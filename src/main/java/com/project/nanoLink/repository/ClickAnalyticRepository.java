package com.project.nanoLink.repository;

import com.project.nanoLink.model.ClickAnalytic;
import com.project.nanoLink.model.UrlMapping;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClickAnalyticRepository extends JpaRepository<ClickAnalytic, Long> {
    List<ClickAnalytic> findByUrlMapping(UrlMapping urlMapping);
}