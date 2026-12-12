package poly.edu.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import poly.edu.entity.Workshop;
import java.time.LocalDate;
import java.util.List;

public interface WorkshopRepository extends JpaRepository<Workshop, Integer> {

    // BAI 1: DSL / Derived Query Method
    List<Workshop> findByTopicContainingIgnoreCase(String topic);
    List<Workshop> findByActive(Boolean active);
    List<Workshop> findByFeeBetween(Double minFee, Double maxFee);
    List<Workshop> findByTitleContainingIgnoreCase(String keyword);
    List<Workshop> findByStartDateAfter(LocalDate date);

    // BAI 2: JPQL voi dieu kien tuy chon
    @Query("SELECT w FROM Workshop w WHERE " +
           "(:keyword IS NULL OR LOWER(w.title) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:topic IS NULL OR LOWER(w.topic) LIKE LOWER(CONCAT('%', :topic, '%'))) AND " +
           "(:minFee IS NULL OR w.fee >= :minFee) AND " +
           "(:maxFee IS NULL OR w.fee <= :maxFee) AND " +
           "(:active IS NULL OR w.active = :active)")
    List<Workshop> searchAdvanced(
        @Param("keyword") String keyword,
        @Param("topic") String topic,
        @Param("minFee") Double minFee,
        @Param("maxFee") Double maxFee,
        @Param("active") Boolean active
    );

    // BAI 4: tim kiem + phan trang
    @Query("SELECT w FROM Workshop w WHERE " +
           "(:keyword IS NULL OR LOWER(w.title) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Workshop> searchPage(@Param("keyword") String keyword, Pageable pageable);

    // BAI 6: Goi NamedQuery khai bao trong Entity
    @Query(name = "Workshop.findByActive")
    List<Workshop> findActiveNamed(@Param("active") Boolean active);

    // BAI 6: Native SQL - workshop co nhieu luot dang ky nhat
    @Query(value = "SELECT TOP 1 w.* FROM Workshops w " +
                   "LEFT JOIN Registrations r ON r.WorkshopId = w.Id " +
                   "GROUP BY w.Id, w.Title, w.Topic, w.Fee, w.StartDate, w.Capacity, w.Active " +
                   "ORDER BY COUNT(r.Id) DESC", nativeQuery = true)
    List<Workshop> findMostRegistered();
}
