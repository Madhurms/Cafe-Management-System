package com.example.demo.serviceImple;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import org.apache.pdfbox.io.IOUtils;
import org.json.JSONArray;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.demo.constants.CafeConstants;
import com.example.demo.dao.BillDao;
import com.example.demo.jwt.JwtFilter;
import com.example.demo.pojo.Bill;
import com.example.demo.service.BillService;
import com.example.demo.util.CafeUtils;
import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.FontFactory;

import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;


@Service
public class BillServiceImple implements BillService
{
	@Autowired
	JwtFilter jwtFilter;
	
	@Autowired
	BillDao billDao;

	private double subTotal;

	@Override
	public ResponseEntity<String> generateReport(Map<String, Object> requestMap)
	{
		try 
		{
			System.out.println(requestMap.toString());
			String fileName;
			double total = 0;
			if(validateRequestMap(requestMap))
			{
				if(requestMap.containsKey("isGenerate") && !(Boolean) requestMap.containsKey("isGenerate"))
				{
					fileName = (String) requestMap.get("uuid");
					
				}else 
				{
					fileName = CafeUtils.getUUID();
					requestMap.put("uuid", fileName);
					insertBill(requestMap);
				}
				
				String data = "Name: "+ requestMap.get("name") + "\n" + "Contact Number: "+ requestMap.get("contactNumber")
				 +"\n"+ "Email: "+ requestMap.get("email") +"\n"+ "PaymentMethod: "+ requestMap.get("paymentMethod");
				
				Document document = new Document();
				
				PdfWriter.getInstance(document, new FileOutputStream(CafeConstants.Store_Location + "\\" + fileName + ".pdf"));
				
				document.open();
				
				setRectanglePdf(document);
				
				Paragraph chunk = new Paragraph("Cafe Management Sysytem", getFont("Header"));
				
				chunk.setAlignment(Element.ALIGN_CENTER);
				
				document.add(chunk);
				
				Paragraph paragraph = new Paragraph(data +"\n \n", getFont("Data"));
				document.add(paragraph);
				
				PdfPTable table = new PdfPTable(5);
				
				table.setWidthPercentage(100);
				addTableHeader(table);
				
				JSONArray jsonArry = CafeUtils.getJsonArrayFromString((String)requestMap.get("productDetails"));
				for(int i=0; i<jsonArry.length(); i++) 
				{
					addRow(table, CafeUtils.getMapFromJson(jsonArry.getString(i)));
					total = total + subTotal;
				}
				document.add(table);
			     
				//requestMap.get("totalAmount")
				Paragraph footer = new Paragraph("Total : " + total+"\n"
				+"Thank you for visiting please visit again!", getFont("Data"));
				document.add(footer);
				
				document.close();
				
				return new ResponseEntity<>("{\"uuid\":\"" + fileName +"\"}", HttpStatus.OK);
				
				
			}
			return CafeUtils.getResponseEntity("Required Result not found", HttpStatus.BAD_REQUEST);
			
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	private void addRow(PdfPTable table, Map<String, Object> data) {
		 
		table.addCell((String)data.get("name"));
		table.addCell((String)data.get("category"));
		table.addCell((String)data.get("quantity"));
		table.addCell(Double.toString((double) data.get("price")));
		//double a = (int)data.get("quantity") * (double)data.get("price");
		
		String q = data.get("quantity").toString();
		String p = data.get("price").toString();
		
		  Double total=  Integer.parseInt(q)*Double.parseDouble(p);
		
		//data.put("total", a);
		table.addCell(Double.toString(total));
		//Double.toString((double) data.get("total"))
		subTotal = total;
		
	}

	private void addTableHeader(PdfPTable table)
	{
		Stream.of("Name", "Category", "Quantity", "Price","Sub-Total").forEach(columnTitle->
		{
			PdfPCell header = new PdfPCell();
			header.setBackgroundColor(BaseColor.LIGHT_GRAY);
			header.setBorderWidth(2);
			header.setPhrase(new Phrase(columnTitle));
			header.setBackgroundColor(BaseColor.YELLOW);
			header.setHorizontalAlignment(Element.ALIGN_CENTER);
			header.setVerticalAlignment(Element.ALIGN_CENTER);
			table.addCell(header);
		});
		
		
	}

	private Font getFont(String type) {
		switch (type) {
		case "Header": {
			
			Font headerFont= FontFactory.getFont(FontFactory.HELVETICA_BOLDOBLIQUE, 18, BaseColor.BLACK);
			headerFont.setStyle(Font.BOLD);
			return headerFont;
		}
		case "Data":{
			
			Font dataFont = FontFactory.getFont(FontFactory.TIMES_ROMAN, 11, BaseColor.BLACK);
			dataFont.setStyle(Font.BOLD);
			return dataFont;
			
		}
		default:
			return new Font();
		}
	
	}

	private void setRectanglePdf(Document document) throws DocumentException
	{
		Rectangle rectangle = new Rectangle(577, 825, 18,15);
		rectangle.enableBorderSide(1);
		rectangle.enableBorderSide(2);
		rectangle.enableBorderSide(4);
		rectangle.enableBorderSide(8);
		rectangle.setBorderColor(BaseColor.BLACK);
		rectangle.setBorderWidth(1);
		document.add(rectangle);
		
		
	}

	private void insertBill(Map<String, Object> requestMap)
	{
		try 
		{
			Bill bill = new Bill();
			bill.setUuid((String) requestMap.get("uuid"));
			bill.setName((String) requestMap.get("name"));
			bill.setEmail((String) requestMap.get("email"));
			bill.setContractNumber((String) requestMap.get("contactNumber"));
			bill.setPaymentMethod((String) requestMap.get("paymentMethod"));
			bill.setTotal(Integer.parseInt((String) requestMap.get("totalAmount")));
			bill.setProductionDetail((String) requestMap.get("productDetails"));
			bill.setCreatedBy(jwtFilter.getCurrentUser());
			billDao.save(bill);
		}catch(Exception ex) 
		{
			ex.printStackTrace();
		}
		
	}

	private boolean validateRequestMap(Map<String, Object> requestMap) {
		
		return requestMap.containsKey("name")
				&& requestMap.containsKey("contactNumber")
				&& requestMap.containsKey("email")
				&& requestMap.containsKey("paymentMethod")
				&& requestMap.containsKey("productDetails")
				&& requestMap.containsKey("totalAmount");
				
	}

	@Override
	public ResponseEntity<List<Bill>> getBills() 
	{
		List<Bill> list = new ArrayList<Bill>();
		if(jwtFilter.isAdmin()) 
		{
			list = billDao.getAllBills();
		}else 
		{
			list = billDao.getBillByUserName(jwtFilter.getCurrentUser());
		}
		
		return new ResponseEntity<>(list, HttpStatus.OK);
	}

	@Override
	public ResponseEntity<byte[]> getPdf(Map<String, Object> request) {
		try 
		{
			byte[]  byteArray = new byte[0];
			
			if(!request.containsKey("uuid") && validateRequestMap(request)) 
			{
				return new ResponseEntity<>(byteArray, HttpStatus.BAD_REQUEST);
			}	
			
			String filePath = CafeConstants.Store_Location+"\\"+(String) request.get("uuid")+".pdf";
				
			if(CafeUtils.isFileExist(filePath)) 
			{
				byteArray = getByteArray(filePath);
				return new ResponseEntity<>(byteArray, HttpStatus.OK);
			}else 
			{
				request.put("isGenerate", false);
				generateReport(request);
				byteArray = getByteArray(filePath);
				return new ResponseEntity<>(byteArray, HttpStatus.OK);
			}
				
			
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return null;
		
	}

	private byte[] getByteArray(String filePath) throws Exception
	{
		File initialFile = new File(filePath);
		java.io.InputStream targetStream = new FileInputStream(initialFile);
		byte[] byteArray = IOUtils.toByteArray(targetStream);
		targetStream.close();
		return byteArray;
	}
	
	public ResponseEntity<String> deleteBill(Integer id)
	{
		try 
		{	
			 Optional optional = billDao.findById(id);
			 if(!optional.isEmpty()) 
			 {
				 billDao.deleteById(id);
				 return CafeUtils.getResponseEntity("Bill Deleted Successfully", HttpStatus.OK);
			 }
			 return CafeUtils.getResponseEntity("Bill id does not exit ", HttpStatus.OK);
			
		}catch(Exception ex)
		{
			ex.printStackTrace();
		}
		
		return CafeUtils.getResponseEntity(CafeConstants.SOMETHING_WENT_WRONG, HttpStatus.INTERNAL_SERVER_ERROR);
		
	}

	
	
	
}
