package com.eeit.midterm.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.eeit.midterm.model.Spot;
import com.eeit.midterm.model.User;

public interface SpotRepository extends JpaRepository<Spot, Integer> {

	Page<Spot> findAll(Pageable pageable);
	
	@Query("SELECT s FROM Spot s WHERE " +
		       "LOWER(s.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
		       "LOWER(s.category) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
		       "LOWER(s.address) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
		       "(s.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
	Page<Spot> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
	
	public Optional<Spot> findByName(String name);
}
