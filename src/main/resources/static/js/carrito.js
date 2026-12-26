document.addEventListener("DOMContentLoaded", () => {
    const listaCarrito = document.getElementById("lista-carrito");
    const resumenCarrito = document.getElementById("resumen-carrito");
    const listaRecomendaciones = document.getElementById("lista-recomendaciones");
    const btnComprar = document.getElementById("btn-comprar");
    const btnEnvioGratis = document.getElementById("btn-envio-gratis");
    const resultadoEnvioGratis = document.getElementById("resultado-envio-gratis");

    const consultar = async (recurso, carrito) => {
        const respuesta = await fetch(`/api/carrito/${recurso}`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(carrito.map(({ id, cantidad }) => ({ id, cantidad })))
        });
        if (!respuesta.ok) throw new Error(`Error ${respuesta.status} al consultar ${recurso}`);
        return respuesta.json();
    };

    const mostrarCarrito = () => {
        const carrito = leerCarrito();
        const vacio = carrito.length === 0;

        btnComprar.hidden = vacio;
        btnEnvioGratis.hidden = vacio;
        resultadoEnvioGratis.style.display = 'none';

        if (vacio) {
            listaCarrito.innerHTML = '<p>Tu carrito está vacío. ¡Añadí algunos productos!</p>';
            resumenCarrito.innerHTML = '';
            listaRecomendaciones.innerHTML = '<p>Añadí productos para ver recomendaciones.</p>';
            return;
        }

        listaCarrito.innerHTML = carrito.map(item => `
            <div class="carrito-item">
                <div class="item-info">
                    <h4 class="item-nombre">${item.nombre}</h4>
                    <p class="item-precio">${formatearPrecio(item.precio)} x ${item.cantidad}</p>
                </div>
                <p class="item-subtotal">Subtotal: <strong>${formatearPrecio(item.precio * item.cantidad)}</strong></p>
            </div>
        `).join('');
        resumenCarrito.innerHTML = `<h3>Total del Carrito: ${formatearPrecio(calcularTotal(carrito))}</h3>`;

        mostrarRecomendaciones(carrito);
    };

    const calcularTotal = (carrito) => carrito.reduce((total, item) => total + item.precio * item.cantidad, 0);

    const mostrarRecomendaciones = async (carrito) => {
        try {
            const recomendaciones = await consultar('recomendaciones', carrito);

            listaRecomendaciones.innerHTML = recomendaciones.map(p => `
                <div class="producto-card recomendacion-card">
                    <img class="producto-img" src="/images/producto.svg" alt="">
                    <h4 class="producto-nombre">${p.nombre}</h4>
                    <p class="producto-precio">${formatearPrecio(p.precio)}</p>
                </div>
            `).join('') || '<p>No encontramos productos para recomendarte.</p>';
        } catch (error) {
            console.error(error);
            listaRecomendaciones.innerHTML = '<p>No pudimos cargar las recomendaciones.</p>';
        }
    };

    const mostrarEnvioGratis = async () => {
        resultadoEnvioGratis.style.display = 'block';
        resultadoEnvioGratis.classList.remove('mostrar-productos');
        resultadoEnvioGratis.innerHTML = '<p>Buscando la mejor selección...</p>';

        try {
            const seleccion = await consultar('envio-gratis', leerCarrito());

            if (seleccion.length === 0) {
                resultadoEnvioGratis.innerHTML = '<p>🎉 ¡Tu compra ya tiene envío gratis!</p>';
                return;
            }

            resultadoEnvioGratis.classList.add('mostrar-productos');
            resultadoEnvioGratis.innerHTML = `
                <p>Para calificar para el Envío Gratis, te sugerimos añadir los siguientes productos:</p>
                <ul class="envio-gratis-list">
                    ${seleccion.map(p => `<li><strong>${p.nombre}</strong> - ${formatearPrecio(p.precio)}</li>`).join('')}
                </ul>
            `;
        } catch (error) {
            console.error(error);
            resultadoEnvioGratis.innerHTML = '<p>😢 No pudimos procesar la búsqueda de envío gratis.</p>';
        }
    };

    btnEnvioGratis.addEventListener('click', mostrarEnvioGratis);

    btnComprar.addEventListener('click', () => {
        const total = calcularTotal(leerCarrito());
        alert(`Simulando compra por un total de ${formatearPrecio(total)}. ¡Gracias por tu pedido!`);
        localStorage.removeItem(STORAGE_KEY);
        mostrarCarrito();
    });

    mostrarCarrito();
});
