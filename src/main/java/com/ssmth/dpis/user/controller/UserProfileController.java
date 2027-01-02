package com.ssmth.dpis.user.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ssmth.dpis.common.exception.FileHandlingException;
import com.ssmth.dpis.springsecurity.service.CustomUserDetails;
import com.ssmth.dpis.user.model.UserProfileFormModel;
import com.ssmth.dpis.user.service.UserProfileService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/userProfile")
public class UserProfileController {

	private static final Logger logger = LoggerFactory.getLogger(UserProfileController.class);

	@Autowired
	private UserProfileService userProfileService;

	@GetMapping
	public String viewProfile(Model model, HttpSession session, Authentication authentication) {
		String userName = resolveCurrentUserName(session, authentication);
		if (userName == null) {
			return "redirect:/login";
		}

		UserProfileFormModel form = userProfileService.getUserProfile(userName);
		model.addAttribute("userProfileForm", form);
		return "user/userProfile";
	}

	@PostMapping("/save")
	public String saveProfile(@Valid @ModelAttribute("userProfileForm") UserProfileFormModel form,
			BindingResult bindingResult,
			@RequestParam(value = "profilePhoto", required = false) MultipartFile profilePhoto,
			HttpSession session, Authentication authentication, Model model, RedirectAttributes redirectAttrs) {

		String userName = resolveCurrentUserName(session, authentication);
		if (userName == null) {
			return "redirect:/login";
		}

		if (bindingResult.hasErrors()) {
			userProfileService.populateReadOnlyFields(userName, form);
			return "user/userProfile";
		}

		try {
			String updatedDisplayName = userProfileService.saveOrUpdateProfile(userName, form, profilePhoto);
			session.setAttribute("userName", updatedDisplayName);
			redirectAttrs.addFlashAttribute("profileUpdated", true);
		} catch (FileHandlingException e) {
			logger.warn("Profile photo upload error for user '{}': {}", userName, e.getMessage());
			userProfileService.populateReadOnlyFields(userName, form);
			model.addAttribute("errorMsg", e.getMessage());
			return "user/userProfile";
		} catch (Exception e) {
			logger.error("Failed to update user profile for '{}': {}", userName, e.getMessage(), e);
			userProfileService.populateReadOnlyFields(userName, form);
			model.addAttribute("errorMsg", "Failed to update profile: " + e.getMessage());
			return "user/userProfile";
		}

		return "redirect:/userProfile";
	}

	@PostMapping("/removePhoto")
	public String removePhoto(HttpSession session, Authentication authentication, RedirectAttributes redirectAttrs) {
		String userName = resolveCurrentUserName(session, authentication);
		if (userName == null) {
			return "redirect:/login";
		}

		try {
			boolean removed = userProfileService.removeProfilePhoto(userName);
			if (removed) {
				redirectAttrs.addFlashAttribute("photoRemoved", true);
			} else {
				redirectAttrs.addFlashAttribute("errorMsg", "No profile photo found to remove.");
			}
		} catch (Exception e) {
			logger.error("Failed to remove profile photo for '{}': {}", userName, e.getMessage(), e);
			redirectAttrs.addFlashAttribute("errorMsg", "Unable to remove profile photo. Please try again.");
		}

		return "redirect:/userProfile";
	}

	private String resolveCurrentUserName(HttpSession session, Authentication authentication) {
		if (session != null) {
			Object sessionUser = session.getAttribute("userId");
			if (sessionUser instanceof String str && !str.isBlank()) {
				return str;
			}
		}
		if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
			return details.getUserMst().getUserName();
		}
		return null;
	}

}
