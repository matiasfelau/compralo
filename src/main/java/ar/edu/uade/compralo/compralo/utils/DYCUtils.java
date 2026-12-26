package ar.edu.uade.compralo.compralo.utils;

import ar.edu.uade.compralo.compralo.model.entity.Producto;

import java.util.ArrayList;
import java.util.List;

/** DIVIDE Y VENCERÁS: ordenamiento por mezcla. */
public class DYCUtils {
    private DYCUtils() {
    }

    /** Devuelve una lista nueva con los productos ordenados por precio, de menor a mayor. */
    public static List<Producto> ordenarLista(List<Producto> lista) {
        if (lista.size() <= 1) return new ArrayList<>(lista);

        int mitad = lista.size() / 2;
        return fusionarMitades(
                ordenarLista(lista.subList(0, mitad)),
                ordenarLista(lista.subList(mitad, lista.size()))
        );
    }

    private static List<Producto> fusionarMitades(List<Producto> izq, List<Producto> der) {
        int i = 0;
        int j = 0;
        List<Producto> resultado = new ArrayList<>(izq.size() + der.size());

        while (i < izq.size() && j < der.size()) {
            if (izq.get(i).getPrecio() <= der.get(j).getPrecio()) {
                resultado.add(izq.get(i++));
            } else {
                resultado.add(der.get(j++));
            }
        }
        resultado.addAll(izq.subList(i, izq.size()));
        resultado.addAll(der.subList(j, der.size()));
        return resultado;
    }
}
