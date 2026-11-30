package ru.fa.sportrental.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.service.CatalogService;

/**
 * Публичный каталог инвентаря с фильтрами.
 */
@Controller
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/catalog")
    public String catalog(@RequestParam(defaultValue = "") String query,
                          @RequestParam(required = false) EquipmentStatus status,
                          @RequestParam(required = false) Long categoryId,
                          @RequestParam(required = false) String sort,
                          @RequestParam(defaultValue = "asc") String direction,
                          Model model) {
        model.addAttribute("items", catalogService.search(query, status, categoryId, sort, direction));
        model.addAttribute("categories", catalogService.getCategories());
        model.addAttribute("statuses", EquipmentStatus.values());
        model.addAttribute("query", query);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("selectedCategoryId", categoryId);
        model.addAttribute("sort", sort == null ? "inventoryNumber" : sort);
        model.addAttribute("direction", direction);
        return "catalog";
    }
}
