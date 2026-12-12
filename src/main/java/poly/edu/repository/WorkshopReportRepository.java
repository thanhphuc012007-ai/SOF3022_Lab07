package poly.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import poly.edu.entity.Workshop;
import poly.edu.projection.WorkshopReport;
import java.util.List;

public interface WorkshopReportRepository extends JpaRepository<Workshop, Integer> {

    // BAI 5: Projection interface + GROUP BY + COUNT + SUM
    @Query("SELECT w.id AS workshopId, w.title AS title, w.topic AS topic, " +
           "COUNT(r.id) AS totalRegistrations, " +
           "SUM(CASE WHEN r.paid = true THEN 1 ELSE 0 END) AS paidRegistrations, " +
           "SUM(CASE WHEN r.paid = false THEN 1 ELSE 0 END) AS unpaidRegistrations, " +
           "SUM(CASE WHEN r.paid = true THEN w.fee ELSE 0 END) AS totalRevenue " +
           "FROM Workshop w LEFT JOIN w.registrations r " +
           "GROUP BY w.id, w.title, w.topic ORDER BY w.id")
    List<WorkshopReport> getWorkshopReport();
}
