package com.rydzo.auth.controller;

import com.rydzo.auth.dto.AadhaarVerifyRequest;
import com.rydzo.auth.service.AadhaarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth/aadhaar")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AadhaarController {
	
	@Autowired
	private AadhaarService aadhaarService;
	
	@PostMapping("/initiate")
	public ResponseEntity<?> initiateAadhaarVerification(@RequestParam String aadhaarNumber, 
													   @RequestParam String userEmail) {
		try {
			aadhaarService.initiateAadhaarVerification(aadhaarNumber, userEmail);
			Map<String, String> response = new HashMap<>();
			response.put("message", "Aadhaar verification initiated");
			response.put("aadhaarNumber", aadhaarNumber);
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return error(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	
	@PostMapping("/verify")
	public ResponseEntity<?> verifyAadhaar(@Valid @RequestBody AadhaarVerifyRequest request) {
		try {
			aadhaarService.verifyAadhaar(request);
			Map<String, String> response = new HashMap<>();
			response.put("message", "Aadhaar verified successfully");
			response.put("aadhaarNumber", request.getAadhaarNumber());
			return ResponseEntity.ok(response);
		} catch (Exception e) {
			return error(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}
	
	private ResponseEntity<?> error(String message, HttpStatus status) {
		Map<String, Object> body = new HashMap<>();
		body.put("status", status.value());
		body.put("message", message);
		body.put("timestamp", System.currentTimeMillis());
		return new ResponseEntity<>(body, status);
	}
}
