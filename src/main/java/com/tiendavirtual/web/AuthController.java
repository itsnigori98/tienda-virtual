package com.tiendavirtual.web;

import com.tiendavirtual.service.NegocioException;
import com.tiendavirtual.service.UsuarioService;
import com.tiendavirtual.web.dto.RegistroForm;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarios;

    public AuthController(UsuarioService usuarios) {
        this.usuarios = usuarios;
    }

    @GetMapping("/login")
    public String login(Principal principal) {
        return principal != null ? "redirect:/" : "auth/login";
    }

    @GetMapping("/registro")
    public String registro(Model model, Principal principal) {
        if (principal != null) {
            return "redirect:/";
        }
        model.addAttribute("form", new RegistroForm());
        return "auth/registro";
    }

    @PostMapping("/registro")
    public String registrar(@Valid @ModelAttribute("form") RegistroForm form, BindingResult errores,
                            Model model, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            return "auth/registro";
        }
        try {
            usuarios.registrar(form);
        } catch (NegocioException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/registro";
        }
        flash.addFlashAttribute("exito", "Creaste tu cuenta. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }
}
