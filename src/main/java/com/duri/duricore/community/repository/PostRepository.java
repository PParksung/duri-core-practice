package com.duri.duricore.community.repository;

import com.duri.duricore.community.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    Page<Post> findByIsHiddenFalse(Pageable pageable);

    Page<Post> findByIsHiddenFalseAndTitleContainingIgnoreCase(String keyword, Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.isHidden = false AND (LOWER(p.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(p.content) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Post> findByIsHiddenFalseAndTitleOrContentContaining(@Param("keyword") String keyword, Pageable pageable);

    Page<Post> findByIsHiddenFalseAndUserUsernameContainingIgnoreCase(String keyword, Pageable pageable);

    long countByIsHiddenFalse();
}
