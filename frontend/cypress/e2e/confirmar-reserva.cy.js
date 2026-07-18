describe('Confirmar reserva como admin', () => {
  const nombreCliente = `Cliente Cypress ${Date.now()}`;

  before(() => {
    // Se crea la reserva por API (no por UI) para no depender del orden de ejecucion
    // de los specs; esta prueba solo verifica el flujo de confirmacion del admin.
    const fechaFutura = new Date();
    fechaFutura.setDate(fechaFutura.getDate() + 5);

    cy.request('POST', 'http://localhost:8080/api/reservas', {
      nombre: nombreCliente,
      telefono: '0987654321',
      email: `cypress.confirmar.${Date.now()}@example.com`,
      idServicio: 1,
      fecha: fechaFutura.toISOString().split('T')[0],
      hora: '09:00',
      observaciones: 'Reserva generada por la prueba E2E de confirmacion',
    });
  });

  it('el admin puede iniciar sesion y confirmar una reserva pendiente', () => {
    // Viewport de escritorio: el sidebar solo es visible desde el breakpoint lg (1024px)
    cy.viewport(1280, 800);
    cy.visit('/');

    cy.get('input[placeholder="admin@reservas.com"]').type('admin@reservas.com');
    cy.get('input[placeholder="Tu contraseña"]').type('password');

    cy.contains('button', 'Iniciar Sesión').click();

    cy.url().should('include', '/dashboard');

    // Ir a la pestaña de Reservas del panel lateral
    cy.contains('nav button', 'Reservas').click();

    // Ubicar la fila de la reserva creada por API, que arranca en estado Pendiente
    cy.contains('tr', nombreCliente).should('contain', 'Pendiente');

    cy.contains('tr', nombreCliente).within(() => {
      cy.contains('button', 'Confirmar').click();
    });

    // El estado cambia a Confirmada y el boton de confirmar desaparece
    cy.contains('tr', nombreCliente).should('contain', 'Confirmada');
    cy.contains('tr', nombreCliente).find('button').should('not.exist');

    cy.screenshot('e2e-2-confirmar-reserva-pass');
  });
});
