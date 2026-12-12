package poly.edu.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.Workshop;
import poly.edu.service.WorkshopService;
import java.time.LocalDate;

@Controller
@RequestMapping("/workshops")
public class WorkshopController {
    private final WorkshopService service;

    public WorkshopController(WorkshopService service) {
        this.service = service;
    }

    @GetMapping
    public String index(@RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "id") String sort,
                        @RequestParam(defaultValue = "asc") String dir,
                        Model model) {
        String[] allowed = {"id", "title", "topic", "fee", "startDate", "capacity"};
        boolean valid = false;
        for (String field : allowed) if (field.equals(sort)) valid = true;
        if (!valid) sort = "id";
        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(Math.max(page, 0), 4, Sort.by(direction, sort));
        Page<Workshop> workshopPage = service.findAll(pageable);

        model.addAttribute("workshopPage", workshopPage);
        model.addAttribute("workshops", workshopPage.getContent());
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);
        model.addAttribute("currentPage", workshopPage.getNumber());
        model.addAttribute("totalPages", workshopPage.getTotalPages());
        model.addAttribute("totalItems", workshopPage.getTotalElements());
        model.addAttribute("form", new Workshop());
        return "workshop/index";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Workshop workshop = service.findById(id).orElse(null);
        if (workshop == null) {
            redirect.addFlashAttribute("error", "Không tìm thấy workshop.");
            return "redirect:/workshops";
        }
        model.addAttribute("form", workshop);
        model.addAttribute("workshops", service.findAll());
        return "workshop/form";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new Workshop());
        return "workshop/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("form") Workshop workshop, RedirectAttributes redirect) {
        if (workshop.getTitle() == null || workshop.getTitle().isBlank()
                || workshop.getTopic() == null || workshop.getTopic().isBlank()
                || workshop.getFee() == null || workshop.getFee() < 0
                || workshop.getStartDate() == null || workshop.getCapacity() == null
                || workshop.getCapacity() < 1) {
            redirect.addFlashAttribute("error", "Vui lòng nhập đầy đủ thông tin hợp lệ.");
            return "redirect:/workshops";
        }
        service.save(workshop);
        redirect.addFlashAttribute("message", "Lưu workshop thành công.");
        return "redirect:/workshops";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        if (service.hasRegistrations(id)) {
            redirect.addFlashAttribute("error", "Không thể xóa workshop đã có lượt đăng ký.");
        } else if (service.findById(id).isPresent()) {
            service.delete(id);
            redirect.addFlashAttribute("message", "Xóa workshop thành công.");
        }
        return "redirect:/workshops";
    }
}
