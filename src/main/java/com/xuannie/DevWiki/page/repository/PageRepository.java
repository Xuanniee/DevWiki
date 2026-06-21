package com.xuannie.DevWiki.page.repository;

import com.xuannie.DevWiki.notebook.model.Notebook;
import com.xuannie.DevWiki.page.model.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Repository to interface with the Database
 * <Page, Long> refers to the Entity that we are interfacing
 * and the data type of the primary ID
 */
public interface PageRepository extends JpaRepository<Page, Long> {
    /**
     * Methods for Nested Pages
     */
    // 1. Retrieve all root pages in a Notebook, i.e. no parent Notebooks
    @Query("SELECT p FROM Page p WHERE p.notebook = :notebook AND p.parentPage IS NULL")
    List<Page> findRootPagesByNotebook(@Param("notebook") Notebook notebook);

    // 2. Retrieve all children pages of a particular Page
    @Query("SELECT p FROM Page p WHERE p.parentPage = :parentPage")
    List<Page> findChildrenByParentPage(@Param("parentPage") Page parentPage);

    // 3. Get all pages in a Notebook, regardless of whether root page or not
    // The param must match the one we used in the query
    @Query("SELECT p FROM Page p WHERE p.notebook = :notebook ORDER BY p.title ASC")
    List<Page> findAllPagesByNotebook(@Param("notebook") Notebook notebook);

    /**
     * Sidebar should hold all the Root and Child Pages in the current Notebook
     *
     * Without @Query, SQL will attempt to form the SQL query based on the method name aka signature, which
     * will not work as I renamed them to fit my needs.
     *
     * Thus, needs to be eagerly loaded (avoid N+1 on tree)
     */
    @Query("SELECT p FROM Page p WHERE p.notebook.id = :notebookId AND p.parentPage IS NULL ORDER BY p.title ASC")
    List<Page> findRootPagesWithChildren(@Param("notebookId") Long notebookId);


    // Spring Data derives this query from the method name alone —
    // no @Query needed. Case-insensitive substring match on both fields.
    // Replace in later phases
    List<Page> findByTitleContainingIgnoreCaseOrBodyContentContainingIgnoreCase(
            String titleTerm, String contentTerm);
}
