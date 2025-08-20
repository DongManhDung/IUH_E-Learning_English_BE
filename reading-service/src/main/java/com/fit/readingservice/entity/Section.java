package com.fit.readingservice.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.constant.SectionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "section")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "section_title")
    private SectionTitle sectionTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private SectionType type;

    @ManyToOne
    @JoinColumn(name = "reading_container_id")
    @JsonBackReference
    private ReadingContainer readingContainer;

    @OneToMany(mappedBy = "section", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Item> items;
}
