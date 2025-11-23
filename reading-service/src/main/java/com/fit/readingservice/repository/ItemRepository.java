package com.fit.readingservice.repository;

import com.fit.readingservice.constant.SectionTitle;
import com.fit.readingservice.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ItemRepository extends JpaRepository<Item, Long> {
    Page<Item> findBySection_SectionTitle(SectionTitle sectionTitle, Pageable pageable);

}
