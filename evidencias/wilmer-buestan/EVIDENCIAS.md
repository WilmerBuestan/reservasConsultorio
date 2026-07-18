# Evidencias — Wilmer Buestan

Mi parte: 2 pruebas unitarias y 2 pruebas end-to-end, ambas de backend
(Spring Boot / JUnit 5). Este documento explica qué prueba es cada una, el
comando exacto para correrla, y el resultado esperado. Las capturas
referenciadas abajo están en esta misma carpeta.

## Checklist

- [ ] `unitaria-1.png` — ServicioServiceTest
- [ ] `unitaria-2.png` — ReservaServiceTest
- [ ] `e2e-1.png` — ReservaFlowE2ETest
- [ ] `e2e-2.png` — AuthFlowE2ETest

---

## Antes de empezar

Todos los comandos se corren desde la carpeta `backend/` del proyecto:

```bash
cd backend
```

No necesitas PostgreSQL corriendo para estos comandos — las 4 pruebas usan
una base de datos H2 en memoria que se crea y se destruye sola en cada
corrida (por eso funcionan igual en tu máquina y en la de cualquiera que
clone el repo).

Para cada prueba de abajo:
1. Corre el comando indicado y espera a que termine.
2. Toma una captura de **toda la terminal visible**, que incluya: el comando
   que escribiste, el nombre de la clase de prueba, y la línea final de
   resultado (`Tests run: ... Failures: 0, Errors: 0` y `BUILD SUCCESS`).
3. Guarda la imagen en esta carpeta con el nombre exacto indicado (PNG).
4. Marca el checkbox de arriba.

---

## Prueba unitaria 1 — ServicioServiceTest

Qué prueba: la lógica de `ServicioService` con Mockito (sin base de datos
real) — que `crearServicio()` arme correctamente la respuesta a partir del
request, y que `actualizarServicio()` lance una excepción cuando el servicio
no existe.

Archivo: `backend/src/test/java/com/reservas/service/ServicioServiceTest.java`

Comando:
```bash
mvn test -Dtest=ServicioServiceTest
```

Salida esperada (al final del log):
```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Captura → guardar como **`unitaria-1.png`**

Referencia en este documento:

![ServicioServiceTest](unitaria-1.png)

---

## Prueba unitaria 2 — ReservaServiceTest

Qué prueba: la lógica de `ReservaService` con Mockito — que `crearReserva()`
cree un usuario nuevo cuando el email no existe y la reserva quede en estado
`"Pendiente"`, y que `confirmarReserva()` cambie el estado a `"Confirmada"`.

Archivo: `backend/src/test/java/com/reservas/service/ReservaServiceTest.java`

Comando:
```bash
mvn test -Dtest=ReservaServiceTest
```

Salida esperada:
```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Captura → guardar como **`unitaria-2.png`**

![ReservaServiceTest](unitaria-2.png)

---

## Prueba end-to-end 1 — ReservaFlowE2ETest

Qué prueba: el flujo completo y real de crear una reserva — levanta todo el
contexto de Spring Boot en un puerto aleatorio, con base de datos H2 real (no
mockeada), hace un `POST /api/reservas` por HTTP de verdad, y luego un
`GET /api/reservas/{id}` para confirmar que quedó guardada con estado
`"Pendiente"` y los datos correctos. Es equivalente a lo que hace el
frontend cuando alguien llena el formulario de reserva.

Archivo: `backend/src/test/java/com/reservas/integration/ReservaFlowE2ETest.java`

Comando:
```bash
mvn test -Dtest=ReservaFlowE2ETest
```

Salida esperada:
```
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Captura → guardar como **`e2e-1.png`**

![ReservaFlowE2ETest](e2e-1.png)

---

## Prueba end-to-end 2 — AuthFlowE2ETest

Qué prueba: el flujo completo de login — crea un usuario administrador real
en la base H2 (con contraseña encriptada con BCrypt, igual que en
producción), y hace un `POST /api/auth/login` por HTTP real dos veces: una
con la contraseña correcta (debe responder `200 OK` con un token) y otra con
una contraseña incorrecta (debe responder `400 Bad Request`).

Archivo: `backend/src/test/java/com/reservas/integration/AuthFlowE2ETest.java`

Comando:
```bash
mvn test -Dtest=AuthFlowE2ETest
```

Salida esperada:
```
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Captura → guardar como **`e2e-2.png`**

![AuthFlowE2ETest](e2e-2.png)

---

## Notas

- Si un comando te muestra `Tests run: 0`, revisa que estés parado en la
  carpeta `backend/` (no en la raíz del proyecto ni dentro de `src`).
- Si quieres una captura más vistosa que la terminal, en VS Code con el
  **Extension Pack for Java** instalado puedes usar el panel **Testing**
  (ícono de matraz en la barra lateral izquierda), correr la clase desde ahí
  y capturar el árbol con los checks verdes en vez del texto de terminal.
- No hace falta correr las 4 pruebas juntas para las capturas — de hecho es
  mejor una por una, así cada imagen prueba una sola clase sin ruido de las
  demás.
