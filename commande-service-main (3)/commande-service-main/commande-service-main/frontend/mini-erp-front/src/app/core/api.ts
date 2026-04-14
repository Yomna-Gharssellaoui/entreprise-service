// Multi-tenant Microservice API Endpoints
export const API_BASE = 'http://localhost:8081/api/commande';           // Order/Invoice Service
export const PRODUCT_API = 'http://localhost:8081/api/commande';        // Product API (Order Service)
export const USER_API = 'http://localhost:8081';                        // User Service (NestJS via Gateway)
export const ENTREPRISE_API = 'http://localhost:8081/api/entreprises';  // Entreprise Service (Parent Entity)
export const FOURNISSEUR_API = 'http://localhost:8081/api/fournisseur'; // Fournisseur Service
export const EUREKA_API = 'http://localhost:8761';                      // Service Registry
