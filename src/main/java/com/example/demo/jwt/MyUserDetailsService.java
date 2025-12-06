

package com.example.demo.jwt;

import java.util.ArrayList;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.example.demo.dao.UserDao;
import com.example.demo.pojo.User;

@Service
public class MyUserDetailsService implements UserDetailsService
{
	@Autowired
	UserDao userDao;
	
	User user;

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
	{
		 user = userDao.findByEmailId(username);
		if(!Objects.isNull(user)) 
		{
			return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), new ArrayList<>());
			
		}else {
			throw new UsernameNotFoundException("user not found");	
		}
	}

	public User getUser() 
	{
		return user;
	}

}