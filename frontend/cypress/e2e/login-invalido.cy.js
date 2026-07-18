describe('Login con credenciales invalidas', () => {
  it('muestra un error y no deja entrar al dashboard con la contraseña incorrecta', () => {
    cy.visit('/');

    cy.get('input[placeholder="admin@reservas.com"]').type('admin@reservas.com');
    cy.get('input[placeholder="Tu contraseña"]').type('password-incorrecta');

    cy.contains('button', 'Iniciar Sesión').click();

    cy.contains('Credenciales inválidas').should('be.visible');

    // No debe haber navegado fuera de la pantalla de login
    cy.url().should('not.include', '/dashboard');
    cy.contains('button', 'Iniciar Sesión').should('be.visible');

    cy.screenshot('e2e-4-login-invalido-pass');
  });
});
