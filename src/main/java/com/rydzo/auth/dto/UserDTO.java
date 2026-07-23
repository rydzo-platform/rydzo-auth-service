package com.rydzo.auth.dto;

import com.rydzo.auth.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
	
	private Long id;
	private String email;
	private String phone;
	private String firstName;
	private String lastName;
	private UserRole role;
	private boolean aadhaarVerified;
	private boolean emailVerified;
	private boolean phoneVerified;
}
