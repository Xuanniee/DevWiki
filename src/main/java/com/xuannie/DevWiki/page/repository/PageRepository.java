package com.xuannie.DevWiki.page.repository;

import com.xuannie.DevWiki.page.model.Page;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository to interface with the Database
 * <Page, Long> refers to the Entity that we are interfacing
 * and the data type of the primary ID
 */
public interface PageRepository extends JpaRepository<Page, Long> {
}
