package ru.fa.sportrental.web;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.fa.sportrental.domain.EquipmentItem;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.service.BookingService;
import ru.fa.sportrental.service.CatalogService;
import ru.fa.sportrental.service.RentalService;
import ru.fa.sportrental.service.StatisticsService;

import java.util.List;

@Controller
public class HomeController {

    private final StatisticsService statisticsService;
    private final RentalService rentalService;
    private final BookingService bookingService;
    private final CatalogService catalogService;

    public HomeController(StatisticsService statisticsService, RentalService rentalService,
                          BookingService bookingService, CatalogService catalogService) {
        this.statisticsService = statisticsService;
        this.rentalService = rentalService;
        this.bookingService = bookingService;
        this.catalogService = catalogService;
    }

    @GetMapping("/")
    public String index(@RequestParam(required = false) String logout, Model model) {
        if (logout != null) {
            model.addAttribute("successMessage", "Вы вышли из системы.");
        }
        List<EquipmentItem> allItems = catalogService.search("", null, "hourlyRate", "asc");
        var categories = catalogService.getCategories();
        long availableCount = allItems.stream()
                .filter(item -> item.getStatus() == EquipmentStatus.AVAILABLE)
                .count();
        model.addAttribute("categories", categories);
        model.addAttribute("featuredItems", allItems.stream().limit(6).toList());
        model.addAttribute("totalItems", allItems.size());
        model.addAttribute("availableItems", availableCount);
        model.addAttribute("categoryCount", categories.size());
        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_CLIENT"))) {
            model.addAttribute("rentals", rentalService.clientHistory(authentication.getName()));
            model.addAttribute("bookings", bookingService.forClient(authentication.getName()));
            return "dashboard-client";
        }
        model.addAttribute("stats", statisticsService.dashboard());
        model.addAttribute("recentRentals", rentalService.search("", null, "startAt", "desc")
                .stream().limit(5).toList());
        return "dashboard";
    }
}
