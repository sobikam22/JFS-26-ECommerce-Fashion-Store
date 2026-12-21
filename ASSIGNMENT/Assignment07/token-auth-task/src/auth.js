const crypto = require('crypto');
const jwt = require('jsonwebtoken');
const config = require('./config');

// Refresh tokens are random strings; only their SHA-256 hashes are stored (in memory here).
const refreshStore = new Map(); // hash -> { user, family, expires, used }
const hash = (t) => crypto.createHash('sha256').update(t).digest('hex');

function issueTokens(user, family = crypto.randomUUID(), expires = Date.now() + config.refreshTtlMs) {
  const accessToken = jwt.sign({ role: user.role }, config.secret, {
    algorithm: config.algorithm,
    expiresIn: config.accessTtlSeconds,
    issuer: config.issuer,
    audience: config.audience,
    subject: String(user.id),
  });
  const refreshToken = crypto.randomBytes(32).toString('hex');
  refreshStore.set(hash(refreshToken), { user, family, expires, used: false });
  return { accessToken, refreshToken, tokenType: 'Bearer', expiresIn: config.accessTtlSeconds };
}

function revokeFamily(family) {
  for (const [key, value] of refreshStore) if (value.family === family) refreshStore.delete(key);
}

// Rotation: each refresh token works once. Reuse suggests theft, so the whole session is revoked.
function rotate(token) {
  const record = typeof token === 'string' && refreshStore.get(hash(token));
  if (!record) return null;
  if (record.used || record.expires < Date.now()) {
    revokeFamily(record.family);
    return null;
  }
  record.used = true;
  return issueTokens(record.user, record.family, record.expires);
}

function logout(token) {
  const record = typeof token === 'string' && refreshStore.get(hash(token));
  if (record) revokeFamily(record.family);
}

// 401 = not authenticated
function authenticate(req, res, next) {
  const [scheme, token] = (req.headers.authorization || '').split(' ');
  if (scheme !== 'Bearer' || !token) return res.status(401).json({ error: 'Missing bearer token' });
  try {
    req.user = jwt.verify(token, config.secret, {
      algorithms: [config.algorithm],
      issuer: config.issuer,
      audience: config.audience,
    });
    next();
  } catch (err) {
    const error = err.name === 'TokenExpiredError' ? 'Token expired' : 'Invalid token';
    res.status(401).json({ error });
  }
}

// 403 = authenticated but not allowed
const authorize = (...roles) => (req, res, next) =>
  roles.includes(req.user.role) ? next() : res.status(403).json({ error: 'Forbidden' });

module.exports = { issueTokens, rotate, logout, authenticate, authorize };
