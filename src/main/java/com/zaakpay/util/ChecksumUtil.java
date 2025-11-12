package com.zaakpay.util;

import org.springframework.stereotype.Component;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.Map;
import java.util.TreeMap;

@Component
public class ChecksumUtil {
    
    public String getChecksumString(TreeMap<String, String> requestParam) {
        String checksumString = "";
        for (Map.Entry<String, String> param : requestParam.entrySet()) {
            checksumString = checksumString + param.getKey() + "=" + param.getValue();
            checksumString = checksumString + "&";
        }
        return checksumString;
    }
    
    public String calculateChecksum(String secretKey, String checksumString) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(secretKey.getBytes(), "HmacSHA256");
            mac.init(secretKeySpec);
            byte[] hash = mac.doFinal(checksumString.getBytes());
            
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error calculating checksum", e);
        }
    }
    
    public TreeMap<String, String> getPaymentRequestParameters(String orderId, String amount, String buyerEmail, 
                                                              String currency, String merchantIdentifier, String returnUrl) {
        TreeMap<String, String> requestParams = new TreeMap<>();
        requestParams.put("orderId", orderId);
        requestParams.put("amount", amount);
        requestParams.put("buyerEmail", buyerEmail);
        requestParams.put("currency", currency);
        requestParams.put("merchantIdentifier", merchantIdentifier);
        requestParams.put("returnUrl", returnUrl);
        return requestParams;
    }
}