# nodejs-todo-api

Node.js (Express) application used for DevOps practice. Port: **3000** — Ingress host: **nodejs-todo.local**

Data is kept **in memory** on purpose (no database needed to practise DevOps).
See the root README for the "what happens when I scale to 2 replicas?" exercise.

## Run locally
```bash
npm install
npm start
```

## Test
```bash
npm test
```

## Docker
```bash
docker build -t nodejs-todo-api:local .
docker run --rm -p 3000:3000 nodejs-todo-api:local
curl localhost:3000/health
```

## Kubernetes (plain manifests)
```bash
kubectl apply -f k8s/
```

## Helm
```bash
helm install nodejs-todo-api ./helm/nodejs-todo-api
helm upgrade nodejs-todo-api ./helm/nodejs-todo-api --set replicaCount=2
helm uninstall nodejs-todo-api
```

## Argo CD
```bash
kubectl apply -f argocd/application.yaml
```
