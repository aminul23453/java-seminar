package hu.seminar.pizza;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class CatalogueEditor {
    private final JdbcClient jdbc;

    CatalogueEditor(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    boolean categoryExists(String name) {
        return jdbc.sql("SELECT COUNT(*) FROM ps_category WHERE name = :name")
                .param("name", name)
                .query(Long.class).single() > 0;
    }

    long add(String name, String category, boolean vegetarian) {
        var key = new org.springframework.jdbc.support.GeneratedKeyHolder();
        jdbc.sql("""
            INSERT INTO ps_pizza (name, category_name, vegetarian)
            VALUES (:name, :category, :vegetarian)
            """)
                .param("name", name)
                .param("category", category)
                .param("vegetarian", vegetarian)
                .update(key, "id");

        return java.util.Objects.requireNonNull(key.getKey()).longValue();
    }

    boolean update(long id, String name, String category, boolean vegetarian) {
        return jdbc.sql("""
                UPDATE ps_pizza
                SET name = :name, category_name = :category, vegetarian = :vegetarian
                WHERE id = :id
                """)
                .param("name", name)
                .param("category", category)
                .param("vegetarian", vegetarian)
                .param("id", id)
                .update() > 0;
    }

    boolean delete(long id) {
        return jdbc.sql("DELETE FROM ps_pizza WHERE id = :id")
                .param("id", id)
                .update() > 0;
    }
}