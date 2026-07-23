package com.rydzo.auth.service;

import com.rydzo.auth.dto.AadhaarVerifyRequest;
import com.rydzo.auth.entity.User;
import com.rydzo.auth.exception.BadRequestException;
import com.rydzo.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class AadhaarService {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private OtpService otpService;
	
	@Autowired
	private WebClient.Builder webClientBuilder;
	
	@Value("${aadhaar.api.url:https://api.aadhaar.mock/}")
	private String aadhaarApiUrl;
	
	@Value("${aadhaar.api.key:}")
	private String aadhaarApiKey;
	
	public void initiateAadhaarVerification(String aadhaarNumber, String userEmail) {
		// Validate Aadhaar number format (12 digits)
		if (!aadhaarNumber.matches("\\d{12}")) {
			throw new BadRequestException("Invalid Aadhaar number format");
		}
		
		// Call Aadhaar API to initiate verification
		sendAadhaarOtp(aadhaarNumber);
	}
	
	public void verifyAadhaar(AadhaarVerifyRequest request) {
		User user = userRepository.findByEmail(request.getUserEmail())
			.orElseThrow(() -> new BadRequestException("User not found"));
		
		// Verify OTP from Aadhaar API
		verifyAadhaarOtp(request.getAadhaarNumber(), request.getOtp());
		
		// Mark user as Aadhaar verified
		user.setAadhaarNumber(request.getAadhaarNumber());
		user.setAadhaarVerified(true);
		userRepository.save(user);
	}
	
	private void sendAadhaarOtp(String aadhaarNumber) {
		// Call Aadhaar API to send OTP
		// Using WebClient for async HTTP calls
		System.out.println("Aadhaar OTP initiated for: " + aadhaarNumber);
	}
	
	private void verifyAadhaarOtp(String aadhaarNumber, String otp) {
		// Validate OTP with Aadhaar API
		// Mock implementation - always return true
		System.out.println("Aadhaar OTP verified for: " + aadhaarNumber);
	}
}
