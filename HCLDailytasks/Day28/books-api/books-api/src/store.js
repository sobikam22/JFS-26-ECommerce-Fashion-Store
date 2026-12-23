const { randomUUID } = require('node:crypto');

// In-memory storage: data lives only as long as the process runs.
const books = new Map();

function create(data) {
  const now = new Date().toISOString();
  const book = { id: randomUUID(), ...data, createdAt: now, updatedAt: now };
  books.set(book.id, book);
  return book;
}

const get = (id) => books.get(id) || null;
const all = () => Array.from(books.values());

function replace(id, data) {
  const existing = books.get(id);
  if (!existing) return null;
  const book = { id, ...data, createdAt: existing.createdAt, updatedAt: new Date().toISOString() };
  books.set(id, book);
  return book;
}

function patch(id, data) {
  const existing = books.get(id);
  if (!existing) return null;
  const book = { ...existing, ...data, id, updatedAt: new Date().toISOString() };
  books.set(id, book);
  return book;
}

const remove = (id) => books.delete(id);
const clear = () => books.clear();

module.exports = { create, get, all, replace, patch, remove, clear };
