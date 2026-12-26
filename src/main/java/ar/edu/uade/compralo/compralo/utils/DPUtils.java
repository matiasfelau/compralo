package ar.edu.uade.compralo.compralo.utils;

import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.model.entity.Recomendacion;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** PROGRAMACIÓN DINÁMICA: elige los productos con la menor suma de distancias. */
public class DPUtils {
    private DPUtils() {
    }

    public static List<Recomendacion> facade(Map<Producto, Double> distancias, int maximo) {
        List<Recomendacion> candidatas = new ArrayList<>();
        distancias.forEach((producto, distancia) ->
                candidatas.add(Recomendacion.builder().producto(producto).interes(distancia).build()));

        if (candidatas.size() <= maximo) return candidatas;
        return reconstruirSolucion(construirTabla(candidatas, maximo), candidatas, maximo);
    }

    /** tabla[i][j]: menor suma posible al elegir j productos entre los primeros i. */
    private static double[][] construirTabla(List<Recomendacion> candidatas, int maximo) {
        double[][] tabla = new double[candidatas.size() + 1][maximo + 1];
        Arrays.fill(tabla[0], Double.POSITIVE_INFINITY);
        tabla[0][0] = 0;

        for (int i = 1; i < tabla.length; i++) {
            double distancia = candidatas.get(i - 1).getInteres();
            for (int j = 1; j <= maximo; j++) {
                tabla[i][j] = Math.min(tabla[i - 1][j], tabla[i - 1][j - 1] + distancia);
            }
        }
        return tabla;
    }

    private static List<Recomendacion> reconstruirSolucion(
            double[][] tabla,
            List<Recomendacion> candidatas,
            int maximo
    ) {
        List<Recomendacion> elegidas = new ArrayList<>();
        int j = maximo;
        for (int i = candidatas.size(); i > 0 && j > 0; i--) {
            if (tabla[i][j] != tabla[i - 1][j]) {
                elegidas.add(candidatas.get(i - 1));
                j--;
            }
        }
        return elegidas;
    }
}
