// Central security configuration
const secret = process.env.JWT_SECRET;
if (!secret || secret.length < 32) {
  throw new Error('JWT_SECRET must be set and at least 32 characters long');
}

module.exports = {
  secret,
  algorithm: 'HS256',
  issuer: 'token-auth-task',
  audience: 'token-auth-client',
  accessTtlSeconds: 15 * 60,
  refreshTtlMs: 7 * 24 * 60 * 60 * 1000,
};
