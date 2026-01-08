# Bakery Backend Application - Launch Guide

## 📋 Description
Spring Boot application for bakery management with features:
- Authentication and authorization (JWT)
- Product management
- Order management
- Multi-country support
- H2 in-memory database

## 🛠 Technologies
- **Java**: 17
- **Spring Boot**: 4.0.0
- **Database**: H2 (in-memory)
- **Security**: JWT tokens
- **ORM**: Hibernate/JPA
- **API Documentation**: Swagger/OpenAPI

## ⚙️ Prerequisites

### 1. Java Development Kit (JDK) 17
Check Java installation:
```powershell
java -version
```

Should output something like:
```
java version "17.x.x"
Java(TM) SE Runtime Environment
```

If Java is not installed, download JDK 17:
- Oracle JDK: https://www.oracle.com/java/technologies/downloads/#java17
- OpenJDK: https://adoptium.net/

### 2. Apache Maven
Check Maven installation:
```powershell
mvn -version
```

If Maven is not installed, download from https://maven.apache.org/download.cgi

### 3. Environment Variables Setup
Make sure `JAVA_HOME` points to JDK 17:
```powershell
$env:JAVA_HOME
```

## 🚀 Running the Application

### Method 1: Using Maven (Recommended for development)

1. Navigate to the project directory:
```powershell
cd D:\Team_2_teamwork\webapplication-main
```

2. Install dependencies and build the project:
```powershell
mvn clean install -DskipTests
```

3. Run the application:
```powershell
java -jar target\webapplication-main-0.0.1-SNAPSHOT.jar
```

**IMPORTANT:** Copy the command WITHOUT markdown symbols (```). Just copy:
```
java -jar target\webapplication-main-0.0.1-SNAPSHOT.jar
```

### Method 2: Quick Start (single command)

```powershell
cd D:\Team_2_teamwork\webapplication-main; mvn clean install -DskipTests; java -jar target\webapplication-main-0.0.1-SNAPSHOT.jar
```

## ✅ Verifying Successful Launch

After launch you should see:
```
  .   ____          _            __ _ _
 /\\ / ___'_ __ _ _(_)_ __  __ _ \ \ \ \
( ( )\___ | '_ | '_| | '_ \/ _` | \ \ \ \
 \\/  ___)| |_)| | | | | || (_| |  ) ) ) )
  '  |____| .__|_| |_|_| |_\__, | / / / /
 =========|_|==============|___/=/_/_/_/

Started WebapplicationMainApplication in X.XXX seconds
```

Application will be available at: **http://localhost:8080**

## 📡 API Endpoints

### Swagger UI (API Documentation)
```
http://localhost:8080/swagger-ui/index.html
```

### H2 Database Console
```
http://localhost:8080/h2-console
```
**Connection parameters:**
- JDBC URL: `jdbc:h2:mem:bakerydb`
- Username: `sa`
- Password: (leave empty)

### Main endpoints

#### Authentication
- POST `/api/auth/register` - Register a new user
- POST `/api/auth/login` - Login (obtain JWT token)
- POST `/api/auth/refresh` - Refresh token

#### Products
- GET `/api/products` - Get all products (with price localization)
- GET `/api/products/{id}` - Get product by ID
- POST `/api/products` - Create new product (Admin)
- PUT `/api/products/{id}` - Update product (Admin)
- DELETE `/api/products/{id}` - Delete product (Admin)

**Detailed documentation:** [API_PRODUCTS.md](./API_PRODUCTS.md)

#### Countries
- GET `/api/countries` - Get all countries

## 🌍 Price Localization

The system supports automatic price localization by country:

**Request header:**
```
X-Country-Code: UZB  (Uzbekistan - UZS)
X-Country-Code: KZT  (Kazakhstan - KZT)
X-Country-Code: USA  (USA - USD)
X-Country-Code: BASE (Base prices in USD)
```

**Example:**
```bash
curl -X GET http://localhost:8080/api/products \
  -H "X-Country-Code: UZB"
```

Prices are automatically converted considering:
- Exchange rates
- Country VAT
- Local currency

## 🔧 Configuration

### Main settings (application.properties)

```properties
# Server port
server.port=8080

# H2 Database
spring.datasource.url=jdbc:h2:mem:bakerydb
spring.datasource.username=sa
spring.datasource.password=

# JWT settings
jwt.access.key=mySecretAccessKeyThatIsLongEnoughForHS256Algorithm12345
jwt.access.expiredAt=3600000 (1 hour)
jwt.refresh.key=mySecretRefreshKeyThatIsLongEnoughForHS256Algorithm12345
jwt.refresh.expiredAt=86400000 (24 hours)

# Default admin
app.admin.username=admin
app.admin.password=admin123
```

## 🔑 Default Credentials

### Administrator
- **Username**: `admin`
- **Password**: `admin123`

## 🛑 Stopping the Application

Press `Ctrl + C` in the terminal where the application is running.

## 🐛 Troubleshooting

### Error: "java is not recognized"
Install Java JDK 17 and configure the `PATH` environment variable.

### Error: "mvn is not recognized"
Install Apache Maven and add to `PATH`.

### Port 8080 already in use
Change the port in `application.properties`:
```properties
server.port=8081
```

### Database is not initializing
Verify that `application.properties` has:
```properties
spring.jpa.hibernate.ddl-auto=create
```

## 📦 Project Structure

```
webapplication-main/
├── src/main/java/org/codewithua/webapplicationmain/
│   ├── common/          # Common components
│   ├── config/          # Spring configuration
│   ├── controller/      # REST controllers
│   ├── entity/          # JPA entities
│   ├── filter/          # Security filters
│   ├── payload/         # DTO objects
│   ├── repository/      # JPA repositories
│   ├── service/         # Business logic
│   └── WebapplicationMainApplication.java
├── src/main/resources/
│   └── application.properties
├── pom.xml
└── README.md
```

## 🔄 Rebuilding After Changes

After code changes:
```powershell
mvn clean install -DskipTests
java -jar target\webapplication-main-0.0.1-SNAPSHOT.jar
```

## 📝 Logging

Hibernate SQL query logs are enabled in the console.
To disable, set in `application.properties`:
```properties
spring.jpa.show-sql=false
```

## 🌐 Frontend Integration

Frontend should make requests to: `http://localhost:8080`

CORS configuration is already enabled for local development.

---

**Version**: 0.0.1-SNAPSHOT  
**Last updated**: December 3, 2025
