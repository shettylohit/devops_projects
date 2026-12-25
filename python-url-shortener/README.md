# python-url-shortener

Python (Flask) application used for DevOps practice. Port: **5000** — Ingress host: **python-shortener.local**

Data is kept **in memory** on purpose (no database needed to practise DevOps).
See the root README for the "what happens when I scale to 2 replicas?" exercise.

## Run locally
```bash
python3 -m venv venv
source venv/bin/activate
pip install -r requirements-dev.txt
python app.py
```

## Test
```bash
flake8 app.py test_app.py --max-line-length 100
pytest
```

## Docker
```bash
docker build -t python-url-shortener:local .
docker run --rm -p 5000:5000 python-url-shortener:local
curl localhost:5000/health
```

## Kubernetes (plain manifests)
```bash
kubectl apply -f k8s/
```

## Helm
```bash
helm install python-url-shortener ./helm/python-url-shortener
helm upgrade python-url-shortener ./helm/python-url-shortener --set replicaCount=2
helm uninstall python-url-shortener
```

## Argo CD
```bash
kubectl apply -f argocd/application.yaml
```
