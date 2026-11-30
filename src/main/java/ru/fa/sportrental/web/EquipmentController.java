package ru.fa.sportrental.web;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.sportrental.domain.EquipmentStatus;
import ru.fa.sportrental.service.CatalogService;
import ru.fa.sportrental.service.DomainException;
import ru.fa.sportrental.web.form.EquipmentForm;

/**
 * Ведение инвентаря администратором.
 */
@Controller
@RequestMapping("/equipment")
public class EquipmentController {

    private final CatalogService catalogService;

    public EquipmentController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("equipmentForm", new EquipmentForm());
        return formModel(model, null);
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("equipmentForm", catalogService.toForm(catalogService.getItem(id)));
        return formModel(model, id);
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("equipmentForm") EquipmentForm form,
                         BindingResult bindingResult, Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return formModel(model, null);
        }
        try {
            catalogService.create(form);
        } catch (DomainException exception) {
            bindingResult.reject("equipment.error", exception.getMessage());
            return formModel(model, null);
        }
        redirectAttributes.addFlashAttribute("successMessage", "Инвентарь добавлен в каталог");
        return "redirect:/catalog";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("equipmentForm") EquipmentForm form,
                         BindingResult bindingResult, Model model,
                         RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return formModel(model, id);
        }
        try {
            catalogService.update(id, form);
        } catch (DomainException exception) {
            bindingResult.reject("equipment.error", exception.getMessage());
            return formModel(model, id);
        }
        redirectAttributes.addFlashAttribute("successMessage", "Карточка инвентаря обновлена");
        return "redirect:/catalog";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            catalogService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Запись удалена");
        } catch (DomainException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Удаление невозможно: у инвентаря есть история аренд. Переведите его в статус «Списан».");
        }
        return "redirect:/catalog";
    }

    private String formModel(Model model, Long id) {
        model.addAttribute("itemId", id);
        model.addAttribute("categories", catalogService.getCategories());
        model.addAttribute("statuses", EquipmentStatus.values());
        return "equipment/form";
    }
}
