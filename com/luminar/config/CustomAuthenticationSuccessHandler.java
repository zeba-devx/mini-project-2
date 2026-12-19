/**
 * @author Zeba T A
 * @purpose A custom authentication success handler for the crane management system application.
 * @since 2026
 */

package com.luminar.config;

import java.io.IOException;
import java.util.Collection;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {


		String redirectUrl="/";
		
		Collection<? extends GrantedAuthority> authorities=
				authentication.getAuthorities();
		
		for(GrantedAuthority authority: authorities) {
			String role= authority.getAuthority();
			if(role.equals("ROLE_ADMIN")) {
				redirectUrl="/admin/dashboard";
				break;
			}else if(role.equals("ROLE_CUSTOMER")) {
				redirectUrl="/customer/dashboard";
				break;
			}
		}
		
		response.sendRedirect(request.getContextPath()+redirectUrl);
		
	}

}
