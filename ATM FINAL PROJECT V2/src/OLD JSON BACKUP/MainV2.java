//public class MainV2 {
//    public static void main(String[] args) {
//
//        DataStore store = JsonDataStore.getInstance("data.json");
//        LogService logService = new LogService("logs.json");
//        ATMResources resources = new ATMResources("resources.json", logService);
//
//        BankService bankService = new SimpleBankService(store, logService);
//        MaintenanceService maintenanceService =
//                new MaintenanceServiceImpl(resources, logService);
//
//        ATM atm = new ATM(bankService, maintenanceService, resources, logService);
//        atm.setVersion(2);   // V2 → Technician FULL MAINTENANCE
//        atm.start();
//    }
//}
