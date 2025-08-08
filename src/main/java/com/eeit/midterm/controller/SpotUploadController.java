package com.eeit.midterm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.eeit.midterm.model.User.Role;
import com.eeit.midterm.service.SpotImportService;
import com.eeit.midterm.util.SessionUtil;

import jakarta.servlet.http.HttpSession;

@Controller
public class SpotUploadController {

	@Autowired
	private SpotImportService spotImportService;
	
	@GetMapping("/upload")
	public String showUploadPage() {
		return "spot/upload";
	}
	
	@PostMapping("/uploadPost")
	public String handleUpload(@RequestParam("file") MultipartFile file,
	                           HttpSession session,
	                           Model model) {
	    String username = (String) session.getAttribute("loginUsername");
	    String roleStr = (String) session.getAttribute("userRole");
	    Role role = null;

	    try {
	        role = Role.valueOf(roleStr); // 把字串轉 enum
	    } catch (Exception e) {
	        model.addAttribute("failMessage", "角色資訊錯誤！");
	        return "spot/upload";
	    }

	    if (username == null || role != Role.ADMIN) {
	        model.addAttribute("failMessage", "您沒有權限匯入資料！");
	        return "spot/upload";
	    }

	    try {
	        spotImportService.importCsv(file, username);
	        model.addAttribute("message", "上傳並匯入成功！");
	    } catch (Exception e) {
	        model.addAttribute("failMessage", "匯入失敗：" + e.getMessage());
	    }

	    return "spot/upload";
	}
	
}