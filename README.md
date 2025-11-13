# Node.js REST API with Express & MongoDB

A complete Node.js REST API built with Express.js and MongoDB, featuring user and product management with comprehensive CRUD operations.

## 🚀 Features

- **Express.js Server** with middleware support
- **MongoDB Integration** using Mongoose ODM
- **RESTful API Design** with proper HTTP status codes
- **Data Validation** with Mongoose schemas
- **Error Handling** with detailed error messages
- **Pagination & Filtering** for efficient data retrieval
- **Search Functionality** for products
- **CORS Support** for frontend integration
- **Environment Configuration** with dotenv
- **Request Logging** for debugging
- **Health Check Endpoint** for monitoring

## 📋 Prerequisites

- Node.js (v14 or higher)
- MongoDB (local installation or MongoDB Atlas)
- npm or yarn package manager

## 🛠️ Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd nodejs-api
   ```

2. **Install dependencies**
   ```bash
   npm install
   ```

3. **Environment Setup**
   
   Create a `.env` file in the root directory:
   ```env
   # MongoDB Connection String
   MONGODB_URI=mongodb://localhost:27017/nodejs_app
   
   # Server Port
   PORT=5000
   
   # Node Environment
   NODE_ENV=development
   ```

4. **Start MongoDB**
   
   Make sure MongoDB is running on your system:
   ```bash
   # For local MongoDB installation
   mongod
   
   # Or use MongoDB Atlas cloud connection
   ```

## 🚀 Usage

### Development Mode
```bash
npm start
```

The server will run on `http://localhost:5000` with auto-restart on file changes.

### Production Mode
```bash
NODE_ENV=production node app.js
```

## 📚 API Documentation

### Base URL
```
http://localhost:5000
```

### Health Check
- **GET** `/health` - Server health status

### Users API (`/users`)

| Method | Endpoint | Description | Query Parameters |
|--------|----------|-------------|------------------|
| GET | `/users` | Get all users | `page`, `limit`, `name`, `email`, `isActive` |
| GET | `/users/:id` | Get user by ID | - |
| POST | `/users` | Create new user | - |
| PUT | `/users/:id` | Update user | - |
| DELETE | `/users/:id` | Delete user | - |

#### User Schema
```json
{
  "name": "string (required, 2-50 chars)",
  "email": "string (required, unique, valid email)",
  "age": "number (0-120)",
  "phone": "string (valid phone format)",
  "address": {
    "street": "string",
    "city": "string",
    "state": "string",
    "zipCode": "string",
    "country": "string"
  },
  "isActive": "boolean (default: true)"
}
```

#### Example User Requests

**Create User:**
```bash
curl -X POST http://localhost:5000/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Doe",
    "email": "john@example.com",
    "age": 30,
    "phone": "+1-555-0123",
    "address": {
      "street": "123 Main St",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001",
      "country": "USA"
    }
  }'
```

**Get Users with Filtering:**
```bash
curl "http://localhost:5000/users?page=1&limit=5&name=john&isActive=true"
```

### Products API (`/products`)

| Method | Endpoint | Description | Query Parameters |
|--------|----------|-------------|------------------|
| GET | `/products` | Get all products | `page`, `limit`, `name`, `category`, `minPrice`, `maxPrice`, `brand`, `isActive`, `sortBy`, `sortOrder` |
| GET | `/products/categories` | Get all categories | - |
| GET | `/products/search` | Search products | `q`, `page`, `limit` |
| GET | `/products/:id` | Get product by ID | - |
| POST | `/products` | Create new product | - |
| PUT | `/products/:id` | Update product | - |
| PATCH | `/products/:id/stock` | Update stock only | - |
| DELETE | `/products/:id` | Delete product | - |

#### Product Schema
```json
{
  "name": "string (required, 2-100 chars)",
  "description": "string (max 500 chars)",
  "price": "number (required, >= 0)",
  "category": "string (required, enum values)",
  "brand": "string (max 50 chars)",
  "sku": "string (required, unique, uppercase)",
  "stock": "number (required, >= 0, default: 0)",
  "images": ["string array"],
  "specifications": {
    "weight": "number",
    "dimensions": {
      "length": "number",
      "width": "number",
      "height": "number"
    },
    "color": "string",
    "material": "string"
  },
  "isActive": "boolean (default: true)",
  "tags": ["string array (lowercase)"]
}
```

#### Available Categories
- Electronics
- Clothing
- Books
- Home & Garden
- Sports
- Toys
- Food
- Other

#### Example Product Requests

**Create Product:**
```bash
curl -X POST http://localhost:5000/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "iPhone 15 Pro",
    "description": "Latest iPhone with advanced features",
    "price": 999.99,
    "category": "Electronics",
    "brand": "Apple",
    "sku": "IPH15PRO001",
    "stock": 50,
    "specifications": {
      "weight": 0.221,
      "color": "Space Black",
      "material": "Titanium"
    },
    "tags": ["smartphone", "apple", "premium"]
  }'
```

**Search Products:**
```bash
curl "http://localhost:5000/products/search?q=iphone&page=1&limit=10"
```

**Filter Products:**
```bash
curl "http://localhost:5000/products?category=Electronics&minPrice=500&maxPrice=1500&sortBy=price&sortOrder=asc"
```

## 🏗️ Project Structure

```
.
├── app.js                 # Main application file
├── config/
│   └── database.js        # MongoDB connection configuration
├── models/
│   ├── User.js           # User schema and model
│   └── Product.js        # Product schema and model
├── routes/
│   ├── users.js          # User routes and controllers
│   └── products.js       # Product routes and controllers
├── .env                  # Environment variables
├── package.json          # Dependencies and scripts
└── README.md            # Project documentation
```

## 🔧 Dependencies

### Production Dependencies
- **express**: Web framework for Node.js
- **mongoose**: MongoDB ODM for Node.js
- **dotenv**: Environment variable loader

### Development Dependencies
- **nodemon**: Development tool for auto-restarting server

## 🚦 Response Format

All API responses follow a consistent format:

### Success Response
```json
{
  "success": true,
  "message": "Operation completed successfully",
  "data": { /* response data */ },
  "pagination": { /* pagination info (for list endpoints) */ }
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error description",
  "error": "Detailed error message",
  "errors": ["Array of validation errors (if applicable)"]
}
```

## 🔍 Testing the API

You can test the API using:

1. **cURL** (examples provided above)
2. **Postman** - Import the endpoints and test interactively
3. **Thunder Client** (VS Code extension)
4. **Insomnia** - REST client

## 🚀 Deployment

### Environment Variables for Production
```env
MONGODB_URI=mongodb+srv://username:password@cluster.mongodb.net/database
PORT=3000
NODE_ENV=production
```

### Docker Deployment (Optional)
```dockerfile
FROM node:18-alpine
WORKDIR /app
COPY package*.json ./
RUN npm ci --only=production
COPY . .
EXPOSE 3000
CMD ["node", "app.js"]
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the ISC License.

## 🆘 Troubleshooting

### Common Issues

1. **MongoDB Connection Error**
   - Ensure MongoDB is running
   - Check connection string in `.env`
   - Verify network connectivity

2. **Port Already in Use**
   - Change PORT in `.env` file
   - Kill existing process: `lsof -ti:5000 | xargs kill -9`

3. **Validation Errors**
   - Check required fields in request body
   - Ensure data types match schema requirements

## 📞 Support

For support and questions, please open an issue in the repository.

