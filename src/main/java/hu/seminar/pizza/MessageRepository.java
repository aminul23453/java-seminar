package hu.seminar.pizza;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class MessageRepository {
    record Message(String name, String email, String body, LocalDateTime sentAt) {}

    private final JdbcClient jdbc;

    MessageRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    void save(String name, String email, String body) {
        jdbc.sql("""
                INSERT INTO ps_message (name, email, body, sent_at)
                VALUES (:name, :email, :body, CURRENT_TIMESTAMP)
                """)
                .param("name", name)
                .param("email", email)
                .param("body", body)
                .update();
    }

    List<Message> newestFirst() {
        return jdbc.sql("""
                SELECT name, email, body, sent_at
                FROM ps_message ORDER BY sent_at DESC, id DESC
                """).query(Message.class).list();
    }
}