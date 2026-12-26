go-web-app: https://github.com/iam-veeramalla/go-web-app
go-web-app-devops: https://github.com/iam-veeramalla/go-web-app-devops


## DevOps Implementation Steps – Existing Node.js Application

Follow this order, assuming your Node.js application is already developed and tested.

### 1. GitHub Actions – CI Pipeline

1. Create a GitHub repository for your Node.js application.
2. Push your existing application code to GitHub.
3. Create a `.github/workflows` directory.
4. Create a CI workflow YAML file.
5. Configure GitHub Actions to trigger on push and pull requests.
6. Configure the Node.js version in the workflow.
7. Install application dependencies.
8. Run unit tests.
9. Run API integration tests.
10. Configure GitHub repository secrets for DockerHub credentials.

### 2. Docker – Image Build and Push

11. Create a production-ready Dockerfile.
12. Build the Docker image locally.
13. Test the Docker container locally.
14. Create a DockerHub repository.
15. Configure DockerHub authentication in GitHub Actions.
16. Add Docker login to the CI workflow.
17. Configure the pipeline to build the Docker image.
18. Tag the image using the Git commit SHA.
19. Push the Docker image to DockerHub.
20. Verify that the image is available on DockerHub.

### 3. Kubernetes Manifest – GitOps Repository

21. Create a separate GitHub repository for Kubernetes deployment configuration.
22. Create a Kubernetes manifests directory.
23. Create a Kubernetes Deployment manifest.
24. Create a Kubernetes Service manifest.
25. Create a Kubernetes Ingress manifest.
26. Create ConfigMap and Secret configurations.
27. Configure the DockerHub image repository in the Deployment manifest.
28. Configure GitHub Actions to update the image tag in the deployment repository.
29. Configure GitHub Actions to commit and push the updated manifest.
30. Verify that every successful image build updates the GitOps repository.

### 4. Helm – Application Deployment Management

31. Install Helm locally.
32. Create a Helm chart for your Node.js application.
33. Create the Chart.yaml file.
34. Create the values.yaml file.
35. Create Deployment and Service templates.
36. Create Ingress, ConfigMap and Secret templates.
37. Configure the Docker image repository and tag in Helm values.
38. Create `values-dev.yaml`.
39. Create `values-staging.yaml`.
40. Create `values-prod.yaml`.
41. Test the Helm chart using `helm lint`.
42. Test rendering using `helm template`.
43. Configure the GitOps repository to use the Helm chart instead of standalone Kubernetes manifests.

### 5. AWS EKS – Kubernetes Infrastructure

44. Create an AWS account and configure IAM access.
45. Provision the EKS cluster.
46. Provision the required worker nodes.
47. Configure networking and security groups.
48. Configure `kubectl` to connect to EKS.
49. Verify cluster connectivity.
50. Create Kubernetes namespaces for development, staging and production.
51. Verify that EKS can pull your DockerHub image.
52. Test a manual Helm deployment to EKS.

### 6. ArgoCD – GitOps Continuous Deployment

53. Install ArgoCD in your EKS cluster.
54. Access the ArgoCD dashboard.
55. Connect ArgoCD to your GitOps GitHub repository.
56. Create an ArgoCD Application.
57. Configure the repository path containing your Helm chart.
58. Configure the target EKS cluster and namespace.
59. Configure the environment-specific Helm values file.
60. Enable automated synchronization.
61. Enable self-healing and pruning.
62. Verify that ArgoCD detects Git changes.
63. Verify that ArgoCD deploys the new Docker image.
64. Test automatic deployment by pushing another application change.

### 7. Prometheus – Metrics Monitoring

65. Install Prometheus in EKS using Helm.
66. Configure Prometheus to scrape application metrics.
67. Configure the Node.js `/metrics` endpoint.
68. Configure Kubernetes cluster metrics collection.
69. Verify that Prometheus receives application metrics.

### 8. Grafana – Monitoring Dashboards

70. Install Grafana in EKS.
71. Connect Prometheus as a Grafana data source.
72. Create a Node.js application dashboard.
73. Create a Kubernetes cluster dashboard.
74. Monitor CPU and memory usage.
75. Monitor HTTP request count and response time.
76. Configure application alerts.

### 9. Loki – Centralized Logging

77. Install Loki in EKS.
78. Install Promtail or Grafana Alloy for log collection.
79. Configure Kubernetes container log collection.
80. Configure Loki as a Grafana data source.
81. Verify that Node.js application logs reach Loki.
82. Create Grafana log dashboards.
83. Configure log filtering and searching.

### 10. OpenTelemetry – Distributed Tracing

84. Add OpenTelemetry instrumentation to your Node.js application.
85. Configure trace collection.
86. Deploy an OpenTelemetry Collector.
87. Configure a trace backend such as Tempo.
88. Connect the tracing backend to Grafana.
89. Verify application request traces.

### 11. Final End-to-End Testing

90. Make a code change in your Node.js application.
91. Push the code to GitHub.
92. GitHub Actions automatically runs tests.
93. GitHub Actions builds a Docker image.
94. GitHub Actions pushes the image to DockerHub.
95. GitHub Actions updates the Helm image tag in the GitOps repository.
96. ArgoCD detects the Git change.
97. ArgoCD synchronizes the Helm deployment to EKS.
98. Verify that the new application version is running.
99. Verify metrics in Prometheus and Grafana.
100. Verify logs in Loki.
101. Verify traces in Grafana.
102. Test rollback to a previous application version.
103. Test application recovery after a failure.

```
[Developer writes code]
    |
[Git push to GitHub]  ........... Day 22-28: Git & GitHub
    |
[GitHub Actions CI]   ........... Day 40-49: GitHub Actions
    |-- Build with Maven
    |-- Run tests
    |-- Build Docker image  ..... Day 29-37: Docker
    |-- Push to DockerHub
    |-- Update K8s manifest
    |-- Commit back to Git
    |
[ArgoCD detects change] ........ Day 84-86: GitOps
    |
[ArgoCD syncs to EKS]  ........ Day 81-83: EKS
    |-- Rolling update
    |-- Health checks pass
    |-- HPA scales as needed ... Day 78-80: Helm (HPA, values)
    |
[Prometheus scrapes metrics] ... Day 73-77: Observability
    |-- Grafana dashboards
    |-- Alerts if something breaks
    |
[App is live with zero downtime]
```

#### Install PostgreSql and create a dashboard

You can install PostgreSQL on your Ubuntu 26.04.1 LTS (AWS EC2) server using `apt`, start the database service, and create a database with a dedicated user.

Follow these steps in order.

## 1. Update Ubuntu packages

bash

```bash
sudo apt update
sudo apt upgrade -y
```

## 2. Install PostgreSQL

bash

```bash
sudo apt install postgresql postgresql-contrib -y
```

This installs:

- PostgreSQL database server
- PostgreSQL client tools
- Additional PostgreSQL extensions

## 3. Start and enable PostgreSQL

bash

```bash
sudo systemctl start postgresql
sudo systemctl enable postgresql
```

Check the service:

bash

```bash
sudo systemctl status postgresql
```

You should see:

text

```text
Active: active (exited)
```

or an active PostgreSQL cluster process. Verify the cluster with:

bash

```bash
pg_lsclusters
```

## 4. Access PostgreSQL

Switch to the PostgreSQL Linux user:

bash

```bash
sudo -i -u postgres
```

Open PostgreSQL shell:

bash

```bash
psql
```

You should see:

text

```text
postgres=#
```

## 5. Create a database user

Inside the `postgres=#` prompt, execute:

sql

```sql
CREATE USER ecommerce WITH PASSWORD 'ecommerce_dev_password';
```

Grant database creation permissions if needed:

sql

```sql
ALTER USER ecommerce CREATEDB;
```

## 6. Create a database

Create a database named `ecommerce`:

sql

```sql
CREATE DATABASE ecommerce OWNER ecommerce;
```

Check the database:

sql

```sql
\l
```

Exit PostgreSQL:

sql

```sql
\q
```

Return to your Ubuntu user:

bash

```bash
exit
```

## 7. Test database connection

Run:

bash

```bash
psql -h localhost -U ecommerce -d ecommerce
```

Enter your password when prompted.

If successful, you should see:

text

```text
myappdb=>
```

Test with:

sql

```sql
SELECT version();
```

Your PostgreSQL database is now installed and ready.

## 8. Useful PostgreSQL commands

| Task | Command |
| --- | --- |
| Check version | `psql --version` |
| Check service | `sudo systemctl status postgresql` |
| Restart PostgreSQL | `sudo systemctl restart postgresql` |
| Stop PostgreSQL | `sudo systemctl stop postgresql` |
| List databases | `sudo -u postgres psql -l` |
| Login as postgres | `sudo -u postgres psql` |
| List clusters | `pg_lsclusters` |

## 9. Important: AWS EC2 security

By default, PostgreSQL accepts local connections only. This is safer.

If you want to connect from another EC2 instance or your local computer:

- Configure PostgreSQL `listen_addresses`.
- Configure `pg_hba.conf` to allow only the required client IP/CIDR.
- Add an AWS Security Group inbound rule for TCP port `5432`, restricted to the trusted client's IP or security group.
- Use password authentication and preferably SSL.

Do not expose port 5432 to `0.0.0.0/0`.

Official installation guide: [Ubuntu PostgreSQL documentation](<https://ubuntu.com/server/docs/databases-postgresql/?utm_source=chatgpt.com>).

## Final setup summary

PostgreSQL

Installation steps

| Setting | Value |
| --- | --- |
| OS | Ubuntu 26.04 LTS |
| Database server | PostgreSQL |
| Database | `myappdb` |
| Username | `appuser` |
| Port | `5432` |
| Host | `localhost` |

Next step: I can also help you configure PostgreSQL on AWS EC2 so that your application running on another server can connect securely.


## Steps to run the application 

1. Copy the .env.example file to .env file 
```
cp .env.example .env
```

2. Check if the postgresql port 
```
sudo pg_lsclusters
```

```
Ver Cluster Port Status Owner    Data directory              Log file
18  main    5432 online postgres /var/lib/postgresql/18/main /var/log/postgresql/postgresql-18-main.log
```

3. Run npm install 
```
npm install
```

4. Run npm test 
```
npm test
```

5. Start the application 
```
npm start
```


### Following changes need to be done before running the docker container 
dockerfile should never have RUN cp .env.example .env
You should never bake environment files or database credentials into your Docker image. 
Pass environment variables when starting the container instead.

if PostgreSQL is running directly on EC2, you'll need to configure the database hostname for container-to-host connectivity. 
localhost inside the container won't point to EC2.

One more important improvement

![alt text](image.png)

It tries to connect to PostgreSQL inside the container, not PostgreSQL on EC2.

Solution: Connect Docker to the EC2 host

Docker provides a special hostname called:


```
host.docker.internal
```
On Linux, we need to map it to the host gateway.

First, verify PostgreSQL is running:

```

sudo pg_lsclusters
```
Then check whether it is listening on port 5432:

```
sudo ss -ltnp | grep 5432
```

Update your DATABASE_URL
You currently have:
```
env
DATABASE_URL=postgres://ecommerce:ecommerce_dev_password@localhost:5432/ecommerce
```
Configure PostgreSQL to listen on the Docker bridge
Open PostgreSQL configuration:


```
sudo nano /etc/postgresql/18/main/postgresql.conf
```
Find:

```
ini
#listen_addresses = 'localhost'
```
Change it to:

```
ini
listen_addresses = 'localhost,172.17.0.1'
This allows PostgreSQL to listen on localhost and the Docker bridge gateway only.
```

Save the file.

Configure PostgreSQL authentication
Open:


```
sudo nano /etc/postgresql/18/main/pg_hba.conf
```

Add this line near the existing IPv4 host rules:

```
ini
host    ecommerce    ecommerce    172.17.0.0/16    scram-sha-256
```

This allows the ecommerce user to connect to the ecommerce database from the Docker bridge subnet using password authentication.

Restart PostgreSQL

```
sudo systemctl restart postgresql
```
Check:


```
sudo pg_lsclusters
```

Then:


```
sudo ss -ltnp | grep 5432
```
You should now see listeners for both:
```
text
127.0.0.1:5432
172.17.0.1:5432

```

Run your Docker container
Use the host gateway mapping:


```
docker run -d \
  --name ecommerce-api \
  -p 3001:3001 \
  --add-host=host.docker.internal:host-gateway \
  -e DATABASE_URL="postgres://ecommerce:ecommerce_dev_password@host.docker.internal:5432/ecommerce" \
  ecommerce:v1
```


### For docker compose 

Add all the credentials into a .env file 

```
PORT=3001
POSTGRES_USER=ecommerce
POSTGRES_PASSWORD=ecommerce_dev_password
POSTGRES_DB=ecommerce
```


## For K8 
Create the manifest file 

make sure to install the Nginx Ingress Controller on AWS 
```
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.11.1/deploy/static/provider/aws/deploy.yaml
```
Once all k8s are created check ingress address using

```
kubectl get ing
```

```
kubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/controller-v1.11.1/deploy/static/provider/aws/deploy.yaml
```

In the cluster security group make sure to add the tcp/433 for ec2 instance security group or it will not be able to connect the cluster 

Once all pods are up and running and ingress address is available do a nslookup on the ingress address

```
nslookup a7631583657814108b4e64116a6b60e4-2abb4cd6ecda9e22.elb.us-east-1.amazonaws.com
Server:         127.0.0.53
Address:        127.0.0.53#53

Non-authoritative answer:
Name:   a7631583657814108b4e64116a6b60e4-2abb4cd6ecda9e22.elb.us-east-1.amazonaws.com
Address: 44.213.21.62
Name:   a7631583657814108b4e64116a6b60e4-2abb4cd6ecda9e22.elb.us-east-1.amazonaws.com
Address: 75.101.161.191
Name:   a7631583657814108b4e64116a6b60e4-2abb4cd6ecda9e22.elb.us-east-1.amazonaws.com
Address: 3.93.129.166
Name:   a7631583657814108b4e64116a6b60e4-2abb4cd6ecda9e22.elb.us-east-1.amazonaws.com
Address: 35.153.42.220
```

Then add the address into /etc/hosts to access the webpage on ec2 instance 
```
cat /etc/hosts
127.0.0.1 localhost

# The following lines are desirable for IPv6 capable hosts
::1 ip6-localhost ip6-loopback
fe00::0 ip6-localnet
ff00::0 ip6-mcastprefix
ff02::1 ip6-allnodes
ff02::2 ip6-allrouters
ff02::3 ip6-allhosts
35.153.42.220 ecommerce-app.local
```
If we want to access on chrome browser add the ipaddress into C:\Windows\System32\drivers\etc\hosts
```
Add-Content -Path "C:\Windows\System32\drivers\etc\hosts" -Value "`r`n35.153.42.220 ecommerce-app.local"
```

Verify the entry
```
Get-Content C:\Windows\System32\drivers\etc\hosts
```

Flush DNS
```
ipconfig /flushdns
```


# Install Argo CD

## Install Argo CD using manifests

```bash
kubectl create namespace argocd
kubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml
```

## Access the Argo CD UI (Loadbalancer service) 

```bash
kubectl patch svc argocd-server -n argocd -p '{"spec": {"type": "LoadBalancer"}}'
```
## Access the Argo CD UI (Loadbalancer service) -For Windows

```bash
kubectl patch svc argocd-server -n argocd -p '{\"spec\": {\"type\": \"LoadBalancer\"}}'
```

## Get the Loadbalancer service IP

```bash
kubectl get svc argocd-server -n argocd
```
## Access the Argo CD UI (ClusterIP service) 

```
kubectl patch svc argocd-server -n argocd -p '{"spec": {"type": "ClusterIP"}}'
```
You should see something similar to:
```
NAME            TYPE        CLUSTER-IP
argocd-server   ClusterIP   10.96.100.20
```
## Access the Argo CD UI using port-forward
```kubectl port-forward svc/argocd-server -n argocd 8080:443```

## On VS Code
On VS code go to the port tab click on 
```https://localhost:8080```


## Port forwarding to access application on Chrome browser 

```
kubectl get svc
```
```
NAME             TYPE        CLUSTER-IP     EXTERNAL-IP   PORT(S)   AGE
java-quote-api   ClusterIP   10.100.5.185   <none>        80/TCP    3m46s

```

## Do port forwarding 
```
kubectl port-forward svc/java-quote-api 8085:80  
# This will only access on localhost:8085
kubectl port-forward --address 0.0.0.0 svc/java-quote-api 8085:80  
# This will have access using EC2 public address 
```
