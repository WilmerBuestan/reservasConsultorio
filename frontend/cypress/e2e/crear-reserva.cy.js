describe('Crear reserva', () => {
  it('un cliente puede crear una reserva desde el formulario publico', () => {
    const fechaFutura = new Date();
    fechaFutura.setDate(fechaFutura.getDate() + 5);
    const fechaISO = fechaFutura.toISOString().split('T')[0];

    cy.visit('/reservar');

    cy.get('input[placeholder="Tu nombre completo"]').type('Carlos Ramirez');
    cy.get('input[placeholder="Ej: +57 300 123 4567"]').type('0991112222');
    cy.get('input[placeholder="tu@email.com"]').type(`carlos.ramirez.${Date.now()}@example.com`);

    cy.get('select').eq(0).find('option').eq(1).then((option) => {
      cy.get('select').eq(0).select(option.val());
    });

    cy.get('input[type="date"]').type(fechaISO);
    cy.get('select').eq(1).select('10:00');

    cy.contains('button', 'Confirmar Reserva').click();

    cy.contains('Reserva creada exitosamente').should('be.visible');

    cy.screenshot('e2e-1-crear-reserva-pass');
  });
});
