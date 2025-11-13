# Node.js Backend Application

A simple yet robust Node.js backend application built with Express.js, featuring Docker containerization, CI/CD pipelines, and Kubernetes deployment capabilities.

## 🚀 Features

- **Express.js Framework**: Lightweight and fast web application framework
- **Docker Support**: Containerized application for consistent deployments
- **CI/CD Pipelines**: Automated builds and deployments with Jenkins and GitHub Actions
- **Kubernetes Ready**: Production-ready Kubernetes deployment configuration
- **Development Tools**: Hot-reload development environment with nodemon

## 📋 Prerequisites

Before running this application, make sure you have the following installed:

- [Node.js](https://nodejs.org/) (v14 or higher)
- [npm](https://www.npmjs.com/) (comes with Node.js)
- [Docker](https://www.docker.com/) (optional, for containerized deployment)
- [Git](https://git-scm.com/)

## 🏃‍♂️ Quick Start

### Local Development

1. **Clone the repository**
   ```bash
   git clone https://github.com/anushree1212/nodejs.git
   cd nodejs
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Start the development server**
   ```bash
   npm start
   ```

4. **Access the application**
   Open your browser and navigate to `http://localhost:5000`

### Using Docker

1. **Build the Docker image**
   ```bash
   docker build -t my-nodejs-app .
   ```

2. **Run the container**
   ```bash
   docker run -d -p 5000:5000 --name nodejs-app my-nodejs-app
   ```

3. **Access the application**
   Open your browser and navigate to `http://localhost:5000`

## 🛠️ Available Scripts

- `npm start` - Start the development server with nodemon (auto-restart on changes)
- `npm test` - Run tests (currently not implemented)

## 📚 API Documentation

The application currently provides the following endpoint:

### GET /
Returns a motivational message.

**Response:**
```
Happiness is not by chance, but by choice.
```

For detailed API documentation, see [API.md](docs/API.md).

## 🏗️ Architecture

This application follows a simple but scalable architecture:

- **Express.js Server**: Handles HTTP requests and responses
- **Docker Container**: Provides consistent runtime environment
- **CI/CD Pipelines**: Automated testing, building, and deployment
- **Kubernetes Deployment**: Scalable container orchestration

For detailed architecture information, see [ARCHITECTURE.md](docs/ARCHITECTURE.md).

## 🚀 Deployment

The application supports multiple deployment methods:

- **Local Development**: Direct Node.js execution
- **Docker**: Containerized deployment
- **Kubernetes**: Orchestrated container deployment
- **CI/CD**: Automated deployment via Jenkins or GitHub Actions

For detailed deployment instructions, see [DEPLOYMENT.md](docs/DEPLOYMENT.md).

## 🔧 Development

For information about setting up the development environment, coding standards, and contribution guidelines, see [DEVELOPMENT.md](docs/DEVELOPMENT.md).

## 📖 Documentation

- [API Documentation](docs/API.md) - Detailed API endpoint documentation
- [Docker Guide](docs/DOCKER.md) - Docker usage and container management
- [CI/CD Guide](docs/CICD.md) - Jenkins and GitHub Actions pipeline documentation
- [Development Guide](docs/DEVELOPMENT.md) - Development workflow and guidelines
- [Deployment Guide](docs/DEPLOYMENT.md) - Deployment procedures and configurations
- [Architecture Overview](docs/ARCHITECTURE.md) - System design and component relationships
- [Troubleshooting](docs/TROUBLESHOOTING.md) - Common issues and solutions

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the ISC License.

## 📞 Support

If you encounter any issues or have questions, please:

1. Check the [Troubleshooting Guide](docs/TROUBLESHOOTING.md)
2. Search existing [GitHub Issues](https://github.com/anushree1212/nodejs/issues)
3. Create a new issue if your problem isn't already documented

---

**Happy coding! 🎉**
