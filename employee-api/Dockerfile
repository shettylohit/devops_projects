
# Builder stage
FROM python:3.13-slim AS builder

WORKDIR /app

COPY requirements.txt .

# Install dependencies into a separate directory
RUN pip install --no-cache-dir --target=/install -r requirements.txt

COPY app/ ./app/

# Final stage
FROM gcr.io/distroless/python3-debian13

WORKDIR /app

# Copy Python dependencies
COPY --from=builder /install /usr/local/lib/python3.13/site-packages

# Copy application
COPY --from=builder /app /app

EXPOSE 8002

ENV PYTHONPATH=/usr/local/lib/python3.13/site-packages

CMD ["-m", "uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8002"]
