package com.example.inventory;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/items")
public class InventoryController {
    private final JdbcTemplate jdbc;

    public InventoryController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    public List<Map<String, Object>> list() {
        return jdbc.queryForList("SELECT * FROM inventory_items ORDER BY id");
    }

    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable long id) {
        List<Map<String, Object>> rows = jdbc.queryForList(
            "SELECT * FROM inventory_items WHERE id=?", id);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
        return rows.get(0);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> create(@Valid @RequestBody ItemRequest request) {
        try {
            jdbc.update("INSERT INTO inventory_items(sku,name,quantity,unit_price) VALUES (?,?,?,?)",
                request.sku(), request.name(), request.quantity(), request.unitPrice());
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "SKU already exists");
        }
        return jdbc.queryForMap("SELECT * FROM inventory_items WHERE sku=?", request.sku());
    }

    @PutMapping("/{id}")
    public Map<String, Object> update(@PathVariable long id, @Valid @RequestBody ItemRequest request) {
        int updated = jdbc.update(
            "UPDATE inventory_items SET sku=?,name=?,quantity=?,unit_price=? WHERE id=?",
            request.sku(), request.name(), request.quantity(), request.unitPrice(), id);
        if (updated == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
        return get(id);
    }

    @PatchMapping("/{id}/stock")
    public Map<String, Object> adjustStock(@PathVariable long id, @RequestBody Map<String, Integer> body) {
        Integer change = body.get("change");
        if (change == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "change is required");
        int updated = jdbc.update(
            "UPDATE inventory_items SET quantity=quantity+? WHERE id=? AND quantity+? >= 0",
            change, id, change);
        if (updated == 0) {
            if (jdbc.queryForObject("SELECT COUNT(*) FROM inventory_items WHERE id=?", Integer.class, id) == 0)
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Stock cannot become negative");
        }
        return get(id);
    }

    @GetMapping("/low-stock")
    public List<Map<String, Object>> lowStock(@RequestParam(defaultValue = "5") int threshold) {
        return jdbc.queryForList(
            "SELECT * FROM inventory_items WHERE quantity <= ? ORDER BY quantity", threshold);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        int deleted = jdbc.update("DELETE FROM inventory_items WHERE id=?", id);
        if (deleted == 0) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found");
    }
}
