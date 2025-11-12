# ZaakPay Payment Service Documentation

## Overview
ZaakPay Java Integration is a Spring Boot application that provides seamless integration with ZaakPay payment gateway. This service handles payment transactions, checksum generation/validation, and response processing for both test and production environments.

## Environment Configuration

### Test Environment
```properties
# application-test.properties
zaakpay.secret.key=your_test_secret_key
zaakpay.transact.api=https://zaakstaging.zaakpay.com/api/paymentTransact/V8
zaakpay.merchant.id=test_merchant_id
server.port=8080
logging.level.com.zaakpay=DEBUG
```

### Production Environment
```properties
# application-prod.properties
zaakpay.secret.key=your_production_secret_key
zaakpay.transact.api=https://zaakpay.zaakpay.com/api/paymentTransact/V8
zaakpay.merchant.id=production_merchant_id
server.port=8080
logging.level.com.zaakpay=INFO
```

## API Endpoints Documentation

### 1. Payment Form Page
**Endpoint:** `GET /`
**Description:** Displays the payment form interface
**Environment:** Both Test & Production

**Response:**
- Returns HTML payment form page
- Status Code: 200 OK

**Usage:**
```bash
curl -X GET http://localhost:8080/
```

### 2. Create Transaction
**Endpoint:** `POST /api/transact`
**Description:** Creates a new payment transaction and generates checksum
**Environment:** Both Test & Production

**Request:**
- Method: POST
- Content-Type: application/json
- No request body required (uses default transaction data)

**Response:**
```json
{
  "orderId": "ORDER_12345",
  "amount": "100.00",
  "currency": "INR",
  "merchantId": "MERCHANT_ID",
  "checksum": "generated_checksum_hash",
  "transactUrl": "https://zaakstaging.zaakpay.com/api/paymentTransact/V8"
}
```

**Usage:**
```bash
# Test Environment
curl -X POST http://localhost:8080/api/transact \
  -H "Content-Type: application/json"

# Production Environment
curl -X POST https://your-domain.com/api/transact \
  -H "Content-Type: application/json"
```

**Response Codes:**
- 200: Transaction created successfully
- 500: Internal server error

### 3. Payment Status Handler
**Endpoint:** `POST /api/status`
**Description:** Handles payment response from ZaakPay gateway
**Environment:** Both Test & Production

**Request Parameters:**
- `responseCode`: Payment response code from ZaakPay
- `orderId`: Transaction order ID
- `checksum`: Response checksum for validation
- Additional ZaakPay response parameters

**Response:**
- Redirects to success page (responseCode = 100)
- Redirects to failure page (responseCode ≠ 100)

**Usage:**
```bash
curl -X POST http://localhost:8080/api/status \
  -d "responseCode=100&orderId=ORDER_12345&checksum=response_checksum"
```

**Response Codes:**
- 302: Redirect to success/failure page
- 400: Bad request (missing parameters)

### 4. Success Page
**Endpoint:** `GET /success`
**Description:** Displays payment success confirmation
**Environment:** Both Test & Production

**Query Parameters:**
- `id`: Order ID
- `checksum`: Transaction checksum

**Response:**
- Returns HTML success page with transaction details
- Status Code: 200 OK

**Usage:**
```bash
curl -X GET "http://localhost:8080/success?id=ORDER_12345&checksum=abc123"
```

### 5. Failure Page
**Endpoint:** `GET /failure`
**Description:** Displays payment failure information
**Environment:** Both Test & Production

**Query Parameters:**
- `id`: Order ID
- `checksum`: Transaction checksum

**Response:**
- Returns HTML failure page with error details
- Status Code: 200 OK

**Usage:**
```bash
curl -X GET "http://localhost:8080/failure?id=ORDER_12345&checksum=abc123"
```

## Payment Flow Process

### 1. Initiate Payment
```javascript
// Frontend JavaScript
fetch('/api/transact', {
    method: 'POST',
    headers: {
        'Content-Type': 'application/json'
    }
})
.then(response => response.json())
.then(data => {
    // Populate form with transaction data
    document.getElementById('orderId').value = data.orderId;
    document.getElementById('amount').value = data.amount;
    document.getElementById('checksum').value = data.checksum;
    // Submit form to ZaakPay
});
```

### 2. Handle Response
The ZaakPay gateway will POST back to `/api/status` with payment results.

## Testing Guide

### Test Environment Setup
1. Start application with test profile:
```bash
mvn spring-boot:run -Dspring.profiles.active=test
```

2. Access test payment form:
```
http://localhost:8080/
```

### Test Scenarios

#### Successful Payment Test
```bash
# Simulate successful payment response
curl -X POST http://localhost:8080/api/status \
  -d "responseCode=100&orderId=TEST_ORDER_001&checksum=test_checksum"
```

#### Failed Payment Test
```bash
# Simulate failed payment response
curl -X POST http://localhost:8080/api/status \
  -d "responseCode=101&orderId=TEST_ORDER_001&checksum=test_checksum"
```

## Production Deployment

### 1. Build Application
```bash
mvn clean package -Dspring.profiles.active=prod
```

### 2. Deploy JAR
```bash
java -jar target/zaakpay-integration-1.0.jar --spring.profiles.active=prod
```

### 3. Health Check
```bash
curl -X GET https://your-domain.com/actuator/health
```

## Security Considerations

### Checksum Validation
- All transactions use HMAC-SHA256 checksum
- Secret key must be kept secure
- Validate checksums on all responses

### HTTPS Requirements
- Production must use HTTPS
- SSL certificates properly configured
- Secure headers implemented

## Error Handling

### Common Response Codes
- 100: Success
- 101: Failed
- 102: Pending
- 103: Cancelled
- 104: Invalid checksum
- 105: Insufficient funds

### Error Responses
```json
{
  "error": "Invalid checksum",
  "code": 104,
  "orderId": "ORDER_12345",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

## Monitoring & Logging

### Log Levels
- Test: DEBUG level for detailed tracing
- Production: INFO level for essential information

### Key Metrics
- Transaction success rate
- Response time
- Error frequency
- Checksum validation failures

## Support & Troubleshooting

### Common Issues
1. **Checksum Mismatch**: Verify secret key configuration
2. **Connection Timeout**: Check ZaakPay API endpoint
3. **Invalid Response**: Validate request parameters

### Debug Mode
Enable debug logging in test environment:
```properties
logging.level.com.zaakpay=DEBUG
logging.level.org.springframework.web=DEBUG
```

## API Rate Limits
- Test Environment: 100 requests/minute
- Production Environment: 1000 requests/minute

## Contact Information
- Technical Support: support@zaakpay.com
- Documentation: https://docs.zaakpay.com
- Status Page: https://status.zaakpay.com