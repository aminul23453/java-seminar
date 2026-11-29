package hu.seminar.pizza;

import java.nio.charset.StandardCharsets;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
class AdminBootstrap implements ApplicationRunner {
    private final AccountRepository accounts;
    private final PasswordEncoder encoder;
    private final String password;

    AdminBootstrap(AccountRepository accounts, PasswordEncoder encoder,
                   @Value("${pizza.admin-password:}") String password) {
        this.accounts = accounts;
        this.encoder = encoder;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            accounts.find("admin");
        } catch (UsernameNotFoundException absent) {
            if (password.isBlank()) {
                return;
            }
            if (password.length() < 12 || password.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalArgumentException(
                        "Admin password must be at least 12 characters and at most 72 UTF-8 bytes.");
            }
            accounts.create("admin", encoder.encode(password), "ADMIN");
        }
    }
}