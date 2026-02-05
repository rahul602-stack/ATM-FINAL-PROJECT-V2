//import java.io.*;
//import java.util.ArrayList;
//import java.util.List;
//
//public class JsonDataStore implements DataStore {
//
//    private static JsonDataStore instance;
//    private final String filePath;
//
//    private final List<Card> cards = new ArrayList<>();
//    private final List<Account> accounts = new ArrayList<>();
//
//    private JsonDataStore(String fileName) {
//        // ✅ Force file to be in project working directory (absolute)
//        this.filePath = new File(System.getProperty("user.dir"), fileName).getAbsolutePath();
//
//        System.out.println("DATA FILE USED: " + this.filePath);
//
//        load();
//
//        // ✅ Ensure both demo users always exist (fixes your issue permanently)
//        ensureDemoUsersExist();
//
//        save();
//    }
//
//    public static JsonDataStore getInstance(String fileName) {
//        if (instance == null) instance = new JsonDataStore(fileName);
//        return instance;
//    }
//
//    public List<Card> getCards() { return cards; }
//    public List<Account> getAccounts() { return accounts; }
//
//    @Override
//    public void load() {
//        cards.clear();
//        accounts.clear();
//
//        File f = new File(filePath);
//        if (!f.exists()) return;
//
//        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
//            String json = br.lines().reduce("", (a, b) -> a + b).trim();
//
//            String cardsArr = extractArray(json, "cards");
//            for (String obj : splitObjects(cardsArr)) {
//                String cardNumber = SimpleJson.getString(obj, "cardNumber", "");
//                String pin = SimpleJson.getString(obj, "pin", "");
//                if (!cardNumber.isEmpty()) cards.add(new Card(cardNumber, pin));
//            }
//
//            String accountsArr = extractArray(json, "accounts");
//            for (String obj : splitObjects(accountsArr)) {
//                String accNo = SimpleJson.getString(obj, "accountNumber", "");
//                double bal = parseDouble(SimpleJson.getString(obj, "balance", "0"));
//                String cardNumber = SimpleJson.getString(obj, "cardNumber", "");
//                if (!accNo.isEmpty()) accounts.add(new Account(accNo, bal, cardNumber));
//            }
//        } catch (Exception ignored) {}
//    }
//
//    @Override
//    public void save() {
//        StringBuilder sb = new StringBuilder();
//        sb.append("{");
//
//        sb.append("\"cards\":[");
//        for (int i = 0; i < cards.size(); i++) {
//            if (i > 0) sb.append(",");
//            Card c = cards.get(i);
//            sb.append("{")
//                    .append("\"cardNumber\":\"").append(escape(c.getCardNumber())).append("\",")
//                    .append("\"pin\":\"").append(escape(c.getPin())).append("\"")
//                    .append("}");
//        }
//        sb.append("],");
//
//        sb.append("\"accounts\":[");
//        for (int i = 0; i < accounts.size(); i++) {
//            if (i > 0) sb.append(",");
//            Account a = accounts.get(i);
//            sb.append("{")
//                    .append("\"accountNumber\":\"").append(escape(a.getAccountNumber())).append("\",")
//                    .append("\"balance\":\"").append(a.getBalance()).append("\",")
//                    .append("\"cardNumber\":\"").append(escape(a.getCardNumber())).append("\"")
//                    .append("}");
//        }
//        sb.append("]");
//
//        sb.append("}");
//
//        try (FileWriter fw = new FileWriter(filePath)) {
//            fw.write(sb.toString());
//        } catch (Exception ignored) {}
//    }
//
//    // ✅ This is the IMPORTANT fix: user2 will always exist after program starts
//    private void ensureDemoUsersExist() {
//        ensureCard("user1", "1111");
//        ensureCard("user2", "2222");
//
//        ensureAccount("ACC1001", 500.0, "user1");
//        ensureAccount("ACC2002", 1200.0, "user2");
//
//        // Also: ensure each account's card exists (integrity)
//        // (already ensured above)
//    }
//
//    private void ensureCard(String cardNumber, String pin) {
//        for (Card c : cards) {
//            if (c.getCardNumber().equals(cardNumber)) {
//                // If exists but PIN wrong, fix it (so login works)
//                if (!c.getPin().equals(pin)) {
//                    cards.remove(c);
//                    cards.add(new Card(cardNumber, pin));
//                }
//                return;
//            }
//        }
//        cards.add(new Card(cardNumber, pin));
//    }
//
//    private void ensureAccount(String accNo, double balance, String cardNumber) {
//        for (Account a : accounts) {
//            if (a.getAccountNumber().equals(accNo)) {
//                // ensure correct linkage
//                if (!a.getCardNumber().equals(cardNumber)) {
//                    accounts.remove(a);
//                    accounts.add(new Account(accNo, a.getBalance(), cardNumber));
//                }
//                return;
//            }
//        }
//        accounts.add(new Account(accNo, balance, cardNumber));
//    }
//
//    // ---- helpers ----
//    private static String escape(String s) {
//        if (s == null) return "";
//        return s.replace("\\", "\\\\").replace("\"", "\\\"");
//    }
//
//    private static double parseDouble(String s) {
//        try { return Double.parseDouble(s); } catch (Exception e) { return 0; }
//    }
//
//    private static String extractArray(String json, String key) {
//        int idx = json.indexOf("\"" + key + "\"");
//        if (idx < 0) return "[]";
//        int start = json.indexOf("[", idx);
//        int end = json.indexOf("]", start);
//        if (start < 0 || end < 0) return "[]";
//        return json.substring(start, end + 1);
//    }
//
//    private static List<String> splitObjects(String arrayJson) {
//        List<String> objs = new ArrayList<>();
//        if (arrayJson == null) return objs;
//        String s = arrayJson.trim();
//        if (!s.startsWith("[") || !s.endsWith("]")) return objs;
//        s = s.substring(1, s.length() - 1).trim();
//        if (s.isEmpty()) return objs;
//
//        String[] parts = s.split("\\},\\{");
//        for (String p : parts) {
//            String obj = p;
//            if (!obj.startsWith("{")) obj = "{" + obj;
//            if (!obj.endsWith("}")) obj = obj + "}";
//            objs.add(obj);
//        }
//        return objs;
//    }
//}
