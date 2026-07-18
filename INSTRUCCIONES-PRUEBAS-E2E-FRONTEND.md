# Tu parte: 2 pruebas end-to-end (frontend, con Cypress)

Contexto rápido: para la entrega necesitamos 2 pruebas unitarias (ya las hice yo,
del lado del backend) y 2 pruebas end-to-end **por integrante**. Yo ya hice las
mías (2, también de backend, con JUnit). Te tocan las tuyas: **2 pruebas
end-to-end de frontend con Cypress**, simulando un usuario real haciendo clic
en la aplicación.

## 0. Antes de empezar

```bash
git clone https://github.com/WilmerBuestan/reservasConsultorio.git
cd reservasConsultorio
```

Necesitas tener corriendo **backend y frontend al mismo tiempo** en local (Cypress
abre un navegador real y necesita la app funcionando):

**Terminal 1 — Backend:**
```bash
cd backend
# Configura PostgreSQL como indica el README, o pídeme el dump si no tienes la BD
./mvnw spring-boot:run
```
Debe quedar escuchando en `http://localhost:8080`.

**Terminal 2 — Frontend:**
```bash
cd frontend
npm install
npm start
```
Debe abrir `http://localhost:3000`.

Antes de escribir las pruebas, **prueba a mano en el navegador** que:
- Puedes crear una reserva en `http://localhost:3000/reservar`
- Puedes iniciar sesión como admin en `http://localhost:3000` (la pantalla de
  login está en la ruta raíz, no en `/admin/login` como dice el README viejo).
  Usuario: `admin@reservas.com`, contraseña: `password` (confirmado contra el
  hash bcrypt de `schema.sql` — `admin123` de INSTRUCCIONES.md está mal, ignora
  esa doc).

## 1. Instalar Cypress

```bash
cd frontend
npm install --save-dev cypress
npx cypress open
```

La primera vez que corras `cypress open` te va a pedir elegir "E2E Testing" y
crear la configuración — acepta los valores por defecto. Esto crea una carpeta
`frontend/cypress/`.

## 2. Prueba 1 — Crear una reserva como cliente

Archivo: `frontend/cypress/e2e/crear-reserva.cy.js`

Flujo a probar:
1. Visitar `http://localhost:3000/reservar`
2. Llenar el formulario:
   - Nombre completo → input con placeholder `"Tu nombre completo"`
   - Teléfono → input con placeholder `"Ej: +57 300 123 4567"`
   - Email → input con placeholder `"tu@email.com"`
   - Servicio → un `<select>` (elige la primera opción real, no la de
     "Selecciona un servicio")
   - Fecha → input `type="date"` (usa una fecha futura, el formulario no deja
     elegir antes de mañana)
   - Hora → `<select>` con horas fijas (ej. `"10:00"`)
3. Click en el botón **"Confirmar Reserva"**
4. Verificar que aparece el toast de éxito con el texto
   `"Reserva creada exitosamente"` (o que redirige de vuelta al login tras
   ~2 segundos)

Ejemplo orientativo (ajústalo si algún selector no calza exacto al correrlo):

```javascript
describe('Crear reserva', () => {
  it('un cliente puede crear una reserva desde el formulario público', () => {
    cy.visit('/reservar');

    cy.get('input[placeholder="Tu nombre completo"]').type('Carlos Ramirez');
    cy.get('input[placeholder="Ej: +57 300 123 4567"]').type('0991112222');
    cy.get('input[placeholder="tu@email.com"]').type('carlos.ramirez@example.com');

    cy.get('select').eq(0).find('option').eq(1).then((option) => {
      cy.get('select').eq(0).select(option.val());
    });

    cy.get('input[type="date"]').type('2026-08-01');
    cy.get('select').eq(1).select('10:00');

    cy.contains('button', 'Confirmar Reserva').click();

    cy.contains('Reserva creada exitosamente').should('be.visible');
  });
});
```

## 3. Prueba 2 — Login de admin y confirmar una reserva

Archivo: `frontend/cypress/e2e/confirmar-reserva.cy.js`

Flujo a probar:
1. Visitar `http://localhost:3000` (esa es la pantalla de login de admin)
2. Llenar el login con `admin@reservas.com` y la contraseña que confirmaste
   en el paso 0
3. Click en **"Iniciar Sesión"**
4. Debe redirigir a `/dashboard`
5. Entrar al detalle de la reserva que creaste en la prueba 1 (o cualquiera
   en estado "Pendiente") — hay un ícono de ojo en la fila que lleva a
   `/reserva/:id`
6. Click en el botón **"Confirmar Reserva"**
7. Verificar que el estado mostrado cambia a **"Confirmada"** y que el botón
   de confirmar desaparece

Ejemplo orientativo:

```javascript
describe('Confirmar reserva como admin', () => {
  it('el admin puede iniciar sesion y confirmar una reserva pendiente', () => {
    cy.visit('/');

    cy.get('input[placeholder="admin@reservas.com"]').type('admin@reservas.com');
    cy.get('input[placeholder="Tu contraseña"]').type('password');

    cy.contains('button', 'Iniciar Sesión').click();

    cy.url().should('include', '/dashboard');

    // Entra al detalle de la primera reserva pendiente en la tabla
    cy.contains('tr', 'Pendiente').find('a').first().click();

    cy.contains('button', 'Confirmar Reserva').click();

    cy.contains('Confirmada').should('be.visible');
  });
});
```

> Nota: los selectores exactos (`tr`, íconos, clases) pueden variar un poco al
> correrlo de verdad — usa `cypress open` en modo interactivo, que te deja ver
> el DOM real y ajustar el selector con el "selector playground" si algo no
> matchea.

## 4. Correr las pruebas

Con backend y frontend corriendo:

```bash
cd frontend
npx cypress run
```

o en modo interactivo (mejor para depurar mientras escribes):

```bash
npx cypress open
```

## 4.1 Evidencias

Cuando cada prueba pase, toma una captura de la ventana de Cypress mostrando
el check verde y el nombre de la prueba, y guárdala en:

```
evidencias/masapanta/e2e-1.png   # crear-reserva.cy.js
evidencias/masapanta/e2e-2.png   # confirmar-reserva.cy.js
```

## 5. Commits (uno por prueba, no todo junto)

```bash
git checkout -b tests/e2e-frontend
git add frontend/package.json frontend/package-lock.json frontend/cypress.config.js
git commit -m "chore: agregar Cypress para pruebas end-to-end de frontend"

git add frontend/cypress/e2e/crear-reserva.cy.js
git commit -m "test: agregar prueba end-to-end de creacion de reserva"

git add frontend/cypress/e2e/confirmar-reserva.cy.js
git commit -m "test: agregar prueba end-to-end de confirmacion de reserva por admin"

git push -u origin tests/e2e-frontend
```

Después avísame y hacemos el merge a `main` juntos.

## Si algo no te cuadra

- Si un selector no encuentra el elemento, corre `npx cypress open`, abre la
  prueba en modo interactivo y usa el botón de "selector playground" (ícono de
  mira, arriba a la izquierda del navegador de Cypress) para copiar el
  selector real.
- Si el backend no arranca por falta de PostgreSQL, dime y coordinamos.
- Cualquier duda, mejor la resolvemos juntos antes de que hagas push — así no
  se rompe lo que ya está pasando en mi parte.
