package ar.edu.uade.compralo.compralo.utils;

import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.model.entity.Relacion;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

public class DijkstraUtils {
    private DijkstraUtils() {
    }

    private record Pendiente(Producto producto, double distancia) {
    }

    /**
     * Distancia mínima desde la raíz a cada producto, sin salir del conjunto recibido.
     *
     * @param productos conjunto de productos alcanzables
     * @param raiz nodo de inicio
     */
    public static Map<Producto, Double> calcularDistancias(Set<Producto> productos, Producto raiz) {
        Map<Producto, Double> distancias = new HashMap<>();
        for (Producto p : productos) {
            distancias.put(p, Double.POSITIVE_INFINITY);
        }
        distancias.put(raiz, 0.0);

        PriorityQueue<Pendiente> pendientes =
                new PriorityQueue<>(Comparator.comparingDouble(Pendiente::distancia));
        pendientes.add(new Pendiente(raiz, 0.0));

        while (!pendientes.isEmpty()) {
            Pendiente actual = pendientes.poll();
            // Ya se llegó a este producto por un camino más corto.
            if (actual.distancia() > distancias.get(actual.producto())) continue;

            for (Relacion relacion : actual.producto().getRelacionados()) {
                Producto relacionado = relacion.getProducto();
                if (!productos.contains(relacionado)) continue;

                double nuevaDistancia = actual.distancia() + relacion.getPeso();
                if (nuevaDistancia < distancias.get(relacionado)) {
                    distancias.put(relacionado, nuevaDistancia);
                    pendientes.add(new Pendiente(relacionado, nuevaDistancia));
                }
            }
        }
        return distancias;
    }
}
