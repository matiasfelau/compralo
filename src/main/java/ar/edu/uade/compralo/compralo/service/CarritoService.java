package ar.edu.uade.compralo.compralo.service;

import ar.edu.uade.compralo.compralo.model.dto.ItemCarritoDTO;
import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.utils.DYCUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@AllArgsConstructor
public class CarritoService {
    private final RecomendacionService recomendacionService;
    private final ProductoService productoService;

    private static final double MONTO_ENVIO_GRATIS = 2000;

    /** Busca los productos del carrito y sus cantidades. Los que ya no existen se ignoran. */
    public Map<Producto, Integer> armarCarrito(List<ItemCarritoDTO> items) {
        Map<Producto, Integer> carrito = new HashMap<>();
        for (ItemCarritoDTO item : items) {
            Producto producto = item.id() == null ? null : productoService.encontrarProducto(item.id());
            if (producto != null) carrito.merge(producto, item.cantidad(), Integer::sum);
        }
        return carrito;
    }

    public Set<Producto> obtenerRecomendaciones(Map<Producto, Integer> carrito) {
        return recomendacionService.obtenerRecomendacionesCarrito(carrito.keySet());
    }

    /**
     * GREEDY: agrega siempre el producto más barato que no esté en el carrito hasta alcanzar
     * el monto del envío gratis.
     */
    public Set<Producto> obtenerEnvioGratis(Map<Producto, Integer> carrito) {
        double suma = 0;
        for (Map.Entry<Producto, Integer> item : carrito.entrySet()) {
            suma += item.getKey().getPrecio() * item.getValue();
        }

        Set<Producto> sugeridos = new LinkedHashSet<>();
        for (Producto producto : DYCUtils.ordenarLista(productoService.encontrarTodosProductos())) {
            if (suma >= MONTO_ENVIO_GRATIS) break;
            if (!carrito.containsKey(producto)) {
                sugeridos.add(producto);
                suma += producto.getPrecio();
            }
        }
        return sugeridos;
    }
}
