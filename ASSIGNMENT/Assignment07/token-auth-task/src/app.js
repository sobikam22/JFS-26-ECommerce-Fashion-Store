const express = require('express');
const bcrypt = require('bcryptjs');
const { rateLimit } = require('express-rate-limit');
const users = require('./users');
const { issueTokens, rotate, logout, authenticate, authorize } = require('./auth');

const app = express();
app.disable('x-powered-by');
app.use(express.json({ limit: '10kb' }));
app.use((req, res, next) => {
  res.set({ 'Cache-Control': 'no-store', 'X-Content-Type-Options': 'nosniff' });
  next();
});

const loginLimiter = rateLimit({ windowMs: 15 * 60 * 1000, limit: 10, skipSuccessfulRequests: true });
const dummyHash = bcrypt.hashSync('dummy-password', 10);

// Public
app.get('/public/health', (req, res) => res.json({ status: 'UP' }));

app.post('/auth/login', loginLimiter, async (req, res) => {
  const { username, password } = req.body || {};
  if (typeof username !== 'string' || typeof password !== 'string') {
    return res.status(400).json({ error: 'username and password are required' });
  }
  const user = users.find((u) => u.username === username);
  const ok = await bcrypt.compare(password, user ? user.passwordHash : dummyHash);
  if (!user || !ok) return res.status(401).json({ error: 'Invalid credentials' });
  res.json(issueTokens(user));
});

app.post('/auth/refresh', (req, res) => {
  const tokens = rotate(req.body?.refreshToken);
  if (!tokens) return res.status(401).json({ error: 'Invalid refresh token' });
  res.json(tokens);
});

app.post('/auth/logout', (req, res) => {
  logout(req.body?.refreshToken);
  res.status(204).end();
});

// Protected
app.get('/api/profile', authenticate, authorize('ADMIN', 'STUDENT'), (req, res) =>
  res.json({ userId: req.user.sub, role: req.user.role }));

app.get('/api/student/courses', authenticate, authorize('STUDENT'), (req, res) =>
  res.json({ courses: ['Web Security', 'Databases'] }));

app.get('/api/admin/users', authenticate, authorize('ADMIN'), (req, res) =>
  res.json(users.map(({ id, username, role }) => ({ id, username, role }))));

module.exports = app;
