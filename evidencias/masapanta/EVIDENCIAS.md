# Evidencias — Masapanta

Mi parte: 4 pruebas end-to-end de frontend (Cypress), simulando un usuario
real haciendo clic en la aplicación. Este documento explica qué prueba es
cada una, el comando exacto para correrla, y el resultado esperado. Las
capturas referenciadas abajo están en esta misma carpeta.

## Checklist

- [x] `e2e-1.png` — crear-reserva.cy.js
- [x] `e2e-2.png` — confirmar-reserva.cy.js
- [x] `e2e-3.png` — rechazar-reserva.cy.js
- [x] `e2e-4.png` — login-invalido.cy.js

---

## Antes de empezar

Estas pruebas abren un navegador real, así que necesitas **backend y
frontend corriendo al mismo tiempo** en local, contra una base de datos
PostgreSQL real (no una H2 en memoria como las de backend):

```bash
# Terminal 1 — backend, apuntando a tu Postgres local
cd backend
mvn spring-boot:run
```

```bash
# Terminal 2 — frontend
cd frontend
npm install
npm start
```

El frontend debe quedar en `http://localhost:3000` y el backend en
`http://localhost:8080`. La base de datos debe tener cargado
`database/schema.sql` (incluye el usuario admin `admin@reservas.com` /
`password` y los servicios de ejemplo que usan las pruebas).

Para cada prueba de abajo:
1. Corre el comando indicado desde `frontend/` y espera a que termine.
2. Toma una captura de la ventana de Cypress (o de la terminal) mostrando el
   check verde y el nombre de la prueba.
3. Guarda la imagen en esta carpeta con el nombre exacto indicado (PNG).

---

## Prueba end-to-end 1 — crear-reserva.cy.js

Qué prueba: un cliente sin sesión iniciada llena el formulario público de
`/reservar` (nombre, teléfono, email, servicio, fecha y hora) y hace click en
"Confirmar Reserva". Verifica que aparece el toast de éxito
`"Reserva creada exitosamente"`, confirmando que la reserva se creó de
verdad contra el backend real (no un mock).

Archivo: `frontend/cypress/e2e/crear-reserva.cy.js`

Comando:
```bash
npx cypress run --spec "cypress/e2e/crear-reserva.cy.js"
```

Salida esperada (al final del log):
```
Crear reserva
  ✓ un cliente puede crear una reserva desde el formulario publico

1 passing
```

Captura → guardada como **`e2e-1.png`**

![crear-reserva.cy.js](e2e-1.png)

---

## Prueba end-to-end 2 — confirmar-reserva.cy.js

Qué prueba: primero crea una reserva pendiente por API (para no depender del
orden de ejecución de los specs), luego simula al administrador iniciando
sesión (`admin@reservas.com` / `password`), navega a la pestaña "Reservas"
del dashboard, ubica esa reserva en la tabla y hace click en el botón
"Confirmar" de su fila. Verifica que el estado mostrado cambia de
"Pendiente" a "Confirmada" y que el botón de confirmar desaparece.

> Nota: el instructivo original describía un ícono de ojo que llevaba a una
> página de detalle (`/reserva/:id`) para confirmar ahí. Ese link no existe
> en el `Dashboard` actual — la confirmación se hace directo desde la fila de
> la tabla, así que la prueba se ajustó a ese flujo real.

Archivo: `frontend/cypress/e2e/confirmar-reserva.cy.js`

Comando:
```bash
npx cypress run --spec "cypress/e2e/confirmar-reserva.cy.js"
```

Salida esperada:
```
Confirmar reserva como admin
  ✓ el admin puede iniciar sesion y confirmar una reserva pendiente

1 passing
```

Captura → guardada como **`e2e-2.png`**

![confirmar-reserva.cy.js](e2e-2.png)

---

## Prueba end-to-end 3 — rechazar-reserva.cy.js

Qué prueba: el mismo flujo que la prueba 2 pero para el camino contrario —
crea una reserva pendiente por API, el admin inicia sesión, va a la pestaña
"Reservas" y hace click en "Rechazar" en la fila correspondiente. Verifica
que el estado cambia a "Rechazada" y que los botones de acción desaparecen
de esa fila.

Archivo: `frontend/cypress/e2e/rechazar-reserva.cy.js`

Comando:
```bash
npx cypress run --spec "cypress/e2e/rechazar-reserva.cy.js"
```

Salida esperada:
```
Rechazar reserva como admin
  ✓ el admin puede iniciar sesion y rechazar una reserva pendiente

1 passing
```

Captura → guardada como **`e2e-3.png`**

![rechazar-reserva.cy.js](e2e-3.png)

---

## Prueba end-to-end 4 — login-invalido.cy.js

Qué prueba: el camino negativo del login — intenta iniciar sesión con el
email correcto (`admin@reservas.com`) pero una contraseña incorrecta.
Verifica que se muestra el toast de error `"Credenciales inválidas"` (el
mensaje real que devuelve `AuthController`) y que la aplicación **no**
navega a `/dashboard`, quedando en la pantalla de login.

Archivo: `frontend/cypress/e2e/login-invalido.cy.js`

Comando:
```bash
npx cypress run --spec "cypress/e2e/login-invalido.cy.js"
```

Salida esperada:
```
Login con credenciales invalidas
  ✓ muestra un error y no deja entrar al dashboard con la contraseña incorrecta

1 passing
```

Captura → guardada como **`e2e-4.png`**

![login-invalido.cy.js](e2e-4.png)

---

## Notas

- Para correr las 4 pruebas juntas: `npx cypress run` (sin `--spec`).
- En modo interactivo, mejor para depurar: `npx cypress open`.
- Si Cypress falla al arrancar con un error tipo `bad option: --smoke-test`,
  revisa que la variable de entorno `ELECTRON_RUN_AS_NODE` no esté seteada en
  tu terminal (puede quedar heredada de herramientas basadas en Electron) —
  Cypress es una app Electron y esa variable fuerza a que se ejecute como
  Node puro en vez de arrancar la app real.
