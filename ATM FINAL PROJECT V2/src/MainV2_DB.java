public class MainV2_DB {
    public static void main(String[] args) {

        LogService logService = new LogService("logs.json");
        ATMResources resources = new ATMResources("resources.json", logService);

        String url = "jdbc:postgresql://localhost:5433/atmdb";
        String user = "postgres";
        String pass = "Rahulsurya879!";

        JdbcDataStore jdbcStore = new JdbcDataStore(url, user, pass);
        BankService bankService = new JdbcBankService(jdbcStore, logService);

        MaintenanceService maintenanceService = new MaintenanceServiceImpl(resources, logService);

        ATM atm = new ATM(bankService, maintenanceService, resources, logService);
        atm.setVersion(2);
        atm.start();
    }
}
