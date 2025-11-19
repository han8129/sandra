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
COPY pyproject.toml .
RUN /tmp/venv/bin/pip install --no-cache-dir .

# Stage 2: Create runtime image
FROM python:3.11-slim

WORKDIR /app
# Install runtime dependencies for ffmpeg and whisper
RUN apt-get update && apt-get install -y --no-install-recommends \
    curl \
    ffmpeg \
    libgcc1 \
    && apt-get clean \
    && rm -rf /var/lib/apt/lists/*
# Copy virtual environment from builder stage
COPY --from=builder /tmp/venv /app/venv
# Copy application code
COPY main.py .
# Activate virtual environment
ENV PATH="/app/venv/bin:$PATH"
ENV PYTHONUNBUFFERED=1

# Use build argument for port
ARG PORT=5000
EXPOSE ${TRANSCRIPTION_PORT}

ENTRYPOINT ["/app/venv/bin/python", "main.py"]
