from app import app


def test_health():
    client = app.test_client()
    res = client.get("/health")
    assert res.status_code == 200
    assert res.get_json()["status"] == "ok"


def test_shorten_rejects_bad_url():
    client = app.test_client()
    res = client.post("/shorten", json={"url": "not-a-url"})
    assert res.status_code == 400


def test_shorten_and_redirect():
    client = app.test_client()
    res = client.post("/shorten", json={"url": "https://example.com"})
    assert res.status_code == 201
    code = res.get_json()["code"]

    redirect_res = client.get(f"/{code}")
    assert redirect_res.status_code == 302
    assert redirect_res.headers["Location"] == "https://example.com"


def test_unknown_code():
    client = app.test_client()
    assert client.get("/doesnotexist").status_code == 404
