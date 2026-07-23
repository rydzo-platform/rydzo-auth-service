package com.rydzo.auth.service;

import com.rydzo.auth.entity.User;
import com.rydzo.auth.entity.UserRole;
import com.rydzo.auth.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
public class OAuth2UserService extends DefaultOAuth2UserService {
	
	@Autowired
	private UserRepository userRepository;
	
	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		OAuth2User oAuth2User = super.loadUser(userRequest);
		
		String email = oAuth2User.getAttribute("email");
		String name = oAuth2User.getAttribute("name");
		String registrationId = userRequest.getClientRegistration().getRegistrationId();
		
		// Find or create user
		User user = userRepository.findByEmail(email)
			.orElseGet(() -> {
				User newUser = new User();
				newUser.setEmail(email);
				newUser.setFirstName(name != null ? name.split(" ")[0] : "");
				newUser.setLastName(name != null && name.split(" ").length > 1 ? name.split(" ")[1] : "");
				newUser.setRole(UserRole.USER);
				newUser.setEmailVerified(true); // OAuth providers already verified email
				return userRepository.save(newUser);
			});
		
		return oAuth2User;
	}
}
