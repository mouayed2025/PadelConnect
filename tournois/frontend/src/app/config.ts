// Mettre demoMode à false avant intégration au portail Keycloak.
// La session et le token doivent alors être fournis par le service d'identité du portail.
export const config = {demoMode: true, apiBase: '/api/tournaments'};
