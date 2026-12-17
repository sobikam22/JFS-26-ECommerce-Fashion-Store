// Starts the API on a random free port, runs the Postman collection with Newman, then shuts down.
const path = require('node:path');
const newman = require('newman');
const app = require('../src/app');

const server = app.listen(0, () => {
  const baseUrl = `http://localhost:${server.address().port}`;
  newman.run(
    {
      collection: path.join(__dirname, '../postman/Books-API.postman_collection.json'),
      environment: path.join(__dirname, '../postman/Books-API.local.postman_environment.json'),
      envVar: [{ key: 'baseUrl', value: baseUrl }],
      reporters: 'cli',
    },
    (err, summary) => {
      server.close();
      if (err) { console.error(err); process.exit(1); }
      process.exit(summary.run.failures.length ? 1 : 0);
    }
  );
});
