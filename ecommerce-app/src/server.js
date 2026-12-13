require('dotenv').config();
const app = require('./app');
const { initializeDatabase, pool } = require('./db');

const port = Number(process.env.PORT || 3001);

initializeDatabase()
  .then(() => app.listen(port, () => console.log(`ecommerce-api listening on ${port}`)))
  .catch(async (error) => {
    console.error('Database initialization failed:', error);
    await pool.end();
    process.exit(1);
  });

process.on('SIGTERM', async () => { await pool.end(); process.exit(0); });
