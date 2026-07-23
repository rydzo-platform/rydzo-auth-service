package com.rydzo.auth.controller;

import com.rydzo.auth.dto.AuthResponse;
import com.rydzo.auth.dto.UserDTO;
import com.rydzo.auth.entity.User;
import com.rydzo.auth.repository.UserRepository;
import com.rydzo.auth.util.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/oauth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class OAuth2Controller {
	
	@Autowired
	private UserRepository userRepository;
	
	@Autowired
	private JwtTokenProvider jwtTokenProvider;
	
	@GetMapping("/callback")
	public ResponseEntity<?> handleOAuth2Callback(OAuth2AuthenticationToken authentication) {
		try {
			OAuth2User oAuth2User = authentication.getPrincipal();
			String email = oAuth2User.getAttribute("email");
			String provider = authentication.getAuthorizedClientRegistrationId();
			
			User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));
			
			String accessToken = jwtTokenProvider.generateToken(user.getEmail(), user.getRole().toString());
			String refreshToken = jwtTokenProvider.generateRefreshToken(user.getEmail());
			
			UserDTO userDTO = new UserDTO();
			userDTO.setId(user.getId());
			userDTO.setEmail(user.getEmail());
			userDTO.setFirstName(user.getFirstName());
			userDTO.setLastName(user.getLastName());
			userDTO.setRole(user.getRole());
			userDTO.setEmailVerified(user.isEmailVerified());
			
			AuthResponse response = AuthResponse.builder()
				.accessToken(accessToken)
				.refreshToken(refreshToken)
				.tokenType("Bearer")
				.expiresIn(jwtTokenProvider.getJwtExpirationMs() / 1000)
				.user(userDTO)
				.build();
			
			Map<String, Object> result = new HashMap<>();
			result.put("provider", provider);
			result.put("auth", response);
			
			return ResponseEntity.ok(result);
		} catch (Exception e) {
			return error(e.getMessage(), 401);
		}
	}
	
	@GetMapping("/user-info")
	public ResponseEntity<?> getUserInfo(OAuth2AuthenticationToken authentication) {
		try {
			if (authentication == null) {
				return error("Not authenticated", 401);
			}
			
			OAuth2User oAuth2User = authentication.getPrincipal();
			Map<String, Object> userInfo = new HashMap<>(oAuth2User.getAttributes());
			userInfo.put("provider", authentication.getAuthorizedClientRegistrationId());
			
			return ResponseEntity.ok(userInfo);
		} catch (Exception e) {
			return error(e.getMessage(), 401);
		}
	}
	
	private ResponseEntity<?> error(String message, int status) {
		Map<String, Object> body = new HashMap<>();
		body.put("status", status);
		body.put("message", message);
		body.put("timestamp", System.currentTimeMillis());
		return ResponseEntity.status(status).body(body);
	}
}
