package com.eeit.midterm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.eeit.midterm.model.User;
import com.eeit.midterm.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class UserController {
	
	@Autowired
	private UserService userService;
	
	@GetMapping("/users/register")
	public String showRegisterPage() {
		
	    return "users/register";
	}

	@PostMapping("/users/registerPost")
	public String register(
	        @RequestParam String username,
	        @RequestParam String password,
	        Model model) {

	    if (userService.findUsersByUsername(username).isPresent()) {
	        model.addAttribute("error", "此帳號已被使用");
	        return "users/register";
	    }

	    userService.register(username, password);

	    model.addAttribute("success", "註冊成功，請登入！");
	    
	    return "users/register";
	}
	
	@GetMapping("/users/login")
	public String login() {
		
		return "users/login";
	}
	
	@PostMapping("/users/loginPost")
	public String loginPost(@RequestParam String username,
			@RequestParam String pwd,
			Model model,
			HttpSession httpSession) {
		
		User usersResult = userService.checkLogin(username, pwd);
		
		if(usersResult == null) {
			model.addAttribute("errMsg", "帳號密碼錯誤");
		}else {
			httpSession.setAttribute("loginUsername", usersResult.getUsername());
			httpSession.setAttribute("loginUserId", usersResult.getId());
			httpSession.setAttribute("userRole", usersResult.getRole().name());
			
			model.addAttribute("okMsg", "即將前往首頁");
		}
		
		return "users/login";
	}
	
	@GetMapping("/users/changePassword")
    public String showChangePasswordForm() {
		
        return "users/changePassword";
    }

    @PostMapping("/users/changePassword")
    public String handleChangePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            HttpSession session,
            Model model) {

        String username = (String) session.getAttribute("loginUsername");

        if (username == null) {
            model.addAttribute("error", "請先登入！");
            return "users/login";
        }

        User updated = userService.changePassword(username, oldPassword, newPassword);
        if (updated != null) {
            model.addAttribute("success", "密碼修改成功！");
        } else {
            model.addAttribute("error", "原密碼錯誤，請重試！");
        }

        return "users/changePassword";
    }
	
	@GetMapping("/logout")
	public String logout(HttpSession httpSession, Model model) {
		httpSession.removeAttribute("loginUsername");
		httpSession.removeAttribute("loginUserId");
		httpSession.removeAttribute("userRole");
		
		model.addAttribute("logoutOK", "登出成功");
		
		return "index";
	}

}