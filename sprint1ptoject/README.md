# Shopping Mall Customer Service

A comprehensive customer management system for shopping malls built with Spring Boot and PostgreSQL.

## Features

- **Customer Management**: Complete CRUD operations for customer data
- **Membership Tiers**: Bronze, Silver, Gold, Platinum, Diamond tiers with automatic upgrades
- **Loyalty Points**: Track and manage customer loyalty points
- **Advanced Search**: Search customers by multiple criteria
- **Analytics**: Customer statistics and reports
- **Validation**: Comprehensive input validation and error handling
- **PostgreSQL Integration**: Robust database connectivity

## Technology Stack

- **Backend**: Spring Boot 3.5.5
- **Database**: PostgreSQL
- **Java Version**: 21
- **Build Tool**: Maven
- **Validation**: Bean Validation (JSR-303)

## Prerequisites

1. **Java 21** or higher
2. **PostgreSQL 12+** installed and running
3. **Maven 3.6+**

## Database Setup

1. Create a PostgreSQL database:
```sql
CREATE DATABASE shopping_mall_db;
```

2. Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/shopping_mall_db
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Running the Application

1. **Clone the repository** (or use existing project)

2. **Navigate to project directory**:
```bash
cd sprint1ptoject
```

3. **Install dependencies**:
```bash
mvn clean install
```

4. **Run the application**:
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080/api/v1`

## API Endpoints

### Health Check
- `GET /api/v1/customers/health` - Check service health

### Customer CRUD Operations

#### Create Customer
```http
POST /api/v1/customers
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@email.com",
  "phoneNumber": "+1234567890",
  "dateOfBirth": "1990-05-15",
  "gender": "MALE",
  "addressLine1": "123 Main St",
  "city": "New York",
  "state": "NY",
  "postalCode": "10001",
  "country": "USA"
}
```

#### Get Customer by ID
```http
GET /api/v1/customers/{customerId}
```

#### Get Customer by Email
```http
GET /api/v1/customers/email/{email}
```

#### Get All Customers (Paginated)
```http
GET /api/v1/customers?paginated=true&page=0&size=10&sortBy=firstName&sortDirection=asc
```

#### Update Customer
```http
PUT /api/v1/customers/{customerId}
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Smith",
  "email": "john.smith@email.com"
}
```

#### Delete Customer
```http
DELETE /api/v1/customers/{customerId}
```

### Customer Status Management

#### Activate/Deactivate Customer
```http
PATCH /api/v1/customers/{customerId}/status?isActive=true
```

#### Update Loyalty Points
```http
PATCH /api/v1/customers/{customerId}/loyalty-points?points=100
```

#### Update Membership Tier
```http
PATCH /api/v1/customers/{customerId}/membership-tier?tier=GOLD
```

### Search and Filter

#### Search Customers
```http
GET /api/v1/customers/search?firstName=John&city=New York&membershipTier=GOLD&page=0&size=10
```

#### Search by Name
```http
GET /api/v1/customers/search/name/{name}
```

#### Get Customers by City
```http
GET /api/v1/customers/city/{city}
```

#### Get Customers by Membership Tier
```http
GET /api/v1/customers/membership-tier/{tier}
```

### Analytics and Statistics

#### Get Customer Counts
```http
GET /api/v1/customers/statistics/counts
```
Returns:
```json
{
  "total": 1000,
  "active": 950,
  "inactive": 50
}
```

#### Get Membership Tier Distribution
```http
GET /api/v1/customers/statistics/membership-tiers
```

#### Get Top Customers by Loyalty Points
```http
GET /api/v1/customers/top-customers?page=0&size=10
```

## Data Models

### Customer Entity Fields

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| customerId | Long | Auto | Primary key |
| firstName | String | Yes | Customer's first name (2-50 chars) |
| lastName | String | Yes | Customer's last name (2-50 chars) |
| email | String | Yes | Unique email address |
| phoneNumber | String | No | Phone number with validation |
| dateOfBirth | LocalDate | No | Date of birth |
| gender | Enum | No | MALE, FEMALE, OTHER, PREFER_NOT_TO_SAY |
| addressLine1 | String | No | Primary address line |
| addressLine2 | String | No | Secondary address line |
| city | String | No | City name |
| state | String | No | State/Province |
| postalCode | String | No | Postal/ZIP code |
| country | String | No | Country name |
| membershipTier | Enum | No | BRONZE, SILVER, GOLD, PLATINUM, DIAMOND |
| loyaltyPoints | Integer | No | Customer loyalty points (default: 0) |
| isActive | Boolean | No | Customer status (default: true) |
| createdAt | LocalDateTime | Auto | Creation timestamp |
| updatedAt | LocalDateTime | Auto | Last update timestamp |

### Membership Tier Upgrade Rules

- **BRONZE**: 0-499 points (default)
- **SILVER**: 500-1999 points
- **GOLD**: 2000-4999 points
- **PLATINUM**: 5000-9999 points
- **DIAMOND**: 10000+ points

Tiers are automatically upgraded when loyalty points are added.

## Error Handling

The API provides comprehensive error responses:

### Validation Errors (400)
```json
{
  "timestamp": "2025-01-09T12:00:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Request validation failed with 2 error(s)",
  "path": "uri=/api/v1/customers",
  "fieldErrors": {
    "firstName": "First name is required",
    "email": "Please provide a valid email address"
  }
}
```

### Not Found Errors (404)
```json
{
  "timestamp": "2025-01-09T12:00:00",
  "status": 404,
  "error": "Customer Not Found",
  "message": "Customer not found with ID: 123",
  "path": "uri=/api/v1/customers/123"
}
```

### Duplicate Resource Errors (409)
```json
{
  "timestamp": "2025-01-09T12:00:00",
  "status": 409,
  "error": "Customer Already Exists",
  "message": "Customer already exists with email: john@example.com",
  "path": "uri=/api/v1/customers"
}
```

## Testing

You can test the API using tools like:
- **Postman**: Import the endpoints and test
- **curl**: Command-line testing
- **Swagger UI**: (if integrated)

### Example curl Commands

Create a customer:
```bash
curl -X POST http://localhost:8080/api/v1/customers \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "phoneNumber": "+1234567890"
  }'
```

Get all customers:
```bash
curl -X GET http://localhost:8080/api/v1/customers
```

## Configuration

### Application Properties
Key configuration options in `application.properties`:

```properties
# Application Name
spring.application.name=shopping-mall-customer-service

# Database Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/shopping_mall_db
spring.datasource.username=postgres
spring.datasource.password=your_password

# JPA Configuration
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Server Configuration
server.port=8080
server.servlet.context-path=/api/v1
```

## Development Notes

1. **Auto-generated IDs**: Customer IDs are auto-generated using PostgreSQL sequences
2. **Timestamps**: Created/updated timestamps are automatically managed
3. **Validation**: Input validation is handled at the DTO level
4. **Transaction Management**: Service methods are transactional
5. **Exception Handling**: Global exception handler provides consistent error responses

## Future Enhancements

- **Authentication & Authorization**: Add security layers
- **API Documentation**: Integrate Swagger/OpenAPI
- **Caching**: Add Redis for performance
- **Audit Logging**: Track all customer changes
- **Bulk Operations**: Enhanced bulk import/export features
- **Email Integration**: Customer communication features

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.

## Support

For support and questions, please contact the development team.
