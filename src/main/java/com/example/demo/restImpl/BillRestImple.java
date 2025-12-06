package com.example.demo.restImpl;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.constants.CafeConstants;
import com.example.demo.pojo.Bill;
import com.example.demo.rest.BillRest;
import com.example.demo.service.BillService;
import com.example.demo.util.CafeUtils;


@RestController
public class BillRestImple implements BillRest
{

	@Autowired
	BillService billService;
	
	@Override
	public ResponseEntity<String> generateReport(Map<String, Object> request)
	{
		try 
		{
			return billService.generateReport(request);
			
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}

	@Override
	public ResponseEntity<List<Bill>> getBills() {
		try 
		{
			return billService.getBills();
			
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return null;
	}

	@Override
	public ResponseEntity<byte[]> getPdf(Map<String, Object> request)
	{
		try 
		{
			return billService.getPdf(request);
			
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return null;
	}

	@Override
	public ResponseEntity<String> deleteBill(Integer id)
	{
		try 
		{
			return billService.deleteBill(id);
			
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);

	}
}
