const mysql = require('mysql2/promise');

async function main() {
  const host = process.env.USER_DB_HOST || 'localhost';
  const port = Number(process.env.USER_DB_PORT || 3306);
  const user = process.env.USER_DB_USER || 'root';
  const password = process.env.USER_DB_PASSWORD || '';
  const userDbName = process.env.USER_DB_NAME || 'mini_erp_user';

  const conn = await mysql.createConnection({ host, port, user, password, multipleStatements: false });
  try {
    await conn.query(`CREATE DATABASE IF NOT EXISTS \`${userDbName}\``);
    // eslint-disable-next-line no-console
    console.log(`[ensure-db] ensured database: ${userDbName}`);
  } finally {
    await conn.end();
  }
}

main().catch((err) => {
  // eslint-disable-next-line no-console
  console.error('[ensure-db] failed:', err?.message || err);
  process.exit(1);
});
