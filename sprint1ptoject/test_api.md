# API Testing Guide

## Test Database Connection

### 1. Health Check
```http
GET http://localhost:8080/api/v1/customers/health
```

Expected Response:
```json
{
  "status": "UP",
  "service": "Customer Service",
  "version": "1.0.0"
}
```

### 2. Create a Test Customer
```http
POST http://localhost:8080/api/v1/customers
Content-Type: application/json

{
  "firstName": "Test",
  "lastName": "Customer",
  "email": "test@example.com",
  "phoneNumber": "+1234567890",
  "city": "Mumbai",
  "state": "Maharashtra",
  "country": "India"
}
```

### 3. Get All Customers
```http
GET http://localhost:8080/api/v1/customers
```

### 4. Get Customer Statistics
```http
GET http://localhost:8080/api/v1/customers/statistics/counts
```

## Using Postman:
1. Download Postman from https://www.postman.com/
2. Create a new request
3. Set method to POST
4. URL: `http://localhost:8080/api/v1/customers`
5. Headers: `Content-Type: application/json`
6. Body: Raw JSON (copy the customer JSON above)
7. Send request

## Using curl (if available):
```bash
curl -X GET http://localhost:8080/api/v1/customers/health
```
