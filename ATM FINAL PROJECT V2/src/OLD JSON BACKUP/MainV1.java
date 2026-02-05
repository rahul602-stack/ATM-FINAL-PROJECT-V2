//public class MainV1 {
//
//    public static void main(String[] args) {
//
//        // ---- JSON-based services ----
//        LogService logService = new LogService("logs.json");
//
//        // ATM physical resources (cash, paper, status)
//        ATMResources resources = new ATMResources("resources.json", logService);
//
//        // JSON persistence for bank data
//        DataStore dataStore = new JsonDataStore("data.json");
//        dataStore.load();
//
//        BankService bankService = new SimpleBankService(dataStore, logService);
//
//        // Technician service (read-only in V1)
//        MaintenanceService maintenanceService =
//                new MaintenanceServiceImpl(resources, logService);
//
//        // ---- Start ATM (Version 1) ----
//        ATM atm = new ATM(bankService, maintenanceService, resources, logService);
//        atm.setVersion(1);
//        atm.start();
//    }
//}
