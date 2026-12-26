package ar.edu.uade.compralo.compralo.model.dto;

/** Producto del carrito tal como lo envía el navegador. Sin cantidad se toma una unidad. */
public record ItemCarritoDTO(Long id, int cantidad) {
    public ItemCarritoDTO {
        cantidad = Math.max(1, cantidad);
    }
}
