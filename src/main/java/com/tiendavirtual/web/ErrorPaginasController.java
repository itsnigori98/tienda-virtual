package com.tiendavirtual.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ErrorPaginasController {

    @GetMapping("/error/403")
    public String prohibido() {
        return "error/403";
    }
}
