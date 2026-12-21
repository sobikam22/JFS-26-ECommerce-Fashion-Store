process.env.JWT_SECRET = 'test-only-secret-0123456789-abcdefghij';
const { test, before, after } = require('node:test');
const assert = require('node:assert');
const jwt = require('jsonwebtoken');
const app = require('../src/app');
const config = require('../src/config');

let server, base, admin, student;
const call = (path, { token, body } = {}) =>
  fetch(base + path, {
    method: body ? 'POST' : 'GET',
    headers: { 'Content-Type': 'application/json', ...(token && { Authorization: `Bearer ${token}` }) },
    body: body && JSON.stringify(body),
  });
const login = async (username, password) =>
  (await call('/auth/login', { body: { username, password } })).json();

before(async () => {
  server = app.listen(0);
  base = `http://127.0.0.1:${server.address().port}`;
  admin = await login('admin1', 'Admin@Test123');
  student = await login('student1', 'Student@Test123');
});
after(() => server.close());

const status = async (path, options, expected) =>
  assert.strictEqual((await call(path, options)).status, expected);

test('public endpoint needs no token -> 200', () => status('/public/health', {}, 200));
test('wrong password -> 401', () => status('/auth/login', { body: { username: 'admin1', password: 'no' } }, 401));
test('no token -> 401', () => status('/api/profile', {}, 401));
test('student reads profile -> 200', () => status('/api/profile', { token: student.accessToken }, 200));
test('student reads courses -> 200', () => status('/api/student/courses', { token: student.accessToken }, 200));
test('student on admin route -> 403', () => status('/api/admin/users', { token: student.accessToken }, 403));
test('admin on admin route -> 200', () => status('/api/admin/users', { token: admin.accessToken }, 200));
test('admin on student-only route -> 403', () => status('/api/student/courses', { token: admin.accessToken }, 403));

test('tampered role (bad signature) -> 401', () => {
  const [h, p, s] = student.accessToken.split('.');
  const payload = JSON.parse(Buffer.from(p, 'base64url'));
  payload.role = 'ADMIN';
  const forged = [h, Buffer.from(JSON.stringify(payload)).toString('base64url'), s].join('.');
  return status('/api/admin/users', { token: forged }, 401);
});

test('expired token -> 401', () => {
  const token = jwt.sign({ role: 'ADMIN', exp: Math.floor(Date.now() / 1000) - 60 }, config.secret,
    { issuer: config.issuer, audience: config.audience, subject: '1' });
  return status('/api/admin/users', { token }, 401);
});

test('unsigned alg=none token -> 401', () => {
  const token = jwt.sign({ role: 'ADMIN' }, null,
    { algorithm: 'none', issuer: config.issuer, audience: config.audience });
  return status('/api/admin/users', { token }, 401);
});

test('refresh rotates; reuse revokes the session', async () => {
  const first = (await login('student1', 'Student@Test123')).refreshToken;
  const res = await call('/auth/refresh', { body: { refreshToken: first } });
  assert.strictEqual(res.status, 200);
  const second = (await res.json()).refreshToken;
  await status('/auth/refresh', { body: { refreshToken: first } }, 401);
  await status('/auth/refresh', { body: { refreshToken: second } }, 401);
});

test('logout revokes refresh token', async () => {
  const { refreshToken } = await login('student1', 'Student@Test123');
  await status('/auth/logout', { body: { refreshToken } }, 204);
  await status('/auth/refresh', { body: { refreshToken } }, 401);
});
