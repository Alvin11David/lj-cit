# bookworm is pinned: the current python:3.12-slim crashes (exit 135) on "import hashlib" here
FROM python:3.12-slim-bookworm
WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY app.py .
CMD ["python", "-u", "app.py"]
