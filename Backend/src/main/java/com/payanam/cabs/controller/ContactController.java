package com.payanam.cabs.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.payanam.cabs.DTO.ContactRequest;
import com.payanam.cabs.Service.MailService;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/contact")
public class ContactController {

    @Autowired
    private MailService mailService;

    @PostMapping("/send")
    public ResponseEntity<String> sendContact(@RequestBody ContactRequest contact) {
        mailService.sendContactMail(contact);
        return ResponseEntity.ok("success");
    }
    
    @PostMapping("/sendotp")
    public String send(@RequestParam String email){
        mailService.sendOtp(email);
        return "OTP SENT";
    }

    @PostMapping("/verify")
    public boolean verify(@RequestParam String email,
                          @RequestParam String otp){
        return mailService.verifyOtp(email,otp);
    }
    
}
