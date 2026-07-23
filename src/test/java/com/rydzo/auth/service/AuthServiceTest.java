package com.rydzo.auth.service;

import com.rydzo.auth.dto.SignupRequest;
import com.rydzo.auth.dto.AuthResponse;
import com.rydzo.auth.entity.User;
import com.rydzo.auth.entity.UserRole;
import com.rydzo.auth.repository.UserRepository;
import com.rydzo.auth.util.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
	
	@Mock
	private UserRepository userRepository;
	
	@Mock
	private PasswordEncoder passwordEncoder;
	
	@Mock
	private JwtTokenProvider jwtTokenProvider;
	
	@Mock
	private OtpService otpService;
	
	@InjectMocks
	private AuthService authService;
	
	@Test
	public void testSignupSuccess() {
		SignupRequest request = new SignupRequest();
		request.setEmail("test@example.com");
		request.setPhone("9876543210");
		request.setFirstName("John");
		request.setLastName("Doe");
		request.setRole(UserRole.USER);
		
		when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
		when(userRepository.existsByPhone(request.getPhone())).thenReturn(false);
		
		User user = new User();
		user.setId(1L);
		user.setEmail(request.getEmail());
		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setRole(UserRole.USER);
		
		when(userRepository.save(any(User.class))).thenReturn(user);
		when(jwtTokenProvider.generateToken(anyString(), anyString())).thenReturn("token");
		when(jwtTokenProvider.generateRefreshToken(anyString())).thenReturn("refreshToken");
		when(jwtTokenProvider.getJwtExpirationMs()).thenReturn(86400000L);
		
		AuthResponse response = authService.signup(request);
		
		assertNotNull(response);
		assertNotNull(response.getAccessToken());
		assertNotNull(response.getRefreshToken());
		assertEquals("token", response.getAccessToken());
		verify(userRepository, times(1)).save(any(User.class));
	}
	
	@Test
	public void testSignupWithDuplicateEmail() {
		SignupRequest request = new SignupRequest();
		request.setEmail("test@example.com");
		request.setPhone("9876543210");
		request.setFirstName("John");
		request.setLastName("Doe");
		
		when(userRepository.existsByEmail(request.getEmail())).thenReturn(true);
		
		assertThrows(Exception.class, () -> authService.signup(request));
	}
}
