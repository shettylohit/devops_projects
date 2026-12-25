
# Builder stage
FROM python:3.13-slim AS builder

WORKDIR /app

COPY requirements.txt .

RUN pip install --no-cache-dir --target=/install -r requirements.txt

COPY . /app

# Final stage
FROM gcr.io/distroless/python3-debian13

WORKDIR /app

COPY --from=builder /app /app

# Install Python dependencies
COPY --from=builder /install /app/dependencies

# Add dependencies to Python path
ENV PYTHONPATH=/app/dependencies

EXPOSE 5000

CMD ["app.py"]
