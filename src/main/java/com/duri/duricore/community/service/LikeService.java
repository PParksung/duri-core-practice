package com.duri.duricore.community.service;

import com.duri.duricore.community.entity.Comment;
import com.duri.duricore.community.entity.Like;
import com.duri.duricore.community.entity.LikeTargetType;
import com.duri.duricore.community.entity.Post;
import com.duri.duricore.community.exception.CommunityErrorCode;
import com.duri.duricore.community.exception.CommunityException;
import com.duri.duricore.community.repository.CommentRepository;
import com.duri.duricore.community.repository.LikeRepository;
import com.duri.duricore.community.repository.PostRepository;
import com.duri.duricore.entity.User;
import com.duri.duricore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    @Transactional
    public com.duri.duricore.community.dto.LikeResponse add(Long userId, LikeTargetType targetType, Long targetId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.USER_NOT_FOUND));
        validateTargetExists(targetType, targetId);
        if (likeRepository.existsByUserUserIdAndTargetTypeAndTargetId(userId, targetType, targetId)) {
            throw new CommunityException(CommunityErrorCode.LIKE_ALREADY_EXISTS);
        }
        Like like = Like.builder()
                .user(user)
                .targetType(targetType)
                .targetId(targetId)
                .build();
        likeRepository.save(like);
        updateLikeCount(targetType, targetId, 1);
        long count = likeRepository.countByTarget(targetType, targetId);
        return com.duri.duricore.community.dto.LikeResponse.builder().liked(true).likeCount(count).build();
    }

    @Transactional
    public com.duri.duricore.community.dto.LikeResponse remove(Long userId, LikeTargetType targetType, Long targetId) {
        validateTargetExists(targetType, targetId);
        Like like = likeRepository.findByUserUserIdAndTargetTypeAndTargetId(userId, targetType, targetId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.LIKE_NOT_FOUND));
        likeRepository.delete(like);
        updateLikeCount(targetType, targetId, -1);
        long count = likeRepository.countByTarget(targetType, targetId);
        return com.duri.duricore.community.dto.LikeResponse.builder().liked(false).likeCount(count).build();
    }

    @Transactional(readOnly = true)
    public com.duri.duricore.community.dto.LikeResponse get(Long userId, LikeTargetType targetType, Long targetId) {
        validateTargetExists(targetType, targetId);
        boolean liked = userId != null && likeRepository.existsByUserUserIdAndTargetTypeAndTargetId(userId, targetType, targetId);
        long count = likeRepository.countByTarget(targetType, targetId);
        return com.duri.duricore.community.dto.LikeResponse.builder().liked(liked).likeCount(count).build();
    }

    private void validateTargetExists(LikeTargetType targetType, Long targetId) {
        if (targetType == LikeTargetType.POST) {
            if (!postRepository.existsById(targetId)) throw new CommunityException(CommunityErrorCode.POST_NOT_FOUND);
        } else {
            if (!commentRepository.existsById(targetId)) throw new CommunityException(CommunityErrorCode.COMMENT_NOT_FOUND);
        }
    }

    private void updateLikeCount(LikeTargetType targetType, Long targetId, int delta) {
        if (targetType == LikeTargetType.POST) {
            Post post = postRepository.findById(targetId).orElseThrow();
            post.setLikeCount(Math.max(0, post.getLikeCount() + delta));
            postRepository.save(post);
        } else {
            Comment comment = commentRepository.findById(targetId).orElseThrow();
            comment.setLikeCount(Math.max(0, comment.getLikeCount() + delta));
            commentRepository.save(comment);
        }
    }
}
