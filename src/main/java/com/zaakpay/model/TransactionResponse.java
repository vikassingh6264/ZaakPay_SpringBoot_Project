package com.zaakpay.model;

public class TransactionResponse {
    private String url;
    private String checksum;
    private TransactionRequest data;
    
    public TransactionResponse() {}
    
    public TransactionResponse(String url, String checksum, TransactionRequest data) {
        this.url = url;
        this.checksum = checksum;
        this.data = data;
    }
    
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    
    public String getChecksum() { return checksum; }
    public void setChecksum(String checksum) { this.checksum = checksum; }
    
    public TransactionRequest getData() { return data; }
    public void setData(TransactionRequest data) { this.data = data; }
}