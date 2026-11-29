package hu.seminar.pizza;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class OrderRepository {
    record OrderLine(long id, String pizza, int amount, LocalDateTime taken, LocalDateTime dispatched) {}

    private final JdbcClient jdbc;

    OrderRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    long count() {
        return jdbc.sql("SELECT COUNT(*) FROM ps_order_line").query(Long.class).single();
    }

    List<OrderLine> page(long offset, int size) {
        return jdbc.sql("""
                SELECT o.id, p.name AS pizza, o.amount, o.taken, o.dispatched
                FROM ps_order_line o JOIN ps_pizza p ON p.id = o.pizza_id
                ORDER BY o.id DESC LIMIT :size OFFSET :offset
                """).param("size", size).param("offset", offset).query(OrderLine.class).list();
    }
}