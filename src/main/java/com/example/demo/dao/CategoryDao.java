package com.example.demo.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.pojo.Category;

@Repository
public interface CategoryDao extends JpaRepository<Category, Integer>
{
	List<Category> getAllCategory();

}