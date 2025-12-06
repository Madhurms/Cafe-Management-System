package com.example.demo.pojo;

import java.io.Serializable;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.NamedQuery;
import jakarta.persistence.Table;


@NamedQuery(name = "Bill.getAllBills", query = "select b from Bill b order by b.id desc")

@NamedQuery(name = "Bill.getBillByUserName", query = "select b from Bill b where b.createdBy=: username order by b.id desc")


@Entity
@Table(name ="bill")
public class Bill implements Serializable
{
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "id")
	private Integer id;
	
	@Column(name = "uuid")
	private String uuid;
	
	@Column(name = "name")
	private String name;
	
	@Column(name = "email")
	private String email;
	
	@Column(name = "contractNumber")
	private String contractNumber;
	
	@Column(name = "paymentMethod")
	private String paymentMethod;
	
	@Column(name = "total")
	private Integer total;
	
	@Column(name = "productionDetail", columnDefinition = "json")
	private String productionDetail;
	
	@Column(name = "createdBy")
	private String createdBy;
	
	
	

	public Bill(Integer id, String uuid, String name, String email, String contractNumber, String paymentMethod,
			Integer total, String productionDetail, String createdBy) {
		super();
		this.id = id;
		this.uuid = uuid;
		this.name = name;
		this.email = email;
		this.contractNumber = contractNumber;
		this.paymentMethod = paymentMethod;
		this.total = total;
		this.productionDetail = productionDetail;
		this.createdBy = createdBy;
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getUuid() {
		return uuid;
	}

	public void setUuid(String uuid) {
		this.uuid = uuid;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getContractNumber() {
		return contractNumber;
	}

	public void setContractNumber(String contractNumber) {
		this.contractNumber = contractNumber;
	}

	public String getPaymentMethod() {
		return paymentMethod;
	}

	public void setPaymentMethod(String paymentMethod) {
		this.paymentMethod = paymentMethod;
	}

	public Integer getTotal() {
		return total;
	}

	public void setTotal(Integer total) {
		this.total = total;
	}

	public String getProductionDetail() {
		return productionDetail;
	}

	public void setProductionDetail(String productionDetail) {
		this.productionDetail = productionDetail;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(String createdBy) {
		this.createdBy = createdBy;
	}

	
	public Bill() {
		super();
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "Bill [id=" + id + ", uuid=" + uuid + ", name=" + name + ", email=" + email + ", contractNumber="
				+ contractNumber + ", paymentMethod=" + paymentMethod + ", total=" + total + ", productionDetail="
				+ productionDetail + ", createdBy=" + createdBy + "]";
	}
	
	

}
