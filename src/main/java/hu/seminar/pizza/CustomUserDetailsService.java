package hu.seminar.pizza;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Service;

// Adapted from CustomUserDetailsService.java in the course Authentication lesson.
@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final AccountRepository accounts;

    public CustomUserDetailsService(AccountRepository accounts) {
        this.accounts = accounts;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        var account = accounts.find(username);
        return User.withUsername(account.username())
                .password(account.passwordHash())
                .roles(account.role())
                .build();
    }
}