package com.example.demo.serviceImple;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.constants.CafeConstants;
import com.example.demo.dao.UserDao;
import com.example.demo.jwt.JwtFilter;
import com.example.demo.jwt.JwtUtil;
import com.example.demo.jwt.MyUserDetailsService;
import com.example.demo.pojo.User;
import com.example.demo.service.UserService;
import com.example.demo.util.CafeUtils;
import com.example.demo.util.EmailUtils;
import com.example.demo.wrapper.UserWrapper;
import com.google.common.base.Strings;


@Service
public class UserServiceImple implements UserService
{
	
	@Autowired
	public UserDao userDao;
	
	
	@Autowired
	JwtUtil jwtUtil;
	
	
	@Autowired
	AuthenticationManager authenticationManager;
	
	
	@Autowired
	MyUserDetailsService myuserDetailsService;
	
	@Autowired
	JwtFilter jwtFilter;
	
	@Autowired
	EmailUtils emailUtils;
	
	BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

	@Override
	public ResponseEntity<String> signUp(Map<String, String> requestMap)
	{
		    //log.info("inside signUp{}", requestMap);
		try {
		if(validateSignUpMap(requestMap)) 
		{
			User user = userDao.findByEmailId(requestMap.get("email"));
			if(Objects.isNull(user)) 
			{
				requestMap.put("password", encoder.encode(requestMap.get("password")));
				userDao.save(getUserFromMap(requestMap));
				return CafeUtils.getResponseEntity("Successfully Registered. ", HttpStatus.OK);
			}else 
			{
				return CafeUtils.getResponseEntity("email Already Existed", HttpStatus.BAD_REQUEST);
			}
			
		}else 
		{
			return CafeUtils.getResponseEntity(CafeConstants.Invalid_Data, HttpStatus.BAD_REQUEST);
		}
		}catch (Exception ex)
		{
			ex.printStackTrace();
		}
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	private boolean validateSignUpMap(Map<String, String> requestMap) 
	{
		if(requestMap.containsKey("name") 
				&& requestMap.containsKey("contractNumber") 
				&& requestMap.containsKey("email")
				&& requestMap.containsKey("password")
		  ){
			return true;
		}
		return false;
	}
	
	
	private User getUserFromMap(Map<String, String> requestMap)
	{
		User user = new User();
		user.setName(requestMap.get("name"));
		user.setContractNumber(requestMap.get("contractNumber"));
		user.setEmail(requestMap.get("email"));
		user.setPassword(requestMap.get("password"));
		user.setStatus("true");
		user.setRole("Admin");
		return user;
	}

	@Override
	public ResponseEntity<String> login(Map<String, String> requestMap) {
		try {
		
		Authentication authentication = authenticationManager
				.authenticate(new UsernamePasswordAuthenticationToken(requestMap.get("email"), requestMap.get("password")));
		if(authentication.isAuthenticated()) 
		{
			if(myuserDetailsService.getUser().getStatus().equalsIgnoreCase("true")) 
			{
				return new ResponseEntity<String>("{\"token\":\""+jwtUtil.generateToken(myuserDetailsService.getUser().getEmail(), myuserDetailsService.getUser().getRole())+"\"}", HttpStatus.OK);
			}
			return new ResponseEntity<String>("{\"message\":\""+"wait for admin Approval. "+"\"}", HttpStatus.OK);
		}
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		return new ResponseEntity<String>("{\"message\":\""+"Bad Credentials. "+"\"}", HttpStatus.BAD_REQUEST);
	}

	@Override
	public ResponseEntity<List<UserWrapper>> getAllUser() {
		try
		{
			if(jwtFilter.isAdmin()) 
			{
				return new ResponseEntity<>(userDao.getAllUser(), HttpStatus.OK);
			}else 
			{
				return new ResponseEntity<>(new ArrayList<>(), HttpStatus.UNAUTHORIZED);
			}
		}
		catch(Exception ex) 
		{
			ex.printStackTrace();
		}

		return new ResponseEntity<List<UserWrapper>>(new ArrayList<>(), HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> update(Map<String, String> requestMap) {
		try
		{
			if(jwtFilter.isAdmin()) 
			{
				Optional<User>optional = userDao.findById(Integer.parseInt(requestMap.get("id")));
				if(!optional.isEmpty()) 
				{
					userDao.updateStatus(requestMap.get("status"), Integer.parseInt(requestMap.get("id")));
					sendMailToAllAdmin(requestMap.get("status"), optional.get().getEmail(), userDao.getAllAdmin());
					return CafeUtils.getResponseEntity("user status updated Successfully", HttpStatus.OK);
					
				}else {
					CafeUtils.getResponseEntity("User id doesn't not exist", HttpStatus.OK);
				}
			}else 
			{
				return CafeUtils.getResponseEntity(CafeConstants.UNAUTHORIZED_ACCESS, HttpStatus.UNAUTHORIZED);
			}
			
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	private void sendMailToAllAdmin(String status, String user, List<String> allAdmin) {
		allAdmin.remove(jwtFilter.getCurrentUser());
		if(status!=null && status.equalsIgnoreCase("true")) 
		{
			emailUtils.sendSimpleMessage(jwtFilter.getCurrentUser(), "Account Approve", "USER:-" + user + "\n is approved by \n ADMIN:-" + jwtFilter.getCurrentUser(), allAdmin);
		}else {
			emailUtils.sendSimpleMessage(jwtFilter.getCurrentUser(), "Account Disable", "USER:-" + user + "\n is disabled by \n ADMIN:-" + jwtFilter.getCurrentUser(), allAdmin);
		}
		
	}

	@Override
	public ResponseEntity<String> checkToken() {
		
		return CafeUtils.getResponseEntity("true", HttpStatus.OK);
	}

	@Override
	public ResponseEntity<String> changePassword(Map<String, String> requestMap)
	{
		try 
		{
			User userObj = userDao.findByEmail(jwtFilter.getCurrentUser());
			if(!userObj.equals(null))
			{
				System.out.println("DBPassword"+userObj.getPassword()+ "Old Password"+requestMap.get("oldPassword"));
				boolean checkPassword=encoder.matches(requestMap.get("oldPassword"), userObj.getPassword());
				System.out.println("checkPassword==="+checkPassword);
				if(checkPassword) 
				{
					
					userObj.setPassword(requestMap.get("newPassword"));
					userDao.save(userObj);
					return CafeUtils.getResponseEntity("Password Updated Successfully", HttpStatus.OK); 
									
				}
				return CafeUtils.getResponseEntity("InCorrect old Password", HttpStatus.INTERNAL_SERVER_ERROR);
			}
			return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.BAD_REQUEST);
			
		}catch(Exception ex) 
		{
			ex.printStackTrace();
		}
		
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<String> forgotPassword(Map<String, String> requestMap)
	{
		try
		{
			User user =  userDao.findByEmail(requestMap.get("email"));
			if(!Objects.isNull(user) && !Strings.isNullOrEmpty(user.getEmail())) {
				emailUtils.forgotMail(user.getEmail(), "Credentials by Cafe Management System", user.getPassword());
				
			}
		  return CafeUtils.getResponseEntity("check your Mail for Credentials", HttpStatus.OK);
			
		}catch(Exception ex) 
		{
			ex.printStackTrace();
		}
		
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
	
	
}
