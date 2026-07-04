package pe.edu.pasajes.service;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_CLIENTE = "CLIENTE";

    public boolean login(String usuario, String password, HttpSession session) {
        if ("UsuarioAdmin".equalsIgnoreCase(usuario) && "admin123".equals(password)) {
            session.setAttribute("usuario", "UsuarioAdmin");
            session.setAttribute("rol", ROL_ADMIN);
            return true;
        }

        if ("Cliente".equalsIgnoreCase(usuario) && "cliente123".equals(password)) {
            session.setAttribute("usuario", "Cliente");
            session.setAttribute("rol", ROL_CLIENTE);
            return true;
        }

        return false;
    }

    public boolean estaLogueado(HttpSession session) {
        return session.getAttribute("rol") != null;
    }

    public boolean esAdmin(HttpSession session) {
        return ROL_ADMIN.equals(session.getAttribute("rol"));
    }

    public String redirigirSiNoLogueado(HttpSession session) {
        return estaLogueado(session) ? null : "redirect:/login";
    }

    public String redirigirSiNoAdmin(HttpSession session) {
        if (!estaLogueado(session)) {
            return "redirect:/login";
        }
        return esAdmin(session) ? null : "redirect:/main";
    }
}
