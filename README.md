# Compralo

Tienda en línea que recomienda productos a partir de un grafo de compras. Cada función del carrito usa una técnica de diseño de algoritmos distinta, implementada a mano sobre los datos de Neo4j.

> **In English:** a small online store that recommends products from a purchase graph. Each cart feature showcases a different algorithm design technique written from scratch: breadth-first search, Dijkstra, dynamic programming, backtracking with pruning, divide and conquer, and greedy. Built with Spring Boot, Neo4j and plain JavaScript.

![Carrito con las sugerencias para el envío gratis y los productos recomendados](docs/carrito.png)

## Cómo recomienda

Los productos son nodos de un grafo y se relacionan cuando se compran juntos. Cuantas más veces pasa, menor es la distancia entre ellos: 1, 1/2, 1/3 y así.

```mermaid
flowchart LR
    carrito["Producto<br/>del carrito"] --> bfs["BFS<br/>vecinos a dos saltos"]
    bfs --> dijkstra["Dijkstra<br/>distancia a cada vecino"]
    dijkstra --> dp["Programación dinámica<br/>los dos más cercanos"]
    dp --> bt["Backtracking con poda<br/>mejor par entre todos"]
    bt --> salida["Recomendaciones"]
```

El envío gratis se alcanza a los $2000. Para sugerir qué agregar, ordena el catálogo por precio con **divide y vencerás** y va sumando el producto más barato que falta, que es la parte **greedy**.

| Técnica | Código |
|---|---|
| Recorrido en anchura | `ProductoService.encontrarProductosRelacionados` |
| Camino mínimo de Dijkstra | `utils/DijkstraUtils` |
| Programación dinámica | `utils/DPUtils` |
| Backtracking con poda | `utils/BTUtils` |
| Divide y vencerás | `utils/DYCUtils` |
| Greedy | `CarritoService.obtenerEnvioGratis` |

Con dos recomendaciones por carrito alcanzaría con ordenar por distancia. Las técnicas se eligieron para ejercitarlas, no porque el tamaño del problema las necesite.

## Cómo correrlo

```bash
docker compose up --build
```

y entrar a <http://localhost:8080>. La primera vez carga un catálogo de ejemplo. El grafo se puede explorar en <http://localhost:7474> con usuario `neo4j` y clave `compralo-local`.

Para desarrollo hace falta Java 17 o posterior. Con la base levantada (`docker compose up neo4j`):

```bash
./mvnw spring-boot:run
```

La conexión se configura con `NEO4J_URI`, `NEO4J_USERNAME` y `NEO4J_PASSWORD`.

## API

| Método | Ruta | Devuelve |
|---|---|---|
| `GET` | `/api/productos` | El catálogo |
| `POST` | `/api/carrito/recomendaciones` | Hasta dos productos que no están en el carrito |
| `POST` | `/api/carrito/envio-gratis` | Qué agregar para llegar al envío gratis, o una lista vacía si ya se alcanza |

Los `POST` reciben el carrito como `[{"id": 1, "cantidad": 2}]`.

## Pruebas

```bash
./mvnw test
```

Comprueban los algoritmos contra casos armados y contra la solución por ordenamiento en entradas al azar. No necesitan la base.

## Alcance

- El carrito se guarda en el navegador y la compra es simulada: no se registra ni modifica las relaciones entre productos, que vienen del catálogo de ejemplo.
- No hay usuarios ni pagos.

Trabajo grupal de 2025 para Ingeniería en Informática, UADE.
