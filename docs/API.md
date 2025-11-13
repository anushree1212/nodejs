# API Documentation

This document provides detailed information about the API endpoints available in the Node.js backend application.

## Base URL

```
http://localhost:5000
```

## Authentication

Currently, this API does not require authentication. All endpoints are publicly accessible.

## Content Type

The API accepts and returns data in the following formats:
- **Request**: `application/json`
- **Response**: `text/html` or `application/json`

## Endpoints

### GET /

Returns a motivational message to brighten your day.

#### Request

```http
GET / HTTP/1.1
Host: localhost:5000
```

#### Response

**Status Code:** `200 OK`

**Content-Type:** `text/html`

**Body:**
```
Happiness is not by chance, but by choice.
```

#### Example

**cURL:**
```bash
curl -X GET http://localhost:5000/
```

**JavaScript (fetch):**
```javascript
fetch('http://localhost:5000/')
  .then(response => response.text())
  .then(data => console.log(data));
```

**Python (requests):**
```python
import requests

response = requests.get('http://localhost:5000/')
print(response.text)
```

## Error Handling

### Standard Error Response

When an error occurs, the API returns an error response with the following structure:

```json
{
  "error": {
    "code": "ERROR_CODE",
    "message": "Human readable error message",
    "details": "Additional error details (optional)"
  }
}
```

### Common HTTP Status Codes

| Status Code | Description |
|-------------|-------------|
| 200 | OK - Request successful |
| 400 | Bad Request - Invalid request format |
| 404 | Not Found - Endpoint not found |
| 500 | Internal Server Error - Server error |

### Error Examples

#### 404 Not Found
```http
GET /nonexistent HTTP/1.1
Host: localhost:5000
```

**Response:**
```html
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="utf-8">
    <title>Error</title>
</head>
<body>
    <pre>Cannot GET /nonexistent</pre>
</body>
</html>
```

## Rate Limiting

Currently, there are no rate limiting restrictions on the API endpoints.

## CORS

Cross-Origin Resource Sharing (CORS) is not explicitly configured. The default Express.js CORS policy applies.

## API Versioning

This API does not currently implement versioning. All endpoints are available at the base URL without version prefixes.

## Future Endpoints

As the application grows, additional endpoints may be added. This documentation will be updated accordingly. Potential future endpoints might include:

- `POST /messages` - Create custom messages
- `GET /messages/:id` - Retrieve specific messages
- `PUT /messages/:id` - Update messages
- `DELETE /messages/:id` - Delete messages
- `GET /health` - Health check endpoint

## Testing the API

### Using cURL

Test the main endpoint:
```bash
curl -v http://localhost:5000/
```

### Using Postman

1. Create a new GET request
2. Set URL to `http://localhost:5000/`
3. Send the request
4. Verify you receive the motivational message

### Using Browser

Simply navigate to `http://localhost:5000/` in your web browser.

## Development Notes

- The application uses Express.js middleware to parse JSON requests
- All responses are currently plain text
- The server runs on port 5000 by default
- Hot-reload is enabled in development mode using nodemon

## Support

For API-related questions or issues:

1. Check the main [README.md](../README.md) for general setup instructions
2. Review the [Troubleshooting Guide](TROUBLESHOOTING.md) for common issues
3. Create an issue on the [GitHub repository](https://github.com/anushree1212/nodejs/issues)

---

*Last updated: November 2024*
