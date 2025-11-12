package com.zaakpay.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ZaakPayConfig {
    
    @Value("${zaakpay.secret.key:0678056d96914a8583fb518caf42828a}")
    private String secretKey;
    
    @Value("${zaakpay.transact.api:https://zaakstaging.zaakpay.com/api/paymentTransact/V8}")
    private String transactApi;
    
    @Value("${zaakpay.update.api:https://zaakstaging.zaakpay.com/updateTxn}")
    private String updateApi;
    
    @Value("${zaakpay.check.status.api:https://zaakstaging.zaakpay.com/checkTxn?v=5}")
    private String checkStatusApi;
    
    @Value("${zaakpay.merchant.id:fb2016ffd3a64b2994a6289dc2b671a4}")
    private String merchantId;
    
    public String getSecretKey() {
        return secretKey;
    }
    
    public String getTransactApi() {
        return transactApi;
    }
    
    public String getUpdateApi() {
        return updateApi;
    }
    
    public String getCheckStatusApi() {
        return checkStatusApi;
    }
    
    public String getMerchantId() {
        return merchantId;
    }
}