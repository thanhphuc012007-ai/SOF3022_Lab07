package poly.edu.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import poly.edu.entity.Workshop;
import poly.edu.repository.WorkshopRepository;
import poly.edu.repository.RegistrationRepository;
import poly.edu.repository.WorkshopReportRepository;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/advanced")
public class AdvancedQueryController {
    private final WorkshopRepository workshopRepository;
    private final RegistrationRepository registrationRepository;
    private final WorkshopReportRepository reportRepository;

    public AdvancedQueryController(WorkshopRepository workshopRepository,
            RegistrationRepository registrationRepository,
            WorkshopReportRepository reportRepository) {
        this.workshopRepository = workshopRepository;
        this.registrationRepository = registrationRepository;
        this.reportRepository = reportRepository;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("workshops", workshopRepository.findAll());
        model.addAttribute("workshopResults", java.util.List.of());
        model.addAttribute("registrationResults", java.util.List.of());
        model.addAttribute("reports", reportRepository.getWorkshopReport());
        model.addAttribute("topWorkshops", workshopRepository.findMostRegistered());
        model.addAttribute("activeWorkshops", workshopRepository.findActiveNamed(true));
        return "advanced/index";
    }

    // BAI 1: DSL / Derived Query Method
    @GetMapping("/dsl")
    public String dsl(@RequestParam(required = false) String topic,
                      @RequestParam(required = false) Boolean active,
                      @RequestParam(required = false) Double minFee,
                      @RequestParam(required = false) Double maxFee,
                      @RequestParam(required = false) String keyword,
                      @RequestParam(required = false) LocalDate afterDate,
                      Model model) {
        List<Workshop> results = workshopRepository.findAll();
        if (keyword != null && !keyword.isBlank()) {
            results = intersect(results, workshopRepository.findByTitleContainingIgnoreCase(keyword.trim()));
        }
        if (topic != null && !topic.isBlank()) {
            results = intersect(results, workshopRepository.findByTopicContainingIgnoreCase(topic.trim()));
        }
        if (active != null) {
            results = intersect(results, workshopRepository.findByActive(active));
        }
        if (minFee != null && maxFee != null) {
            results = intersect(results, workshopRepository.findByFeeBetween(minFee, maxFee));
        } else if (minFee != null) {
            final Double min = minFee;
            results = results.stream().filter(w -> w.getFee() != null && w.getFee() >= min).toList();
        } else if (maxFee != null) {
            final Double max = maxFee;
            results = results.stream().filter(w -> w.getFee() != null && w.getFee() <= max).toList();
        }
        if (afterDate != null) {
            results = intersect(results, workshopRepository.findByStartDateAfter(afterDate));
        }
        model.addAttribute("workshopResults", results);
        model.addAttribute("mode", "DSL");
        return load(model);
    }

    private List<Workshop> intersect(List<Workshop> current, List<Workshop> found) {
        return current.stream().filter(found::contains).toList();
    }

    // BAI 2: @Query JPQL
    @GetMapping("/jpql")
    public String jpql(@RequestParam(required=false) String keyword,
                       @RequestParam(required=false) String topic,
                       @RequestParam(required=false) Double minFee,
                       @RequestParam(required=false) Double maxFee,
                       @RequestParam(required=false) Boolean active, Model model) {
        model.addAttribute("workshopResults", workshopRepository.searchAdvanced(
            blankToNull(keyword), blankToNull(topic), minFee, maxFee, active));
        model.addAttribute("mode", "JPQL");
        return load(model);
    }

    // BAI 3: Registration
    @GetMapping("/registrations")
    public String registrations(@RequestParam(required=false) String email,
            @RequestParam(required=false) Boolean paid,
            @RequestParam(required=false) Integer workshopId,
            @RequestParam(required=false) LocalDate fromDate,
            @RequestParam(required=false) String student, Model model) {
        model.addAttribute("registrationResults", registrationRepository.searchRegistrations(
            blankToNull(email), paid, workshopId, fromDate, blankToNull(student)));
        model.addAttribute("workshops", workshopRepository.findAll());
        return load(model);
    }

    // BAI 4: search + sort + pagination, 4 items/page
    @GetMapping("/page")
    public String page(@RequestParam(required=false) String keyword,
            @RequestParam(defaultValue="0") int page,
            @RequestParam(defaultValue="startDate") String sort,
            @RequestParam(defaultValue="asc") String dir, Model model) {
        String[] allowed = {"title", "fee", "startDate"};
        if (java.util.Arrays.stream(allowed).noneMatch(sort::equals)) sort = "startDate";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), 4, Sort.by(direction, sort));
        Page<Workshop> result = workshopRepository.searchPage(blankToNull(keyword), pageable);
        model.addAttribute("pageResult", result);
        model.addAttribute("keyword", keyword);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        return "advanced/page";
    }

    private String load(Model model) {
        if (!model.containsAttribute("workshops")) model.addAttribute("workshops", workshopRepository.findAll());
        if (!model.containsAttribute("workshopResults")) model.addAttribute("workshopResults", java.util.List.of());
        if (!model.containsAttribute("registrationResults")) model.addAttribute("registrationResults", java.util.List.of());
        if (!model.containsAttribute("reports")) model.addAttribute("reports", reportRepository.getWorkshopReport());
        if (!model.containsAttribute("topWorkshops")) model.addAttribute("topWorkshops", workshopRepository.findMostRegistered());
        if (!model.containsAttribute("activeWorkshops")) model.addAttribute("activeWorkshops", workshopRepository.findActiveNamed(true));
        return "advanced/index";
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
