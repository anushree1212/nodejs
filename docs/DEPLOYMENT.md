# Deployment Guide

This guide covers deployment procedures for the Node.js backend application across different environments and platforms.

## Overview

The application supports multiple deployment strategies:

- **Local Development** - Direct Node.js execution
- **Docker Containers** - Containerized deployment
- **Kubernetes** - Container orchestration
- **Cloud Platforms** - AWS, Azure, GCP
- **CI/CD Automated** - Jenkins and GitHub Actions

## Prerequisites

### General Requirements

- Node.js v14 or higher
- Docker (for containerized deployments)
- kubectl (for Kubernetes deployments)
- Access to target deployment environment

### Environment Variables

Configure the following environment variables for each deployment:

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `NODE_ENV` | Environment mode | `development` | No |
| `PORT` | Application port | `5000` | No |
| `LOG_LEVEL` | Logging level | `info` | No |

## Local Deployment

### Direct Node.js Deployment

1. **Install Dependencies**
   ```bash
   npm install --production
   ```

2. **Set Environment Variables**
   ```bash
   export NODE_ENV=production
   export PORT=5000
   ```

3. **Start Application**
   ```bash
   node app.js
   ```

4. **Verify Deployment**
   ```bash
   curl http://localhost:5000/
   ```

### Using PM2 (Process Manager)

1. **Install PM2**
   ```bash
   npm install -g pm2
   ```

2. **Create PM2 Configuration**
   ```javascript
   // ecosystem.config.js
   module.exports = {
     apps: [{
       name: 'nodejs-app',
       script: 'app.js',
       instances: 'max',
       exec_mode: 'cluster',
       env: {
         NODE_ENV: 'development',
         PORT: 5000
       },
       env_production: {
         NODE_ENV: 'production',
         PORT: 5000
       }
     }]
   };
   ```

3. **Start with PM2**
   ```bash
   pm2 start ecosystem.config.js --env production
   ```

4. **Monitor Application**
   ```bash
   pm2 status
   pm2 logs nodejs-app
   pm2 monit
   ```

## Docker Deployment

### Single Container Deployment

1. **Build Docker Image**
   ```bash
   docker build -t my-nodejs-app:latest .
   ```

2. **Run Container**
   ```bash
   docker run -d \
     --name nodejs-app \
     -p 5000:5000 \
     -e NODE_ENV=production \
     --restart unless-stopped \
     my-nodejs-app:latest
   ```

3. **Verify Deployment**
   ```bash
   docker ps
   curl http://localhost:5000/
   ```

### Docker Compose Deployment

1. **Create docker-compose.yml**
   ```yaml
   version: '3.8'
   
   services:
     nodejs-app:
       build: .
       ports:
         - "5000:5000"
       environment:
         - NODE_ENV=production
         - PORT=5000
       restart: unless-stopped
       healthcheck:
         test: ["CMD", "curl", "-f", "http://localhost:5000/"]
         interval: 30s
         timeout: 10s
         retries: 3
         start_period: 40s
       logging:
         driver: "json-file"
         options:
           max-size: "10m"
           max-file: "3"
   ```

2. **Deploy with Docker Compose**
   ```bash
   docker-compose up -d
   ```

3. **Monitor Deployment**
   ```bash
   docker-compose ps
   docker-compose logs -f nodejs-app
   ```

## Kubernetes Deployment

### Basic Kubernetes Deployment

1. **Create Deployment Manifest**
   ```yaml
   # k8s/deployment.yaml
   apiVersion: apps/v1
   kind: Deployment
   metadata:
     name: nodejs-app
     labels:
       app: nodejs-app
   spec:
     replicas: 3
     selector:
       matchLabels:
         app: nodejs-app
     template:
       metadata:
         labels:
           app: nodejs-app
       spec:
         containers:
         - name: nodejs-app
           image: my-nodejs-app:latest
           ports:
           - containerPort: 5000
           env:
           - name: NODE_ENV
             value: "production"
           - name: PORT
             value: "5000"
           resources:
             requests:
               memory: "128Mi"
               cpu: "100m"
             limits:
               memory: "256Mi"
               cpu: "200m"
           livenessProbe:
             httpGet:
               path: /
               port: 5000
             initialDelaySeconds: 30
             periodSeconds: 10
           readinessProbe:
             httpGet:
               path: /
               port: 5000
             initialDelaySeconds: 5
             periodSeconds: 5
   ```

2. **Create Service Manifest**
   ```yaml
   # k8s/service.yaml
   apiVersion: v1
   kind: Service
   metadata:
     name: nodejs-app-service
   spec:
     selector:
       app: nodejs-app
     ports:
     - protocol: TCP
       port: 80
       targetPort: 5000
     type: LoadBalancer
   ```

3. **Deploy to Kubernetes**
   ```bash
   kubectl apply -f k8s/deployment.yaml
   kubectl apply -f k8s/service.yaml
   ```

4. **Verify Deployment**
   ```bash
   kubectl get deployments
   kubectl get pods
   kubectl get services
   ```

### Advanced Kubernetes Configuration

1. **ConfigMap for Environment Variables**
   ```yaml
   # k8s/configmap.yaml
   apiVersion: v1
   kind: ConfigMap
   metadata:
     name: nodejs-app-config
   data:
     NODE_ENV: "production"
     PORT: "5000"
     LOG_LEVEL: "info"
   ```

2. **Horizontal Pod Autoscaler**
   ```yaml
   # k8s/hpa.yaml
   apiVersion: autoscaling/v2
   kind: HorizontalPodAutoscaler
   metadata:
     name: nodejs-app-hpa
   spec:
     scaleTargetRef:
       apiVersion: apps/v1
       kind: Deployment
       name: nodejs-app
     minReplicas: 2
     maxReplicas: 10
     metrics:
     - type: Resource
       resource:
         name: cpu
         target:
           type: Utilization
           averageUtilization: 70
   ```

3. **Ingress Configuration**
   ```yaml
   # k8s/ingress.yaml
   apiVersion: networking.k8s.io/v1
   kind: Ingress
   metadata:
     name: nodejs-app-ingress
     annotations:
       kubernetes.io/ingress.class: "nginx"
       cert-manager.io/cluster-issuer: "letsencrypt-prod"
   spec:
     tls:
     - hosts:
       - your-domain.com
       secretName: nodejs-app-tls
     rules:
     - host: your-domain.com
       http:
         paths:
         - path: /
           pathType: Prefix
           backend:
             service:
               name: nodejs-app-service
               port:
                 number: 80
   ```

## Cloud Platform Deployments

### AWS Deployment

#### AWS ECS (Elastic Container Service)

1. **Create Task Definition**
   ```json
   {
     "family": "nodejs-app",
     "networkMode": "awsvpc",
     "requiresCompatibilities": ["FARGATE"],
     "cpu": "256",
     "memory": "512",
     "executionRoleArn": "arn:aws:iam::account:role/ecsTaskExecutionRole",
     "containerDefinitions": [
       {
         "name": "nodejs-app",
         "image": "your-account.dkr.ecr.region.amazonaws.com/nodejs-app:latest",
         "portMappings": [
           {
             "containerPort": 5000,
             "protocol": "tcp"
           }
         ],
         "environment": [
           {
             "name": "NODE_ENV",
             "value": "production"
           }
         ],
         "logConfiguration": {
           "logDriver": "awslogs",
           "options": {
             "awslogs-group": "/ecs/nodejs-app",
             "awslogs-region": "us-east-1",
             "awslogs-stream-prefix": "ecs"
           }
         }
       }
     ]
   }
   ```

2. **Create ECS Service**
   ```bash
   aws ecs create-service \
     --cluster your-cluster \
     --service-name nodejs-app-service \
     --task-definition nodejs-app:1 \
     --desired-count 2 \
     --launch-type FARGATE \
     --network-configuration "awsvpcConfiguration={subnets=[subnet-12345],securityGroups=[sg-12345],assignPublicIp=ENABLED}"
   ```

#### AWS Elastic Beanstalk

1. **Create Dockerrun.aws.json**
   ```json
   {
     "AWSEBDockerrunVersion": "1",
     "Image": {
       "Name": "my-nodejs-app:latest",
       "Update": "true"
     },
     "Ports": [
       {
         "ContainerPort": "5000"
       }
     ]
   }
   ```

2. **Deploy to Elastic Beanstalk**
   ```bash
   eb init nodejs-app
   eb create production
   eb deploy
   ```

### Azure Deployment

#### Azure Container Instances

```bash
az container create \
  --resource-group myResourceGroup \
  --name nodejs-app \
  --image my-nodejs-app:latest \
  --dns-name-label nodejs-app-unique \
  --ports 5000 \
  --environment-variables NODE_ENV=production PORT=5000
```

#### Azure App Service

```bash
az webapp create \
  --resource-group myResourceGroup \
  --plan myAppServicePlan \
  --name nodejs-app \
  --deployment-container-image-name my-nodejs-app:latest
```

### Google Cloud Platform

#### Google Cloud Run

```bash
gcloud run deploy nodejs-app \
  --image gcr.io/project-id/nodejs-app:latest \
  --platform managed \
  --region us-central1 \
  --allow-unauthenticated \
  --set-env-vars NODE_ENV=production,PORT=8080
```

#### Google Kubernetes Engine

```bash
gcloud container clusters create nodejs-cluster \
  --num-nodes=3 \
  --zone=us-central1-a

kubectl apply -f k8s/
```

## CI/CD Automated Deployment

### GitHub Actions Deployment

The existing GitHub Actions workflow automatically deploys to Kubernetes:

```yaml
# .github/workflows/ci.yml (excerpt)
- name: Update Kubernetes Deployment
  run: |
    kubectl set image deployment/nodejs-app nodejs-app=3012anu/nodejs-app:latest
    kubectl rollout status deployment/nodejs-app
```

### Jenkins Deployment

The Jenkins pipeline includes automated Docker deployment:

```groovy
// Jenkinsfile (excerpt)
stage('Run Docker Container') {
    steps {
        script {
            bat 'docker run -d -p 5000:5000 --name nodejs my-nodejs-app'
        }
    }
}
```

## Environment-Specific Configurations

### Development Environment

```yaml
# docker-compose.dev.yml
version: '3.8'
services:
  nodejs-app:
    build: .
    ports:
      - "5000:5000"
    environment:
      - NODE_ENV=development
      - PORT=5000
    volumes:
      - .:/usr/src/app
      - /usr/src/app/node_modules
    command: npm start
```

### Staging Environment

```yaml
# docker-compose.staging.yml
version: '3.8'
services:
  nodejs-app:
    image: my-nodejs-app:staging
    ports:
      - "5000:5000"
    environment:
      - NODE_ENV=staging
      - PORT=5000
    restart: unless-stopped
```

### Production Environment

```yaml
# docker-compose.prod.yml
version: '3.8'
services:
  nodejs-app:
    image: my-nodejs-app:latest
    ports:
      - "5000:5000"
    environment:
      - NODE_ENV=production
      - PORT=5000
    restart: unless-stopped
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"
    deploy:
      resources:
        limits:
          memory: 512M
        reservations:
          memory: 256M
```

## Monitoring and Health Checks

### Application Health Checks

Add health check endpoint to your application:

```javascript
// Add to app.js
app.get('/health', (req, res) => {
  res.status(200).json({
    status: 'healthy',
    timestamp: new Date().toISOString(),
    uptime: process.uptime(),
    version: process.env.npm_package_version || '1.0.0'
  });
});
```

### Docker Health Checks

```dockerfile
# Add to Dockerfile
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:5000/health || exit 1
```

### Kubernetes Probes

```yaml
# In deployment.yaml
livenessProbe:
  httpGet:
    path: /health
    port: 5000
  initialDelaySeconds: 30
  periodSeconds: 10

readinessProbe:
  httpGet:
    path: /health
    port: 5000
  initialDelaySeconds: 5
  periodSeconds: 5
```

## Security Considerations

### Production Security Checklist

- [ ] Use HTTPS/TLS encryption
- [ ] Implement proper authentication
- [ ] Set up rate limiting
- [ ] Configure security headers
- [ ] Use secrets management
- [ ] Enable logging and monitoring
- [ ] Regular security updates
- [ ] Network security (firewalls, VPCs)

### Container Security

```dockerfile
# Security best practices in Dockerfile
FROM node:14-alpine

# Create non-root user
RUN addgroup -g 1001 -S nodejs
RUN adduser -S nodejs -u 1001

# Set working directory
WORKDIR /usr/src/app

# Copy and install dependencies
COPY package*.json ./
RUN npm ci --only=production && npm cache clean --force

# Copy application code
COPY . .

# Change ownership to nodejs user
RUN chown -R nodejs:nodejs /usr/src/app
USER nodejs

EXPOSE 5000
CMD ["node", "app.js"]
```

## Rollback Procedures

### Docker Rollback

```bash
# Tag current version
docker tag my-nodejs-app:latest my-nodejs-app:backup

# Rollback to previous version
docker stop nodejs-app
docker rm nodejs-app
docker run -d --name nodejs-app -p 5000:5000 my-nodejs-app:previous-version
```

### Kubernetes Rollback

```bash
# View rollout history
kubectl rollout history deployment/nodejs-app

# Rollback to previous version
kubectl rollout undo deployment/nodejs-app

# Rollback to specific revision
kubectl rollout undo deployment/nodejs-app --to-revision=2
```

## Troubleshooting Deployment Issues

### Common Issues

1. **Port Conflicts**
   ```bash
   # Check port usage
   netstat -tulpn | grep :5000
   lsof -i :5000
   ```

2. **Container Issues**
   ```bash
   # Check container logs
   docker logs nodejs-app
   
   # Debug container
   docker exec -it nodejs-app sh
   ```

3. **Kubernetes Issues**
   ```bash
   # Check pod status
   kubectl describe pod <pod-name>
   
   # Check logs
   kubectl logs <pod-name>
   
   # Debug pod
   kubectl exec -it <pod-name> -- sh
   ```

### Performance Monitoring

```bash
# Monitor resource usage
docker stats nodejs-app

# Kubernetes resource monitoring
kubectl top pods
kubectl top nodes
```

## Support

For deployment-related issues:

1. Check the [Troubleshooting Guide](TROUBLESHOOTING.md)
2. Review deployment logs and error messages
3. Verify environment configurations
4. Check network connectivity and firewall rules
5. Create an issue on the [GitHub repository](https://github.com/anushree1212/nodejs/issues)

---

*Last updated: November 2024*
