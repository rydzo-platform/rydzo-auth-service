package com.rydzo.auth.service;

import com.rydzo.auth.dto.*;
import com.rydzo.auth.entity.User;
import com.rydzo.auth.entity.UserRole;
import com.rydzo.auth.exception.BadRequestException;
import com.rydzo.auth.exception.ResourceNotFoundException;
import com.rydzo.auth.repository.UserRepository;
import com.rydzo.auth.util.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private JwtTokenProvider jwtTokenProvider;
	
	@Autowired
	private OtpService otpService;
	
	public AuthResponse signup(SignupRequest request) {
		if (userRepository.existsByEmail(request.getEmail())) {
			throw new BadRequestException("Email already registered");
		}
		
		if (request.getPhone() != null && userRepository.existsByPhone(request.getPhone())) {
			throw new BadRequestException("Phone number already registered");
		}
		
		User user = new User();
		user.setEmail(request.getEmail());
		user.setPhone(request.getPhone());
		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setRole(request.getRole() != null ? request.getRole() : UserRole.USER);
		user.setPassword(null); // No password initially, use OTP
		
		user = userRepository.save(user);
		
		// Send OTP for email verification
		OtpRequest otpRequest = new OtpRequest();
		otpRequest.setContactInfo(request.getEmail());
		otpRequest.setType("EMAIL");
		otpService.sendOtp(otpRequest);
		
		return generateAuthResponse(user);
	}
	
	public AuthResponse login(LoginRequest request) {
		User user;
		
		if (request.isUseOtp()) {
			// OTP-based login
			String contactInfo = request.getEmail() != null ? request.getEmail() : request.getPhone();
			user = userRepository.findByEmail(contactInfo)
				.or(() -> userRepository.findByPhone(contactInfo))
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
			
			// Verify OTP
			OtpVerifyRequest otpVerifyRequest = new OtpVerifyRequest();
			otpVerifyRequest.setContactInfo(contactInfo);
			otpVerifyRequest.setOtp(request.getOtp());
			otpService.verifyOtp(otpVerifyRequest);
		} else {
			// Password-based login
			String email = request.getEmail();
			user = userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
			
			if (user.getPassword() == null || 
				!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
				throw new BadRequestException("Invalid credentials");
			}
		}
		
		if (!user.isEnabled()) {
			throw new BadRequestException("User account is disabled");
		}
		
		return generateAuthResponse(user);
	}
	
	public AuthResponse refreshToken(RefreshTokenRequest request) {
		String email = jwtTokenProvider.extractEmail(request.getRefreshToken());
		
		User user = userRepository.findByEmail(email)
			.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		
		return generateAuthResponse(user);
	}
	
	private AuthResponse generateAuthResponse(User user) {
		String accessToken = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().toString());
		String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());
		
		UserDTO userDTO = new UserDTO();
		userDTO.setId(user.getId());
		userDTO.setEmail(user.getEmail());
		userDTO.setPhone(user.getPhone());
		userDTO.setFirstName(user.getFirstName());
		userDTO.setLastName(user.getLastName());
		userDTO.setRole(user.getRole());
		userDTO.setAadhaarVerified(user.isAadhaarVerified());
		userDTO.setEmailVerified(user.isEmailVerified());
		userDTO.setPhoneVerified(user.isPhoneVerified());
		
		return AuthResponse.builder()
			.accessToken(accessToken)
			.refreshToken(refreshToken)
			.tokenType("Bearer")
			.expiresIn(jwtTokenProvider.getJwtExpirationMs() / 1000)
			.user(userDTO)
			.build();
	}
}
