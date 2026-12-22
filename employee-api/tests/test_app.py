from app.main import EmployeeCreate, root
from pydantic import ValidationError
import pytest

def test_root():
    assert root()["application"] == "employee-api"

def test_employee_validation():
    with pytest.raises(ValidationError):
        EmployeeCreate(first_name="", last_name="Rao", email="not-an-email",
                       job_title="Engineer")
