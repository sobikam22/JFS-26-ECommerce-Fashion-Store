const express = require('express');
const booksRouter = require('./routes/books');
const { HttpError } = require('./httpError');

const app = express();
app.use(express.json());

app.get('/health', (_req, res) => res.json({ status: 'ok' }));
app.use('/api/books', booksRouter);

app.use((req, _res, next) => next(new HttpError(404, `Route ${req.method} ${req.originalUrl} not found`)));

// eslint-disable-next-line no-unused-vars
app.use((err, _req, res, _next) => {
  let status = err.status || 500;
  let message = err.message;
  if (err.type === 'entity.parse.failed') { status = 400; message = 'Malformed JSON body'; }
  if (status === 500) { console.error(err); message = 'Internal server error'; }
  res.status(status).json({ error: { status, message, ...(err.details && { details: err.details }) } });
});

module.exports = app;
