package com.eeit.midterm.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.eeit.midterm.model.User;
import com.eeit.midterm.model.User.Role;
import com.eeit.midterm.repository.UserRepository;

@Service
public class UserService {
	@Autowired
	private PasswordEncoder pwdEncoder;

	@Autowired
	private UserRepository userRepository;
	
	public User register(String username, String pwd) {
		
	    User user = new User();
	    
	    user.setUsername(username);
	    user.setPassword(pwdEncoder.encode(pwd));
	    user.setRole(Role.USER);
	    user.setCreatedBy(username);
	    user.setUpdatedBy(username);
	    
	    return userRepository.save(user);
	}
	
	public Optional<User> findUsersByUsername(String username){
		return userRepository.findByUsername(username);
	}
	
	public User checkLogin(String username, String pwd) {	
		
		Optional<User> optional = userRepository.findByUsername(username);
		
		if(optional.isEmpty()) {
			return null;
		}
		
		User user = optional.get();
		boolean result = pwdEncoder.matches(pwd, optional.get().getPassword());		
		if(result) {
			return user;
		}	
		
		return null;
	}

	public User changePassword(String username,String oldPass, String newPass) {
		
		Optional<User> userOpt = userRepository.findByUsername(username);
		
		if(userOpt.isPresent()) {
			User user = userOpt.get();
			if (pwdEncoder.matches(oldPass, user.getPassword())) {
	            user.setPassword(pwdEncoder.encode(newPass));
	            user.setUpdatedBy(user.getUsername());
	            return userRepository.save(user);
	        }
		}
		
		return null;
	}
}
