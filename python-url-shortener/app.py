import os
import random
import string

from flask import Flask, jsonify, redirect, request

app = Flask(__name__)

# In-memory storage (data is lost on restart and is NOT shared between pods!)
URLS = {}


def make_code(length=6):
    alphabet = string.ascii_letters + string.digits
    while True:
        code = "".join(random.choices(alphabet, k=length))
        if code not in URLS:
            return code


@app.get("/")
def index():
    return jsonify(
        service="python-url-shortener",
        version=os.getenv("APP_VERSION", "1.0.0"),
        endpoints=[
            "GET /health",
            'POST /shorten   {"url": "https://example.com"}',
            "GET /<code>     (redirects)",
            "GET /urls",
        ],
    )


# Used by Kubernetes liveness/readiness probes
@app.get("/health")
def health():
    return jsonify(status="ok")


@app.post("/shorten")
def shorten():
    data = request.get_json(silent=True) or {}
    url = data.get("url", "")
    if not url.startswith(("http://", "https://")):
        return jsonify(error="url must start with http:// or https://"), 400
    code = make_code()
    URLS[code] = url
    return jsonify(code=code, short_path=f"/{code}", original=url), 201


@app.get("/urls")
def list_urls():
    return jsonify(URLS)


@app.get("/<code>")
def follow(code):
    url = URLS.get(code)
    if url is None:
        return jsonify(error="code not found"), 404
    return redirect(url, code=302)


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.getenv("PORT", "5000")))
