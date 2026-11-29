package hu.seminar.pizza;

import java.util.Locale;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Repository;

@Repository
class AccountRepository {
    record Account(String username, String passwordHash, String role) {}

    private final JdbcClient jdbc;

    AccountRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Account find(String username) {
        return jdbc.sql("""
                SELECT username, password_hash, role
                FROM ps_account WHERE username = :username
                """)
                .param("username", normalize(username))
                .query(Account.class).optional()
                .orElseThrow(() -> new UsernameNotFoundException("Unknown username"));
    }

    void create(String username, String passwordHash, String role) {
        jdbc.sql("""
                INSERT INTO ps_account (username, password_hash, role)
                VALUES (:username, :passwordHash, :role)
                """)
                .param("username", normalize(username))
                .param("passwordHash", passwordHash)
                .param("role", role)
                .update();
    }

    static String normalize(String username) {
        return username.toLowerCase(Locale.ROOT);
    }
}