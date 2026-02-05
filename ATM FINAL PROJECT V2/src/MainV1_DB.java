//public class MainV1_DB {
//    public static void main(String[] args) {
//
//        // Logs + Resources can stay JSON
//        LogService logService = new LogService("logs.json");
//        ATMResources resources = new ATMResources("resources.json", logService);
//
//        // PostgreSQL connection (IMPORTANT: port 5433)
//        String url = "jdbc:postgresql://localhost:5433/atmdb";
//        String user = "postgres";
//        String pass = "Rahulsurya879!";
//
//        JdbcDataStore jdbcStore = new JdbcDataStore(url, user, pass);
//        BankService bankService = new JdbcBankService(jdbcStore, logService);
//
//        MaintenanceService maintenanceService = new MaintenanceServiceImpl(resources, logService);
//
//        ATM atm = new ATM(bankService, maintenanceService, resources, logService);
//        atm.setVersion(1);
//        atm.start();
//    }
//}
