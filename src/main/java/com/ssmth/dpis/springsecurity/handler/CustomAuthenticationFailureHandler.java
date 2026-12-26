package com.ssmth.dpis.springsecurity.handler;

import java.io.IOException;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.security.core.AuthenticationException;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationFailureHandler implements AuthenticationFailureHandler {

	@Override
	public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response,
			AuthenticationException exception) throws IOException, ServletException {

		String errorMessage = null;

		if (exception instanceof LockedException) {
			errorMessage = "Your account is locked. Please contact administrator.";
		} else if (exception instanceof DisabledException) {
			errorMessage = "Your account is disabled. Please contact administrator.";
		} else if (exception instanceof BadCredentialsException) {
			errorMessage = "Invalid username or password. please try again.";
		}

		// Store message in session (safe for redirect)
		request.getSession().setAttribute("LOGIN_ERROR_MESSAGE", errorMessage);

		// Redirect back to login page
		response.sendRedirect(request.getContextPath() + "/");
	}
	
}
