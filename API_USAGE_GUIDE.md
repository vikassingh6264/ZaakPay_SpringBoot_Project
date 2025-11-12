# ZaakPay API Usage Guide

## Quick Start

### 1. Start the Service
```bash
# Test Environment
mvn spring-boot:run -Dspring.profiles.active=test

# Production Environment  
mvn spring-boot:run -Dspring.profiles.active=prod
```

### 2. Basic Payment Flow
```bash
# Step 1: Create transaction
curl -X POST http://localhost:8080/api/transact

# Step 2: Use response to submit payment form to ZaakPay
# Step 3: ZaakPay redirects to /api/status with results
```

## Detailed API Usage

### Payment Form Integration

#### HTML Form Example
```html
<!DOCTYPE html>
<html>
<head>
    <title>ZaakPay Payment</title>
</head>
<body>
    <form id="paymentForm" method="POST">
        <input type="hidden" id="orderId" name="orderId">
        <input type="hidden" id="amount" name="amount">
        <input type="hidden" id="currency" name="currency">
        <input type="hidden" id="merchantId" name="merchantId">
        <input type="hidden" id="checksum" name="checksum">
        <button type="button" onclick="initiatePayment()">Pay Now</button>
    </form>

    <script>
        function initiatePayment() {
            fetch('/api/transact', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                }
            })
            .then(response => response.json())
            .then(data => {
                // Populate form
                document.getElementById('orderId').value = data.orderId;
                document.getElementById('amount').value = data.amount;
                document.getElementById('currency').value = data.currency;
                document.getElementById('merchantId').value = data.merchantId;
                document.getElementById('checksum').value = data.checksum;
                
                // Set form action to ZaakPay URL
                document.getElementById('paymentForm').action = data.transactUrl;
                
                // Submit to ZaakPay
                document.getElementById('paymentForm').submit();
            })
            .catch(error => {
                console.error('Error:', error);
                alert('Payment initiation failed');
            });
        }
    </script>
</body>
</html>
```

### REST API Examples

#### 1. Create Transaction API

**Request:**
```bash
curl -X POST http://localhost:8080/api/transact \
  -H "Content-Type: application/json" \
  -H "Accept: application/json"
```

**Response:**
```json
{
  "orderId": "ORD_20240115_001",
  "amount": "100.00",
  "currency": "INR",
  "merchantId": "ZAAK_MERCHANT_001",
  "checksum": "a1b2c3d4e5f6g7h8i9j0k1l2m3n4o5p6",
  "transactUrl": "https://zaakstaging.zaakpay.com/api/paymentTransact/V8"
}
```

#### 2. Payment Status Handler

**ZaakPay Response (POST to /api/status):**
```bash
curl -X POST http://localhost:8080/api/status \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "responseCode=100" \
  -d "orderId=ORD_20240115_001" \
  -d "amount=100.00" \
  -d "checksum=response_checksum_from_zaakpay" \
  -d "merchantId=ZAAK_MERCHANT_001" \
  -d "currency=INR"
```

**Response:** HTTP 302 Redirect to success/failure page

### Java Client Integration

#### Using RestTemplate
```java
@Service
public class PaymentClient {
    
    @Autowired
    private RestTemplate restTemplate;
    
    public TransactionResponse createTransaction() {
        String url = "http://localhost:8080/api/transact";
        
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        
        HttpEntity<String> entity = new HttpEntity<>(headers);
        
        ResponseEntity<TransactionResponse> response = restTemplate.exchange(
            url, HttpMethod.POST, entity, TransactionResponse.class);
            
        return response.getBody();
    }
}
```

#### Using WebClient (Reactive)
```java
@Service
public class ReactivePaymentClient {
    
    private final WebClient webClient;
    
    public ReactivePaymentClient() {
        this.webClient = WebClient.builder()
            .baseUrl("http://localhost:8080")
            .build();
    }
    
    public Mono<TransactionResponse> createTransaction() {
        return webClient.post()
            .uri("/api/transact")
            .contentType(MediaType.APPLICATION_JSON)
            .retrieve()
            .bodyToMono(TransactionResponse.class);
    }
}
```

### Frontend Integration Examples

#### React Component
```jsx
import React, { useState } from 'react';

const PaymentComponent = () => {
    const [loading, setLoading] = useState(false);
    
    const handlePayment = async () => {
        setLoading(true);
        
        try {
            const response = await fetch('/api/transact', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                }
            });
            
            const data = await response.json();
            
            // Create form and submit to ZaakPay
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = data.transactUrl;
            
            Object.keys(data).forEach(key => {
                if (key !== 'transactUrl') {
                    const input = document.createElement('input');
                    input.type = 'hidden';
                    input.name = key;
                    input.value = data[key];
                    form.appendChild(input);
                }
            });
            
            document.body.appendChild(form);
            form.submit();
            
        } catch (error) {
            console.error('Payment error:', error);
            alert('Payment failed to initiate');
        } finally {
            setLoading(false);
        }
    };
    
    return (
        <button onClick={handlePayment} disabled={loading}>
            {loading ? 'Processing...' : 'Pay Now'}
        </button>
    );
};

export default PaymentComponent;
```

#### Angular Service
```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class PaymentService {
  
  constructor(private http: HttpClient) { }
  
  createTransaction(): Observable<any> {
    return this.http.post('/api/transact', {});
  }
  
  initiatePayment(): void {
    this.createTransaction().subscribe(
      data => {
        const form = document.createElement('form');
        form.method = 'POST';
        form.action = data.transactUrl;
        
        Object.keys(data).forEach(key => {
          if (key !== 'transactUrl') {
            const input = document.createElement('input');
            input.type = 'hidden';
            input.name = key;
            input.value = data[key];
            form.appendChild(input);
          }
        });
        
        document.body.appendChild(form);
        form.submit();
      },
      error => {
        console.error('Payment initiation failed:', error);
      }
    );
  }
}
```

### Mobile App Integration

#### Android (Kotlin)
```kotlin
class PaymentActivity : AppCompatActivity() {
    
    private fun initiatePayment() {
        val client = OkHttpClient()
        val request = Request.Builder()
            .url("http://your-server.com/api/transact")
            .post(RequestBody.create(null, ""))
            .build()
            
        client.newCall(request).enqueue(object : Callback {
            override fun onResponse(call: Call, response: Response) {
                val responseData = response.body?.string()
                val gson = Gson()
                val transactionData = gson.fromJson(responseData, TransactionResponse::class.java)
                
                // Open WebView with ZaakPay form
                openPaymentWebView(transactionData)
            }
            
            override fun onFailure(call: Call, e: IOException) {
                // Handle error
            }
        })
    }
    
    private fun openPaymentWebView(data: TransactionResponse) {
        val webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        
        val html = createPaymentForm(data)
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }
}
```

#### iOS (Swift)
```swift
class PaymentViewController: UIViewController {
    
    func initiatePayment() {
        guard let url = URL(string: "http://your-server.com/api/transact") else { return }
        
        var request = URLRequest(url: url)
        request.httpMethod = "POST"
        request.setValue("application/json", forHTTPHeaderField: "Content-Type")
        
        URLSession.shared.dataTask(with: request) { data, response, error in
            guard let data = data else { return }
            
            do {
                let transactionData = try JSONDecoder().decode(TransactionResponse.self, from: data)
                DispatchQueue.main.async {
                    self.openPaymentWebView(with: transactionData)
                }
            } catch {
                print("Error decoding response: \(error)")
            }
        }.resume()
    }
    
    func openPaymentWebView(with data: TransactionResponse) {
        let webView = WKWebView()
        let html = createPaymentForm(data: data)
        webView.loadHTMLString(html, baseURL: nil)
        view.addSubview(webView)
    }
}
```

## Testing Scenarios

### 1. Successful Payment Test
```bash
# Create transaction
RESPONSE=$(curl -s -X POST http://localhost:8080/api/transact)
ORDER_ID=$(echo $RESPONSE | jq -r '.orderId')

# Simulate successful payment callback
curl -X POST http://localhost:8080/api/status \
  -d "responseCode=100&orderId=$ORDER_ID&checksum=test_checksum"
```

### 2. Failed Payment Test
```bash
# Simulate failed payment
curl -X POST http://localhost:8080/api/status \
  -d "responseCode=101&orderId=TEST_ORDER&checksum=test_checksum"
```

### 3. Load Testing
```bash
# Using Apache Bench
ab -n 100 -c 10 -p /dev/null -T application/json http://localhost:8080/api/transact

# Using curl in loop
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/transact &
done
wait
```

## Environment-Specific Usage

### Development Environment
```bash
# Start with debug logging
mvn spring-boot:run -Dspring.profiles.active=dev -Dlogging.level.com.zaakpay=DEBUG
```

### Staging Environment
```bash
# Use staging ZaakPay endpoints
mvn spring-boot:run -Dspring.profiles.active=staging
```

### Production Environment
```bash
# Production deployment
java -jar zaakpay-integration.jar --spring.profiles.active=prod --server.port=8080
```

## Webhook Configuration

### ZaakPay Webhook Setup
Configure these URLs in your ZaakPay merchant panel:

- **Return URL:** `https://your-domain.com/api/status`
- **Success URL:** `https://your-domain.com/success`
- **Failure URL:** `https://your-domain.com/failure`

## Security Best Practices

### 1. Checksum Validation
Always validate checksums on payment responses:
```java
public boolean validateChecksum(String receivedChecksum, Map<String, String> params) {
    String calculatedChecksum = checksumUtil.generateChecksum(params);
    return receivedChecksum.equals(calculatedChecksum);
}
```

### 2. HTTPS Only
Ensure all production traffic uses HTTPS:
```properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=password
```

### 3. Input Validation
Validate all input parameters:
```java
@PostMapping("/api/status")
public String handlePaymentResponse(@Valid @RequestBody PaymentResponse response) {
    // Process validated response
}
```