public class Session {
    private String cardNumber;
    private boolean authenticated;

    public void login(String cardNumber) {
        this.cardNumber = cardNumber;
        this.authenticated = true;
    }

    public void logout() {
        this.cardNumber = null;
        this.authenticated = false;
    }

    public boolean isAuthenticated() {
        return authenticated;
    }

    public String getCardNumber() {
        return cardNumber;
    }
}
