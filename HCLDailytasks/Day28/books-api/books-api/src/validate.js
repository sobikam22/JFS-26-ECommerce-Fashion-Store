const MAX_YEAR = new Date().getFullYear() + 1;

// Validates book fields. `partial` = PATCH semantics (only validate what's present).
function validateBook(input, { partial = false } = {}) {
  const errors = [];
  const out = {};
  const body = input && typeof input === 'object' && !Array.isArray(input) ? input : {};

  const str = (field, { required = false, max = 200 } = {}) => {
    const v = body[field];
    if (v === undefined || v === null) {
      if (required && !partial) errors.push(`"${field}" is required`);
      else if (!partial) out[field] = null;
      else if (v === null) errors.push(`"${field}" cannot be null`);
      return;
    }
    if (typeof v !== 'string' || (required && v.trim() === '')) {
      errors.push(`"${field}" must be a${required ? ' non-empty' : ''} string`);
    } else if (v.length > max) {
      errors.push(`"${field}" must be at most ${max} characters`);
    } else {
      out[field] = v.trim();
    }
  };

  str('title', { required: true });
  str('author', { required: true });
  str('isbn', { max: 20 });
  str('genre', { max: 100 });

  const y = body.year;
  if (y === undefined || y === null) {
    if (!partial) out.year = null;
  } else if (!Number.isInteger(y) || y < 0 || y > MAX_YEAR) {
    errors.push(`"year" must be an integer between 0 and ${MAX_YEAR}`);
  } else {
    out.year = y;
  }

  if (partial && Object.keys(out).length === 0 && errors.length === 0) {
    errors.push('Provide at least one field to update (title, author, isbn, genre, year)');
  }
  return { errors, data: out };
}

module.exports = { validateBook };
