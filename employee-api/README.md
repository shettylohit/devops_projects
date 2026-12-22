# Employee Management API (Python + FastAPI)

A REST API for managing employees and departments.

## Requirements

Docker + Compose (recommended), or Python 3.12+ and PostgreSQL 16+.

## Run with Docker

```bash
docker compose up --build
```

API: `http://localhost:8002`
Interactive API docs: `http://localhost:8002/docs`

```bash
curl http://localhost:8002/health
```

## Run without Docker

Create PostgreSQL database `employees`, user `employee`, password `employee_dev_password`, on port 5434. Or change `DATABASE_URL`.

```bash
python -m venv .venv
source .venv/bin/activate       # Windows PowerShell: .venv\Scripts\Activate.ps1
pip install -r requirements.txt
export DATABASE_URL='postgresql://employee:employee_dev_password@localhost:5434/employees'
uvicorn app.main:app --reload --port 8002
```

## API examples

List departments:

```bash
curl http://localhost:8002/api/departments
```

Create a department:

```bash
curl -X POST http://localhost:8002/api/departments \
  -H 'Content-Type: application/json' -d '{"name":"Finance"}'
```

Create an employee (use a valid department ID returned above):

```bash
curl -X POST http://localhost:8002/api/employees \
  -H 'Content-Type: application/json' \
  -d '{"first_name":"Asha","last_name":"Rao","email":"asha@example.com","job_title":"Platform Engineer","department_id":1}'
```

List and filter employees:

```bash
curl http://localhost:8002/api/employees
curl 'http://localhost:8002/api/employees?department_id=1'
```

Get, update and delete:

```bash
curl http://localhost:8002/api/employees/1
curl -X PUT http://localhost:8002/api/employees/1 \
  -H 'Content-Type: application/json' \
  -d '{"first_name":"Asha","last_name":"Rao","email":"asha@example.com","job_title":"Senior Platform Engineer","department_id":1}'
curl -X DELETE http://localhost:8002/api/employees/1
```

## Tests

```bash
pytest
```

The application creates its tables and two starter departments at startup. FastAPI validates request bodies using Pydantic.
