package com.example.demo.jwt;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

@Service
public class JwtUtil 
{
	private final static String secretkey = "adfghjklqwertyuiop==zxcvbnmasdfghjkffjkghjfghgfdsdfghjkkgfdghjkjhgf";
	
	public String generateToken(String username, String role)
	{
		Map<String, Object> claims = new HashMap<>();
		claims.put("role", role);
		return Jwts.builder()
				.setClaims(claims)
				.setSubject(username)
				.setIssuedAt(new Date(System.currentTimeMillis()))
				.setExpiration(new Date(System.currentTimeMillis()+1000*60*60))
				.signWith(SignatureAlgorithm.HS256, secretkey).compact();
	}
	
	
	public String extractUsername(String token) 
	{
		return extractClaims(token, Claims :: getSubject);
	}

	public <T>  T extractClaims(String token, Function<Claims, T> claimResolver) {
		Claims claims = extractAllClaims(token);
		return claimResolver.apply(claims);
	}

	public Claims extractAllClaims(String token) {
		// TODO Auto-generated method stub
		return Jwts.parser().setSigningKey(secretkey).parseClaimsJws(token).getBody();
	}
	
	public Boolean tokenValidation(String token, UserDetails userDetails)
	{
		String username = extractUsername(token);
		return (username.equals(userDetails.getUsername()) && !istokenValied(token));
	}

	private boolean istokenValied(String token) {
		
		return extractTokenValidation(token).before(new Date());
	}

	private Date extractTokenValidation(String token) {
		
		return extractClaims(token, Claims:: getExpiration);
	}
	

}
