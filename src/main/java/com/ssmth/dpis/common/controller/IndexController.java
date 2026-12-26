package com.ssmth.dpis.common.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class IndexController {

	private static final Logger logger = LoggerFactory.getLogger(IndexController.class);

	@GetMapping({ "/", "/login" })
	public String index(HttpServletRequest request, Model model) {

		logger.info("Login page requested | URI={}", request.getRequestURI());

		HttpSession session = request.getSession(false);

		if (session != null) {
			Object msg = session.getAttribute("LOGIN_ERROR_MESSAGE");

			if (msg != null) {
				logger.warn("Login failed due to invalid credentials");
				model.addAttribute("loginErrorMessage", msg.toString());
				session.removeAttribute("LOGIN_ERROR_MESSAGE");
			} else {
				logger.debug("No login error message found in session");
			}
		} else {
			logger.debug("No active session found for login request");
		}

		return "common/index";
	}
}
