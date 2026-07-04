package pe.edu.pasajes.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class DBController {

    private final JdbcTemplate jdbc;

    public DBController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping("/debug/usuarios")
    public List<Map<String, Object>> usuarios() {
        return jdbc.queryForList("SELECT * FROM usuario");
    }
}
