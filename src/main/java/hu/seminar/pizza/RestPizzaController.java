package hu.seminar.pizza;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@Controller
class RestPizzaController {
    record PizzaRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 60) String category,
            @NotNull Boolean vegetarian) {}

    private final PizzaRepository pizzas;
    private final CatalogueEditor editor;

    RestPizzaController(PizzaRepository pizzas, CatalogueEditor editor) {
        this.pizzas = pizzas;
        this.editor = editor;
    }

    @GetMapping("/rest")
    String help() {
        return "rest";
    }

    @GetMapping("/api/pizzas")
    @ResponseBody
    List<PizzaRepository.Pizza> list() {
        return pizzas.pizzas();
    }

    @GetMapping("/api/pizzas/{id}")
    @ResponseBody
    PizzaRepository.Pizza get(@PathVariable long id) {
        return pizzas.pizza(id).orElseThrow(this::missing);
    }

    @PostMapping(path = "/api/pizzas", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<PizzaRepository.Pizza> create(@Valid @RequestBody PizzaRequest form) {
        checkCategory(form.category());

        long id;
        try {
            id = editor.add(form.name().strip(), form.category(), form.vegetarian());
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate pizza name");
        }

        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(id).toUri();
        return ResponseEntity.created(location).body(get(id));
    }

    @PutMapping(path = "/api/pizzas/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    PizzaRepository.Pizza update(@PathVariable long id, @Valid @RequestBody PizzaRequest form) {
        checkCategory(form.category());

        try {
            if (!editor.update(id, form.name().strip(), form.category(), form.vegetarian())) {
                throw missing();
            }
        } catch (DuplicateKeyException duplicate) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Duplicate pizza name");
        }
        return get(id);
    }

    @DeleteMapping("/api/pizzas/{id}")
    ResponseEntity<Void> delete(@PathVariable long id) {
        try {
            if (!editor.delete(id)) {
                throw missing();
            }
        } catch (DataIntegrityViolationException inUse) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Pizza has historical orders");
        }
        return ResponseEntity.noContent().build();
    }

    private void checkCategory(String name) {
        if (!editor.categoryExists(name)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown price category");
        }
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND);
    }
}