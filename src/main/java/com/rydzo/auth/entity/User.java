package com.rydzo.auth.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(unique = true, nullable = false)
	private String email;
	
	@Column(unique = true)
	private String phone;
	
	private String password;
	
	@Column(unique = true)
	private String aadhaarNumber;
	
	private String firstName;
	private String lastName;
	
	@Enumerated(EnumType.STRING)
	private UserRole role;
	
	private boolean aadhaarVerified;
	private boolean emailVerified;
	private boolean phoneVerified;
	
	private boolean enabled = true;
	
	@Column(name = "created_at", nullable = false, updatable = false)
	private Long createdAt = System.currentTimeMillis();
	
	@Column(name = "updated_at")
	private Long updatedAt = System.currentTimeMillis();
}
