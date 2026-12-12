package poly.edu.projection;

public interface WorkshopReport {
    Integer getWorkshopId();
    String getTitle();
    String getTopic();
    Long getTotalRegistrations();
    Long getPaidRegistrations();
    Long getUnpaidRegistrations();
    Double getTotalRevenue();
}
