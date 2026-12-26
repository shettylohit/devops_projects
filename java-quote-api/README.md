# java-quote-api

Java (Spring Boot) application used for DevOps practice. Port: **8080** — Ingress host: **java-quotes.local**

Data is kept **in memory** on purpose (no database needed to practise DevOps).
See the root README for the "what happens when I scale to 2 replicas?" exercise.

## Run locally
```bash
mvn spring-boot:run
```

## Test
```bash
mvn verify
```

## Docker
```bash
docker build -t java-quote-api:local .
docker run --rm -p 8080:8080 java-quote-api:local
curl localhost:8080/health
```

## Kubernetes (plain manifests)
```bash
kubectl apply -f k8s/
```

## Helm
```bash
helm install java-quote-api ./helm/java-quote-api
helm upgrade java-quote-api ./helm/java-quote-api --set replicaCount=2
helm uninstall java-quote-api
```

## Argo CD
```bash
kubectl apply -f argocd/application.yaml
```
