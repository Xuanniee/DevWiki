package com.xuannie.DevWiki.notebook.repository;

import com.xuannie.DevWiki.notebook.model.Notebook;
import org.aspectj.weaver.ast.Not;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NotebookRepository extends JpaRepository<Notebook, Long> {
    /**
     * Methods that allow us to find Notebooks by Slugs as well instead of just Notebook ID
     */
    // May not return notebook
    Optional<Notebook> findBySlug(String notebookSlug);
    boolean existsBySlug(String notebookSlug);
}
