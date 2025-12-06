package com.example.demo.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;

import com.example.demo.pojo.Bill;


public interface BillService {

	ResponseEntity<String> generateReport(Map<String, Object> request);

	ResponseEntity<List<Bill>> getBills();

	ResponseEntity<byte[]> getPdf(Map<String, Object> request);

	ResponseEntity<String> deleteBill(Integer id);

}
