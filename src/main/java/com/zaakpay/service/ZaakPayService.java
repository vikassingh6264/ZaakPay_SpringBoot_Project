package com.zaakpay.service;

import com.zaakpay.config.ZaakPayConfig;
import com.zaakpay.model.TransactionRequest;
import com.zaakpay.model.TransactionResponse;
import com.zaakpay.util.ChecksumUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.TreeMap;

@Service
public class ZaakPayService {
    
    @Autowired
    private ZaakPayConfig config;
    
    @Autowired
    private ChecksumUtil checksumUtil;
    
    public TransactionResponse createTransaction(TransactionRequest request) {
        String orderId = "ORID" + System.currentTimeMillis();
        request.setOrderId(orderId);
        
        // Set default values if not provided
        if (request.getCurrency() == null) request.setCurrency("INR");
        if (request.getMerchantIdentifier() == null) request.setMerchantIdentifier(config.getMerchantId());
        if (request.getReturnUrl() == null) request.setReturnUrl("http://localhost:8082/api/status");
        
        TreeMap<String, String> requestParams = checksumUtil.getPaymentRequestParameters(
            request.getOrderId(),
            String.valueOf((int)request.getAmount()),
            request.getBuyerEmail(),
            request.getCurrency(),
            request.getMerchantIdentifier(),
            request.getReturnUrl()
        );
        
        String checksumString = checksumUtil.getChecksumString(requestParams);
        String checksum = checksumUtil.calculateChecksum(config.getSecretKey(), checksumString);
        
        return new TransactionResponse(config.getTransactApi(), checksum, request);
    }
}