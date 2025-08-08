package com.eeit.midterm.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.InputStream;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
public class SpotImportServiceTest {

	@Autowired
    private SpotImportService importService;

    @Test
    @Transactional
    public void testImportCsv() throws Exception {
    	InputStream is = getClass().getClassLoader().getResourceAsStream("test-spots.csv");
        assertNotNull(is);

        MockMultipartFile file = new MockMultipartFile("file", "test-spots.csv", "text/csv", is);

        importService.importCsv(file, "admin");
        
        assertDoesNotThrow(() -> importService.importCsv(file, "admin"));
    }
}
