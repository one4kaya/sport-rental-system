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
import ru.fa.sportrental.domain.Payment;
import ru.fa.sportrental.payment.PaymentService;
import ru.fa.sportrental.service.BookingService;
import ru.fa.sportrental.service.CatalogService;
import ru.fa.sportrental.service.DomainException;
import ru.fa.sportrental.web.form.BookingForm;

import java.time.LocalDateTime;

/**
 * Брони клиента: создание, оплата, отмена и просмотр.
 */
@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final CatalogService catalogService;

    public BookingController(BookingService bookingService, PaymentService paymentService,
                             CatalogService catalogService) {
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.catalogService = catalogService;
    }

    @GetMapping
    public String list(Authentication authentication, Model model,
                       @RequestParam(required = false) Long paid) {
        boolean client = authentication.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_CLIENT"));
        model.addAttribute("bookings", client
                ? bookingService.forClient(authentication.getName()) : bookingService.all());
        model.addAttribute("clientView", client);
        model.addAttribute("staff", !client);
        model.addAttribute("payments", paymentService
                .mapByBookingId(client
                        ? bookingService.forClient(authentication.getName())
                        : bookingService.all()));
        if (paid != null) {
            model.addAttribute("successMessage",
                    "Оплата получена, бронь подтверждена. Инвентарь закреплён за вами на выбранный период.");
        }
        return "bookings/list";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long itemId, Model model) {
        BookingForm form = new BookingForm();
        form.setDesiredStartAt(LocalDateTime.now().plusDays(1).withSecond(0).withNano(0));
        if (itemId != null) {
            form.setItemId(itemId);
        }
        model.addAttribute("bookingForm", form);
        model.addAttribute("availableItems", catalogService.bookableItems());
        return "bookings/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("bookingForm") BookingForm form,
                         BindingResult bindingResult, Authentication authentication,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("availableItems", catalogService.bookableItems());
            return "bookings/form";
        }
        Payment payment;
        try {
            payment = bookingService.create(authentication.getName(), form);
        } catch (DomainException exception) {
            bindingResult.reject("booking.error", exception.getMessage());
            model.addAttribute("availableItems", catalogService.bookableItems());
            return "bookings/form";
        }
        return "redirect:" + payment.getConfirmationUrl();
    }

    @PostMapping("/{id}/cancel")
    public String cancel(@PathVariable Long id, Authentication authentication,
                         RedirectAttributes redirectAttributes) {
        try {
            bookingService.cancel(id, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Бронь отменена");
        } catch (DomainException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/bookings";
    }

    @PostMapping("/{id}/no-show")
    public String noShow(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            bookingService.markNoShow(id);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Отмечена неявка: предоплата остаётся у проката, период освобождён");
        } catch (DomainException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        }
        return "redirect:/bookings";
    }
}
