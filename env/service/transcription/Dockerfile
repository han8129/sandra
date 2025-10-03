FROM python:3.11-alpine

WORKDIR /app

COPY requirements.txt .
RUN apk add --no-cache --virtual .build-deps gcc musl-dev \
    && apk add --no-cache ffmpeg \
    && pip install --no-cache-dir -r requirements.txt \
    && apk del .build-deps

COPY . .

ENV PYTHONUNBUFFERED=1
EXPOSE 8000

CMD ["python", "main.py"]]