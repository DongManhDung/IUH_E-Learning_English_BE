package com.fit.readingservice.service;

import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.constant.SectionType;
import com.fit.readingservice.entity.Section;
import com.fit.readingservice.repository.SectionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class SectionService {
    private final SectionRepository sectionRepository;

    public SectionService(SectionRepository sectionRepository) {
        this.sectionRepository = sectionRepository;
    }

    public List<Section> getAllSections(){
        return sectionRepository.findAll();
    }


    public List<String> getAllSectionTitles() {
        List<String> sectionTitles = sectionRepository.findAllSectionTitle();
        return sectionTitles.stream()
                .map(titles -> SectionTitle.valueOf(titles).getValue())
                .sorted()
                .collect(Collectors.toList());
    }

    public List<String> getAllSectionTypes(){
        List<String> sectionTyes = sectionRepository.findAllSectionType();
        return sectionTyes.stream()
                .map(types -> SectionType.valueOf(types).getDisplayName())
                .sorted()
                .collect(Collectors.toList());
    }
}
