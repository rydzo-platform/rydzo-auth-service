package com.rydzo.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpVerifyRequest {
	
	@NotBlank(message = "Contact info is required")
	private String contactInfo;
	
	@NotBlank(message = "OTP is required")
	private String otp;
}
