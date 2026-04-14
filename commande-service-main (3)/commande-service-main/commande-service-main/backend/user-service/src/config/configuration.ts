export default () => ({
  port: Number(process.env.PORT || 3000),
  jwtSecret: process.env.JWT_SECRET || '0123456789abcdef0123456789abcdef',
  commandeServiceBaseUrl: process.env.COMMANDE_SERVICE_BASE_URL || 'http://commande-service:8084/api/commande',
  entrepriseServiceBaseUrl: process.env.ENTREPRISE_SERVICE_BASE_URL || 'http://entreprise-service:8082',
  mysql: {
    host: process.env.USER_DB_HOST || 'localhost',
    port: Number(process.env.USER_DB_PORT || 3306),
    user: process.env.USER_DB_USER || 'root',
    password: process.env.USER_DB_PASSWORD || '',
    userDbName: process.env.USER_DB_NAME || 'mini_erp_user',
    orderDbName: process.env.ORDER_DB_NAME || 'mini_erp',
  },
});
