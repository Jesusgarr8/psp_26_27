# Plantillas PSP - Concurrencia en Java (Unidad 2)

Guía rápida para elegir el molde correcto en 30 segundos y adaptarlo sin errores en el examen.

## 1. Cómo identificar qué molde usar

| Molde | Tipo | Pistas clave en el enunciado | Cierre del programa | Ejemplos |
| :--- | :--- | :--- | :--- | :--- |
| **`molde1/`** | **1A** (Productor-Consumidor por lotes) | Productores fabrican N unidades con velocidades distintas, hay un almacén/buffer con capacidad máxima y consumidores retiran en tandas de K unidades (o de 1 en 1). | `join()` productores -> `almacen.finalizarProduccion()` -> `join()` consumidores. | Panadería, Restaurante, Fantasy Toys, Aceitunas. |
| **`molde2/`** | **1B** (Tanque / Recurso numérico con umbral) | Stock numérico (litros, botellines, cafés). Clientes finitos consumen N veces y terminan; proveedores infinitos rellenan cuando baja de un umbral o falta stock. | `join()` clientes -> `tanque.finalizarSimulacion()` -> `join()` proveedores. | Petromax, 100 Montaditos, Cafetera. |
| **`molde3/`** | **2** (Pool de recursos + Prioridad + Paso único) | N puestos/cabinas/pistas/puertas en paralelo. Opcionalmente prioridad (VIP / combustible bajo) y/o cuello de botella de 1 en 1 al final. | Cada hilo hace su recorrido lineal y termina solo (`join()` a todos). | Peaje Inteligente, Aeropuerto Sky Harbor, Taller. |

---

## 2. Checklist de los 6 errores que tumban un examen

1. **`static` en `AtomicInteger`:**
   - **Con `static`:** IDs globales únicos compartidos entre instancias (`Producto #1, #2, #3...`), empezando en `1`.
   - **Sin `static`:** Contadores propios de cada objeto (ej. atendidos en *Puesto 1* vs *Puesto 2*), empezando en `0`.
2. **Siempre `while` antes de `wait()`, nunca `if`:** Al despertar hay que reevaluar la condición por competencia entre hilos o despertares espurios.
3. **Siempre `notifyAll()`, nunca `notify()`:** Evita despertar al hilo equivocado y provocar deadlock.
4. **Ubicación de `Thread.sleep()`:**
   - **Fuera** de `synchronized` si varios hilos trabajan en paralelo (hornear, repartir, atender cabinas, descargar cisterna).
   - **Dentro** de `synchronized` SOLO si el recurso exige exclusión mutua estricta de 1 en 1 (`PasoUnico` / `BarreraSalida`).
5. **Logs ordenados:** Los `System.out.println` que describen entradas/salidas del recurso compartido van **dentro** de los métodos `synchronized` del monitor.
6. **Dos bucles en `Main`:** Un `for` para `.start()` y otro `for` separado para `.join()`. Nunca juntarlos en el mismo bucle.

---

## 3. Cómo buscar qué cambiar en cada plantilla

En todos los archivos Java, cada punto modificable según el enunciado está marcado con la etiqueta **`[ADAPTAR]`**. Haz `Ctrl + F` buscando `[ADAPTAR]` dentro del molde elegido y repasa uno a uno antes de ejecutar.
