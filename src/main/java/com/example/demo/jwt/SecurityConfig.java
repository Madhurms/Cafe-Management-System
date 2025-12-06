package com.example.demo.jwt;
import java.io.FileReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig 
{
	@Autowired
	JwtFilter jwtFilter;
	
	@Autowired
	MyUserDetailsService myUserDetailsService;
	
	@Bean
	public AuthenticationProvider authenticationProvider() 
	{
		System.out.println("******AuthenticationProvider*******");
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(myUserDetailsService);
		provider.setPasswordEncoder(new BCryptPasswordEncoder(12));
		return provider;
	}
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception 
	{
		System.out.println("******SecurityFilterChain*******");
		 http.csrf(Customizer->Customizer.disable());
		 http.headers(headers->headers.frameOptions().disable());
		 http.authorizeHttpRequests(request->request
				 .requestMatchers("/user/signup", "/user/login", "/h2-console/**", "/user/forgotPassword")
				 .permitAll()
				 .anyRequest()
				 .authenticated());
		 http.sessionManagement(session-> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
		 http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
		 
		 return http.build();
	}
	
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception 
	{
		System.out.println("******AuthenticationManager*******");
		return config.getAuthenticationManager();
	}

}