package ar.edu.uade.compralo.compralo.utils;

import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.model.entity.Recomendacion;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** BACKTRACKING con poda: combinación de recomendaciones con la menor suma de distancias. */
public class BTUtils {
    private final List<Recomendacion> recomendaciones;
    private final int maximo;

    private double menor = Double.POSITIVE_INFINITY;
    private List<Recomendacion> mejor = new ArrayList<>();

    private BTUtils(List<Recomendacion> recomendaciones, int maximo) {
        this.recomendaciones = recomendaciones;
        this.maximo = maximo;
    }

    public static Set<Producto> facade(List<Recomendacion> recomendaciones, int maximo) {
        if (recomendaciones.size() <= maximo) return transform(recomendaciones);

        BTUtils busqueda = new BTUtils(recomendaciones, maximo);
        busqueda.backtrack(0, 0.0, new ArrayList<>());
        return transform(busqueda.mejor);
    }

    private void backtrack(int posicion, double suma, List<Recomendacion> actual) {
        if (actual.size() == maximo) {
            if (suma < menor) {
                menor = suma;
                mejor = new ArrayList<>(actual);
            }
            return;
        }

        int faltan = maximo - actual.size();
        if (recomendaciones.size() - posicion < faltan) return;

        // PODA: ni con las más cercanas de las que quedan se mejora lo ya encontrado.
        if (suma + sumarMenores(posicion, faltan) >= menor) return;

        Recomendacion recomendacion = recomendaciones.get(posicion);

        actual.add(recomendacion);
        backtrack(posicion + 1, suma + recomendacion.getInteres(), actual);
        actual.remove(actual.size() - 1);

        backtrack(posicion + 1, suma, actual);
    }

    private double sumarMenores(int inicio, int cantidad) {
        return recomendaciones.subList(inicio, recomendaciones.size()).stream()
                .mapToDouble(Recomendacion::getInteres)
                .sorted()
                .limit(cantidad)
                .sum();
    }

    private static Set<Producto> transform(List<Recomendacion> recomendaciones) {
        return recomendaciones.stream()
                .map(Recomendacion::getProducto)
                .collect(Collectors.toSet());
    }
}
