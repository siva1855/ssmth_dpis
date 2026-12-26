package com.ssmth.dpis.user.controller;

import java.time.LocalTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ssmth.dpis.springsecurity.service.CustomUserDetails;
import com.ssmth.dpis.user.model.LoginFormModel;
import com.ssmth.dpis.user.service.LoginService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

	private static final Logger logger = LoggerFactory.getLogger(LoginController.class);
	
	@Autowired
	private LoginService loginService;
	
	@GetMapping("/getLogin")
	public String getLogin(Model model, @ModelAttribute("loginFormModel") LoginFormModel loginFormModel,
			Authentication authentication, HttpServletRequest request, RedirectAttributes redirect,
			HttpSession session) {
		logger.info("===LoginController class getLogin() started {}");
		CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

		// String userId=user.getUsername();

		session.setAttribute("userName", user.getUserMst().getDisplayUserName());
		session.setAttribute("userId", user.getUserMst().getUserName());
		LocalTime newLastLoginTime = LocalTime.now();
		session.setAttribute("lastLoginTime", newLastLoginTime);
		return "redirect:/home";
	}

	@GetMapping("/home")
	public String home(Model model, HttpServletRequest request, RedirectAttributes redirect,
			Authentication authentication) {
		HttpSession session = request.getSession(false);

		try {
			logger.info("===LoginController class home() started {}");
			CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
			// Long role_code=user.getEmployee().getRole().getRoleId();
			Integer role_code = user.getUserMst().getRole().getRoleId();
			if (role_code != null) {
				 List<?> serviceMenuList= loginService.getUserServicesMenuList(role_code);
				 System.out.println("userServicesMenuList----"+serviceMenuList);
				 session.setAttribute("serviceMenuList", serviceMenuList);
			}
		} catch (Exception e) {
			e.printStackTrace();
			model.addAttribute("error", "something went wrong");
			return "redirect:/login";
		}
		return "common/userHomePage";
	}

}
