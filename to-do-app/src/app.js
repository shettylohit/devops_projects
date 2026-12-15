const express = require("express");

const app = express();
app.use(express.json());

// In-memory storage (data is lost on restart and is NOT shared between pods!)
let todos = [];
let nextId = 1;

app.get("/", (req, res) => {
  res.json({
    service: "nodejs-todo-api",
    version: process.env.APP_VERSION || "1.0.0",
    endpoints: [
      "GET /health",
      "GET /todos",
      'POST /todos   {"title": "learn helm"}',
      "PUT /todos/:id/done",
      "DELETE /todos/:id",
    ],
  });
});

// Used by Kubernetes liveness/readiness probes
app.get("/health", (req, res) => {
  res.json({ status: "ok" });
});

app.get("/todos", (req, res) => {
  res.json(todos);
});

app.post("/todos", (req, res) => {
  const title = req.body && req.body.title;
  if (!title || typeof title !== "string") {
    return res.status(400).json({ error: "title is required" });
  }
  const todo = { id: nextId++, title, done: false };
  todos.push(todo);
  res.status(201).json(todo);
});

app.put("/todos/:id/done", (req, res) => {
  const todo = todos.find((t) => t.id === Number(req.params.id));
  if (!todo) return res.status(404).json({ error: "todo not found" });
  todo.done = true;
  res.json(todo);
});

app.delete("/todos/:id", (req, res) => {
  const index = todos.findIndex((t) => t.id === Number(req.params.id));
  if (index === -1) return res.status(404).json({ error: "todo not found" });
  todos.splice(index, 1);
  res.status(204).send();
});

module.exports = app;
