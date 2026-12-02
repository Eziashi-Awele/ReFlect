package com.reflect.reflect;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
	}

	public RegisterResponse register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
		}

		String passwordHash = passwordEncoder.encode(request.password());
		User user = new User(request.firstName(), request.lastName(), request.email(), request.programme(),
				passwordHash);
		try {
			return RegisterResponse.from(userRepository.save(user));
		} catch (DataIntegrityViolationException exception) {
			if (userRepository.existsByEmail(request.email())) {
				throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered", exception);
			}
			throw exception;
		}
	}
}
