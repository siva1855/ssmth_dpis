package com.ssmth.dpis.user.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ssmth.dpis.user.service.ChangePwdService;

import jakarta.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("/changePwd")
public class ChangePwdController {

	@Autowired
	private ChangePwdService changePwdService;

	@GetMapping
	public String viewForm() {
		return "user/changePwd";
	}

	@PostMapping("/checkCurrentPwd")
	@ResponseBody
	public String checkCurrentPassword(@RequestParam("currentPwd") String currentPwd, HttpServletRequest req) {

		String userId = (String) req.getSession().getAttribute("userId");
		if (userId == null) {
			return "INVALID";
		}
		return changePwdService.checkCurrentPassword(userId, currentPwd) ? "VALID" : "INVALID";
	}

	@PostMapping("/updatePwd")
	public String updatePassword(@RequestParam("newPwd") String newPwd, @RequestParam("confirmPwd") String confirmPwd,
			HttpServletRequest req, RedirectAttributes redirectAttrs) {

		try {
			String userId = (String) req.getSession().getAttribute("userId");
			changePwdService.updatePassword(userId, newPwd, confirmPwd);
			redirectAttrs.addAttribute("pwdChanged", "true");
		} catch (Exception e) {
			redirectAttrs.addAttribute("errorMsg", e.getMessage());
		}
		return "redirect:/changePwd";
	}

}
