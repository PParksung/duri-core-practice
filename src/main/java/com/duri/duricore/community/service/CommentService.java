package com.duri.duricore.community.service;

import com.duri.duricore.community.dto.CommentCreateRequest;
import com.duri.duricore.community.dto.CommentResponse;
import com.duri.duricore.community.dto.CommentUpdateRequest;
import com.duri.duricore.community.dto.PageResponse;
import com.duri.duricore.community.entity.Comment;
import com.duri.duricore.community.entity.Post;
import com.duri.duricore.community.exception.CommunityErrorCode;
import com.duri.duricore.community.exception.CommunityException;
import com.duri.duricore.community.repository.CommentRepository;
import com.duri.duricore.community.repository.PostRepository;
import com.duri.duricore.entity.User;
import com.duri.duricore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final PostService postService;

    @Transactional
    public CommentResponse create(Long postId, CommentCreateRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.POST_NOT_FOUND));
        if (Boolean.TRUE.equals(post.getIsHidden())) {
            throw new CommunityException(CommunityErrorCode.POST_NOT_FOUND);
        }
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.USER_NOT_FOUND));
        postService.checkUserStatus(user);
        Comment comment = Comment.builder()
                .post(post)
                .user(user)
                .content(request.getContent())
                .build();
        comment = commentRepository.save(comment);
        return toResponse(comment);
    }

    @Transactional(readOnly = true)
    public PageResponse<CommentResponse> listByPost(Long postId, int page, int size) {
        if (!postRepository.existsById(postId)) {
            throw new CommunityException(CommunityErrorCode.POST_NOT_FOUND);
        }
        Page<Comment> commentPage = commentRepository.findByPostPostIdAndIsHiddenFalse(postId, PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "createdAt")));
        List<CommentResponse> content = commentPage.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return PageResponse.<CommentResponse>builder()
                .content(content)
                .page(commentPage.getNumber())
                .size(commentPage.getSize())
                .totalElements(commentPage.getTotalElements())
                .totalPages(commentPage.getTotalPages())
                .first(commentPage.isFirst())
                .last(commentPage.isLast())
                .build();
    }

    @Transactional
    public CommentResponse update(Long commentId, Long userId, CommentUpdateRequest request) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.COMMENT_NOT_FOUND));
        if (!comment.getUser().getUserId().equals(userId)) {
            throw new CommunityException(CommunityErrorCode.FORBIDDEN_COMMENT);
        }
        if (request.getContent() != null) comment.setContent(request.getContent());
        comment = commentRepository.save(comment);
        return toResponse(comment);
    }

    @Transactional
    public void delete(Long commentId, Long userId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.COMMENT_NOT_FOUND));
        if (!comment.getUser().getUserId().equals(userId)) {
            throw new CommunityException(CommunityErrorCode.FORBIDDEN_COMMENT);
        }
        commentRepository.delete(comment);
    }

    private CommentResponse toResponse(Comment comment) {
        return CommentResponse.builder()
                .commentId(comment.getCommentId())
                .postId(comment.getPost().getPostId())
                .userId(comment.getUser().getUserId())
                .authorUsername(comment.getUser().getUsername())
                .content(comment.getContent())
                .likeCount(comment.getLikeCount())
                .createdAt(comment.getCreatedAt())
                .updatedAt(comment.getUpdatedAt())
                .build();
    }
}
