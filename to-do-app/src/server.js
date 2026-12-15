const app = require("./app");

const PORT = process.env.PORT || 3000;

app.listen(PORT, "0.0.0.0", () => {
  console.log(`nodejs-todo-api listening on port ${PORT}`);
});
