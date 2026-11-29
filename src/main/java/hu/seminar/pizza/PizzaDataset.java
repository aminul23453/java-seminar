package hu.seminar.pizza;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
class PizzaDataset implements ApplicationRunner {
    private static final DateTimeFormatter SOURCE_DATE =
            DateTimeFormatter.ofPattern("uuuu.MM.dd H:mm:ss");

    private final JdbcTemplate jdbc;
    private final Path directory;

    PizzaDataset(JdbcTemplate jdbc, @Value("${pizza.data-dir}") String directory) {
        this.jdbc = jdbc;
        this.directory = Path.of(directory);
    }

    @Override
    @Transactional(rollbackFor = IOException.class)
    public void run(ApplicationArguments args) throws IOException {
        if (Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT COUNT(*) > 0 FROM ps_dataset_import WHERE id = 1", Boolean.class))) {
            return;
        }

        List<String[]> categories = rows("category.txt", "cname\tprice");
        List<String[]> pizzas = rows("pizza.txt", "pname\tcategoryname\tvegetarian");
        List<String[]> orders = rows("order.txt", "pizzaname\tamount\ttaken\tdispatched");

        jdbc.batchUpdate("INSERT INTO ps_category (name, price) VALUES (?, ?)",
                categories, 100, (statement, row) -> {
                    statement.setString(1, row[0]);
                    statement.setInt(2, Integer.parseInt(row[1]));
                });

        jdbc.batchUpdate("INSERT INTO ps_pizza (name, category_name, vegetarian) VALUES (?, ?, ?)",
                pizzas, 100, (statement, row) -> {
                    statement.setString(1, row[0]);
                    statement.setString(2, row[1]);
                    statement.setBoolean(3, "1".equals(row[2]));
                });

        Map<String, Long> ids = new HashMap<>();
        jdbc.query("SELECT id, name FROM ps_pizza", result -> {
            ids.put(result.getString("name"), result.getLong("id"));
        });

        jdbc.batchUpdate("""
                INSERT INTO ps_order_line (pizza_id, amount, taken, dispatched)
                VALUES (?, ?, ?, ?)
                """, orders, 500, (statement, row) -> {
            Long pizzaId = ids.get(row[0]);
            if (pizzaId == null) {
                throw new IllegalArgumentException("Unknown pizza in order.txt: " + row[0]);
            }
            statement.setLong(1, pizzaId);
            statement.setInt(2, Integer.parseInt(row[1]));
            statement.setTimestamp(3, timestamp(row[2]));
            statement.setTimestamp(4, timestamp(row[3]));
        });

        jdbc.update("INSERT INTO ps_dataset_import (id) VALUES (1)");
    }

    private List<String[]> rows(String file, String header) throws IOException {
        Path path = directory.resolve(file);
        if (!Files.isRegularFile(path)) {
            throw new IOException("Missing Pizza dataset file: " + path.toAbsolutePath()
                    + ". Copy category.txt, pizza.txt and order.txt into " + directory.toAbsolutePath());
        }

        List<String> lines = Files.readAllLines(path);
        if (lines.isEmpty() || !header.equals(lines.get(0))) {
            throw new IOException("Unexpected header in " + path);
        }
        return lines.stream().skip(1).map(line -> line.split("\t", -1)).toList();
    }

    private Timestamp timestamp(String value) {
        return Timestamp.valueOf(LocalDateTime.parse(value, SOURCE_DATE));
    }
}