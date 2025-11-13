# CI/CD Guide

This guide covers the Continuous Integration and Continuous Deployment (CI/CD) pipelines configured for the Node.js backend application.

## Overview

The project includes two CI/CD pipeline configurations:

1. **Jenkins Pipeline** - Traditional CI/CD with Jenkins
2. **GitHub Actions** - Cloud-native CI/CD with GitHub Actions

Both pipelines provide automated building, testing, and deployment capabilities with Docker containerization and Kubernetes deployment support.

## Jenkins Pipeline

### Pipeline Overview

The Jenkins pipeline is defined in `Jenkinsfile` and includes the following stages:

1. **Checkout Code** - Pull latest changes from the repository
2. **Commit and Push Changes** - Automated commit and push (if needed)
3. **Build Docker Image** - Create containerized application
4. **Run Docker Container** - Deploy and test the container
5. **Stop and Remove Docker Container** - Cleanup after deployment

### Pipeline Configuration

```groovy
pipeline {
    agent any
    environment {
        GIT_REPO = 'https://github.com/anushree1212/nodejs.git'
        GIT_BRANCH = 'main'
    }
    stages {
        // ... pipeline stages
    }
    post {
        always {
            cleanWs()
        }
    }
}
```

### Prerequisites

Before running the Jenkins pipeline, ensure:

1. **Jenkins Server Setup**:
   - Jenkins installed and running
   - Docker installed on Jenkins agent
   - Git configured with appropriate credentials

2. **Required Plugins**:
   - Pipeline plugin
   - Docker plugin
   - Git plugin

3. **Credentials Configuration**:
   - GitHub credentials for repository access
   - Docker Hub credentials (if pushing images)

### Setting Up Jenkins Pipeline

1. **Create New Pipeline Job**:
   ```
   New Item → Pipeline → Enter name → OK
   ```

2. **Configure Pipeline**:
   - Definition: Pipeline script from SCM
   - SCM: Git
   - Repository URL: `https://github.com/anushree1212/nodejs.git`
   - Branch: `main`
   - Script Path: `Jenkinsfile`

3. **Configure Build Triggers**:
   - Poll SCM: `H/5 * * * *` (every 5 minutes)
   - Or use GitHub webhooks for instant triggers

### Pipeline Stages Breakdown

#### Stage 1: Checkout Code
```groovy
stage('Checkout Code') {
    steps {
        script {
            bat 'cd C:\\Users\\anush\\my-nodejs-app && git pull origin main'
        }
    }
}
```

#### Stage 2: Build Docker Image
```groovy
stage('Build Docker Image') {
    steps {
        script {
            bat 'cd C:\\Users\\anush\\my-nodejs-app && docker build -t my-nodejs-app .'
        }
    }
}
```

#### Stage 3: Run Docker Container
```groovy
stage('Run Docker Container') {
    steps {
        script {
            bat 'docker run -d -p 5000:5000 --name nodejs my-nodejs-app'
            bat 'docker ps'
        }
    }
}
```

### Customizing Jenkins Pipeline

To modify the pipeline for your environment:

1. **Update Paths**: Change `C:\\Users\\anush\\my-nodejs-app` to your local path
2. **Configure Environment Variables**: Add necessary environment variables
3. **Add Testing Stage**: Include automated tests before deployment
4. **Configure Notifications**: Add email or Slack notifications

Example enhanced pipeline stage:
```groovy
stage('Test') {
    steps {
        script {
            bat 'cd C:\\Users\\anush\\my-nodejs-app && npm test'
        }
    }
}
```

## GitHub Actions

### Workflow Overview

The GitHub Actions workflow is defined in `.github/workflows/ci.yml` and includes:

1. **Code Checkout** - Retrieve source code
2. **Docker Setup** - Configure Docker Buildx
3. **Build and Push** - Create and publish Docker image
4. **Kubernetes Deployment** - Deploy to Kubernetes cluster

### Workflow Configuration

```yaml
name: CI/CD Pipeline for Node.js App

on:
  push:
    branches:
      - main

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      # ... workflow steps
```

### Prerequisites

1. **Repository Secrets**:
   - `DOCKER_HUB_USERNAME` - Docker Hub username
   - `DOCKER_HUB_ACCESS_TOKEN` - Docker Hub access token
   - `KUBECONFIG` - Kubernetes cluster configuration

2. **Docker Hub Account**:
   - Account with repository access
   - Access token generated

3. **Kubernetes Cluster**:
   - Accessible Kubernetes cluster
   - Deployment configuration

### Setting Up GitHub Actions

1. **Configure Repository Secrets**:
   ```
   Repository → Settings → Secrets and variables → Actions
   ```

2. **Add Required Secrets**:
   - `DOCKER_HUB_USERNAME`: Your Docker Hub username
   - `DOCKER_HUB_ACCESS_TOKEN`: Docker Hub access token
   - `KUBECONFIG`: Base64 encoded kubeconfig file

3. **Verify Workflow File**:
   Ensure `.github/workflows/ci.yml` exists and is properly configured

### Workflow Steps Breakdown

#### Step 1: Checkout Code
```yaml
- name: Checkout code
  uses: actions/checkout@v2
```

#### Step 2: Docker Setup
```yaml
- name: Set up Docker Buildx
  uses: docker/setup-buildx-action@v2
```

#### Step 3: Build and Push
```yaml
- name: Build and push Docker image
  uses: docker/build-push-action@v2
  with:
    context: .
    push: true
    tags: 3012anu/nodejs-app:latest
```

#### Step 4: Kubernetes Deployment
```yaml
- name: Update Kubernetes Deployment
  run: |
    kubectl set image deployment/nodejs-app nodejs-app=3012anu/nodejs-app:latest
    kubectl rollout status deployment/nodejs-app
```

### Customizing GitHub Actions

1. **Update Docker Image Tag**: Change `3012anu/nodejs-app:latest` to your image
2. **Add Testing**: Include test steps before deployment
3. **Configure Environments**: Set up staging and production environments
4. **Add Notifications**: Configure Slack or email notifications

Example enhanced workflow:
```yaml
- name: Run Tests
  run: |
    npm install
    npm test

- name: Security Scan
  uses: securecodewarrior/github-action-add-sarif@v1
  with:
    sarif-file: 'security-scan-results.sarif'
```

## Comparison: Jenkins vs GitHub Actions

| Feature | Jenkins | GitHub Actions |
|---------|---------|----------------|
| **Setup Complexity** | High (requires server) | Low (cloud-hosted) |
| **Cost** | Infrastructure costs | Free tier available |
| **Customization** | Highly customizable | Good customization |
| **Integration** | Plugin ecosystem | Native GitHub integration |
| **Scalability** | Manual scaling | Auto-scaling |
| **Maintenance** | Requires maintenance | Managed service |

## Best Practices

### General CI/CD Best Practices

1. **Version Control Everything**:
   - Pipeline configurations
   - Deployment scripts
   - Environment configurations

2. **Implement Proper Testing**:
   - Unit tests
   - Integration tests
   - Security scans

3. **Use Environment Variables**:
   - Avoid hardcoded values
   - Secure sensitive information

4. **Implement Rollback Strategies**:
   - Blue-green deployments
   - Canary releases
   - Database migration rollbacks

### Security Best Practices

1. **Secure Secrets Management**:
   - Use encrypted secrets
   - Rotate credentials regularly
   - Limit secret access

2. **Container Security**:
   - Scan images for vulnerabilities
   - Use minimal base images
   - Run as non-root user

3. **Access Control**:
   - Implement proper RBAC
   - Use service accounts
   - Audit access logs

## Monitoring and Logging

### Pipeline Monitoring

1. **Jenkins**:
   - Build history and trends
   - Console output logs
   - Plugin-based monitoring

2. **GitHub Actions**:
   - Workflow run history
   - Step-by-step logs
   - Action insights

### Application Monitoring

Consider implementing:
- Health check endpoints
- Application metrics
- Log aggregation
- Error tracking

## Troubleshooting

### Common Jenkins Issues

1. **Build Failures**:
   ```bash
   # Check Jenkins logs
   tail -f /var/log/jenkins/jenkins.log
   
   # Verify Docker connectivity
   docker version
   ```

2. **Permission Issues**:
   ```bash
   # Add Jenkins user to Docker group
   sudo usermod -aG docker jenkins
   ```

3. **Git Authentication**:
   - Verify credentials in Jenkins
   - Check SSH key configuration
   - Test Git connectivity

### Common GitHub Actions Issues

1. **Secret Access**:
   - Verify secret names match exactly
   - Check repository permissions
   - Ensure secrets are set at correct level

2. **Docker Build Failures**:
   - Check Dockerfile syntax
   - Verify base image availability
   - Review build context

3. **Kubernetes Deployment Issues**:
   - Validate kubeconfig
   - Check cluster connectivity
   - Verify deployment manifests

### Debugging Steps

1. **Enable Debug Logging**:
   ```yaml
   # GitHub Actions
   - name: Debug
     run: echo "Debug information"
     env:
       ACTIONS_STEP_DEBUG: true
   ```

2. **Test Locally**:
   ```bash
   # Test Docker build
   docker build -t test-app .
   
   # Test application
   docker run -p 5000:5000 test-app
   ```

3. **Validate Configurations**:
   ```bash
   # Validate YAML syntax
   yamllint .github/workflows/ci.yml
   
   # Test Kubernetes manifests
   kubectl apply --dry-run=client -f k8s/
   ```

## Future Enhancements

Consider implementing:

1. **Multi-Environment Deployments**:
   - Staging and production environments
   - Environment-specific configurations
   - Approval workflows

2. **Advanced Testing**:
   - End-to-end tests
   - Performance testing
   - Security scanning

3. **Deployment Strategies**:
   - Blue-green deployments
   - Canary releases
   - Feature flags

4. **Monitoring Integration**:
   - Application performance monitoring
   - Log aggregation
   - Alert management

## Support

For CI/CD related issues:

1. Check the [Troubleshooting Guide](TROUBLESHOOTING.md)
2. Review pipeline logs and error messages
3. Consult official documentation:
   - [Jenkins Documentation](https://www.jenkins.io/doc/)
   - [GitHub Actions Documentation](https://docs.github.com/en/actions)
4. Create an issue on the [GitHub repository](https://github.com/anushree1212/nodejs/issues)

---

*Last updated: November 2024*
