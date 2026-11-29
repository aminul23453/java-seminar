package hu.seminar.pizza;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
class ChartController {
    record PizzaQuantity(String pizza, long quantity) {}

    private final JdbcClient jdbc;

    ChartController(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/chart")
    String chart(Model model) {
        List<PizzaQuantity> top = jdbc.sql("""
                SELECT p.name AS pizza, SUM(o.amount) AS quantity
                FROM ps_order_line o JOIN ps_pizza p ON p.id = o.pizza_id
                GROUP BY p.id, p.name
                ORDER BY quantity DESC, p.name
                LIMIT 10
                """).query(PizzaQuantity.class).list();

        model.addAttribute("top", top);
        model.addAttribute("labels", top.stream().map(PizzaQuantity::pizza).toList());
        model.addAttribute("quantities", top.stream().map(PizzaQuantity::quantity).toList());
        return "chart";
    }
}