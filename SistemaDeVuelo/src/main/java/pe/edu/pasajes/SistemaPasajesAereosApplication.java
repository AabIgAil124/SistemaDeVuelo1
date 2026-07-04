package pe.edu.pasajes; // <-- Si te sale error en esta línea, bórrala.

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

// Cambiar esto para desactivar el login automático:
@SpringBootApplication(exclude = { SecurityAutoConfiguration.class })
public class SistemaPasajesAereosApplication {
    public static void main(String[] args) {
        SpringApplication.run(SistemaPasajesAereosApplication.class, args);
    }
}