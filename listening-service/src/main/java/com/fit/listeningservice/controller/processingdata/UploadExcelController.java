package com.fit.listeningservice.controller.processingdata;

import com.fit.listeningservice.service.processingdata.ExcelUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/listening-service/api/upload")
@RequiredArgsConstructor
public class UploadExcelController {
    private final ExcelUploadService csvUploadService;
    @PostMapping("/excel")
    public String uploadExcel(@RequestParam("file") MultipartFile file) {
        try {
            csvUploadService.parseAndSave(file);
            return "Excel uploaded successfully";
        } catch (Exception e) {
            e.printStackTrace();
            return "Excel upload failed: " + e.getMessage();
        }
    }
}
