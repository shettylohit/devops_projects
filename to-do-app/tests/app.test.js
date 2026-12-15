const request = require("supertest");
const app = require("../src/app");

describe("nodejs-todo-api", () => {
  test("GET /health returns ok", async () => {
    const res = await request(app).get("/health");
    expect(res.statusCode).toBe(200);
    expect(res.body.status).toBe("ok");
  });

  test("POST /todos validates input", async () => {
    const res = await request(app).post("/todos").send({});
    expect(res.statusCode).toBe(400);
  });

  test("create, complete and delete a todo", async () => {
    const created = await request(app).post("/todos").send({ title: "learn helm" });
    expect(created.statusCode).toBe(201);
    const id = created.body.id;

    const done = await request(app).put(`/todos/${id}/done`);
    expect(done.body.done).toBe(true);

    const list = await request(app).get("/todos");
    expect(list.body.some((t) => t.id === id)).toBe(true);

    const del = await request(app).delete(`/todos/${id}`);
    expect(del.statusCode).toBe(204);
  });
});
