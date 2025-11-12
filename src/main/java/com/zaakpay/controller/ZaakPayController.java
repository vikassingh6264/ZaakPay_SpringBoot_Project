package com.zaakpay.controller;

import com.zaakpay.model.TransactionRequest;
import com.zaakpay.model.TransactionResponse;
import com.zaakpay.service.ZaakPayService;
import com.zaakpay.util.ResponseCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@CrossOrigin(origins = "*")
public class ZaakPayController {
    
    @Autowired
    private ZaakPayService zaakPayService;
    
    @Autowired
    private ResponseCodeUtil responseCodeUtil;
    
    @GetMapping("/")
    public String home(Model model) {
        return "index";
    }
    
    @PostMapping("/api/transact")
    @ResponseBody
    public ResponseEntity<TransactionResponse> createTransaction(@RequestBody TransactionRequest request) {
        TransactionResponse response = zaakPayService.createTransaction(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/api/status")
    public String handlePaymentResponse(@RequestParam Map<String, String> params, Model model) {
        String responseCode = params.get("responseCode");
        String orderId = params.get("orderId");
        String checksum = params.get("checksum");
        
        System.out.println("Payment Response: " + params);
        
        if (responseCode != null) {
            int code = Integer.parseInt(responseCode);
            String message = responseCodeUtil.getResponseMessage(code);
            System.out.println("Message: " + message);
            
            if (code == 100) {
                return "redirect:http://localhost:8080/success.html?id=" + orderId + "&checksum=" + checksum;
            } else {
                return "redirect:http://localhost:8080/failure.html?id=" + orderId + "&checksum=" + checksum;
            }
        }
        
        return "redirect:http://localhost:8081/failure.html";
    }
    
    @GetMapping("/success")
    public String success(@RequestParam String id, @RequestParam String checksum, Model model) {
        model.addAttribute("orderId", id);
        model.addAttribute("checksum", checksum);
        return "success";
    }
    
    @GetMapping("/failure")
    public String failure(@RequestParam String id, @RequestParam String checksum, Model model) {
        model.addAttribute("orderId", id);
        model.addAttribute("checksum", checksum);
        return "failure";
    }
}