const express = require('express');
const store = require('../store');
const { validateBook } = require('../validate');
const { HttpError } = require('../httpError');

const router = express.Router();

const SORT_FIELDS = ['title', 'author', 'year', 'createdAt'];

function intParam(value, name, { min, max } = {}) {
  if (value === undefined) return undefined;
  const n = Number(value);
  if (value === '' || !Number.isInteger(n) || (min !== undefined && n < min) || (max !== undefined && n > max)) {
    throw new HttpError(400, `Query param "${name}" must be an integer${min !== undefined ? ` >= ${min}` : ''}${max !== undefined ? ` and <= ${max}` : ''}`);
  }
  return n;
}

const has = (text, needle) => typeof text === 'string' && text.toLowerCase().includes(needle.toLowerCase());

// GET /api/books  – list + search
// Query: q, title, author, genre, isbn, year, minYear, maxYear, sort, order, page, limit
router.get('/', (req, res) => {
  const { q, title, author, genre, isbn } = req.query;
  for (const [k, v] of Object.entries({ q, title, author, genre, isbn })) {
    if (v !== undefined && typeof v !== 'string') throw new HttpError(400, `Query param "${k}" must be a single string`);
  }
  const year = intParam(req.query.year, 'year');
  const minYear = intParam(req.query.minYear, 'minYear');
  const maxYear = intParam(req.query.maxYear, 'maxYear');
  const page = intParam(req.query.page, 'page', { min: 1 }) ?? 1;
  const limit = intParam(req.query.limit, 'limit', { min: 1, max: 100 }) ?? 10;

  const sort = req.query.sort ?? 'createdAt';
  const order = (req.query.order ?? 'asc').toLowerCase();
  if (!SORT_FIELDS.includes(sort)) throw new HttpError(400, `"sort" must be one of: ${SORT_FIELDS.join(', ')}`);
  if (!['asc', 'desc'].includes(order)) throw new HttpError(400, '"order" must be "asc" or "desc"');

  let results = store.all().filter((b) => {
    if (q && !(has(b.title, q) || has(b.author, q) || has(b.genre, q) || has(b.isbn, q))) return false;
    if (title && !has(b.title, title)) return false;
    if (author && !has(b.author, author)) return false;
    if (isbn && b.isbn !== isbn) return false;
    if (genre && (b.genre || '').toLowerCase() !== genre.toLowerCase()) return false;
    if (year !== undefined && b.year !== year) return false;
    if (minYear !== undefined && !(b.year !== null && b.year >= minYear)) return false;
    if (maxYear !== undefined && !(b.year !== null && b.year <= maxYear)) return false;
    return true;
  });

  const dir = order === 'desc' ? -1 : 1;
  results.sort((a, b) => {
    const av = a[sort], bv = b[sort];
    if (av === bv) return 0;
    if (av === null || av === undefined) return 1; // nulls last
    if (bv === null || bv === undefined) return -1;
    return (av < bv ? -1 : 1) * dir;
  });

  const total = results.length;
  const data = results.slice((page - 1) * limit, page * limit);
  res.set('X-Total-Count', String(total));
  res.json({ data, meta: { total, page, limit, totalPages: Math.ceil(total / limit) } });
});

// POST /api/books  → 201 + Location
router.post('/', (req, res) => {
  const { errors, data } = validateBook(req.body);
  if (errors.length) throw new HttpError(400, 'Validation failed', errors);
  const book = store.create(data);
  res.status(201).location(`${req.baseUrl}/${book.id}`).json(book);
});

// GET /api/books/:id
router.get('/:id', (req, res) => {
  const book = store.get(req.params.id);
  if (!book) throw new HttpError(404, `Book ${req.params.id} not found`);
  res.json(book);
});

// PUT /api/books/:id  – full replace
router.put('/:id', (req, res) => {
  const { errors, data } = validateBook(req.body);
  if (errors.length) throw new HttpError(400, 'Validation failed', errors);
  const book = store.replace(req.params.id, data);
  if (!book) throw new HttpError(404, `Book ${req.params.id} not found`);
  res.json(book);
});

// PATCH /api/books/:id  – partial update
router.patch('/:id', (req, res) => {
  const { errors, data } = validateBook(req.body, { partial: true });
  if (errors.length) throw new HttpError(400, 'Validation failed', errors);
  const book = store.patch(req.params.id, data);
  if (!book) throw new HttpError(404, `Book ${req.params.id} not found`);
  res.json(book);
});

// DELETE /api/books/:id  → 204 No Content
router.delete('/:id', (req, res) => {
  if (!store.remove(req.params.id)) throw new HttpError(404, `Book ${req.params.id} not found`);
  res.status(204).end();
});

module.exports = router;
