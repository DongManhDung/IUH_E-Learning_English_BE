package com.fit.readingservice.entity;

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
    @Column(name = "section_title", nullable = false)
    private SectionTitle sectionTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private SectionType type;

    @ManyToOne
    @JoinColumn(name = "reading_container_id", nullable = false)
    @JsonManagedReference
    private ReadingContainer readingContainer;

    @OneToMany(mappedBy = "section", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference
    private List<Item> items;
}
