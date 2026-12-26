package ar.edu.uade.compralo.compralo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Páginas HTML. */
@Controller
public class ViewController {
    @GetMapping({"/", "/catalogo.html"})
    public String catalogo() {
        return "catalogo";
    }

    @GetMapping("/carrito.html")
    public String carrito() {
        return "carrito";
    }
}
