public class Account {
    private final String accountNumber;
    private double balance;
    private final String cardNumber; // Card 1–1 Account link

    public Account(String accountNumber, double balance, String cardNumber) {
        this.accountNumber = accountNumber;
        this.balance = balance;
        this.cardNumber = cardNumber;
    }

    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public String getCardNumber() { return cardNumber; }

    public void credit(double amount) {
        balance += amount;
    }

    public boolean debit(double amount) {
        if (amount <= 0) return false;
        if (balance < amount) return false;
        balance -= amount;
        return true;
    }
}
