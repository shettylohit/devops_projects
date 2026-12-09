const express = require('express');
const { pool } = require('./db');

const app = express();
app.use(express.json());

app.get('/', (_req, res) => res.json({
  application: 'ecommerce-api',
  message: 'Product catalog API',
  endpoints: ['/health', '/api/products']
}));

app.get('/health', async (_req, res) => {
  try {
    await pool.query('SELECT 1');
    res.json({ status: 'UP', database: 'UP' });
  } catch (_error) {
    res.status(503).json({ status: 'DOWN', database: 'DOWN' });
  }
});

app.get('/api/products', async (req, res, next) => {
  try {
    const values = [];
    let sql = 'SELECT * FROM products';
    if (req.query.category) {
      values.push(req.query.category);
      sql += ' WHERE category = $1';
    }
    sql += ' ORDER BY id';
    const result = await pool.query(sql, values);
    res.json(result.rows);
  } catch (error) { next(error); }
});

app.get('/api/products/:id', async (req, res, next) => {
  try {
    const result = await pool.query('SELECT * FROM products WHERE id = $1', [req.params.id]);
    if (!result.rowCount) return res.status(404).json({ error: 'Product not found' });
    res.json(result.rows[0]);
  } catch (error) { next(error); }
});

app.post('/api/products', async (req, res, next) => {
  try {
    const { name, description = '', category, price, stock = 0 } = req.body;
    if (!name || !category || price === undefined || Number(price) < 0 ||
        !Number.isInteger(Number(stock)) || Number(stock) < 0) {
      return res.status(400).json({ error: 'name, category, non-negative price and non-negative integer stock are required' });
    }
    const result = await pool.query(
      `INSERT INTO products(name, description, category, price, stock)
       VALUES($1,$2,$3,$4,$5) RETURNING *`,
      [name, description, category, price, stock]
    );
    res.status(201).json(result.rows[0]);
  } catch (error) { next(error); }
});

app.put('/api/products/:id', async (req, res, next) => {
  try {
    const { name, description = '', category, price, stock } = req.body;
    if (!name || !category || price === undefined || Number(price) < 0 ||
        !Number.isInteger(Number(stock)) || Number(stock) < 0) {
      return res.status(400).json({ error: 'Provide name, category, non-negative price and non-negative integer stock' });
    }
    const result = await pool.query(
      `UPDATE products SET name=$1, description=$2, category=$3, price=$4, stock=$5
       WHERE id=$6 RETURNING *`,
      [name, description, category, price, stock, req.params.id]
    );
    if (!result.rowCount) return res.status(404).json({ error: 'Product not found' });
    res.json(result.rows[0]);
  } catch (error) { next(error); }
});

app.delete('/api/products/:id', async (req, res, next) => {
  try {
    const result = await pool.query('DELETE FROM products WHERE id=$1 RETURNING id', [req.params.id]);
    if (!result.rowCount) return res.status(404).json({ error: 'Product not found' });
    res.status(204).send();
  } catch (error) { next(error); }
});

app.use((error, _req, res, _next) => {
  console.error(error);
  res.status(500).json({ error: 'Internal server error' });
});

module.exports = app;
