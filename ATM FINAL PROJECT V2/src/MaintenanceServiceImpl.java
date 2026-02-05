public class MaintenanceServiceImpl implements MaintenanceService {

    private final ATMResources resources;
    private final LogService logService;

    public MaintenanceServiceImpl(ATMResources resources, LogService logService) {
        this.resources = resources;
        this.logService = logService;
    }

    @Override
    public void refillCash(int amount) {
        resources.addCash(amount);
    }

    @Override
    public void refillPaper(int pages) {
        resources.addPaper(pages);
    }

    @Override
    public int collectMoney() {
        return resources.collectMoney();
    }

    @Override
    public void setServiceMode(boolean inService) {
        resources.setInService(inService);
    }

    @Override
    public String viewLogs() {
        logService.log("Technician viewed logs.");
        return logService.getAll();
    }
}
