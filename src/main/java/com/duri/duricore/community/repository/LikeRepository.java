package com.duri.duricore.community.repository;

import com.duri.duricore.community.entity.Like;
import com.duri.duricore.community.entity.LikeTargetType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LikeRepository extends JpaRepository<Like, Long> {

    Optional<Like> findByUserUserIdAndTargetTypeAndTargetId(Long userId, LikeTargetType targetType, Long targetId);

    boolean existsByUserUserIdAndTargetTypeAndTargetId(Long userId, LikeTargetType targetType, Long targetId);

    @Query("SELECT COUNT(l) FROM Like l WHERE l.targetType = :targetType AND l.targetId = :targetId")
    long countByTarget(@Param("targetType") LikeTargetType targetType, @Param("targetId") Long targetId);
}
