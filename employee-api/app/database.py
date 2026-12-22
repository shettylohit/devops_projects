import os
import psycopg
from psycopg.rows import dict_row

DATABASE_URL = os.getenv(
    "DATABASE_URL",
    "postgresql://employee:employee_dev_password@localhost:5434/employees",
)

def connect():
    return psycopg.connect(DATABASE_URL, row_factory=dict_row)

def initialize_database():
    with connect() as conn:
        conn.execute("""
            CREATE TABLE IF NOT EXISTS departments (
                id SERIAL PRIMARY KEY,
                name VARCHAR(100) UNIQUE NOT NULL
            )
        """)
        conn.execute("""
            CREATE TABLE IF NOT EXISTS employees (
                id SERIAL PRIMARY KEY,
                first_name VARCHAR(80) NOT NULL,
                last_name VARCHAR(80) NOT NULL,
                email VARCHAR(160) UNIQUE NOT NULL,
                job_title VARCHAR(120) NOT NULL,
                department_id INTEGER REFERENCES departments(id),
                created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
            )
        """)
        conn.execute(
            "INSERT INTO departments(name) VALUES (%s) ON CONFLICT (name) DO NOTHING",
            ("Engineering",),
        )
        conn.execute(
            "INSERT INTO departments(name) VALUES (%s) ON CONFLICT (name) DO NOTHING",
            ("Human Resources",),
        )
