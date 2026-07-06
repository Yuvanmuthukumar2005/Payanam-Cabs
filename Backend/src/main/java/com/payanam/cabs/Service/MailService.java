package com.payanam.cabs.Service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.payanam.cabs.DTO.ContactRequest;

@Service
public class MailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendContactMail(ContactRequest contact) {

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo("payanam2026@gmail.com"); // YOUR MAIL
        mail.setSubject("New Contact Message: " + contact.getSubject());
        mail.setText(
            "Name: " + contact.getName() + "\n" +
            "Email: " + contact.getEmail() + "\n\n" +
            "Message:\n" + contact.getMessage()
        );

        mailSender.send(mail);
    }
    
    class OtpData {
    	   String otp;
    	   long expiry;
    	}

    	Map<String,OtpData> otpMap = new HashMap<>();

    	public void sendOtp(String email){

    	    String otp = String.valueOf((int)(Math.random()*900000)+100000);

    	    OtpData data = new OtpData();
    	    data.otp = otp;
    	    data.expiry = System.currentTimeMillis() + 2*60*1000;

    	    otpMap.put(email,data);
    	    SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(email);
            msg.setSubject("Payanam Driver OTP");
            msg.setText("Your OTP is: " + otp);

            mailSender.send(msg);
    	}


    	public boolean verifyOtp(String email,String otp){

    		   OtpData data = otpMap.get(email);

    		   if(data == null) return false;
    		   if(System.currentTimeMillis() > data.expiry) return false;

    		   return otp.equals(data.otp);
    		}
    	
    	public void sendDriverStatusMail(String email, String status) {
    	    String subject;
    	    String body;

    	    if ("approved".equalsIgnoreCase(status)) {
    	        subject = "Your Driver Account is Approved ✅";
    	        body = "Congratulations! Your driver account has been approved. You can now log in and start driving with Payanam.";
    	    } else {
    	        subject = "Your Driver Account is Rejected ❌";
    	        body = "We regret to inform you that your driver account has been rejected. Please contact support for more details.";
    	    }

    	    SimpleMailMessage msg = new SimpleMailMessage();
    	    msg.setTo(email);
    	    msg.setSubject(subject);
    	    msg.setText(body);

    	    mailSender.send(msg);
    	}


    
}
