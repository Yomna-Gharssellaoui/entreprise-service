export const environment = {
  production: true,
  apiBaseUrl: 'http://localhost:8081', // API Gateway base URL for prod (update for real deployment)
  api: {
    teamManagement: '/api/team-management',
    orderInvoice: '/api/order-invoice',
    fournisseur: '/api/fournisseur',
    user: '/users',
    entreprise: '/api/entreprises'
  }
};
