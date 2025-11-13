# Docker Guide

This guide covers everything you need to know about using Docker with the Node.js backend application.

## Overview

The application is containerized using Docker for consistent deployment across different environments. The Docker setup uses a multi-stage build approach with Node.js 14 Alpine Linux as the base image for optimal size and security.

## Dockerfile Breakdown

```dockerfile
# Use a smaller base image
FROM node:14-alpine

# Set working directory
WORKDIR /usr/src/app

# Copy only the necessary files for dependencies
COPY package*.json ./

# Install dependencies
RUN npm install

# Copy the rest of the application code
COPY . .

EXPOSE 5000

CMD ["node", "app.js"]
```

### Key Features:
- **Alpine Linux**: Minimal base image for reduced attack surface and smaller size
- **Layer Optimization**: Dependencies are installed before copying source code for better caching
- **Port Exposure**: Port 5000 is exposed for external access
- **Production Command**: Uses `node` directly instead of `nodemon` for production stability

## Building the Docker Image

### Basic Build

```bash
docker build -t my-nodejs-app .
```

### Build with Custom Tag

```bash
docker build -t my-nodejs-app:v1.0.0 .
```

### Build with Build Arguments (if needed)

```bash
docker build --build-arg NODE_ENV=production -t my-nodejs-app .
```

## Running the Container

### Basic Run

```bash
docker run -d -p 5000:5000 --name nodejs-app my-nodejs-app
```

### Run with Environment Variables

```bash
docker run -d \
  -p 5000:5000 \
  --name nodejs-app \
  -e NODE_ENV=production \
  -e PORT=5000 \
  my-nodejs-app
```

### Run with Volume Mounts (for development)

```bash
docker run -d \
  -p 5000:5000 \
  --name nodejs-app \
  -v $(pwd):/usr/src/app \
  -v /usr/src/app/node_modules \
  my-nodejs-app
```

## Docker Compose (Optional)

Create a `docker-compose.yml` file for easier container management:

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
```

### Using Docker Compose

```bash
# Start the application
docker-compose up -d

# View logs
docker-compose logs -f

# Stop the application
docker-compose down
```

## Container Management

### View Running Containers

```bash
docker ps
```

### View All Containers

```bash
docker ps -a
```

### Stop Container

```bash
docker stop nodejs-app
```

### Start Stopped Container

```bash
docker start nodejs-app
```

### Remove Container

```bash
docker rm nodejs-app
```

### View Container Logs

```bash
docker logs nodejs-app

# Follow logs in real-time
docker logs -f nodejs-app
```

### Execute Commands in Running Container

```bash
# Interactive shell
docker exec -it nodejs-app sh

# Run specific command
docker exec nodejs-app npm --version
```

## Image Management

### List Images

```bash
docker images
```

### Remove Image

```bash
docker rmi my-nodejs-app
```

### Clean Up Unused Images

```bash
docker image prune
```

### Clean Up Everything

```bash
docker system prune -a
```

## Environment Variables

The following environment variables can be configured:

| Variable | Default | Description |
|----------|---------|-------------|
| `NODE_ENV` | `development` | Node.js environment mode |
| `PORT` | `5000` | Port number for the application |

## Health Checks

### Manual Health Check

```bash
curl http://localhost:5000/
```

### Docker Health Check

Add to Dockerfile:
```dockerfile
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
  CMD curl -f http://localhost:5000/ || exit 1
```

## Multi-Stage Build (Advanced)

For production optimization, consider a multi-stage build:

```dockerfile
# Build stage
FROM node:14-alpine AS builder
WORKDIR /usr/src/app
COPY package*.json ./
RUN npm ci --only=production

# Production stage
FROM node:14-alpine AS production
WORKDIR /usr/src/app
COPY --from=builder /usr/src/app/node_modules ./node_modules
COPY . .
EXPOSE 5000
USER node
CMD ["node", "app.js"]
```

## Security Best Practices

### 1. Use Non-Root User

```dockerfile
# Add to Dockerfile
RUN addgroup -g 1001 -S nodejs
RUN adduser -S nodejs -u 1001
USER nodejs
```

### 2. Use .dockerignore

Create `.dockerignore`:
```
node_modules
npm-debug.log
.git
.gitignore
README.md
.env
.nyc_output
coverage
.nyc_output
```

### 3. Scan for Vulnerabilities

```bash
docker scan my-nodejs-app
```

## Troubleshooting

### Container Won't Start

1. Check container logs:
   ```bash
   docker logs nodejs-app
   ```

2. Verify port availability:
   ```bash
   netstat -tulpn | grep :5000
   ```

3. Check if image built correctly:
   ```bash
   docker images | grep my-nodejs-app
   ```

### Application Not Accessible

1. Verify port mapping:
   ```bash
   docker port nodejs-app
   ```

2. Check if container is running:
   ```bash
   docker ps | grep nodejs-app
   ```

3. Test from inside container:
   ```bash
   docker exec nodejs-app curl localhost:5000
   ```

### Performance Issues

1. Monitor resource usage:
   ```bash
   docker stats nodejs-app
   ```

2. Check container resource limits:
   ```bash
   docker inspect nodejs-app | grep -A 10 "Resources"
   ```

### Build Issues

1. Clear Docker cache:
   ```bash
   docker builder prune
   ```

2. Build without cache:
   ```bash
   docker build --no-cache -t my-nodejs-app .
   ```

## Integration with CI/CD

The Docker setup integrates with both Jenkins and GitHub Actions pipelines:

- **Jenkins**: Uses Docker commands in the pipeline stages
- **GitHub Actions**: Builds and pushes images to Docker Hub

See [CICD.md](CICD.md) for detailed CI/CD integration information.

## Production Considerations

### Resource Limits

```bash
docker run -d \
  -p 5000:5000 \
  --name nodejs-app \
  --memory="512m" \
  --cpus="0.5" \
  my-nodejs-app
```

### Logging

Configure proper logging for production:

```bash
docker run -d \
  -p 5000:5000 \
  --name nodejs-app \
  --log-driver=json-file \
  --log-opt max-size=10m \
  --log-opt max-file=3 \
  my-nodejs-app
```

### Restart Policies

```bash
docker run -d \
  -p 5000:5000 \
  --name nodejs-app \
  --restart=unless-stopped \
  my-nodejs-app
```

## Support

For Docker-related issues:

1. Check the [Troubleshooting Guide](TROUBLESHOOTING.md)
2. Review Docker logs and container status
3. Consult the [official Docker documentation](https://docs.docker.com/)
4. Create an issue on the [GitHub repository](https://github.com/anushree1212/nodejs/issues)

---

*Last updated: November 2024*
