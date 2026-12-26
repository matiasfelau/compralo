package ar.edu.uade.compralo.compralo.controller;

import ar.edu.uade.compralo.compralo.model.dto.ItemCarritoDTO;
import ar.edu.uade.compralo.compralo.model.dto.ProductoDTO;
import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.service.CarritoService;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/api/carrito")
@AllArgsConstructor
public class CarritoController {
    private final CarritoService carritoService;

    @PostMapping("/recomendaciones")
    public List<ProductoDTO> obtenerRecomendaciones(@RequestBody List<ItemCarritoDTO> items) {
        return aDTO(carritoService.obtenerRecomendaciones(carritoService.armarCarrito(items)));
    }

    /** Productos sugeridos para llegar al envío gratis. Vacío si el carrito ya lo alcanza. */
    @PostMapping("/envio-gratis")
    public List<ProductoDTO> obtenerEnvioGratis(@RequestBody List<ItemCarritoDTO> items) {
        return aDTO(carritoService.obtenerEnvioGratis(carritoService.armarCarrito(items)));
    }

    private static List<ProductoDTO> aDTO(Collection<Producto> productos) {
        return productos.stream()
                .map(p -> new ProductoDTO(p.getId(), p.getNombre(), p.getPrecio()))
                .toList();
    }
}
