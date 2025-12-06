//package com.pack.jwt;
//
//import java.util.Collection;
//import java.util.Collections;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.security.core.userdetails.UserDetails;
//
//import com.pack.pojo.User;
//
//public class UserPrincipal implements UserDetails
//{
//	private User users;
//	public UserPrincipal(User users) {
//		super();
//		this.users = users;
//	}
//
//
//	@Override
//	public Collection<? extends GrantedAuthority> getAuthorities() {
//		return Collections.singleton(new SimpleGrantedAuthority("USER"));
//	}
//
//	@Override
//	public String getPassword() {
//		// TODO Auto-generated method stub
//		return users.getPassword();
//	}
//
//	@Override
//	public String getUsername() {
//		// TODO Auto-generated method stub
//		return users.getEmail();
//	}
//	
//	public String getRole() 
//	{
//		return users.getRole();
//	}
//
//}





