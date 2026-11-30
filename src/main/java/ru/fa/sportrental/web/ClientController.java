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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.sportrental.service.ClientService;
import ru.fa.sportrental.service.DomainException;
import ru.fa.sportrental.web.form.ClientForm;

/**
 * Справочник клиентов для сотрудника и администратора.
 */
@Controller
@RequestMapping("/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String query,
                       @RequestParam(required = false) String sort,
                       @RequestParam(defaultValue = "asc") String direction,
                       Model model) {
        model.addAttribute("clients", clientService.search(query, sort, direction));
        model.addAttribute("query", query);
        model.addAttribute("sort", sort == null ? "fullName" : sort);
        model.addAttribute("direction", direction);
        return "clients/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("clientForm", new ClientForm());
        return "clients/form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("clientForm", clientService.toForm(clientService.get(id)));
        model.addAttribute("clientId", id);
        return "clients/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("clientForm") ClientForm form,
                         BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "clients/form";
        }
        try {
            clientService.create(form);
        } catch (DomainException exception) {
            bindingResult.reject("client.error", exception.getMessage());
            return "clients/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Клиент добавлен");
        return "redirect:/clients";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("clientForm") ClientForm form,
                         BindingResult bindingResult, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "clients/form";
        }
        try {
            clientService.update(id, form);
        } catch (DomainException exception) {
            bindingResult.reject("client.error", exception.getMessage());
            return "clients/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Данные клиента обновлены");
        return "redirect:/clients";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            clientService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "Клиент удалён");
        } catch (DataIntegrityViolationException exception) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Удаление невозможно: у клиента есть аренды или связанная учётная запись");
        }
        return "redirect:/clients";
    }
}
