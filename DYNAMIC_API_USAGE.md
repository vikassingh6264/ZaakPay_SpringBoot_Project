# Dynamic ZaakPay API Usage

## Updated API - Dynamic Transaction Creation

The `/api/transact` endpoint now accepts dynamic transaction parameters instead of static values.

### Request Format

**Endpoint:** `POST /api/transact`
**Content-Type:** `application/json`

**Request Body:**
```json
{
  "amount": 200,
  "firstName": "John Doe",
  "buyerEmail": "john.doe@example.com",
  "currency": "INR",
  "merchantIdentifier": "your_merchant_id",
  "returnUrl": "http://localhost:8080/api/status"
}
```

### Field Descriptions

| Field | Type | Required | Description | Default |
|-------|------|----------|-------------|---------|
| `amount` | double | Yes | Amount in paise (e.g., 200 = ₹2.00) | - |
| `firstName` | string | Yes | Customer's name | - |
| `buyerEmail` | string | Yes | Customer's email address | - |
| `currency` | string | No | Currency code | "INR" |
| `merchantIdentifier` | string | No | Merchant ID | From config |
| `returnUrl` | string | No | Callback URL | "http://localhost:8080/api/status" |

### Usage Examples

#### Basic Payment Request
```bash
curl -X POST http://localhost:8080/api/transact \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 500,
    "firstName": "Alice Smith",
    "buyerEmail": "alice@example.com"
  }'
```

#### Full Payment Request
```bash
curl -X POST http://localhost:8080/api/transact \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1000,
    "firstName": "Bob Johnson",
    "buyerEmail": "bob@company.com",
    "currency": "INR",
    "merchantIdentifier": "custom_merchant_id",
    "returnUrl": "https://mysite.com/payment/callback"
  }'
```

### JavaScript Integration

#### Frontend Form
```html
<form id="paymentForm">
  <input type="number" id="amount" placeholder="Amount (in paise)" required>
  <input type="text" id="firstName" placeholder="Full Name" required>
  <input type="email" id="buyerEmail" placeholder="Email" required>
  <button type="submit">Pay Now</button>
</form>

<script>
document.getElementById('paymentForm').addEventListener('submit', async (e) => {
  e.preventDefault();
  
  const paymentData = {
    amount: parseInt(document.getElementById('amount').value),
    firstName: document.getElementById('firstName').value,
    buyerEmail: document.getElementById('buyerEmail').value
  };
  
  try {
    const response = await fetch('/api/transact', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(paymentData)
    });
    
    const data = await response.json();
    
    // Create and submit form to ZaakPay
    const form = document.createElement('form');
    form.method = 'POST';
    form.action = data.transactUrl;
    
    // Add all transaction data as hidden fields
    Object.keys(data.transactionRequest).forEach(key => {
      const input = document.createElement('input');
      input.type = 'hidden';
      input.name = key;
      input.value = data.transactionRequest[key];
      form.appendChild(input);
    });
    
    // Add checksum
    const checksumInput = document.createElement('input');
    checksumInput.type = 'hidden';
    checksumInput.name = 'checksum';
    checksumInput.value = data.checksum;
    form.appendChild(checksumInput);
    
    document.body.appendChild(form);
    form.submit();
    
  } catch (error) {
    console.error('Payment initiation failed:', error);
    alert('Payment failed to initiate');
  }
});
</script>
```

#### React Component
```jsx
import React, { useState } from 'react';

const DynamicPaymentForm = () => {
  const [formData, setFormData] = useState({
    amount: '',
    firstName: '',
    buyerEmail: ''
  });
  
  const handleSubmit = async (e) => {
    e.preventDefault();
    
    const paymentData = {
      ...formData,
      amount: parseInt(formData.amount)
    };
    
    try {
      const response = await fetch('/api/transact', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify(paymentData)
      });
      
      const data = await response.json();
      
      // Submit to ZaakPay
      const form = document.createElement('form');
      form.method = 'POST';
      form.action = data.transactUrl;
      
      Object.entries(data.transactionRequest).forEach(([key, value]) => {
        const input = document.createElement('input');
        input.type = 'hidden';
        input.name = key;
        input.value = value;
        form.appendChild(input);
      });
      
      const checksumInput = document.createElement('input');
      checksumInput.type = 'hidden';
      checksumInput.name = 'checksum';
      checksumInput.value = data.checksum;
      form.appendChild(checksumInput);
      
      document.body.appendChild(form);
      form.submit();
      
    } catch (error) {
      console.error('Payment error:', error);
    }
  };
  
  return (
    <form onSubmit={handleSubmit}>
      <input
        type="number"
        placeholder="Amount (in paise)"
        value={formData.amount}
        onChange={(e) => setFormData({...formData, amount: e.target.value})}
        required
      />
      <input
        type="text"
        placeholder="Full Name"
        value={formData.firstName}
        onChange={(e) => setFormData({...formData, firstName: e.target.value})}
        required
      />
      <input
        type="email"
        placeholder="Email"
        value={formData.buyerEmail}
        onChange={(e) => setFormData({...formData, buyerEmail: e.target.value})}
        required
      />
      <button type="submit">Pay Now</button>
    </form>
  );
};

export default DynamicPaymentForm;
```

### Java Client Example
```java
@Service
public class PaymentService {
    
    @Autowired
    private RestTemplate restTemplate;
    
    public TransactionResponse createPayment(PaymentRequest request) {
        TransactionRequest transactionRequest = new TransactionRequest();
        transactionRequest.setAmount(request.getAmount());
        transactionRequest.setFirstName(request.getCustomerName());
        transactionRequest.setBuyerEmail(request.getCustomerEmail());
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<TransactionRequest> entity = new HttpEntity<>(transactionRequest, headers);
        
        return restTemplate.postForObject(
            "http://localhost:8080/api/transact",
            entity,
            TransactionResponse.class
        );
    }
}
```

### Response Format
```json
{
  "transactUrl": "https://zaakstaging.zaakpay.com/api/paymentTransact/V8",
  "checksum": "generated_checksum_hash",
  "transactionRequest": {
    "orderId": "ORID1705123456789",
    "amount": 200.0,
    "firstName": "John Doe",
    "buyerEmail": "john.doe@example.com",
    "currency": "INR",
    "merchantIdentifier": "fb2016ffd3a64b2994a6289dc2b671a4",
    "returnUrl": "http://localhost:8080/api/status"
  }
}
```

### Configuration Properties

Add these to your `application.properties`:

```properties
# Required
zaakpay.secret.key=your_secret_key
zaakpay.merchant.id=your_merchant_id

# Optional (defaults provided)
zaakpay.transact.api=https://zaakstaging.zaakpay.com/api/paymentTransact/V8
```

### Validation Rules

- `amount`: Must be positive integer (in paise)
- `firstName`: Required, non-empty string
- `buyerEmail`: Required, valid email format
- `currency`: Optional, defaults to "INR"
- `merchantIdentifier`: Optional, uses config default
- `returnUrl`: Optional, uses default callback URL

### Error Handling

```json
{
  "error": "Validation failed",
  "message": "Amount must be greater than 0",
  "timestamp": "2024-01-15T10:30:00Z"
}
```

Common validation errors:
- Missing required fields (amount, firstName, buyerEmail)
- Invalid email format
- Amount less than or equal to 0
- Invalid currency code