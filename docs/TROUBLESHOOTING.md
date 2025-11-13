# Troubleshooting Guide

This guide helps you diagnose and resolve common issues with the Node.js backend application.

## Quick Diagnostics

### Application Health Check

First, verify if the application is running:

```bash
# Check if application is responding
curl http://localhost:5000/

# Expected response
"Happiness is not by chance, but by choice. "
```

### System Status Check

```bash
# Check Node.js version
node --version

# Check npm version
npm --version

# Check if port 5000 is in use
netstat -tulpn | grep :5000
# or
lsof -i :5000
```

## Common Issues and Solutions

### 1. Application Won't Start

#### Issue: "Port 5000 is already in use"

**Symptoms:**
```
Error: listen EADDRINUSE: address already in use :::5000
```

**Solutions:**

1. **Find and kill the process using port 5000:**
   ```bash
   # Find process using port 5000
   lsof -i :5000
   
   # Kill the process (replace PID with actual process ID)
   kill -9 <PID>
   ```

2. **Use a different port:**
   ```bash
   PORT=3000 npm start
   ```

3. **For Windows users:**
   ```cmd
   netstat -ano | findstr :5000
   taskkill /PID <PID> /F
   ```

#### Issue: "Module not found" errors

**Symptoms:**
```
Error: Cannot find module 'express'
```

**Solutions:**

1. **Install dependencies:**
   ```bash
   npm install
   ```

2. **Clear npm cache and reinstall:**
   ```bash
   npm cache clean --force
   rm -rf node_modules package-lock.json
   npm install
   ```

3. **Check Node.js version compatibility:**
   ```bash
   node --version
   # Should be v14 or higher
   ```

#### Issue: Permission denied errors

**Symptoms:**
```
Error: EACCES: permission denied
```

**Solutions:**

1. **Fix npm permissions:**
   ```bash
   sudo chown -R $(whoami) ~/.npm
   ```

2. **Use npx instead of global install:**
   ```bash
   npx nodemon app.js
   ```

3. **Run with appropriate permissions:**
   ```bash
   sudo npm start  # Use with caution
   ```

### 2. Docker Issues

#### Issue: Docker build fails

**Symptoms:**
```
ERROR [internal] load metadata for docker.io/library/node:14-alpine
```

**Solutions:**

1. **Check Docker daemon:**
   ```bash
   docker version
   docker info
   ```

2. **Pull base image manually:**
   ```bash
   docker pull node:14-alpine
   ```

3. **Build with no cache:**
   ```bash
   docker build --no-cache -t my-nodejs-app .
   ```

4. **Check Dockerfile syntax:**
   ```bash
   docker build --dry-run -t my-nodejs-app .
   ```

#### Issue: Container won't start

**Symptoms:**
```
docker: Error response from daemon: driver failed programming external connectivity
```

**Solutions:**

1. **Check if port is available:**
   ```bash
   netstat -tulpn | grep :5000
   ```

2. **Use different port mapping:**
   ```bash
   docker run -d -p 3000:5000 --name nodejs-app my-nodejs-app
   ```

3. **Check container logs:**
   ```bash
   docker logs nodejs-app
   ```

4. **Restart Docker daemon:**
   ```bash
   sudo systemctl restart docker
   ```

#### Issue: Container exits immediately

**Symptoms:**
```
Container exits with code 0 or 1
```

**Solutions:**

1. **Check application logs:**
   ```bash
   docker logs nodejs-app
   ```

2. **Run container interactively:**
   ```bash
   docker run -it my-nodejs-app sh
   ```

3. **Verify Dockerfile CMD:**
   ```dockerfile
   CMD ["node", "app.js"]  # Correct
   # Not: CMD ["npm", "start"]  # May cause issues in production
   ```

### 3. Development Issues

#### Issue: Nodemon not restarting

**Symptoms:**
- Changes to code don't trigger restart
- Nodemon seems to hang

**Solutions:**

1. **Check nodemon configuration:**
   ```bash
   npx nodemon --version
   ```

2. **Restart nodemon manually:**
   ```bash
   # Stop current process (Ctrl+C)
   npm start
   ```

3. **Clear nodemon cache:**
   ```bash
   npx nodemon --clear
   ```

4. **Use polling for file watching:**
   ```bash
   npx nodemon --legacy-watch app.js
   ```

#### Issue: Environment variables not loading

**Symptoms:**
- `process.env.VARIABLE` returns undefined
- Application uses default values

**Solutions:**

1. **Install dotenv:**
   ```bash
   npm install dotenv
   ```

2. **Load environment variables:**
   ```javascript
   require('dotenv').config();
   ```

3. **Check .env file format:**
   ```env
   NODE_ENV=development
   PORT=5000
   # No spaces around =
   ```

4. **Verify file location:**
   ```bash
   ls -la .env  # Should be in project root
   ```

### 4. CI/CD Issues

#### Issue: Jenkins build fails

**Symptoms:**
- Pipeline fails at Docker build stage
- Git authentication errors

**Solutions:**

1. **Check Jenkins logs:**
   ```bash
   tail -f /var/log/jenkins/jenkins.log
   ```

2. **Verify Docker installation on Jenkins:**
   ```bash
   docker version
   sudo usermod -aG docker jenkins
   sudo systemctl restart jenkins
   ```

3. **Check Git credentials:**
   - Verify GitHub credentials in Jenkins
   - Test Git connectivity from Jenkins server

4. **Update Jenkinsfile paths:**
   ```groovy
   // Update paths to match your environment
   bat 'cd /path/to/your/app && docker build -t my-nodejs-app .'
   ```

#### Issue: GitHub Actions workflow fails

**Symptoms:**
- Workflow fails at build or deploy stage
- Secret access errors

**Solutions:**

1. **Check workflow syntax:**
   ```bash
   yamllint .github/workflows/ci.yml
   ```

2. **Verify repository secrets:**
   - Go to Repository → Settings → Secrets and variables → Actions
   - Ensure all required secrets are set

3. **Check Docker Hub credentials:**
   ```yaml
   - name: Login to Docker Hub
     uses: docker/login-action@v2
     with:
       username: ${{ secrets.DOCKER_HUB_USERNAME }}
       password: ${{ secrets.DOCKER_HUB_ACCESS_TOKEN }}
   ```

4. **Debug workflow:**
   ```yaml
   - name: Debug
     run: |
       echo "Node version: $(node --version)"
       echo "NPM version: $(npm --version)"
       ls -la
   ```

### 5. Kubernetes Issues

#### Issue: Pod won't start

**Symptoms:**
```
kubectl get pods
NAME                          READY   STATUS    RESTARTS   AGE
nodejs-app-xxx-xxx           0/1     Pending   0          5m
```

**Solutions:**

1. **Check pod description:**
   ```bash
   kubectl describe pod <pod-name>
   ```

2. **Check node resources:**
   ```bash
   kubectl top nodes
   kubectl describe nodes
   ```

3. **Verify image availability:**
   ```bash
   kubectl get events
   docker pull my-nodejs-app:latest
   ```

4. **Check resource requests:**
   ```yaml
   resources:
     requests:
       memory: "64Mi"    # Reduce if needed
       cpu: "50m"        # Reduce if needed
   ```

#### Issue: Service not accessible

**Symptoms:**
- Can't access application through service
- Connection timeouts

**Solutions:**

1. **Check service configuration:**
   ```bash
   kubectl get services
   kubectl describe service nodejs-app-service
   ```

2. **Verify pod labels match service selector:**
   ```bash
   kubectl get pods --show-labels
   ```

3. **Test service internally:**
   ```bash
   kubectl exec -it <pod-name> -- curl localhost:5000
   ```

4. **Check ingress configuration:**
   ```bash
   kubectl get ingress
   kubectl describe ingress nodejs-app-ingress
   ```

### 6. Performance Issues

#### Issue: High memory usage

**Symptoms:**
- Application becomes slow
- Out of memory errors

**Solutions:**

1. **Monitor memory usage:**
   ```bash
   # Local monitoring
   top -p $(pgrep node)
   
   # Docker monitoring
   docker stats nodejs-app
   
   # Kubernetes monitoring
   kubectl top pods
   ```

2. **Check for memory leaks:**
   ```javascript
   // Add memory monitoring
   setInterval(() => {
     const used = process.memoryUsage();
     console.log('Memory usage:', used);
   }, 10000);
   ```

3. **Optimize application:**
   ```javascript
   // Limit JSON payload size
   app.use(express.json({ limit: '1mb' }));
   
   // Add compression
   const compression = require('compression');
   app.use(compression());
   ```

4. **Set container limits:**
   ```yaml
   resources:
     limits:
       memory: "512Mi"
       cpu: "500m"
   ```

#### Issue: Slow response times

**Symptoms:**
- API responses take too long
- Timeouts occur

**Solutions:**

1. **Add response time monitoring:**
   ```javascript
   const responseTime = require('response-time');
   app.use(responseTime());
   ```

2. **Check for blocking operations:**
   ```javascript
   // Use async/await properly
   app.get('/', async (req, res) => {
     try {
       const result = await someAsyncOperation();
       res.send(result);
     } catch (error) {
       res.status(500).send(error.message);
     }
   });
   ```

3. **Implement caching:**
   ```javascript
   const cache = require('memory-cache');
   
   app.get('/', (req, res) => {
     const cached = cache.get('homepage');
     if (cached) {
       return res.send(cached);
     }
     
     const response = 'Happiness is not by chance, but by choice. ';
     cache.put('homepage', response, 60000); // Cache for 1 minute
     res.send(response);
   });
   ```

### 7. Network Issues

#### Issue: Cannot connect to application

**Symptoms:**
- Connection refused errors
- Timeouts when accessing the application

**Solutions:**

1. **Check if application is listening:**
   ```bash
   netstat -tulpn | grep :5000
   ss -tulpn | grep :5000
   ```

2. **Verify firewall settings:**
   ```bash
   # Ubuntu/Debian
   sudo ufw status
   sudo ufw allow 5000
   
   # CentOS/RHEL
   sudo firewall-cmd --list-ports
   sudo firewall-cmd --add-port=5000/tcp --permanent
   sudo firewall-cmd --reload
   ```

3. **Check application binding:**
   ```javascript
   // Make sure app binds to all interfaces
   app.listen(port, '0.0.0.0', () => {
     console.log(`Server running at http://0.0.0.0:${port}`);
   });
   ```

4. **Test connectivity:**
   ```bash
   # Test from same machine
   curl http://localhost:5000
   
   # Test from different machine
   curl http://<server-ip>:5000
   
   # Test with telnet
   telnet <server-ip> 5000
   ```

## Debugging Tools and Techniques

### 1. Application Debugging

#### Enable Debug Mode

```bash
# Set debug environment
DEBUG=* npm start

# Node.js inspector
node --inspect app.js

# Remote debugging
node --inspect=0.0.0.0:9229 app.js
```

#### Add Logging

```javascript
// Enhanced logging
const winston = require('winston');

const logger = winston.createLogger({
  level: 'info',
  format: winston.format.json(),
  transports: [
    new winston.transports.File({ filename: 'error.log', level: 'error' }),
    new winston.transports.File({ filename: 'combined.log' })
  ]
});

// Use logger instead of console.log
logger.info('Server starting', { port: 5000 });
```

### 2. Container Debugging

```bash
# Run container with shell access
docker run -it my-nodejs-app sh

# Execute commands in running container
docker exec -it nodejs-app sh

# Copy files from container
docker cp nodejs-app:/usr/src/app/logs ./logs

# Inspect container configuration
docker inspect nodejs-app
```

### 3. Kubernetes Debugging

```bash
# Get detailed pod information
kubectl describe pod <pod-name>

# View pod logs
kubectl logs <pod-name>
kubectl logs -f <pod-name>  # Follow logs

# Execute commands in pod
kubectl exec -it <pod-name> -- sh

# Port forward for testing
kubectl port-forward <pod-name> 5000:5000

# Debug networking
kubectl exec -it <pod-name> -- nslookup kubernetes.default
```

## Performance Monitoring

### 1. Application Metrics

```javascript
// Add basic metrics endpoint
app.get('/metrics', (req, res) => {
  const metrics = {
    uptime: process.uptime(),
    memory: process.memoryUsage(),
    cpu: process.cpuUsage(),
    timestamp: new Date().toISOString()
  };
  res.json(metrics);
});
```

### 2. System Monitoring

```bash
# Monitor system resources
htop
iostat -x 1
vmstat 1

# Monitor network
netstat -i
ss -tuln

# Monitor disk usage
df -h
du -sh /path/to/app
```

### 3. Container Monitoring

```bash
# Docker stats
docker stats --no-stream
docker stats --format "table {{.Container}}\t{{.CPUPerc}}\t{{.MemUsage}}"

# Kubernetes monitoring
kubectl top nodes
kubectl top pods
kubectl get events --sort-by=.metadata.creationTimestamp
```

## Getting Help

### 1. Log Analysis

When reporting issues, include relevant logs:

```bash
# Application logs
npm start > app.log 2>&1

# Docker logs
docker logs nodejs-app > docker.log 2>&1

# Kubernetes logs
kubectl logs <pod-name> > k8s.log
```

### 2. System Information

Provide system details:

```bash
# System info
uname -a
cat /etc/os-release

# Node.js info
node --version
npm --version

# Docker info
docker version
docker info

# Kubernetes info
kubectl version
kubectl cluster-info
```

### 3. Issue Reporting Template

When creating an issue, include:

1. **Environment Details:**
   - OS and version
   - Node.js version
   - Docker version (if applicable)
   - Kubernetes version (if applicable)

2. **Steps to Reproduce:**
   - Exact commands run
   - Configuration used
   - Expected vs actual behavior

3. **Error Messages:**
   - Complete error messages
   - Relevant log excerpts
   - Stack traces

4. **Additional Context:**
   - Recent changes made
   - Workarounds attempted
   - Related issues

## Support Resources

- **GitHub Issues**: [Create an issue](https://github.com/anushree1212/nodejs/issues)
- **Documentation**: Check other documentation files in the `docs/` directory
- **Community**: Node.js and Express.js community forums
- **Official Docs**: 
  - [Node.js Documentation](https://nodejs.org/docs/)
  - [Express.js Documentation](https://expressjs.com/)
  - [Docker Documentation](https://docs.docker.com/)
  - [Kubernetes Documentation](https://kubernetes.io/docs/)

---

*Last updated: November 2024*
