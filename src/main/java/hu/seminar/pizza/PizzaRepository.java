package hu.seminar.pizza;

import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class PizzaRepository {
    record Category(String name, int price) {}
    record Pizza(long id, String name, String category, int price, boolean vegetarian) {}

    private static final String PIZZA_SELECT = """
            SELECT p.id, p.name, p.category_name AS category, c.price, p.vegetarian
            FROM ps_pizza p JOIN ps_category c ON p.category_name = c.name
            """;

    private final JdbcClient jdbc;

    PizzaRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<Category> categories() {
        return jdbc.sql("SELECT name, price FROM ps_category ORDER BY price")
                .query(Category.class).list();
    }

    List<Pizza> pizzas() {
        return jdbc.sql(PIZZA_SELECT + " ORDER BY p.name, p.id")
                .query(Pizza.class).list();
    }

    Optional<Pizza> pizza(long id) {
        return jdbc.sql(PIZZA_SELECT + " WHERE p.id = :id")
                .param("id", id).query(Pizza.class).optional();
    }
}