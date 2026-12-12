package poly.edu.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "Workshops")
@NamedQuery(
    name = "Workshop.findByActive",
    query = "SELECT w FROM Workshop w WHERE w.active = :active"
)
public class Workshop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Integer id;

    @Column(name = "Title", nullable = false, length = 150)
    private String title;

    @Column(name = "Topic", nullable = false, length = 100)
    private String topic;

    @Column(name = "Fee", nullable = false)
    private Double fee;

    @Column(name = "StartDate", nullable = false)
    private LocalDate startDate;

    @Column(name = "Capacity", nullable = false)
    private Integer capacity;

    @Column(name = "Active", nullable = false)
    private Boolean active = true;

    @OneToMany(mappedBy = "workshop", fetch = FetchType.LAZY)
    private List<Registration> registrations = new ArrayList<>();

    public Workshop() {}

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public Double getFee() { return fee; }
    public void setFee(Double fee) { this.fee = fee; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public List<Registration> getRegistrations() { return registrations; }
    public void setRegistrations(List<Registration> registrations) { this.registrations = registrations; }
}
