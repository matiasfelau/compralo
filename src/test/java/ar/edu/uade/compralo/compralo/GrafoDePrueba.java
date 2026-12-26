package ar.edu.uade.compralo.compralo;

import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.model.entity.Relacion;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Productos relacionados entre sí, en memoria. Los id se asignan por orden de creación. */
public class GrafoDePrueba {
    private final Map<String, Producto> productos = new LinkedHashMap<>();

    public Producto producto(String nombre, double precio) {
        Producto producto = new Producto((long) productos.size(), nombre, precio, new HashSet<>());
        productos.put(nombre, producto);
        return producto;
    }

    public void relacionar(Producto a, Producto b, double peso) {
        a.getRelacionados().add(Relacion.builder().id(id(a, b)).producto(b).peso(peso).build());
        b.getRelacionados().add(Relacion.builder().id(id(b, a)).producto(a).peso(peso).build());
    }

    public List<Producto> todos() {
        return List.copyOf(productos.values());
    }

    private static Long id(Producto desde, Producto hasta) {
        return desde.getId() * 1000 + hasta.getId();
    }
}
