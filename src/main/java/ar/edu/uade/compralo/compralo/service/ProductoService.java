package ar.edu.uade.compralo.compralo.service;

import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.model.entity.Relacion;
import ar.edu.uade.compralo.compralo.repository.ProductoRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

@Service
@AllArgsConstructor
public class ProductoService {
    private final ProductoRepository productoRepository;

    private static final Double PESO_INICIAL = 1.0;

    public void agregarProducto(String nombre, Double precio) {
        productoRepository.save(Producto.builder().nombre(nombre).precio(precio).build());
    }

    public Producto encontrarProducto(Long id) {
        return productoRepository.findById(id).orElse(null);
    }

    public List<Producto> encontrarTodosProductos() {
        return productoRepository.findAll();
    }

    @Transactional
    public void relacionarProductos(Producto productoA, Producto productoB) {
        productoA = encontrarProducto(productoA.getId());
        productoB = encontrarProducto(productoB.getId());

        Relacion relacionExistente = null;

        for (Relacion relacion : productoA.getRelacionados()) {
            if (relacion.getProducto().equals(productoB)) {
                relacionExistente = relacion;
                break;
            }
        }

        if (relacionExistente != null) {
            relacionExistente.setPeso(calcularPeso(relacionExistente.getPeso()));
            productoRepository.save(productoA);

            productoB = encontrarProducto(productoB.getId());
            for (Relacion relacion : productoB.getRelacionados()) {
                if (relacion.getProducto().equals(productoA)) {
                    relacion.setPeso(calcularPeso(relacion.getPeso()));
                    break;
                }
            }
            productoRepository.save(productoB);
        } else {
            productoA.getRelacionados().add(Relacion.builder().producto(productoB).peso(PESO_INICIAL).build());
            productoRepository.save(productoA);

            productoB = encontrarProducto(productoB.getId());
            productoB.getRelacionados().add(Relacion.builder().producto(productoA).peso(PESO_INICIAL).build());
            productoRepository.save(productoB);
        }
    }

    /**
     * BFS
     * @param raiz el nodo desde el cual se buscarán productos relacionados.
     * @param profundidad la distancia máxima respecto al nodo ingresado como raiz.
     * @return el conjunto de productos relacionados, incluida la raiz.
     */
    public Set<Producto> encontrarProductosRelacionados(Producto raiz, int profundidad) {
        Queue<Producto> pendiente = new ArrayDeque<>();
        Set<Producto> visitados = new HashSet<>();
        pendiente.add(raiz);

        for (int nivel = 0; nivel <= profundidad && !pendiente.isEmpty(); nivel++) {
            for (int n = pendiente.size(); n > 0; n--) {
                Producto producto = pendiente.poll();
                if (!visitados.add(producto)) continue;

                for (Relacion relacion : producto.getRelacionados()) {
                    productoRepository.findById(relacion.getProducto().getId()).ifPresent(pendiente::add);
                }
            }
        }

        return visitados;
    }

    /** Cada compra conjunta acorta la distancia entre dos productos: 1, 1/2, 1/3... */
    private Double calcularPeso(Double peso) {
        return 1 / (1 / peso + 1);
    }
}
