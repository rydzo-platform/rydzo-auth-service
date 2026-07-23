package com.rydzo.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpRequest {
	
	@NotBlank(message = "Contact info is required (email or phone)")
	private String contactInfo;
	
	private String type; // EMAIL or SMS
}
