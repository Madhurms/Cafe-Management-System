package com.example.demo.restImpl;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.rest.DashboardRest;
import com.example.demo.service.DashboardService;


@RestController
public class DashboardRestImple implements DashboardRest
{

	@Autowired
	DashboardService dashboardService;
	
	
	@Override
	public ResponseEntity<Map<String, Object>> getCount() {
		
		return dashboardService.getCount();
	}

}
