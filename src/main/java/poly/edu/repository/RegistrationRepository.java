package poly.edu.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import poly.edu.entity.Registration;
import java.time.LocalDate;
import java.util.List;

public interface RegistrationRepository extends JpaRepository<Registration, Integer> {
    boolean existsByWorkshop_Id(Integer workshopId);

    // BAI 3: DSL truy van qua quan he Workshop
    List<Registration> findByWorkshop_Id(Integer workshopId);
    List<Registration> findByEmailContainingIgnoreCase(String email);
    List<Registration> findByPaid(Boolean paid);

    // BAI 3: JPQL loc nhieu dieu kien
    @Query("SELECT r FROM Registration r JOIN r.workshop w WHERE " +
           "(:email IS NULL OR LOWER(r.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
           "(:paid IS NULL OR r.paid = :paid) AND " +
           "(:workshopId IS NULL OR w.id = :workshopId) AND " +
           "(:fromDate IS NULL OR r.registerDate >= :fromDate) AND " +
           "(:student IS NULL OR LOWER(r.studentName) LIKE LOWER(CONCAT('%', :student, '%')))")
    List<Registration> searchRegistrations(
        @Param("email") String email,
        @Param("paid") Boolean paid,
        @Param("workshopId") Integer workshopId,
        @Param("fromDate") LocalDate fromDate,
        @Param("student") String student
    );
}
