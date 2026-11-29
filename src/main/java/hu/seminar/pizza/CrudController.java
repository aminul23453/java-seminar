package hu.seminar.pizza;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
class CrudController {
    record PizzaForm(
            @NotBlank @Size(max = 100) String name,
            @NotBlank String category,
            Boolean vegetarian) {}

    private final PizzaRepository pizzas;
    private final CatalogueEditor editor;

    CrudController(PizzaRepository pizzas, CatalogueEditor editor) {
        this.pizzas = pizzas;
        this.editor = editor;
    }

    @GetMapping("/admin/pizzas")
    String list(Model model) {
        model.addAttribute("pizzas", pizzas.pizzas());
        return "crud";
    }

    @GetMapping("/admin/pizzas/new")
    String createForm(@ModelAttribute("pizzaForm") PizzaForm form, Model model) {
        return formPage(null, model);
    }

    @GetMapping("/admin/pizzas/{id}/edit")
    String editForm(@PathVariable long id, Model model) {
        var pizza = pizzas.pizza(id).orElseThrow(this::missing);
        model.addAttribute("pizzaForm",
                new PizzaForm(pizza.name(), pizza.category(), pizza.vegetarian()));
        return formPage(id, model);
    }

    @PostMapping("/admin/pizzas")
    String create(@Valid @ModelAttribute("pizzaForm") PizzaForm form,
                  BindingResult errors, Model model) {
        return save(null, form, errors, model);
    }

    @PostMapping("/admin/pizzas/{id}")
    String update(@PathVariable long id,
                  @Valid @ModelAttribute("pizzaForm") PizzaForm form,
                  BindingResult errors, Model model) {
        return save(id, form, errors, model);
    }

    @PostMapping("/admin/pizzas/{id}/delete")
    String delete(@PathVariable long id, RedirectAttributes redirect) {
        try {
            if (!editor.delete(id)) {
                throw missing();
            }
            redirect.addFlashAttribute("notice", "Pizza deleted.");
        } catch (DataIntegrityViolationException used) {
            redirect.addFlashAttribute("notice",
                    "This pizza has historical orders and cannot be deleted.");
        }
        return "redirect:/admin/pizzas";
    }

    private String save(Long id, PizzaForm form, BindingResult errors, Model model) {
        if (!errors.hasFieldErrors("category") && !editor.categoryExists(form.category())) {
            errors.rejectValue("category", "unknown", "Select a price category.");
        }
        if (errors.hasErrors()) {
            return formPage(id, model);
        }

        String name = form.name().strip();
        boolean vegetarian = Boolean.TRUE.equals(form.vegetarian());

        try {
            if (id == null) {
                editor.add(name, form.category(), vegetarian);
            } else if (!editor.update(id, name, form.category(), vegetarian)) {
                throw missing();
            }
            return "redirect:/admin/pizzas";
        } catch (DuplicateKeyException duplicate) {
            errors.rejectValue("name", "duplicate", "A pizza with this name already exists.");
            return formPage(id, model);
        }
    }

    private String formPage(Long id, Model model) {
        model.addAttribute("pizzaId", id);
        model.addAttribute("categories", pizzas.categories());
        return "pizza-form";
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}