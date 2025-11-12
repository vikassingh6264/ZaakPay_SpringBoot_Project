# ZaakPay Java Integration

A Spring Boot application for integrating with ZaakPay payment gateway, converted from the original Node.js implementation.

## Features

- ZaakPay payment gateway integration
- Checksum generation and validation
- Transaction processing
- Success/Failure page handling
- RESTful API endpoints

## Technology Stack

- Java 17
- Spring Boot 3.2.0
- Thymeleaf (for templating)
- Maven (for dependency management)

## Project Structure

```
src/
├── main/
│   ├── java/com/zaakpay/
│   │   ├── ZaakPayApplication.java          # Main application class
│   │   ├── config/
│   │   │   └── ZaakPayConfig.java           # Configuration properties
│   │   ├── controller/
│   │   │   └── ZaakPayController.java       # Web controllers
│   │   ├── model/
│   │   │   ├── TransactionRequest.java      # Request model
│   │   │   └── TransactionResponse.java     # Response model
│   │   ├── service/
│   │   │   └── ZaakPayService.java          # Business logic
│   │   └── util/
│   │       ├── ChecksumUtil.java            # Checksum utilities
│   │       └── ResponseCodeUtil.java        # Response code mapping
│   └── resources/
│       ├── application.properties           # App configuration
│       └── templates/
│           ├── index.html                   # Payment form
│           ├── success.html                 # Success page
│           └── failure.html                 # Failure page
```

## Configuration

Update the following properties in `application.properties`:

```properties
zaakpay.secret.key=your_secret_key
zaakpay.transact.api=https://zaakstaging.zaakpay.com/api/paymentTransact/V8
```

## API Endpoints

- `GET /` - Payment form page
- `POST /api/transact` - Create transaction and get checksum
- `POST /api/status` - Handle payment response from ZaakPay
- `GET /success` - Payment success page
- `GET /failure` - Payment failure page

## Running the Application

1. Ensure Java 17 is installed
2. Navigate to project directory
3. Run: `mvn spring-boot:run`
4. Access: `http://localhost:8080`

## Key Differences from Node.js Version

- Uses Spring Boot instead of Express.js
- Thymeleaf templates instead of React components
- Java HMAC-SHA256 implementation for checksum
- Maven for dependency management
- Structured Java packages for better organization

## Payment Flow

1. User visits the payment page
2. JavaScript calls `/api/transact` to get transaction data
3. Form is populated with transaction details
4. User submits form to ZaakPay gateway
5. ZaakPay redirects to `/api/status` with response
6. Application redirects to success/failure page based on response code