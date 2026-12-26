package ar.edu.uade.compralo.compralo.service;

import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.model.entity.Recomendacion;
import ar.edu.uade.compralo.compralo.utils.BTUtils;
import ar.edu.uade.compralo.compralo.utils.DPUtils;
import ar.edu.uade.compralo.compralo.utils.DijkstraUtils;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BinaryOperator;

@Service
@AllArgsConstructor
public class RecomendacionService {
    private final ProductoService productoService;

    private static final int MAXIMA_PROFUNDIDAD = 2;
    private static final int MAXIMO_RECOMENDACIONES = 2;

    /**
     * Por cada producto del carrito elige los más cercanos en el grafo, y de todos ellos se queda
     * con la mejor combinación. No recomienda lo que ya está en el carrito.
     */
    public Set<Producto> obtenerRecomendacionesCarrito(Set<Producto> carrito) {
        BinaryOperator<Recomendacion> masCercana =
                BinaryOperator.minBy(Comparator.comparing(Recomendacion::getInteres));
        Map<Producto, Recomendacion> candidatas = new HashMap<>();

        for (Producto producto : carrito) {
            Set<Producto> relacionados = productoService.encontrarProductosRelacionados(producto, MAXIMA_PROFUNDIDAD);
            Map<Producto, Double> distancias = DijkstraUtils.calcularDistancias(relacionados, producto);
            distancias.keySet().removeAll(carrito);

            for (Recomendacion recomendacion : DPUtils.facade(distancias, MAXIMO_RECOMENDACIONES)) {
                candidatas.merge(recomendacion.getProducto(), recomendacion, masCercana);
            }
        }

        return BTUtils.facade(new ArrayList<>(candidatas.values()), MAXIMO_RECOMENDACIONES);
    }
}
