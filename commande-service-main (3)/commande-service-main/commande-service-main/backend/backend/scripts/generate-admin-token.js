const jwt = require('jsonwebtoken');
const crypto = require('crypto');
const fs = require('fs');
const path = require('path');

function loadDotEnvIfPresent() {
  const envPath = path.join(__dirname, '..', '.env');
  if (!fs.existsSync(envPath)) {
    return;
  }
  const content = fs.readFileSync(envPath, 'utf8');
  for (const rawLine of content.split(/\r?\n/)) {
    const line = rawLine.trim();
    if (!line || line.startsWith('#')) {
      continue;
    }
    const idx = line.indexOf('=');
    if (idx <= 0) {
      continue;
    }
    const key = line.slice(0, idx).trim();
    let value = line.slice(idx + 1).trim();
    if (!key) {
      continue;
    }
    if ((value.startsWith('"') && value.endsWith('"')) || (value.startsWith("'") && value.endsWith("'"))) {
      value = value.slice(1, -1);
    }
    if (process.env[key] === undefined) {
      process.env[key] = value;
    }
  }
}

loadDotEnvIfPresent();

// Keep defaults aligned with Spring Boot config in src/main/resources/application.yml
const secret =
  process.env.JWT_SECRET || '0123456789abcdef0123456789abcdef';

const expirationSecondsRaw = process.env.JWT_EXPIRATION_SECONDS;
const expirationSeconds =
  typeof expirationSecondsRaw === 'string' && expirationSecondsRaw.trim() !== ''
    ? Number(expirationSecondsRaw)
    : undefined;

const noExpiration =
  String(process.env.JWT_NO_EXPIRATION || '').toLowerCase() === 'true' ||
  expirationSeconds === 0;

const expiresIn = noExpiration
  ? undefined
  : (process.env.JWT_EXPIRATION ||
      (expirationSeconds
        ? `${expirationSeconds}s`
        : '1h'));

function isUuid(value) {
  return typeof value === 'string' && /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i.test(value);
}

const requestedAdminUserId = process.env.ADMIN_USER_ID;
const adminUserId = isUuid(requestedAdminUserId)
  ? requestedAdminUserId
  : (requestedAdminUserId
      ? crypto.randomUUID()
  : crypto.randomUUID());

const payload = {
  sub: adminUserId,
  tenantId: process.env.ADMIN_TENANT_ID || 'tenant-demo',
  role: 'ADMIN',
  email: process.env.ADMIN_EMAIL || 'admin@demo.local',
  fullName: process.env.ADMIN_NAME || 'Admin Demo',
};

if (requestedAdminUserId && !isUuid(requestedAdminUserId)) {
  console.warn(
    `ADMIN_USER_ID is not a UUID (got: ${requestedAdminUserId}). Using generated UUID instead: ${adminUserId}`,
  );
}

const signOptions = expiresIn ? { expiresIn } : undefined;

jwt.sign(payload, secret, signOptions, (err, token) => {
  if (err) {
    console.error('Unable to generate token:', err.message);
    process.exit(1);
  }
  console.log('\nPayload:', payload);
  console.log('\nToken:', token);
  console.log('\nExpires in:', expiresIn ?? 'none');
});
