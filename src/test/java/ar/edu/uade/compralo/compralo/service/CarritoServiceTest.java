package ar.edu.uade.compralo.compralo.service;

import ar.edu.uade.compralo.compralo.GrafoDePrueba;
import ar.edu.uade.compralo.compralo.model.dto.ItemCarritoDTO;
import ar.edu.uade.compralo.compralo.model.entity.Producto;
import ar.edu.uade.compralo.compralo.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CarritoServiceTest {
    private final GrafoDePrueba grafo = new GrafoDePrueba();
    private final Producto mouse = grafo.producto("Mouse", 300);
    private final Producto teclado = grafo.producto("Teclado", 200);
    private final Producto monitor = grafo.producto("Monitor", 400);
    private final Producto webcam = grafo.producto("Webcam", 450);
    private final Producto gabinete = grafo.producto("Gabinete", 1200);

    private CarritoService carritoService;

    @BeforeEach
    void armarServicio() {
        ProductoRepository repositorio = mock(ProductoRepository.class);
        when(repositorio.findAll()).thenReturn(grafo.todos());
        when(repositorio.findById(anyLong())).thenAnswer(llamada -> grafo.todos().stream()
                .filter(p -> p.getId().equals(llamada.getArgument(0)))
                .findFirst());

        ProductoService productoService = new ProductoService(repositorio);
        carritoService = new CarritoService(new RecomendacionService(productoService), productoService);
    }

    @Test
    void recomiendaLosMasCercanosQueNoEstanEnElCarrito() {
        grafo.relacionar(mouse, teclado, 0.25);
        grafo.relacionar(mouse, monitor, 0.5);
        grafo.relacionar(teclado, monitor, 1);
        grafo.relacionar(monitor, webcam, 0.5);

        assertThat(carritoService.obtenerRecomendaciones(Map.of(mouse, 1)))
                .containsExactlyInAnyOrder(teclado, monitor);
        assertThat(carritoService.obtenerRecomendaciones(Map.of(mouse, 1, teclado, 1)))
                .containsExactlyInAnyOrder(monitor, webcam);
    }

    @Test
    void unProductoSinRelacionesNoSeRecomiendaASiMismo() {
        assertThat(carritoService.obtenerRecomendaciones(Map.of(gabinete, 1))).isEmpty();
    }

    @Test
    void sugiereLosMasBaratosHastaLlegarAlEnvioGratis() {
        assertThat(carritoService.obtenerEnvioGratis(Map.of(gabinete, 1)))
                .containsExactly(teclado, mouse, monitor);
    }

    @Test
    void lasCantidadesCuentanParaElEnvioGratis() {
        assertThat(carritoService.obtenerEnvioGratis(Map.of(gabinete, 2))).isEmpty();
    }

    @Test
    void sugiereTodoElCatalogoSiNoAlcanza() {
        assertThat(carritoService.obtenerEnvioGratis(Map.of(teclado, 1)))
                .containsExactly(mouse, monitor, webcam, gabinete);
    }

    @Test
    void armaElCarritoIgnorandoProductosQueNoExisten() {
        Map<Producto, Integer> carrito = carritoService.armarCarrito(List.of(
                new ItemCarritoDTO(mouse.getId(), 3),
                new ItemCarritoDTO(monitor.getId(), 0),
                new ItemCarritoDTO(999L, 1),
                new ItemCarritoDTO(null, 1)
        ));

        assertThat(carrito).containsOnly(Map.entry(mouse, 3), Map.entry(monitor, 1));
    }
}
