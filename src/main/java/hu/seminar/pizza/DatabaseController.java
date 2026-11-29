package hu.seminar.pizza;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestParam;

@Controller

class DatabaseController {

    private static final int PAGE_SIZE = 25;

    private final PizzaRepository pizzas;

    private final OrderRepository orders;

    DatabaseController(PizzaRepository pizzas, OrderRepository orders) {

        this.pizzas = pizzas;

        this.orders = orders;

    }

    @GetMapping("/database")

    String database(@RequestParam(defaultValue = "1") long page, Model model) {

        long count = orders.count();

        long pageCount = Math.max(1, (count + PAGE_SIZE - 1) / PAGE_SIZE);

        long current = Math.max(1, Math.min(page, pageCount));

        model.addAttribute("categories", pizzas.categories());

        model.addAttribute("pizzas", pizzas.pizzas());

        model.addAttribute("orders", orders.page((current - 1) * PAGE_SIZE, PAGE_SIZE));

        model.addAttribute("orderCount", count);

        model.addAttribute("page", current);

        model.addAttribute("pageCount", pageCount);

        return "database";

    }

}
