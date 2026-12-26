package ar.edu.uade.compralo.compralo.utils;

import ar.edu.uade.compralo.compralo.GrafoDePrueba;
import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.model.entity.Recomendacion;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class AlgoritmosTest {
    private final GrafoDePrueba grafo = new GrafoDePrueba();

    @Test
    void ordenaPorPrecio() {
        Producto monitor = grafo.producto("Monitor", 400);
        Producto teclado = grafo.producto("Teclado", 200);
        Producto mouse = grafo.producto("Mouse", 300);

        assertThat(DYCUtils.ordenarLista(grafo.todos())).containsExactly(teclado, mouse, monitor);
        assertThat(DYCUtils.ordenarLista(List.of())).isEmpty();
    }

    @Test
    void dijkstraUsaElCaminoMasCortoAunqueTengaMasPasos() {
        Producto mouse = grafo.producto("Mouse", 300);
        Producto teclado = grafo.producto("Teclado", 200);
        Producto monitor = grafo.producto("Monitor", 400);
        Producto parlantes = grafo.producto("Parlantes", 220);
        grafo.relacionar(mouse, monitor, 1);
        grafo.relacionar(mouse, teclado, 0.25);
        grafo.relacionar(teclado, monitor, 0.5);
        grafo.relacionar(monitor, parlantes, 1);

        Map<Producto, Double> distancias =
                DijkstraUtils.calcularDistancias(Set.of(mouse, teclado, monitor), mouse);

        assertThat(distancias).containsOnly(
                Map.entry(mouse, 0.0), Map.entry(teclado, 0.25), Map.entry(monitor, 0.75));
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 5})
    void programacionDinamicaYBacktrackingEncuentranLaMenorSuma(int maximo) {
        Random azar = new Random(7);

        for (int prueba = 0; prueba < 200; prueba++) {
            Map<Producto, Double> distancias = new HashMap<>();
            int cantidad = azar.nextInt(10);
            for (long id = 0; id < cantidad; id++) {
                distancias.put(new Producto(id, "Producto " + id, 1.0, Set.of()), 0.1 + azar.nextDouble());
            }
            double menorSuma = distancias.values().stream().mapToDouble(d -> d).sorted().limit(maximo).sum();

            List<Recomendacion> dinamica = DPUtils.facade(distancias, maximo);
            Set<Producto> backtracking = BTUtils.facade(aRecomendaciones(distancias), maximo);

            assertThat(dinamica).hasSize(Math.min(maximo, distancias.size()));
            assertThat(dinamica.stream().mapToDouble(Recomendacion::getInteres).sum())
                    .isCloseTo(menorSuma, within(1e-9));
            assertThat(backtracking).hasSize(Math.min(maximo, distancias.size()));
            assertThat(backtracking.stream().mapToDouble(distancias::get).sum())
                    .isCloseTo(menorSuma, within(1e-9));
        }
    }

    private static List<Recomendacion> aRecomendaciones(Map<Producto, Double> distancias) {
        List<Recomendacion> recomendaciones = new ArrayList<>();
        distancias.forEach((producto, distancia) ->
                recomendaciones.add(Recomendacion.builder().producto(producto).interes(distancia).build()));
        return recomendaciones;
    }
}
