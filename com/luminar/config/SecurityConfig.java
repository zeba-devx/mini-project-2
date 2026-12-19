/**
 * @author Zeba T A
 * @purpose Security configuration for the crane management system application.
 * @since 2026
 * 
 **/

package com.luminar.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

	@Autowired
	private CustomAuthenticationSuccessHandler successHandler;

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		http.authorizeHttpRequests(auth -> auth
				.requestMatchers("/", "/login", "/registration", "/register", "/css/**", "/js/**", "/images/**")
				.permitAll().requestMatchers("/admin/**").hasRole("ADMIN").requestMatchers("/customer/**")
				.hasRole("CUSTOMER").anyRequest().authenticated())

				.formLogin(form -> form.loginPage("/").loginProcessingUrl("/login").successHandler(successHandler)
						.permitAll())

				.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/").invalidateHttpSession(true)
						.clearAuthentication(true).deleteCookies("JSESSIONID")

				);

		return http.build();
	}
}
