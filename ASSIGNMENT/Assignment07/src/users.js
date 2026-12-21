const bcrypt = require('bcryptjs');

// TEST CREDENTIALS ONLY. A real system stores hashes in a database.
module.exports = [
  { id: 1, username: 'admin1', role: 'ADMIN', passwordHash: bcrypt.hashSync('Admin@Test123', 10) },
  { id: 2, username: 'student1', role: 'STUDENT', passwordHash: bcrypt.hashSync('Student@Test123', 10) },
];
