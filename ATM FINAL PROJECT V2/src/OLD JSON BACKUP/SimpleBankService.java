//public class SimpleBankService implements BankService {
//
//    private final JsonDataStore store;
//    private final LogService logService;
//
//    public SimpleBankService(DataStore store, LogService logService) {
//        this.store = (JsonDataStore) store;
//        this.logService = logService;
//    }
//
//    @Override
//    public boolean authenticate(String cardNumber, String pin) {
//        if (cardNumber == null || pin == null) return false;
//
//        String cn = cardNumber.trim();
//        String p = pin.trim();
//
//        for (Card c : store.getCards()) {
//            if (c.getCardNumber().equals(cn) && c.getPin().equals(p)) {
//                return true;
//            }
//        }
//        return false;
//    }
//
//    @Override
//    public double getBalance(String cardNumber) {
//        Account acc = findAccountByCard(cardNumber.trim());
//        return acc == null ? 0 : acc.getBalance();
//    }
//
//    @Override
//    public boolean deposit(String cardNumber, double amount) {
//        if (amount <= 0) return false;
//
//        Account acc = findAccountByCard(cardNumber.trim());
//        if (acc == null) return false;
//
//        acc.credit(amount);
//        store.save();
//        logService.log("Deposit €" + amount + " to " + cardNumber.trim());
//        return true;
//    }
//
//    @Override
//    public boolean withdraw(String cardNumber, double amount) {
//        if (amount <= 0) return false;
//
//        Account acc = findAccountByCard(cardNumber.trim());
//        if (acc == null) return false;
//
//        boolean ok = acc.debit(amount);
//        if (!ok) return false;
//
//        store.save();
//        logService.log("Withdraw €" + amount + " from " + cardNumber.trim());
//        return true;
//    }
//
//    @Override
//    public boolean transfer(String fromCardNumber, String toAccountNumber, double amount) {
//        if (amount <= 0) return false;
//
//        Account from = findAccountByCard(fromCardNumber.trim());
//        Account to = findAccountByAccountNumber(toAccountNumber.trim());
//
//        if (from == null || to == null) return false;
//        if (!from.debit(amount)) return false;
//
//        to.credit(amount);
//        store.save();
//        logService.log("Transfer €" + amount + " from " + fromCardNumber.trim() + " to " + toAccountNumber.trim());
//        return true;
//    }
//
//    private Account findAccountByCard(String cardNumber) {
//        for (Account a : store.getAccounts()) {
//            if (a.getCardNumber().equals(cardNumber)) return a;
//        }
//        return null;
//    }
//
//    private Account findAccountByAccountNumber(String accNo) {
//        for (Account a : store.getAccounts()) {
//            if (a.getAccountNumber().equals(accNo)) return a;
//        }
//        return null;
//    }
//}
