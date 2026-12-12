package poly.edu.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import poly.edu.entity.Registration;
import poly.edu.entity.Workshop;
import poly.edu.service.RegistrationService;
import poly.edu.service.WorkshopService;
import java.time.LocalDate;

@Controller
@RequestMapping("/registrations")
public class RegistrationController {
    private final RegistrationService registrationService;
    private final WorkshopService workshopService;

    public RegistrationController(RegistrationService registrationService, WorkshopService workshopService) {
        this.registrationService = registrationService;
        this.workshopService = workshopService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("registrations", registrationService.findAll());
        return "registration/index";
    }

    @GetMapping("/new")
    public String create(Model model) {
        Registration registration = new Registration();
        registration.setRegisterDate(LocalDate.now());
        model.addAttribute("form", registration);
        model.addAttribute("workshops", workshopService.findAll());
        return "registration/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Registration registration = registrationService.findById(id).orElse(null);
        if (registration == null) {
            redirect.addFlashAttribute("error", "Không tìm thấy lượt đăng ký.");
            return "redirect:/registrations";
        }
        model.addAttribute("form", registration);
        model.addAttribute("workshops", workshopService.findAll());
        return "registration/form";
    }

    @PostMapping("/save")
    public String save(@ModelAttribute("form") Registration registration,
                       @RequestParam(required = false) Integer workshopId, RedirectAttributes redirect) {
        Workshop workshop = (workshopId != null) ? workshopService.findById(workshopId).orElse(null) : null;
        if (workshop == null || registration.getStudentName() == null
                || registration.getStudentName().isBlank()
                || registration.getEmail() == null || registration.getEmail().isBlank()) {
            redirect.addFlashAttribute("error", "Vui lòng nhập tên, email và chọn workshop hợp lệ.");
            return "redirect:/registrations";
        }
        registration.setWorkshop(workshop);
        if (registration.getRegisterDate() == null) registration.setRegisterDate(LocalDate.now());
        registrationService.save(registration);
        redirect.addFlashAttribute("message", "Lưu đăng ký thành công.");
        return "redirect:/registrations";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes redirect) {
        if (registrationService.findById(id).isPresent()) {
            registrationService.delete(id);
            redirect.addFlashAttribute("message", "Xóa đăng ký thành công.");
        }
        return "redirect:/registrations";
    }
}
