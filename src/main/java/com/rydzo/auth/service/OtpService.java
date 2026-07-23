package com.rydzo.auth.service;

import com.rydzo.auth.dto.OtpRequest;
import com.rydzo.auth.dto.OtpVerifyRequest;
import com.rydzo.auth.entity.OtpType;
import com.rydzo.auth.entity.OtpVerification;
import com.rydzo.auth.exception.BadRequestException;
import com.rydzo.auth.repository.OtpVerificationRepository;
import com.rydzo.auth.util.OtpGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class OtpService {
	
	@Autowired
	private OtpVerificationRepository otpRepository;
	
	@Autowired
	private WebClient.Builder webClientBuilder;
	
	@Value("${twilio.account.sid:}")
	private String accountSid;
	
	@Value("${twilio.auth.token:}")
	private String authToken;
	
	@Value("${twilio.from.number:}")
	private String fromNumber;
	
	// OTP validity: 10 minutes
	private static final long OTP_VALIDITY_MS = 10 * 60 * 1000;
	
	public void sendOtp(OtpRequest request) {
		String contactInfo = request.getContactInfo();
		String type = request.getType() != null ? request.getType() : "EMAIL";
		
		String otp = OtpGenerator.generateOtp();
		
		// Save OTP to database
		OtpVerification otpVerification = new OtpVerification();
		otpVerification.setContactInfo(contactInfo);
		otpVerification.setOtp(otp);
		otpVerification.setType(OtpType.valueOf(type));
		otpVerification.setCreatedAt(System.currentTimeMillis());
		otpVerification.setExpiresAt(System.currentTimeMillis() + OTP_VALIDITY_MS);
		otpRepository.save(otpVerification);
		
		// Send OTP based on type
		if ("SMS".equalsIgnoreCase(type)) {
			sendSmsOtp(contactInfo, otp);
		} else {
			sendEmailOtp(contactInfo, otp);
		}
	}
	
	public boolean verifyOtp(OtpVerifyRequest request) {
		OtpVerification otpRecord = otpRepository
			.findByContactInfoAndOtpAndVerifiedFalse(request.getContactInfo(), request.getOtp())
			.orElseThrow(() -> new BadRequestException("Invalid OTP"));
		
		if (otpRecord.isExpired()) {
			throw new BadRequestException("OTP has expired");
		}
		
		if (otpRecord.isMaxAttemptsExceeded()) {
			throw new BadRequestException("Maximum OTP attempts exceeded");
		}
		
		otpRecord.setVerified(true);
		otpRepository.save(otpRecord);
		
		return true;
	}
	
	private void sendEmailOtp(String email, String otp) {
		// Implementation for sending email OTP
		System.out.println("Email OTP sent to: " + email + " OTP: " + otp);
	}
	
	private void sendSmsOtp(String phone, String otp) {
		// Implementation for sending SMS using Twilio
		System.out.println("SMS OTP sent to: " + phone + " OTP: " + otp);
	}
}
