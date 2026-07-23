package com.rydzo.auth.controller;

import com.rydzo.auth.dto.*;
import com.rydzo.auth.service.AuthService;
import com.rydzo.auth.service.OtpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {
	
	@Autowired
	private AuthService authService;
	
	@Autowired
	private OtpService otpService;
	
	@PostMapping("/signup")
	public ResponseEntity<?> signup(@Valid @RequestBody SignupRequest request) {
		try {
			AuthResponse response = authService.signup(request);
			return ResponseEntity.status(HttpStatus.CREATED).body(response);
		} catch (Exception e) {
			return error(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	
	@PostMapping("/login")
	public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
		try {
			AuthResponse response = authService.login(request);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return error(e.getMessage(), HttpStatus.UNAUTHORIZED);
		}
	}
	
	@PostMapping("/refresh-token")
	public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
		try {
			AuthResponse response = authService.refreshToken(request);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return error(e.getMessage(), HttpStatus.UNAUTHORIZED);
		}
	}
	
	@PostMapping("/send-otp")
	public ResponseEntity<?> sendOtp(@Valid @RequestBody OtpRequest request) {
		try {
			otpService.sendOtp(request);
			Map<String, String> response = new HashMap<>();
			response.put("message", "OTP sent successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return error(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	
	@PostMapping("/verify-otp")
	public ResponseEntity<?> verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
		try {
			boolean result = otpService.verifyOtp(request);
			Map<String, Object> response = new HashMap<>();
			response.put("verified", result);
			response.put("message", "OTP verified successfully");
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return error(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	
	@GetMapping("/health")
	public ResponseEntity<?> health() {
		Map<String, String> response = new HashMap<>();
		response.put("status", "UP");
		response.put("service", "Rydzo Auth Service");
		return ResponseEntity.ok(response);
	}
	
	private ResponseEntity<?> error(String message, HttpStatus status) {
		Map<String, Object> body = new HashMap<>();
		body.put("status", status.value());
		body.put("message", message);
		body.put("timestamp", System.currentTimeMillis());
		return new ResponseEntity<>(body, status);
	}
}
