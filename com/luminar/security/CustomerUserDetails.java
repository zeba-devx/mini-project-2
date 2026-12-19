/**
 * @author : Zeba T A
 * @purpose Custom implementation of Spring Security's UserDetails interface.Wraps the application's User entity and provides user authentication
 *			 information, including username, password, authorities and account status.
 * @version 1.0
 * @since 2026 
 */
package com.luminar.security;

import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.luminar.entity.User;

public class CustomerUserDetails implements UserDetails {
	
	private static final long serialVersionUID = 1L;
	private final User user;
	
	public CustomerUserDetails(User user) {
		this.user = user;
	}

	/**
	 * Returns the authorities assigned to the user based on their role.
	 */
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		
		return Collections.singletonList(new SimpleGrantedAuthority(user.getRole()));
	}
	//=======================================================================================================================================
	@Override
	public @Nullable String getPassword() {
		return user.getPassword();
	}
	//=======================================================================================================================================


	@Override
	public String getUsername() {
		return user.getUsername();
	}
	
	//=======================================================================================================================================
	
	@Override
    public boolean isEnabled() {
        return user.getEnable();
    }
	
	//=======================================================================================================================================

	public User getUser() {
	    return user;
	}

}
