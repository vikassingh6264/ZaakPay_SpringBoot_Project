package com.zaakpay.model;

public class TransactionRequest {
    private double amount;
    private String firstName;
    private String buyerEmail;
    private String currency;
    private String merchantIdentifier;
    private String orderId;
    private String returnUrl;
    
    public TransactionRequest() {}
    
    public TransactionRequest(double amount, String firstName, String buyerEmail, 
                            String currency, String merchantIdentifier, String orderId, String returnUrl) {
        this.amount = amount;
        this.firstName = firstName;
        this.buyerEmail = buyerEmail;
        this.currency = currency;
        this.merchantIdentifier = merchantIdentifier;
        this.orderId = orderId;
        this.returnUrl = returnUrl;
    }
    
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    
    public String getBuyerEmail() { return buyerEmail; }
    public void setBuyerEmail(String buyerEmail) { this.buyerEmail = buyerEmail; }
    
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    
    public String getMerchantIdentifier() { return merchantIdentifier; }
    public void setMerchantIdentifier(String merchantIdentifier) { this.merchantIdentifier = merchantIdentifier; }
    
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    
    public String getReturnUrl() { return returnUrl; }
    public void setReturnUrl(String returnUrl) { this.returnUrl = returnUrl; }
}