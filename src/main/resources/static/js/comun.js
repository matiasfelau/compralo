const STORAGE_KEY = 'compraloCarrito';

const leerCarrito = () => JSON.parse(localStorage.getItem(STORAGE_KEY)) ?? [];

const guardarCarrito = (carrito) => localStorage.setItem(STORAGE_KEY, JSON.stringify(carrito));

const formatearPrecio = (precio) => `$${precio.toFixed(2)}`;
