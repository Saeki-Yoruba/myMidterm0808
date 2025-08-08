package com.eeit.midterm.service;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.eeit.midterm.model.User;
import com.eeit.midterm.model.User.Role;
import com.eeit.midterm.repository.UserRepository;

@SpringBootTest
public class UserServiceTest {
	
	@Autowired
	UserService userService;
	@Autowired
	UserRepository usersRepo;
	@Autowired
	PasswordEncoder pwdEncoder;
	
	@Test
	public void createAdminAccount() {
	    if (usersRepo.findByUsername("admin").isPresent()) {
			Optional<User> admin = usersRepo.findByUsername("admin");
			User userAdmin = admin.get();
			userAdmin.setRole(Role.ADMIN);
			System.out.println("修改成功");
	        return;
	    }

	    User admin = new User();
	    admin.setUsername("admin");
	    admin.setPassword(pwdEncoder.encode("123"));
	    admin.setRole(Role.ADMIN);
	    admin.setCreatedBy("admin");
	    admin.setUpdatedBy("admin");

	    usersRepo.save(admin);
	    System.out.println("管理員帳號建立成功！");
	}
}
