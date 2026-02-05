public interface
BankService {
    boolean authenticate(String cardNumber, String pin);
    double getBalance(String cardNumber);
    boolean deposit(String cardNumber, double amount);
    boolean withdraw(String cardNumber, double amount);
    boolean transfer(String fromCardNumber, String toAccountNumber, double amount);
}
