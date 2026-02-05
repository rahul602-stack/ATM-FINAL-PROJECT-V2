import java.math.BigDecimal;

public class JdbcBankService implements BankService {

    private final JdbcDataStore store;
    private final LogService logService;

    public JdbcBankService(JdbcDataStore store, LogService logService) {
        this.store = store;
        this.logService = logService;
    }

    @Override
    public boolean authenticate(String cardNumber, String pin) {
        boolean ok = store.authenticateCard(cardNumber, pin);
        if (!ok) logService.log("DB: Auth failed for card=" + cardNumber);
        else logService.log("DB: Auth success for card=" + cardNumber);
        return ok;
    }

    @Override
    public double getBalance(String cardNumber) {
        BigDecimal bal = store.getBalanceByCard(cardNumber);
        logService.log("DB: Balance checked for card=" + cardNumber + " balance=" + bal);
        return bal.doubleValue();
    }

    @Override
    public boolean deposit(String cardNumber, double amount) {
        BigDecimal a = BigDecimal.valueOf(amount);
        boolean ok = store.depositByCard(cardNumber, a);
        if (ok) logService.log("DB: Deposit " + a + " for card=" + cardNumber);
        else logService.log("DB: Deposit failed " + a + " for card=" + cardNumber);
        return ok;
    }

    @Override
    public boolean withdraw(String cardNumber, double amount) {
        BigDecimal a = BigDecimal.valueOf(amount);
        boolean ok = store.withdrawByCard(cardNumber, a);
        if (ok) logService.log("DB: Withdraw " + a + " for card=" + cardNumber);
        else logService.log("DB: Withdraw failed " + a + " for card=" + cardNumber);
        return ok;
    }

    @Override
    public boolean transfer(String fromCardNumber, String toAccountNumber, double amount) {
        BigDecimal a = BigDecimal.valueOf(amount);
        boolean ok = store.transferByCardToAccount(fromCardNumber, toAccountNumber, a);
        if (ok) logService.log("DB: Transfer " + a + " from card=" + fromCardNumber + " to account=" + toAccountNumber);
        else logService.log("DB: Transfer failed " + a + " from card=" + fromCardNumber + " to account=" + toAccountNumber);
        return ok;
    }
}
