# Stage 1: Build the virtual environment and install dependencies
FROM python:3.11-slim AS builder

WORKDIR /build
# Install system dependencies
# Install system dependencies
RUN apt-get update && apt-get install -y \
    gcc \
    python3-dev

# Create and activate virtual environment
RUN python3.11 -m venv /tmp/venv
ENV PATH="/tmp/venv/bin:$PATH"
# Copy and install Python dependencies
COPY requirements.txt .
RUN /tmp/venv/bin/pip install --no-cache-dir -r requirements.txt

# Stage 2: Create runtime image
FROM python:3.11-alpine

WORKDIR /app
# Install runtime dependencies
RUN apk add --no-cache ffmpeg
# Copy virtual environment from builder stage
COPY --from=builder /tmp/venv /app/venv
# Copy application code
COPY main.py .
# Activate virtual environment
ENV PATH="/app/venv/bin:$PATH"
ENV PYTHONUNBUFFERED=1

# Use build argument for port
ARG PORT=5000
EXPOSE ${PORT}

ENTRYPOINT ["/app/venv/bin/python", "main.py"]
