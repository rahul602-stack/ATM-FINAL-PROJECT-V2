import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class ATM {

    private final BankService bankService;
    private final MaintenanceService maintenanceService; // kept for UML consistency
    private final ATMResources resources;
    private final LogService logService;
    private final Session session = new Session();

    private int version = 1;

    public ATM(BankService bankService,
               MaintenanceService maintenanceService,
               ATMResources resources,
               LogService logService) {
        this.bankService = bankService;
        this.maintenanceService = maintenanceService;
        this.resources = resources;
        this.logService = logService;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public void start() {
        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== ATM SYSTEM (V" + version + ") =====");
            System.out.println("1) Customer");
            System.out.println("2) Technician");
            System.out.println("0) Exit");
            System.out.print("Choose: ");

            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1" -> customerFlow(sc);
                case "2" -> technicianFlow(sc);
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ===================== CUSTOMER (same in V1 and V2) =====================
    private void customerFlow(Scanner sc) {
        if (!resources.isInService()) {
            System.out.println("ATM is OUT OF SERVICE. Please try later.");
            return;
        }

        if (!authenticateCustomer(sc)) return;

        while (true) {
            System.out.println("\n--- Customer Menu ---");
            System.out.println("1) Check Balance");
            System.out.println("2) Deposit Funds");
            System.out.println("3) Withdraw Cash ");
            System.out.println("4) Transfer Funds");
            System.out.println("5) Transaction History");
            System.out.println("9) Logout");
            System.out.print("Choose: ");

            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> checkBalance(sc);
                case "2" -> depositFunds(sc);
                case "3" -> withdrawWithNotes(sc);
                case "4" -> transferFunds(sc);
                case "5" -> transactionHistory();
                case "9" -> {
                    session.logout();
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private boolean authenticateCustomer(Scanner sc) {
        System.out.print("\nUsername/Card: ");
        String user = sc.nextLine().trim();
        System.out.print("PIN: ");
        String pin = sc.nextLine().trim();

        boolean ok = bankService.authenticate(user, pin);
        if (!ok) {
            System.out.println("Login failed.");
            logService.log("CUSTOMER: Login FAILED card=" + user);
            return false;
        }

        session.login(user);
        System.out.println("Login successful.");
        logService.log("CUSTOMER: Login SUCCESS card=" + user);
        return true;
    }

    private void checkBalance(Scanner sc) {
        double bal = bankService.getBalance(session.getCardNumber());
        System.out.println("Balance: €" + bal);
        logService.log("CUSTOMER: Balance card=" + session.getCardNumber() + " = €" + bal);
        offerReceipt(sc, "Check Balance", "Balance: €" + bal);
    }

    private void depositFunds(Scanner sc) {
        Double amt = readAmountOrCancel(sc, "Enter deposit amount (€)");
        if (amt == null) return;

        boolean ok = bankService.deposit(session.getCardNumber(), amt);
        if (!ok) {
            System.out.println("Deposit failed.");
            logService.log("CUSTOMER: Deposit FAILED card=" + session.getCardNumber() + " amount=€" + amt);
            return;
        }

        // deposit money is stored physically inside ATM
        resources.addCollectedMoney((int) Math.round(amt));

        System.out.println("✅ Deposit successful (DB updated).");
        showUpdatedBalance();

        logService.log("CUSTOMER: Deposit SUCCESS card=" + session.getCardNumber() + " amount=€" + amt);
        offerReceipt(sc, "Deposit Funds", "Deposited: €" + amt);
    }

    // Withdraw with notes: 10/20/50/100
    private void withdrawWithNotes(Scanner sc) {
        Integer note = chooseNoteOrCancel(sc);
        if (note == null) return;

        Integer count = readIntOrCancel(sc, "How many notes of €" + note + " ?");
        if (count == null) return;

        int amount = note * count;

        if (!resources.hasCash(amount)) {
            System.out.println("ATM has insufficient cash.");
            logService.log("CUSTOMER: Withdraw FAILED (ATM cash low) card=" + session.getCardNumber() + " amount=€" + amount);
            return;
        }

        boolean ok = bankService.withdraw(session.getCardNumber(), amount);
        if (!ok) {
            System.out.println("Withdraw failed (insufficient balance).");
            logService.log("CUSTOMER: Withdraw FAILED (balance) card=" + session.getCardNumber() + " amount=€" + amount);
            return;
        }

        resources.removeCash(amount);

        System.out.println("✅ Withdraw successful (DB updated). Please take your cash: €" + amount);
        showUpdatedBalance();

        logService.log("CUSTOMER: Withdraw SUCCESS card=" + session.getCardNumber()
                + " amount=€" + amount + " (" + count + " x €" + note + ")");
        offerReceipt(sc, "Withdraw Cash", "Withdrawn: €" + amount + " (" + count + " x €" + note + ")");
    }

    private void transferFunds(Scanner sc) {
        System.out.print("Enter target account number (or 0 to cancel): ");
        String target = sc.nextLine().trim();
        if ("0".equals(target)) return;

        Double amt = readAmountOrCancel(sc, "Enter transfer amount (€)");
        if (amt == null) return;

        boolean ok = bankService.transfer(session.getCardNumber(), target, amt);
        if (!ok) {
            System.out.println("Transfer failed (invalid target or insufficient funds).");
            logService.log("CUSTOMER: Transfer FAILED from=" + session.getCardNumber() + " to=" + target + " amount=€" + amt);
            return;
        }

        System.out.println("✅ Transfer successful (DB updated). Sent €" + amt + " to " + target);
        showUpdatedBalance();

        logService.log("CUSTOMER: Transfer SUCCESS from=" + session.getCardNumber() + " to=" + target + " amount=€" + amt);
        offerReceipt(sc, "Transfer Funds", "Transferred €" + amt + " to account " + target);
    }

    private void showUpdatedBalance() {
        double bal = bankService.getBalance(session.getCardNumber());
        System.out.println("👉 Updated balance: €" + bal);
    }

    // Transaction history (simple): show last 10 customer log entries for this card
    private void transactionHistory() {
        String all = logService.getAll();
        String card = session.getCardNumber();

        System.out.println("\n--- Transaction History (Last 10) for " + card + " ---");

        String[] lines = all.split("\n");
        List<String> matched = new ArrayList<>();
        for (String line : lines) {
            if (line.contains("CUSTOMER:") && line.contains(card)) {
                matched.add(line);
            }
        }

        if (matched.isEmpty()) {
            System.out.println("No history found yet.");
            return;
        }

        int start = Math.max(0, matched.size() - 10);
        for (int i = start; i < matched.size(); i++) {
            System.out.println(matched.get(i));
        }
    }

    // Receipt consumes 1 paper + 1 ink
    private void offerReceipt(Scanner sc, String action, String details) {
        System.out.print("Print receipt? (yes/no): ");
        if (!sc.nextLine().trim().toLowerCase().startsWith("y")) return;

        if (!resources.hasPaper(1)) {
            System.out.println("Cannot print receipt (no paper).");
            return;
        }
        if (!resources.hasInk(1)) {
            System.out.println("Cannot print receipt (no ink).");
            return;
        }

        resources.usePaper(1);
        resources.useInk(1);

        System.out.println("\n--- RECEIPT ---");
        System.out.println("Transaction: " + action);
        System.out.println(details);
        System.out.println("Thank you.");
        System.out.println("---------------\n");

        logService.log("CUSTOMER: Receipt printed card=" + session.getCardNumber() + " action=" + action);
    }

    private Integer chooseNoteOrCancel(Scanner sc) {
        while (true) {
            System.out.println("\nChoose note value:");
            System.out.println("1) €10");
            System.out.println("2) €20");
            System.out.println("3) €50");
            System.out.println("4) €100");
            System.out.println("0) Cancel");
            System.out.print("Choose: ");

            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> { return 10; }
                case "2" -> { return 20; }
                case "3" -> { return 50; }
                case "4" -> { return 100; }
                case "0" -> { return null; }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // ===================== TECHNICIAN =====================
    private void technicianFlow(Scanner sc) {
        System.out.print("\nTech Username: ");
        String u = sc.nextLine().trim();
        System.out.print("PIN: ");
        String p = sc.nextLine().trim();

        // Educational credentials
        if (!("tech".equals(u) && "1234".equals(p))) {
            System.out.println("Access denied.");
            logService.log("TECH: Login FAILED username=" + u);
            return;
        }

        logService.log("TECH: Login SUCCESS");

        if (version == 1) technicianMenuV1(sc);
        else technicianMenuV2(sc);
    }

    // V1: read-only status
    private void technicianMenuV1(Scanner sc) {
        while (true) {
            System.out.println("\n--- Technician Dashboard (V1 Read Only) ---");
            printStatus();

            System.out.println("\n1) Check ATM Status");
            System.out.println("2) View Logs");
            System.out.println("9) Logout");
            System.out.print("Choose: ");

            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> printStatus();
                case "2" -> {
                    System.out.println("\n--- LOGS ---");
                    System.out.println(logService.getAll());
                }
                case "9" -> {
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    // V2: maintenance + diagnostics + hardware upgrade
    private void technicianMenuV2(Scanner sc) {
        while (true) {
            System.out.println("\n--- Technician (V2 Maintenance) ---");
            printStatus();

            System.out.println("\n1) Refill Cash");
            System.out.println("2) Refill Paper");
            System.out.println("3) Refill Ink");
            System.out.println("4) Collect Stored Cash");
            System.out.println("5) Set ATM In/Out of Service");
            System.out.println("6) Update Software");
            System.out.println("7) Check ATM Status");
            System.out.println("8) View Logs");
            System.out.println("10) On-site Diagnostics");
            System.out.println("11) Upgrade Hardware (Simulated)");
            System.out.println("9) Logout");
            System.out.print("Choose: ");

            String c = sc.nextLine().trim();
            switch (c) {
                case "1" -> {
                    Integer v = readIntOrCancel(sc, "Enter cash amount to add (€)");
                    if (v != null) resources.addCash(v);
                }
                case "2" -> {
                    Integer v = readIntOrCancel(sc, "Enter paper units to add");
                    if (v != null) resources.addPaper(v);
                }
                case "3" -> {
                    Integer v = readIntOrCancel(sc, "Enter ink units to add");
                    if (v != null) resources.addInk(v);
                }
                case "4" -> {
                    int collected = resources.collectMoney();
                    System.out.println("Collected stored cash: €" + collected);
                }
                case "5" -> {
                    System.out.println("1) Set IN SERVICE");
                    System.out.println("2) Set OUT OF SERVICE");
                    System.out.print("Choose: ");
                    String m = sc.nextLine().trim();
                    if ("1".equals(m)) resources.setInService(true);
                    else if ("2".equals(m)) resources.setInService(false);
                    else System.out.println("Invalid.");
                }
                case "6" -> {
                    System.out.print("Enter new software version (or 0 to cancel): ");
                    String v = sc.nextLine().trim();
                    if (!"0".equals(v)) {
                        resources.updateSoftware(v);
                        System.out.println("Software updated to v" + resources.getSoftwareVersion());
                    }
                }
                case "7" -> printStatus();
                case "8" -> {
                    System.out.println("\n--- LOGS ---");
                    System.out.println(logService.getAll());
                }

                // ✅ NEW: On-site Diagnostics
                case "10" -> {
                    System.out.println("\n--- ON-SITE DIAGNOSTICS ---");
                    printStatus();
                    System.out.println("Diagnostics Result: OK (no critical faults detected).");
                    logService.log("TECH: On-site diagnostics performed");
                }

                // ✅ NEW: Hardware Upgrade (Simulated)
                case "11" -> {
                    System.out.println("\n--- HARDWARE UPGRADE (SIMULATED) ---");
                    System.out.println("This simulates replacing printer & cash cassette components.");

                    // Simple simulation: top up resources + log it
                    resources.addPaper(50);
                    resources.addInk(50);
                    resources.addCash(1000);

                    System.out.println("Hardware upgraded: +50 paper, +50 ink, +€1000 cash");
                    logService.log("TECH: Hardware upgrade simulated (paper+ink+cash refilled)");
                }

                case "9" -> {
                    System.out.println("Logged out.");
                    return;
                }
                default -> System.out.println("Invalid option.");
            }
        }
    }

    private void printStatus() {
        System.out.println("ATM In Service: " + resources.isInService());
        System.out.println("Cash Available: €" + resources.getCashAvailable());
        System.out.println("Paper Available: " + resources.getPaperAvailable());
        System.out.println("Ink Available: " + resources.getInkAvailable());
        System.out.println("Stored/Collected Cash: €" + resources.getCollectedMoney());
        System.out.println("Software Version: v" + resources.getSoftwareVersion());
    }

    // ===================== INPUT HELPERS =====================
    private static Double readAmountOrCancel(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt + " (0 to cancel): ");
            String in = sc.nextLine().trim();
            try {
                double v = Double.parseDouble(in);
                if (v == 0) return null;
                if (v > 0) return v;
            } catch (Exception ignored) {}
            System.out.println("Invalid amount.");
        }
    }

    private static Integer readIntOrCancel(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt + " (0 to cancel): ");
            String in = sc.nextLine().trim();
            try {
                int v = Integer.parseInt(in);
                if (v == 0) return null;
                if (v > 0) return v;
            } catch (Exception ignored) {}
            System.out.println("Invalid number.");
        }
    }
}
