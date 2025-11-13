# Development Guide

This guide covers the development workflow, coding standards, and best practices for contributing to the Node.js backend application.

## Development Environment Setup

### Prerequisites

Ensure you have the following installed on your development machine:

- **Node.js** (v14 or higher) - [Download](https://nodejs.org/)
- **npm** (comes with Node.js) or **yarn**
- **Git** - [Download](https://git-scm.com/)
- **Docker** (optional) - [Download](https://www.docker.com/)
- **Code Editor** (VS Code recommended)

### Initial Setup

1. **Clone the Repository**
   ```bash
   git clone https://github.com/anushree1212/nodejs.git
   cd nodejs
   ```

2. **Install Dependencies**
   ```bash
   npm install
   ```

3. **Verify Installation**
   ```bash
   npm start
   ```
   The application should start on `http://localhost:5000`

### Development Tools

#### Recommended VS Code Extensions

- **Node.js Extension Pack** - Essential Node.js tools
- **ESLint** - JavaScript linting
- **Prettier** - Code formatting
- **GitLens** - Enhanced Git capabilities
- **Docker** - Docker container management
- **REST Client** - API testing

#### Package Scripts

The following npm scripts are available:

```json
{
  "scripts": {
    "start": "nodemon app.js",
    "test": "echo \"Error: no test specified\" && exit 1"
  }
}
```

- `npm start` - Start development server with hot-reload
- `npm test` - Run tests (to be implemented)

## Project Structure

```
nodejs/
├── .github/
│   └── workflows/
│       └── ci.yml          # GitHub Actions workflow
├── docs/                   # Documentation files
│   ├── API.md
│   ├── DOCKER.md
│   ├── CICD.md
│   └── ...
├── node_modules/           # Dependencies (auto-generated)
├── app.js                  # Main application file
├── package.json            # Project configuration
├── package-lock.json       # Dependency lock file
├── Dockerfile              # Docker configuration
├── Jenkinsfile            # Jenkins pipeline configuration
└── README.md              # Project overview
```

### File Descriptions

- **app.js** - Main Express.js application entry point
- **package.json** - Project metadata and dependencies
- **Dockerfile** - Container configuration for deployment
- **Jenkinsfile** - Jenkins CI/CD pipeline definition
- **.github/workflows/ci.yml** - GitHub Actions workflow

## Coding Standards

### JavaScript Style Guide

Follow these coding standards for consistency:

#### 1. Code Formatting

- Use **2 spaces** for indentation
- Use **single quotes** for strings
- Add **semicolons** at the end of statements
- Keep line length under **100 characters**

```javascript
// Good
const express = require('express');
const app = express();
const port = 5000;

// Bad
const express=require("express")
const app=express()
const port=5000
```

#### 2. Naming Conventions

- Use **camelCase** for variables and functions
- Use **PascalCase** for classes and constructors
- Use **UPPER_SNAKE_CASE** for constants
- Use descriptive names

```javascript
// Good
const serverPort = 5000;
const MAX_RETRY_ATTEMPTS = 3;

function handleUserRequest() {
  // implementation
}

// Bad
const p = 5000;
const max = 3;

function handle() {
  // implementation
}
```

#### 3. Function Structure

- Keep functions small and focused
- Use arrow functions for callbacks
- Add proper error handling

```javascript
// Good
const processRequest = (req, res) => {
  try {
    const result = handleBusinessLogic(req.body);
    res.json({ success: true, data: result });
  } catch (error) {
    res.status(500).json({ error: error.message });
  }
};

// Bad
const processRequest = function(req, res) {
  const result = handleBusinessLogic(req.body);
  res.json({ success: true, data: result });
};
```

### Express.js Best Practices

#### 1. Middleware Organization

```javascript
// Security middleware first
app.use(helmet());
app.use(cors());

// Body parsing middleware
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true }));

// Custom middleware
app.use(requestLogger);

// Routes
app.use('/api/v1', apiRoutes);

// Error handling middleware (last)
app.use(errorHandler);
```

#### 2. Route Organization

```javascript
// Separate routes into modules
const userRoutes = require('./routes/users');
const authRoutes = require('./routes/auth');

app.use('/api/users', userRoutes);
app.use('/api/auth', authRoutes);
```

#### 3. Error Handling

```javascript
// Centralized error handling
const errorHandler = (err, req, res, next) => {
  console.error(err.stack);
  
  const statusCode = err.statusCode || 500;
  const message = err.message || 'Internal Server Error';
  
  res.status(statusCode).json({
    error: {
      message,
      ...(process.env.NODE_ENV === 'development' && { stack: err.stack })
    }
  });
};
```

## Development Workflow

### Git Workflow

1. **Create Feature Branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

2. **Make Changes**
   - Write code following the coding standards
   - Add tests for new functionality
   - Update documentation if needed

3. **Commit Changes**
   ```bash
   git add .
   git commit -m "feat: add user authentication endpoint"
   ```

4. **Push and Create PR**
   ```bash
   git push origin feature/your-feature-name
   ```
   Then create a Pull Request on GitHub

### Commit Message Convention

Use conventional commit messages:

- `feat:` - New feature
- `fix:` - Bug fix
- `docs:` - Documentation changes
- `style:` - Code style changes (formatting, etc.)
- `refactor:` - Code refactoring
- `test:` - Adding or updating tests
- `chore:` - Maintenance tasks

Examples:
```
feat: add user registration endpoint
fix: resolve memory leak in request handler
docs: update API documentation
test: add unit tests for auth middleware
```

### Branch Naming

Use descriptive branch names:

- `feature/user-authentication`
- `fix/memory-leak-issue`
- `docs/api-documentation`
- `refactor/error-handling`

## Testing

### Testing Framework Setup

Currently, the project doesn't have tests implemented. Here's how to set up testing:

1. **Install Testing Dependencies**
   ```bash
   npm install --save-dev jest supertest
   ```

2. **Update package.json**
   ```json
   {
     "scripts": {
       "test": "jest",
       "test:watch": "jest --watch",
       "test:coverage": "jest --coverage"
     }
   }
   ```

3. **Create Test Files**
   ```
   tests/
   ├── app.test.js
   ├── routes/
   │   └── api.test.js
   └── utils/
       └── helpers.test.js
   ```

### Example Test

```javascript
// tests/app.test.js
const request = require('supertest');
const app = require('../app');

describe('GET /', () => {
  it('should return motivational message', async () => {
    const response = await request(app)
      .get('/')
      .expect(200);
    
    expect(response.text).toBe('Happiness is not by chance, but by choice. ');
  });
});
```

### Running Tests

```bash
# Run all tests
npm test

# Run tests in watch mode
npm run test:watch

# Run tests with coverage
npm run test:coverage
```

## Debugging

### Local Debugging

1. **Using Node.js Debugger**
   ```bash
   node --inspect app.js
   ```

2. **Using VS Code Debugger**
   Create `.vscode/launch.json`:
   ```json
   {
     "version": "0.2.0",
     "configurations": [
       {
         "name": "Launch Program",
         "program": "${workspaceFolder}/app.js",
         "request": "launch",
         "skipFiles": ["<node_internals>/**"],
         "type": "pwa-node"
       }
     ]
   }
   ```

3. **Using Console Logging**
   ```javascript
   console.log('Debug info:', { variable, anotherVariable });
   console.error('Error occurred:', error);
   ```

### Docker Debugging

```bash
# Run container with debug port exposed
docker run -d -p 5000:5000 -p 9229:9229 --name nodejs-debug my-nodejs-app

# View container logs
docker logs -f nodejs-debug

# Execute commands in container
docker exec -it nodejs-debug sh
```

## Environment Configuration

### Environment Variables

Create `.env` file for local development:

```env
NODE_ENV=development
PORT=5000
LOG_LEVEL=debug
```

### Loading Environment Variables

```javascript
// Load environment variables
require('dotenv').config();

const port = process.env.PORT || 5000;
const nodeEnv = process.env.NODE_ENV || 'development';
```

## Performance Optimization

### Best Practices

1. **Use Compression**
   ```javascript
   const compression = require('compression');
   app.use(compression());
   ```

2. **Implement Caching**
   ```javascript
   const cache = require('memory-cache');
   
   const cacheMiddleware = (duration) => {
     return (req, res, next) => {
       const key = '__express__' + req.originalUrl || req.url;
       const cachedBody = cache.get(key);
       
       if (cachedBody) {
         res.send(cachedBody);
         return;
       }
       
       res.sendResponse = res.send;
       res.send = (body) => {
         cache.put(key, body, duration * 1000);
         res.sendResponse(body);
       };
       
       next();
     };
   };
   ```

3. **Monitor Performance**
   ```javascript
   const responseTime = require('response-time');
   app.use(responseTime());
   ```

## Security Considerations

### Security Middleware

```javascript
const helmet = require('helmet');
const rateLimit = require('express-rate-limit');

// Security headers
app.use(helmet());

// Rate limiting
const limiter = rateLimit({
  windowMs: 15 * 60 * 1000, // 15 minutes
  max: 100 // limit each IP to 100 requests per windowMs
});
app.use(limiter);
```

### Input Validation

```javascript
const { body, validationResult } = require('express-validator');

const validateInput = [
  body('email').isEmail(),
  body('password').isLength({ min: 6 }),
  (req, res, next) => {
    const errors = validationResult(req);
    if (!errors.isEmpty()) {
      return res.status(400).json({ errors: errors.array() });
    }
    next();
  }
];
```

## Contributing Guidelines

### Before Contributing

1. Check existing issues and PRs
2. Create an issue for new features
3. Follow the coding standards
4. Add tests for new functionality
5. Update documentation

### Pull Request Process

1. **Fork the Repository**
2. **Create Feature Branch**
3. **Make Changes**
4. **Add Tests**
5. **Update Documentation**
6. **Submit Pull Request**

### PR Requirements

- [ ] Code follows style guidelines
- [ ] Tests pass
- [ ] Documentation updated
- [ ] No merge conflicts
- [ ] Descriptive PR title and description

## Troubleshooting

### Common Development Issues

1. **Port Already in Use**
   ```bash
   # Find process using port 5000
   lsof -i :5000
   
   # Kill process
   kill -9 <PID>
   ```

2. **Module Not Found**
   ```bash
   # Clear npm cache
   npm cache clean --force
   
   # Reinstall dependencies
   rm -rf node_modules package-lock.json
   npm install
   ```

3. **Permission Issues**
   ```bash
   # Fix npm permissions
   sudo chown -R $(whoami) ~/.npm
   ```

### Getting Help

1. Check the [Troubleshooting Guide](TROUBLESHOOTING.md)
2. Search existing GitHub issues
3. Create a new issue with:
   - Clear description of the problem
   - Steps to reproduce
   - Expected vs actual behavior
   - Environment details

## Resources

### Documentation

- [Node.js Documentation](https://nodejs.org/docs/)
- [Express.js Guide](https://expressjs.com/en/guide/)
- [npm Documentation](https://docs.npmjs.com/)

### Tools

- [Postman](https://www.postman.com/) - API testing
- [Insomnia](https://insomnia.rest/) - API client
- [MongoDB Compass](https://www.mongodb.com/products/compass) - Database GUI

### Learning Resources

- [Node.js Best Practices](https://github.com/goldbergyoni/nodebestpractices)
- [Express.js Security Best Practices](https://expressjs.com/en/advanced/best-practice-security.html)
- [JavaScript Style Guide](https://github.com/airbnb/javascript)

---

*Last updated: November 2024*
