package com.eeit.midterm.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.eeit.midterm.model.Spot;
import com.eeit.midterm.model.User.Role;
import com.eeit.midterm.service.SpotService;
import com.eeit.midterm.service.UserService;
import com.eeit.midterm.util.SessionUtil;

import jakarta.servlet.http.HttpSession;

@Controller
public class SpotController {

	@Autowired
	private SpotService spotService;

	@GetMapping("/spots")
	public String listSpots(@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "9") int size,
			@RequestParam(required = false) String keyword,
			Model model) {

		Pageable pageable = PageRequest.of(page, size);
		Page<Spot> spotPage;

		if (keyword != null && !keyword.trim().isEmpty()) {
			spotPage = spotService.searchSpots(keyword.trim(), pageable);
		} else {
			spotPage = spotService.getAllSpots(pageable);
		}

		model.addAttribute("spotPage", spotPage);
		model.addAttribute("spots", spotPage.getContent());
		model.addAttribute("currentPage", page);
		model.addAttribute("keyword", keyword == null ? "" : keyword);
		return "spot/list";
	}

	@GetMapping("/spots/{id}")
	public String viewSpot(@PathVariable Integer id, Model model) {
		Optional<Spot> spotOpt = spotService.findById(id);
		if (spotOpt.isEmpty()) {
			model.addAttribute("error", "找不到此景點");
			return "error/404";
		}
		model.addAttribute("spot", spotOpt.get());
		return "spot/view";
	}

	@GetMapping("/spots/new")
	public String showCreateForm(HttpSession session, Model model) {
		String username = (String) session.getAttribute("loginUsername");
		if (username == null) {
			return "error/401";
		}
		
		model.addAttribute("spot", new Spot());
		return "spot/create";
	}

	@PostMapping("/spots/newPost")
	public String createSpot(@ModelAttribute Spot spot,
			HttpSession session,
			RedirectAttributes ra) {

		String username = (String) session.getAttribute("loginUsername");
		if (username == null) {
			ra.addFlashAttribute("errorMessage", "請先登入才能新增景點");
			return "redirect:/users/login";
		}

		try {
			spotService.addNewSpot(spot, username);
			ra.addFlashAttribute("successMessage", "景點新增成功！");
		} catch (IllegalArgumentException e) {
			ra.addFlashAttribute("errorMessage", e.getMessage());
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "新增失敗：" + e.getMessage());
		}

		return "redirect:/spots/new";
	}

	@GetMapping("/spots/{id}/edit")
	public String showEditForm(@PathVariable Integer id, Model model, HttpSession session) {

		Optional<Spot> spotOpt = spotService.findById(id);
		if (spotOpt.isEmpty()) {
			return "error/404";
		}

		String username = (String) session.getAttribute("loginUsername");
		if (username == null) {
			return "error/401";
		}
		model.addAttribute("spot", spotOpt.get());
		return "spot/edit"; // 對應 templates/spot/edit.html
	}

	@PostMapping("/spots/{id}/edit")
	public String updateSpot(@PathVariable Integer id,
			@ModelAttribute Spot updatedSpot,
			HttpSession session,
			RedirectAttributes ra) {

		String username = (String) session.getAttribute("loginUsername");
		if (username == null) {
			ra.addFlashAttribute("errorMessage", "請先登入才能修改景點");
			return "users/login";
		}

		try {
			spotService.updateSpot(id, updatedSpot, username);
			ra.addFlashAttribute("successMessage", "更新成功！");
		} catch (Exception e) {
			ra.addFlashAttribute("errorMessage", "更新失敗：" + e.getMessage());
		}

		return "redirect:/spots/" + id;
	}

	@PostMapping("/spots/{id}/delete")
	public String deleteSpot(@PathVariable Integer id,
			HttpSession session,
			Model model) {

		String roleStr = (String) session.getAttribute("userRole");

		Role role = null;
		try {
			role = Role.valueOf(roleStr);
		} catch (IllegalArgumentException | NullPointerException e) {
			return "error/403";
		}

		if (role != Role.ADMIN) {
			return "error/403";
		}

		spotService.deleteById(id);
		model.addAttribute("successMessage", "刪除成功！");

		return "spot/delete-success";
	}

}
