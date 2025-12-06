
package com.example.demo.jwt;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter 
{
	@Autowired
	JwtUtil jwtUtil;
	
	@Autowired
	MyUserDetailsService myUserDetailsService;
	
    String username = null;
	
	//int role = 0;
	
	Claims claims = null;

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException
	{
		
		System.out.println("******doFilterInternal*******");
		String authHeader = request.getHeader("Authorization");
		String token = null;
		username = null;
		
		if(authHeader!=null && authHeader.startsWith("Bearer ")) 
		{
			System.out.println("******authHeader*******");
			token = authHeader.substring(7);
			username = jwtUtil.extractUsername(token);
			claims =  jwtUtil.extractAllClaims(token);
		}
		
		if(username!=null) 
		{
			System.out.println("******usernameChecking*******");
			UserDetails userDetails = myUserDetailsService.loadUserByUsername(username);
			if(jwtUtil.tokenValidation(token, userDetails)) 
			{
				UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(username, userDetails.getAuthorities(), null);
				authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
				SecurityContextHolder.getContext().setAuthentication(authToken);
			}
			
		}
		System.out.println("******filterChain*******");
	filterChain.doFilter(request, response);	
	}
	
	public boolean isAdmin() 
	{
		return "admin".equalsIgnoreCase((String) claims.get("role"));
	}
	
	
	public boolean isUser() 
	{
		return "user".equalsIgnoreCase((String) claims.get("role"));
	}
	
	public String getCurrentUser() 
	{
		return username;
	}
}