package com.eeit.midterm.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "spots")
public class Spot extends Auditable {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@Column(columnDefinition = "NVARCHAR(100)")
	private String name;

	@Column(columnDefinition = "NVARCHAR(100)")
	private String kana;

	@Column(columnDefinition = "NVARCHAR(200)")
	private String nameEn;

	@Column(columnDefinition = "NVARCHAR(50)")
	private String category;

	@Column(columnDefinition = "NVARCHAR(50)")
	private String type;

	@Column(columnDefinition = "NVARCHAR(200)")
	private String address;

	private Double latitude;
	private Double longitude;

	private LocalDate designatedDate;

	@Column(columnDefinition = "NVARCHAR(100)")
	private String availableDays;

	@Lob
	@Column(columnDefinition = "NVARCHAR(MAX)")
	private String description;
}
