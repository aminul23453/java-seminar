package hu.seminar.pizza;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
class AccountController {
    record Registration(
            @NotBlank
            @Pattern(regexp = "[A-Za-z0-9_.-]{3,40}",
                    message = "Use 3–40 letters, numbers, dots, underscores or hyphens.")
            String username,
            @NotBlank @Size(min = 8, max = 72) String password) {}

    private final AccountRepository accounts;
    private final PasswordEncoder encoder;

    AccountController(AccountRepository accounts, PasswordEncoder encoder) {
        this.accounts = accounts;
        this.encoder = encoder;
    }

    @GetMapping("/login")
    String login() {
        return "login";
    }

    @GetMapping("/register")
    String register(@ModelAttribute("registration") Registration registration) {
        return "register";
    }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute("registration") Registration form,
                    BindingResult errors) {
        if ("admin".equalsIgnoreCase(form.username())) {
            errors.rejectValue("username", "reserved", "Choose another username.");
        }
        if (form.password() != null
                && form.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "tooLong", "Use a shorter password.");
        }
        if (errors.hasErrors()) {
            return "register";
        }

        try {
            accounts.create(form.username(), encoder.encode(form.password()), "USER");
        } catch (DuplicateKeyException duplicate) {
            errors.rejectValue("username", "duplicate", "That username is already taken.");
            return "register";
        }

        return "redirect:/login?registered";
    }
}