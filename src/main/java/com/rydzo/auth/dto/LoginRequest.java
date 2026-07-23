package com.rydzo.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginRequest {
	
	private String email;
	private String phone;
	private String password;
	
	// For OTP login
	private String otp;
	private boolean useOtp;
}
