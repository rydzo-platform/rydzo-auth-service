package com.rydzo.auth.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "otp_verifications")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtpVerification {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false)
	private String contactInfo; // email or phone
	
	@Column(nullable = false)
	private String otp;
	
	@Enumerated(EnumType.STRING)
	private OtpType type; // EMAIL or SMS
	
	private int attempts = 0;
	
	private boolean verified = false;
	
	@Column(name = "created_at", nullable = false)
	private Long createdAt = System.currentTimeMillis();
	
	@Column(name = "expires_at", nullable = false)
	private Long expiresAt;
	
	public boolean isExpired() {
		return System.currentTimeMillis() > expiresAt;
	}
	
	public boolean isMaxAttemptsExceeded() {
		return attempts >= 5;
	}
}
