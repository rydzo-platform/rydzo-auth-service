package com.rydzo.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AadhaarVerifyRequest {
	
	@NotBlank(message = "Aadhaar number is required")
	private String aadhaarNumber;
	
	@NotBlank(message = "OTP is required")
	private String otp;
	
	private String userEmail;
}
