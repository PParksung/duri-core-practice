package com.duri.duricore.community.repository;

import com.duri.duricore.community.entity.Comment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {

    List<Comment> findByPostPostIdAndIsHiddenFalseOrderByCreatedAtAsc(Long postId);

    Page<Comment> findByPostPostIdAndIsHiddenFalse(Long postId, Pageable pageable);
}
