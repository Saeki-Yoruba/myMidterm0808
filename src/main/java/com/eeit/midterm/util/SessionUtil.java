package com.eeit.midterm.util;

import com.eeit.midterm.model.User.Role;

import jakarta.servlet.http.HttpSession;

public class SessionUtil {
    public static boolean isAdmin(HttpSession session) {
        Role role = (Role) session.getAttribute("userRole");
        if(role == null) {
        	return false;
        }
        return role == Role.ADMIN;
    }
}