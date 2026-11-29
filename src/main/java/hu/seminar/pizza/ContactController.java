package hu.seminar.pizza;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
class ContactController {
    record ContactForm(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(max = 2000) String body) {}

    private final MessageRepository messages;

    ContactController(MessageRepository messages) {
        this.messages = messages;
    }

    @GetMapping("/contact")
    String contact(@ModelAttribute("contact") ContactForm contact) {
        return "contact";
    }

    @PostMapping("/contact")
    String contact(@Valid @ModelAttribute("contact") ContactForm form,
                   BindingResult errors) {
        if (errors.hasErrors()) {
            return "contact";
        }
        messages.save(form.name().strip(), form.email().strip(), form.body().strip());
        return "redirect:/contact?sent";
    }

    @GetMapping("/messages")
    String messages(Model model) {
        model.addAttribute("messages", messages.newestFirst());
        return "messages";
    }
}