import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DbConnectionTest {


    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5433/atmdb";
        String user = "postgres";
        String pass = "Rahulsurya879!"; // put your real postgres password

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT account_number, balance FROM accounts ORDER BY account_number")) {

            System.out.println("✅ CONNECTED TO POSTGRESQL");

            while (rs.next()) {
                System.out.println(
                        rs.getString("account_number") + " -> " +
                                rs.getDouble("balance"));
            }

        } catch (Exception e) {
            System.out.println("❌ FAILED");
            e.printStackTrace();
        }

        // 👉 CALL SECOND INTEGRATION TEST
        checkNoNegativeBalances();
    }

    // ===== INTEGRATION TEST 2 (NEW – ADDED UNDER FIRST) =====
    // Purpose: Validate business rule using real database data
    public static void checkNoNegativeBalances() {

        String url = "jdbc:postgresql://localhost:5433/atmdb";
        String user = "postgres";
        String pass = "Rahulsurya879!";

        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT account_number, balance FROM accounts")) {

            System.out.println("🔍 CHECKING FOR NEGATIVE BALANCES");

            boolean allValid = true;

            while (rs.next()) {
                String account = rs.getString("account_number");
                double balance = rs.getDouble("balance");

                if (balance < 0) {
                    System.out.println(
                            "❌ NEGATIVE BALANCE FOUND: " +
                                    account + " -> " + balance);
                    allValid = false;
                }
            }

            if (allValid) {
                System.out.println("✅ ALL ACCOUNTS HAVE NON-NEGATIVE BALANCES");
            }

        } catch (Exception e) {
            System.out.println("❌ BALANCE CHECK FAILED");
            e.printStackTrace();
        }
    }
}
