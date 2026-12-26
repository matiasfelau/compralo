document.addEventListener("DOMContentLoaded", () => {
    const contenedorProductos = document.getElementById("productos");

    const cargarProductos = async () => {
        try {
            const respuesta = await fetch("/api/productos");
            if (!respuesta.ok) throw new Error("Error al obtener los productos");

            contenedorProductos.innerHTML = "";
            (await respuesta.json()).forEach(p => contenedorProductos.appendChild(crearCard(p)));
        } catch (error) {
            console.error(error);
            contenedorProductos.innerHTML = "<p>Error al cargar los productos 😢</p>";
        }
    };

    const crearCard = (producto) => {
        const card = document.createElement("div");
        card.classList.add("producto-card");
        card.innerHTML = `
            <img class="producto-img" src="/images/producto.svg" alt="">
            <h3 class="producto-nombre">${producto.nombre}</h3>
            <p class="producto-precio">${formatearPrecio(producto.precio)}</p>
            <button class="btn-agregar">Agregar al carrito</button>
        `;
        card.querySelector(".btn-agregar").addEventListener("click", () => agregarAlCarrito(producto));
        return card;
    };

    const agregarAlCarrito = ({ id, nombre, precio }) => {
        const carrito = leerCarrito();
        const productoExistente = carrito.find(item => item.id === id);

        if (productoExistente) {
            productoExistente.cantidad += 1;
        } else {
            carrito.push({ id, nombre, precio, cantidad: 1 });
        }

        guardarCarrito(carrito);
        mostrarPopupConfirmacion(nombre);
    };

    const mostrarPopupConfirmacion = (nombreProducto) => {
        document.getElementById('popup-confirmacion')?.remove();

        const popup = document.createElement('div');
        popup.id = 'popup-confirmacion';
        popup.innerHTML = `<p>✅ <strong>${nombreProducto}</strong> agregado al carrito.</p>`;
        document.body.appendChild(popup);

        setTimeout(() => popup.remove(), 2000);
    };

    cargarProductos();
});
