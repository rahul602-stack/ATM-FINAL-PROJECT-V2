import java.sql.*;
import java.math.BigDecimal;

public class JdbcDataStore implements DataStore {

    private final String url;
    private final String user;
    private final String pass;

    public JdbcDataStore(String url, String user, String pass) {
        this.url = url;
        this.user = user;
        this.pass = pass;
    }

    private Connection conn() throws SQLException {
        return DriverManager.getConnection(url, user, pass);
    }

    @Override
    public void load() { /* DB is live */ }

    @Override
    public void save() { /* DB updates immediately */ }

    // ---------------- AUTH & BALANCE ----------------

    public boolean authenticateCard(String cardNumber, String pin) {
        String sql = "SELECT 1 FROM cards WHERE card_number = ? AND pin = ?";
        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, cardNumber.trim());
            ps.setString(2, pin.trim());

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("DB auth error: " + e.getMessage());
            return false;
        }
    }

    public BigDecimal getBalanceByCard(String cardNumber) {
        String sql = "SELECT balance FROM accounts WHERE card_number = ?";
        try (Connection c = conn();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, cardNumber.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return BigDecimal.ZERO;
                return rs.getBigDecimal("balance");
            }
        } catch (SQLException e) {
            System.out.println("DB getBalance error: " + e.getMessage());
            return BigDecimal.ZERO;
        }
    }

    // ---------------- TRANSACTION LOGGING ----------------

    private void insertTx(Connection c,
                          String txType,
                          BigDecimal amount,
                          String fromCard,
                          String toAccount,
                          String status) throws SQLException {

        String sql = """
            INSERT INTO transactions(tx_type, amount, from_card, to_account, status)
            VALUES (?, ?, ?, ?, ?)
        """;

        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, txType);
            ps.setBigDecimal(2, amount == null ? BigDecimal.ZERO : amount);
            ps.setString(3, fromCard);
            ps.setString(4, toAccount);
            ps.setString(5, status);
            ps.executeUpdate();
        }
    }

    // ---------------- DEPOSIT ----------------

    public boolean depositByCard(String cardNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;

        String update = "UPDATE accounts SET balance = balance + ? WHERE card_number = ?";

        try (Connection c = conn()) {
            c.setAutoCommit(false);

            boolean ok;
            try (PreparedStatement ps = c.prepareStatement(update)) {
                ps.setBigDecimal(1, amount);
                ps.setString(2, cardNumber.trim());
                ok = (ps.executeUpdate() == 1);
            }

            insertTx(c, "DEPOSIT", amount, cardNumber.trim(), null, ok ? "SUCCESS" : "FAILED");

            if (ok) c.commit(); else c.rollback();
            return ok;

        } catch (SQLException e) {
            System.out.println("DB deposit error: " + e.getMessage());
            return false;
        }
    }

    // ---------------- WITHDRAW ----------------

    public boolean withdrawByCard(String cardNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;

        String lockSql = "SELECT balance FROM accounts WHERE card_number = ? FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = balance - ? WHERE card_number = ?";

        try (Connection c = conn()) {
            c.setAutoCommit(false);

            BigDecimal balance;
            try (PreparedStatement ps = c.prepareStatement(lockSql)) {
                ps.setString(1, cardNumber.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        insertTx(c, "WITHDRAW", amount, cardNumber.trim(), null, "FAILED");
                        c.rollback();
                        return false;
                    }
                    balance = rs.getBigDecimal("balance");
                }
            }

            if (balance.compareTo(amount) < 0) {
                insertTx(c, "WITHDRAW", amount, cardNumber.trim(), null, "FAILED");
                c.rollback();
                return false;
            }

            int updated;
            try (PreparedStatement ps = c.prepareStatement(updateSql)) {
                ps.setBigDecimal(1, amount);
                ps.setString(2, cardNumber.trim());
                updated = ps.executeUpdate();
            }

            boolean ok = (updated == 1);
            insertTx(c, "WITHDRAW", amount, cardNumber.trim(), null, ok ? "SUCCESS" : "FAILED");

            if (ok) c.commit(); else c.rollback();
            return ok;

        } catch (SQLException e) {
            System.out.println("DB withdraw error: " + e.getMessage());
            return false;
        }
    }

    // ---------------- TRANSFER ----------------

    public boolean transferByCardToAccount(String fromCardNumber, String toAccountNumber, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) return false;

        String lockFrom = "SELECT balance FROM accounts WHERE card_number = ? FOR UPDATE";
        String lockTo = "SELECT account_number FROM accounts WHERE account_number = ? FOR UPDATE";
        String debit = "UPDATE accounts SET balance = balance - ? WHERE card_number = ?";
        String credit = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection c = conn()) {
            c.setAutoCommit(false);

            BigDecimal fromBal;
            try (PreparedStatement ps = c.prepareStatement(lockFrom)) {
                ps.setString(1, fromCardNumber.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        insertTx(c, "TRANSFER", amount, fromCardNumber.trim(), toAccountNumber.trim(), "FAILED");
                        c.rollback();
                        return false;
                    }
                    fromBal = rs.getBigDecimal("balance");
                }
            }

            if (fromBal.compareTo(amount) < 0) {
                insertTx(c, "TRANSFER", amount, fromCardNumber.trim(), toAccountNumber.trim(), "FAILED");
                c.rollback();
                return false;
            }

            // validate target exists
            try (PreparedStatement ps = c.prepareStatement(lockTo)) {
                ps.setString(1, toAccountNumber.trim());
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        insertTx(c, "TRANSFER", amount, fromCardNumber.trim(), toAccountNumber.trim(), "FAILED");
                        c.rollback();
                        return false;
                    }
                }
            }

            // debit sender
            try (PreparedStatement ps = c.prepareStatement(debit)) {
                ps.setBigDecimal(1, amount);
                ps.setString(2, fromCardNumber.trim());
                if (ps.executeUpdate() != 1) {
                    insertTx(c, "TRANSFER", amount, fromCardNumber.trim(), toAccountNumber.trim(), "FAILED");
                    c.rollback();
                    return false;
                }
            }

            // credit receiver
            try (PreparedStatement ps = c.prepareStatement(credit)) {
                ps.setBigDecimal(1, amount);
                ps.setString(2, toAccountNumber.trim());
                if (ps.executeUpdate() != 1) {
                    insertTx(c, "TRANSFER", amount, fromCardNumber.trim(), toAccountNumber.trim(), "FAILED");
                    c.rollback();
                    return false;
                }
            }

            insertTx(c, "TRANSFER", amount, fromCardNumber.trim(), toAccountNumber.trim(), "SUCCESS");
            c.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("DB transfer error: " + e.getMessage());
            return false;
        }
    }
}
