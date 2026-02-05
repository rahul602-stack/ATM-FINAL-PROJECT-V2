public interface MaintenanceService {
    void refillCash(int amount);
    void refillPaper(int pages);
    int collectMoney();
    void setServiceMode(boolean inService);
    String viewLogs();
}
