from contextlib import asynccontextmanager
from fastapi import FastAPI, HTTPException, Query
from pydantic import BaseModel, EmailStr, Field
from psycopg.errors import UniqueViolation
from .database import connect, initialize_database

@asynccontextmanager
async def lifespan(_app: FastAPI):
    initialize_database()
    yield

app = FastAPI(title="Employee Management API", version="1.0.0", lifespan=lifespan)

class EmployeeCreate(BaseModel):
    first_name: str = Field(min_length=1, max_length=80)
    last_name: str = Field(min_length=1, max_length=80)
    email: EmailStr
    job_title: str = Field(min_length=1, max_length=120)
    department_id: int | None = None

class DepartmentCreate(BaseModel):
    name: str = Field(min_length=1, max_length=100)

@app.get("/")
def root():
    return {"application": "employee-api", "message": "Employee management API"}

@app.get("/health")
def health():
    try:
        with connect() as conn:
            conn.execute("SELECT 1")
        return {"status": "UP", "database": "UP"}
    except Exception:
        raise HTTPException(status_code=503, detail="Database unavailable")

@app.get("/api/departments")
def list_departments():
    with connect() as conn:
        return conn.execute("SELECT * FROM departments ORDER BY id").fetchall()

@app.post("/api/departments", status_code=201)
def create_department(payload: DepartmentCreate):
    try:
        with connect() as conn:
            row = conn.execute(
                "INSERT INTO departments(name) VALUES (%s) RETURNING *",
                (payload.name,),
            ).fetchone()
            return row
    except UniqueViolation:
        raise HTTPException(status_code=409, detail="Department already exists")

@app.get("/api/employees")
def list_employees(department_id: int | None = Query(default=None)):
    sql = """
        SELECT e.*, d.name AS department_name
        FROM employees e LEFT JOIN departments d ON d.id=e.department_id
    """
    params = ()
    if department_id is not None:
        sql += " WHERE e.department_id=%s"
        params = (department_id,)
    sql += " ORDER BY e.id"
    with connect() as conn:
        return conn.execute(sql, params).fetchall()

@app.get("/api/employees/{employee_id}")
def get_employee(employee_id: int):
    with connect() as conn:
        row = conn.execute(
            "SELECT * FROM employees WHERE id=%s", (employee_id,)
        ).fetchone()
    if not row:
        raise HTTPException(status_code=404, detail="Employee not found")
    return row

@app.post("/api/employees", status_code=201)
def create_employee(payload: EmployeeCreate):
    try:
        with connect() as conn:
            if payload.department_id is not None:
                dept = conn.execute(
                    "SELECT id FROM departments WHERE id=%s",
                    (payload.department_id,),
                ).fetchone()
                if not dept:
                    raise HTTPException(status_code=400, detail="Department does not exist")
            row = conn.execute(
                """
                INSERT INTO employees(first_name,last_name,email,job_title,department_id)
                VALUES (%s,%s,%s,%s,%s) RETURNING *
                """,
                (payload.first_name, payload.last_name, str(payload.email),
                 payload.job_title, payload.department_id),
            ).fetchone()
            return row
    except UniqueViolation:
        raise HTTPException(status_code=409, detail="Email already exists")

@app.put("/api/employees/{employee_id}")
def update_employee(employee_id: int, payload: EmployeeCreate):
    try:
        with connect() as conn:
            row = conn.execute(
                """
                UPDATE employees SET first_name=%s,last_name=%s,email=%s,
                    job_title=%s,department_id=%s
                WHERE id=%s RETURNING *
                """,
                (payload.first_name, payload.last_name, str(payload.email),
                 payload.job_title, payload.department_id, employee_id),
            ).fetchone()
    except UniqueViolation:
        raise HTTPException(status_code=409, detail="Email already exists")
    if not row:
        raise HTTPException(status_code=404, detail="Employee not found")
    return row

@app.delete("/api/employees/{employee_id}", status_code=204)
def delete_employee(employee_id: int):
    with connect() as conn:
        result = conn.execute(
            "DELETE FROM employees WHERE id=%s", (employee_id,)
        )
    if result.rowcount == 0:
        raise HTTPException(status_code=404, detail="Employee not found")
    return None
