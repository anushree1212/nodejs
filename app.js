// app.js
require('dotenv').config();
const express = require('express');
const connectDB = require('./config/database');

// Import routes
const userRoutes = require('./routes/users');
const productRoutes = require('./routes/products');

const app = express();
const port = process.env.PORT || 5000;

// Connect to MongoDB
connectDB();

// Middleware
app.use(express.json({ limit: '10mb' })); // Parse JSON bodies
app.use(express.urlencoded({ extended: true })); // Parse URL-encoded bodies

// CORS middleware (for frontend integration)
app.use((req, res, next) => {
  res.header('Access-Control-Allow-Origin', '*');
  res.header('Access-Control-Allow-Methods', 'GET, POST, PUT, PATCH, DELETE, OPTIONS');
  res.header('Access-Control-Allow-Headers', 'Origin, X-Requested-With, Content-Type, Accept, Authorization');
  
  if (req.method === 'OPTIONS') {
    res.sendStatus(200);
  } else {
    next();
  }
});

// Request logging middleware
app.use((req, res, next) => {
  console.log(`${new Date().toISOString()} - ${req.method} ${req.path}`);
  next();
});

// Routes
app.get('/', (req, res) => {
  res.json({
    success: true,
    message: 'Welcome to the Node.js API! 🚀',
    version: '1.0.0',
    endpoints: {
      users: '/users',
      products: '/products',
      health: '/health'
    },
    documentation: {
      users: {
        'GET /users': 'Get all users with pagination and filtering',
        'GET /users/:id': 'Get user by ID',
        'POST /users': 'Create new user',
        'PUT /users/:id': 'Update user',
        'DELETE /users/:id': 'Delete user'
      },
      products: {
        'GET /products': 'Get all products with pagination and filtering',
        'GET /products/categories': 'Get all product categories',
        'GET /products/search': 'Search products by text',
        'GET /products/:id': 'Get product by ID',
        'POST /products': 'Create new product',
        'PUT /products/:id': 'Update product',
        'PATCH /products/:id/stock': 'Update product stock',
        'DELETE /products/:id': 'Delete product'
      }
    }
  });
});

// Health check endpoint
app.get('/health', (req, res) => {
  res.json({
    success: true,
    message: 'Server is healthy! ✅',
    timestamp: new Date().toISOString(),
    uptime: process.uptime(),
    environment: process.env.NODE_ENV || 'development'
  });
});

// API Routes
app.use('/users', userRoutes);
app.use('/products', productRoutes);

// 404 handler
app.use('*', (req, res) => {
  res.status(404).json({
    success: false,
    message: 'Route not found',
    path: req.originalUrl
  });
});

// Global error handler
app.use((error, req, res, next) => {
  console.error('❌ Global Error:', error);
  
  res.status(error.status || 500).json({
    success: false,
    message: error.message || 'Internal server error',
    ...(process.env.NODE_ENV === 'development' && { stack: error.stack })
  });
});

// Server listening
app.listen(port, () => {
  console.log(`🚀 Server running at http://localhost:${port}`);
  console.log(`📚 API Documentation available at http://localhost:${port}`);
  console.log(`❤️ Health check at http://localhost:${port}/health`);
});
