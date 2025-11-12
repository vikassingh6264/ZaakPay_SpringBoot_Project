package com.zaakpay.util;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class ResponseCodeUtil {
    
    private static final Map<Integer, String> RESPONSE_CODES = new HashMap<>();
    
    static {
        RESPONSE_CODES.put(100, "The transaction was completed successfully.");
        RESPONSE_CODES.put(101, "Merchant not found. Please check your merchantIdentifier field.");
        RESPONSE_CODES.put(102, "Customer cancelled transaction.");
        RESPONSE_CODES.put(103, "Fraud Detected.");
        RESPONSE_CODES.put(104, "Customer Not Found.");
        RESPONSE_CODES.put(105, "Transaction details not matched.");
        RESPONSE_CODES.put(106, "IpAddress BlackListed.");
        RESPONSE_CODES.put(107, "Transaction Amount not in specified amount range.");
        RESPONSE_CODES.put(108, "Validation Successful.");
        RESPONSE_CODES.put(109, "Validation Failed.");
        RESPONSE_CODES.put(110, "MerchantIdentifier field missing or blank.");
        RESPONSE_CODES.put(180, "Checksum received with request is not equal to what we calculated.");
        RESPONSE_CODES.put(183, "Unfortunately, the transaction has failed.");
        RESPONSE_CODES.put(400, "The transaction was declined by the issuing bank.");
        RESPONSE_CODES.put(401, "The transaction was rejected by the acquiring bank.");
        RESPONSE_CODES.put(402, "This test transaction has been successfully completed.");
    }
    
    public String getResponseMessage(int responseCode) {
        return RESPONSE_CODES.getOrDefault(responseCode, "Unknown error");
    }
}