# Subtotal de un pedido

Dos servicios en Java 21 (solo JDK) orquestados con Docker Compose:

**entrada**: recibe la solicitud del cliente en el puerto 8080 (único publicado al host).
**procesador**: calcula subtotal = cantidad × precio (solo accesible en la red interna).

## Ejecución

```bash
docker compose up --build
```
Para detener: docker compose down.
## Prueba

**curl "http://localhost:8080/subtotal?cantidad=3&precio=4"**

Respuesta:

**{"cantidad":3,"precio":4,"subtotal":12}**

Para repetir con otros valores, cambie cantidad y precio en la URL.

## Recorrido de la solicitud

1. El cliente envía GET /subtotal?cantidad=3&precio=4 a localhost:8080`.
2. Docker reenvía la solicitud al contenedor **entrada**.
3. **entrada** llama a http://procesador:8080/calcular?cantidad=3&precio=4.
4. **procesador** calcula 3 × 4 = 12 y responde con el JSON.
5. **entrada** devuelve esa respuesta al cliente.

## ¿Por qué falla si entrada usa localhost?

Cada contenedor tiene su propia red. En **entrada** localhost apunta al mismo contenedor de entrada, no a procesador por lo que la conexión fala.

**Corrección:** usar el nombre del servicio http://procesador:8080 Compose concta los contenedores a la misma red y resuelve ese nombre con su DNS interno.
