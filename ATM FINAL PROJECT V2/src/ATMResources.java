public class ATMResources {

    private int cashAvailable;
    private int paperAvailable;
    private int inkAvailable;
    private boolean inService;
    private int collectedMoney;
    private String softwareVersion;

    private final String filePath;
    private final LogService logService;

    public ATMResources(String filePath, LogService logService) {
        this.filePath = filePath;
        this.logService = logService;

        // Default values (first run)
        this.cashAvailable = 1000;
        this.paperAvailable = 50;
        this.inkAvailable = 50;
        this.inService = true;
        this.collectedMoney = 0;
        this.softwareVersion = "1.0.0";

        loadFromFile();
        saveToFile();
    }

    // ---------- CASH ----------
    public int getCashAvailable() {
        return cashAvailable;
    }

    public boolean hasCash(int amount) {
        return cashAvailable >= amount;
    }

    public void addCash(int amount) {
        if (amount <= 0) return;
        cashAvailable += amount;
        logService.log("TECH: Refill cash +" + amount + "€");
        saveToFile();
    }

    public void removeCash(int amount) {
        if (amount <= 0) return;
        cashAvailable = Math.max(0, cashAvailable - amount);
        saveToFile();
    }

    // ---------- PAPER ----------
    public int getPaperAvailable() {
        return paperAvailable;
    }

    public boolean hasPaper(int units) {
        return paperAvailable >= units;
    }

    public void addPaper(int units) {
        if (units <= 0) return;
        paperAvailable += units;
        logService.log("TECH: Refill paper +" + units);
        saveToFile();
    }

    public void usePaper(int units) {
        if (units <= 0) return;
        paperAvailable = Math.max(0, paperAvailable - units);
        saveToFile();
    }

    // ---------- INK ----------
    public int getInkAvailable() {
        return inkAvailable;
    }

    public boolean hasInk(int units) {
        return inkAvailable >= units;
    }

    public void addInk(int units) {
        if (units <= 0) return;
        inkAvailable += units;
        logService.log("TECH: Refill ink +" + units);
        saveToFile();
    }

    public void useInk(int units) {
        if (units <= 0) return;
        inkAvailable = Math.max(0, inkAvailable - units);
        saveToFile();
    }

    // ---------- SERVICE MODE ----------
    public boolean isInService() {
        return inService;
    }

    public void setInService(boolean inService) {
        this.inService = inService;
        logService.log("TECH: ATM set to " + (inService ? "IN SERVICE" : "OUT OF SERVICE"));
        saveToFile();
    }

    // ---------- STORED CASH (deposits held inside ATM) ----------
    public int getCollectedMoney() {
        return collectedMoney;
    }

    public void addCollectedMoney(int amount) {
        if (amount <= 0) return;
        collectedMoney += amount;
        saveToFile();
    }

    public int collectMoney() {
        int amount = collectedMoney;
        collectedMoney = 0;
        logService.log("TECH: Collected stored cash = " + amount + "€");
        saveToFile();
        return amount;
    }

    // ---------- SOFTWARE ----------
    public String getSoftwareVersion() {
        return softwareVersion;
    }

    public void updateSoftware(String newVersion) {
        if (newVersion == null || newVersion.trim().isEmpty()) return;
        softwareVersion = newVersion.trim();
        logService.log("TECH: Software updated to v" + softwareVersion);
        saveToFile();
    }

    // ---------- SIMPLE JSON STORAGE ----------
    private void loadFromFile() {
        try {
            String json = SimpleJson.readFile(filePath);
            if (json == null || json.trim().isEmpty()) return;

            cashAvailable = SimpleJson.getInt(json, "cashAvailable", cashAvailable);
            paperAvailable = SimpleJson.getInt(json, "paperAvailable", paperAvailable);
            inkAvailable = SimpleJson.getInt(json, "inkAvailable", inkAvailable);
            inService = SimpleJson.getBoolean(json, "inService", inService);
            collectedMoney = SimpleJson.getInt(json, "collectedMoney", collectedMoney);
            softwareVersion = SimpleJson.getString(json, "softwareVersion", softwareVersion);

        } catch (Exception ignored) {}
    }

    private void saveToFile() {
        try {
            String json = "{\n" +
                    "  \"cashAvailable\": " + cashAvailable + ",\n" +
                    "  \"paperAvailable\": " + paperAvailable + ",\n" +
                    "  \"inkAvailable\": " + inkAvailable + ",\n" +
                    "  \"inService\": " + inService + ",\n" +
                    "  \"collectedMoney\": " + collectedMoney + ",\n" +
                    "  \"softwareVersion\": \"" + softwareVersion + "\"\n" +
                    "}";
            SimpleJson.writeFile(filePath, json);
        } catch (Exception ignored) {}
    }
}
