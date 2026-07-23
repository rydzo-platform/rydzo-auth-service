package com.rydzo.auth.repository;

import com.rydzo.auth.entity.OtpVerification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends JpaRepository<OtpVerification, Long> {
	
	Optional<OtpVerification> findByContactInfoAndOtpAndVerifiedFalse(String contactInfo, String otp);
	
	Optional<OtpVerification> findLatestByContactInfo(String contactInfo);
}
