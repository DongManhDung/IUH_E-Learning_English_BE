package com.fit.readingservice.controller;

import com.fit.readingservice.entity.Section;
import com.fit.readingservice.service.SectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/reading-service/api/sections")
public class SectionController {

    @Autowired
    private final SectionService sectionService;

    public SectionController(SectionService sectionService) {
        this.sectionService = sectionService;
    }

    @GetMapping
    public List<Section> getAllSection(){
        return sectionService.getAllSections();
    }


    @GetMapping("/getAllSectionTitle")
    public List<String> getAllSectionTitles() {
        return sectionService.getAllSectionTitles();
    }

    @GetMapping("/getAllSectionType")
    public List<String> getAllSectionTypes(){
        return sectionService.getAllSectionTypes();
    }
}
