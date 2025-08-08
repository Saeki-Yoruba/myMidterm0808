package com.eeit.midterm.service;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.eeit.midterm.model.Spot;
import com.eeit.midterm.repository.SpotRepository;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

@Service
public class SpotImportService {

	@Autowired
	private SpotRepository spotRepo;
	
	public void importCsv(MultipartFile file, String username) throws CsvValidationException {
	    List<Spot> list = new ArrayList<>();

	    try (
	        InputStreamReader isr = new InputStreamReader(file.getInputStream(), Charset.forName("MS932"));
	        CSVReader reader = new CSVReader(isr)
	    ) {
	        String[] line;
	        int row = 0;

	        while ((line = reader.readNext()) != null) {
	            if (row == 0) {
	                row++;
	                continue; // skip header
	            }

	            Spot spot = new Spot();
	            
	            spot.setName(line[4]);
	            spot.setKana(line[5]);
	            spot.setNameEn(line[7]);
	            spot.setCategory(line[8]);
	            spot.setType(line[9]);
	            spot.setAddress(line[11]);
	            spot.setLatitude(toDouble(line[13]));
	            spot.setLongitude(toDouble(line[14]));
	            spot.setAvailableDays(line[22]);

	            try {
	                if (!line[21].isBlank()) {
	                    spot.setDesignatedDate(LocalDate.parse(line[21]));
	                }
	            } catch (Exception e) {
	                e.getStackTrace();
	            }

	            spot.setDescription(line[30]);

	            spot.setCreatedBy(username);
	            spot.setUpdatedBy(username);

	            list.add(spot);
	        }

	        spotRepo.saveAll(list);
	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}

    private Double toDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (Exception e) {
            return null;
        }
    }
	
}
