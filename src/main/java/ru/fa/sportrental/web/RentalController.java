package ru.fa.sportrental.web;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.domain.Rental;
import ru.fa.sportrental.domain.RentalStatus;
import ru.fa.sportrental.service.BookingService;
import ru.fa.sportrental.service.CatalogService;
import ru.fa.sportrental.service.ClientService;
import ru.fa.sportrental.service.DomainException;
import ru.fa.sportrental.service.RentalService;
import ru.fa.sportrental.web.form.RentalForm;
import ru.fa.sportrental.web.form.ReturnForm;

import java.time.LocalDateTime;

/**
 * Журнал аренд и операции выдачи и возврата.
 */
@Controller
@RequestMapping("/rentals")
public class RentalController {

    private final RentalService rentalService;
    private final CatalogService catalogService;
    private final ClientService clientService;
    private final BookingService bookingService;

    public RentalController(RentalService rentalService, CatalogService catalogService,
                            ClientService clientService, BookingService bookingService) {
        this.rentalService = rentalService;
        this.catalogService = catalogService;
        this.clientService = clientService;
        this.bookingService = bookingService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String query,
                       @RequestParam(required = false) RentalStatus status,
                       @RequestParam(required = false) String sort,
                       @RequestParam(defaultValue = "desc") String direction,
                       Authentication authentication, Model model) {
        boolean client = authentication.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_CLIENT"));
        model.addAttribute("rentals", client
                ? rentalService.clientHistory(authentication.getName())
                : rentalService.search(query, status, sort, direction));
        model.addAttribute("clientView", client);
        model.addAttribute("statuses", RentalStatus.values());
        model.addAttribute("query", query);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("sort", sort == null ? "startAt" : sort);
        model.addAttribute("direction", direction);
        return "rentals/list";
    }

    @GetMapping("/new")
    public String issueForm(Model model) {
        RentalForm form = new RentalForm();
        form.setStartAt(LocalDateTime.now().withSecond(0).withNano(0));
        form.setDueAt(form.getStartAt().plusHours(2));
        model.addAttribute("rentalForm", form);
        return issueFormModel(model);
    }

    @PostMapping
    public String issue(@Valid @ModelAttribute("rentalForm") RentalForm form,
                        BindingResult bindingResult, Authentication authentication,
                        Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return issueFormModel(model);
        }
        Rental rental;
        try {
            rental = rentalService.issue(form, authentication.getName());
        } catch (DomainException exception) {
            bindingResult.reject("rental.error", exception.getMessage());
            return issueFormModel(model);
        }
        redirectAttributes.addFlashAttribute("successMessage",
                "Выдача №" + rental.getId() + " зарегистрирована");
        return "redirect:/rentals";
    }

    @GetMapping("/{id}/return")
    public String returnForm(@PathVariable Long id, Model model) {
        Rental rental = rentalService.get(id);
        ReturnForm form = new ReturnForm();
        form.setReturnedAt(LocalDateTime.now().withSecond(0).withNano(0));
        model.addAttribute("rental", rental);
        model.addAttribute("returnForm", form);
        model.addAttribute("equipmentStatuses", new EquipmentStatus[]{
                EquipmentStatus.AVAILABLE, EquipmentStatus.MAINTENANCE});
        return "rentals/return";
    }

    @PostMapping("/{id}/return")
    public String acceptReturn(@PathVariable Long id,
                               @Valid @ModelAttribute("returnForm") ReturnForm form,
                               BindingResult bindingResult, Model model,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return returnFormModel(id, model);
        }
        Rental rental;
        try {
            rental = rentalService.acceptReturn(id, form);
        } catch (DomainException exception) {
            bindingResult.reject("return.error", exception.getMessage());
            return returnFormModel(id, model);
        }
        redirectAttributes.addFlashAttribute("successMessage",
                "Возврат принят. Итоговая сумма: " + rental.getTotalAmount() + " ₽");
        return "redirect:/rentals";
    }

    private String issueFormModel(Model model) {
        model.addAttribute("clients", clientService.search("", "fullName", "asc"));
        model.addAttribute("availableItems", catalogService.availableItems());
        model.addAttribute("approvedBookings", bookingService.approvedForIssue());
        return "rentals/issue";
    }

    private String returnFormModel(Long id, Model model) {
        model.addAttribute("rental", rentalService.get(id));
        model.addAttribute("equipmentStatuses", new EquipmentStatus[]{
                EquipmentStatus.AVAILABLE, EquipmentStatus.MAINTENANCE});
        return "rentals/return";
    }
}
