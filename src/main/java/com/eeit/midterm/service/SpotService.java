package com.eeit.midterm.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.eeit.midterm.model.Spot;
import com.eeit.midterm.model.User;
import com.eeit.midterm.repository.SpotRepository;
import com.eeit.midterm.repository.UserRepository;

@Service
public class SpotService {

	@Autowired
	private SpotRepository spotRepository;
	@Autowired
	private UserRepository userRepository;

	public Page<Spot> getAllSpots(Pageable pageable) {
		return spotRepository.findAll(pageable);
	}

	public Page<Spot> searchSpots(String keyword, Pageable pageable) {
		if (keyword == null || keyword.trim().isEmpty()) {
			return spotRepository.findAll(pageable);
		}
		return spotRepository.searchByKeyword(keyword.trim(), pageable);
	}

	public Optional<Spot> findById(Integer id) {
		return spotRepository.findById(id);
	}

	public Spot addNewSpot(Spot spot, String username) {
		Optional<User> userOpt = userRepository.findByUsername(username);
		if (userOpt.isEmpty()) {
			throw new RuntimeException("找不到使用者：" + username);
		}

		Optional<Spot> existing = spotRepository.findByName(spot.getName().trim());
		if (existing.isPresent()) {
			throw new IllegalArgumentException("景點名稱已存在");
		}
		if (spot.getLatitude() == null || spot.getLongitude() == null || spot.getLatitude() > 90.0
				|| spot.getLatitude() < -90.0 || spot.getLongitude() > 180.0
				|| spot.getLongitude() < -180.0) {
			throw new IllegalArgumentException("經緯度範圍錯誤");
		}

		User user = userOpt.get();

		spot.setCreatedBy(user.getUsername());
		spot.setUpdatedBy(user.getUsername());
		spot.setCreatedTime(LocalDateTime.now());
		spot.setUpdatedTime(LocalDateTime.now());

		return spotRepository.save(spot);
	}

	public Spot updateSpot(Integer id, Spot updatedSpot, String username) {
		Spot original = spotRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("找不到景點 ID：" + id));

		if (updatedSpot.getLatitude() == null || updatedSpot.getLongitude() == null || updatedSpot.getLatitude() > 90.0
				|| updatedSpot.getLatitude() < -90.0 || updatedSpot.getLongitude() > 180.0
				|| updatedSpot.getLongitude() < -180.0) {
			throw new IllegalArgumentException("經緯度範圍錯誤");
		}

		original.setName(updatedSpot.getName());
		original.setKana(updatedSpot.getKana());
		original.setNameEn(updatedSpot.getNameEn());
		original.setAddress(updatedSpot.getAddress());
		original.setCategory(updatedSpot.getCategory());
		original.setType(updatedSpot.getType());
		original.setAvailableDays(updatedSpot.getAvailableDays());
		original.setDesignatedDate(updatedSpot.getDesignatedDate());
		original.setLatitude(updatedSpot.getLatitude());
		original.setLongitude(updatedSpot.getLongitude());
		original.setDescription(updatedSpot.getDescription());

		original.setUpdatedBy(username);
		original.setUpdatedTime(LocalDateTime.now());

		return spotRepository.save(original);
	}

	public void deleteById(Integer id) {
		spotRepository.deleteById(id);
	}
}
