package com.duri.duricore.community.service;

import com.duri.duricore.community.dto.*;
import com.duri.duricore.community.entity.Post;
import com.duri.duricore.community.exception.CommunityErrorCode;
import com.duri.duricore.community.exception.CommunityException;
import com.duri.duricore.community.repository.PostRepository;
import com.duri.duricore.entity.User;
import com.duri.duricore.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;

    private static final String SHARE_BASE_URL = "https://duri.app/community/posts/";

    @Transactional
    public PostResponse create(PostCreateRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.USER_NOT_FOUND));
        checkUserStatus(user);
        Post post = Post.builder()
                .user(user)
                .title(request.getTitle())
                .content(request.getContent())
                .viewCount(0)
                .likeCount(0)
                .build();
        post = postRepository.save(post);
        return toResponse(post);
    }

    @Transactional
    public PostResponse getById(Long postId, Long requestUserId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.POST_NOT_FOUND));
        if (Boolean.TRUE.equals(post.getIsHidden())) {
            throw new CommunityException(CommunityErrorCode.POST_NOT_FOUND);
        }
        post.setViewCount(post.getViewCount() + 1);
        postRepository.save(post);
        return toResponse(post);
    }

    @Transactional
    public PostResponse update(Long postId, Long userId, PostUpdateRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.POST_NOT_FOUND));
        if (!post.getUser().getUserId().equals(userId)) {
            throw new CommunityException(CommunityErrorCode.FORBIDDEN_POST);
        }
        if (request.getTitle() != null) post.setTitle(request.getTitle());
        if (request.getContent() != null) post.setContent(request.getContent());
        post = postRepository.save(post);
        return toResponse(post);
    }

    @Transactional
    public void delete(Long postId, Long userId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.POST_NOT_FOUND));
        if (!post.getUser().getUserId().equals(userId)) {
            throw new CommunityException(CommunityErrorCode.FORBIDDEN_POST);
        }
        postRepository.delete(post);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostListItemResponse> list(int page, int size, String sortBy, String keyword, String searchType) {
        Sort sort = switch (sortBy != null ? sortBy.toUpperCase() : "LATEST") {
            case "VIEWS" -> Sort.by(Sort.Direction.DESC, "viewCount");
            case "LIKES" -> Sort.by(Sort.Direction.DESC, "likeCount");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Post> postPage;
        if (keyword != null && !keyword.isBlank() && searchType != null) {
            switch (searchType.toUpperCase()) {
                case "TITLE" -> postPage = postRepository.findByIsHiddenFalseAndTitleContainingIgnoreCase(keyword, pageable);
                case "TITLE_CONTENT" -> postPage = postRepository.findByIsHiddenFalseAndTitleOrContentContaining(keyword, pageable);
                case "AUTHOR" -> postPage = postRepository.findByIsHiddenFalseAndUserUsernameContainingIgnoreCase(keyword, pageable);
                default -> postPage = postRepository.findByIsHiddenFalse(pageable);
            }
        } else {
            postPage = postRepository.findByIsHiddenFalse(pageable);
        }
        List<PostListItemResponse> content = postPage.getContent().stream()
                .map(this::toListItemResponse)
                .collect(Collectors.toList());
        return PageResponse.<PostListItemResponse>builder()
                .content(content)
                .page(postPage.getNumber())
                .size(postPage.getSize())
                .totalElements(postPage.getTotalElements())
                .totalPages(postPage.getTotalPages())
                .first(postPage.isFirst())
                .last(postPage.isLast())
                .build();
    }

    @Transactional(readOnly = true)
    public PostShareResponse getShareInfo(Long postId) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new CommunityException(CommunityErrorCode.POST_NOT_FOUND));
        if (Boolean.TRUE.equals(post.getIsHidden())) {
            throw new CommunityException(CommunityErrorCode.POST_NOT_FOUND);
        }
        String url = SHARE_BASE_URL + postId;
        String description = post.getContent().length() > 100 ? post.getContent().substring(0, 100) + "..." : post.getContent();
        return PostShareResponse.builder()
                .shareUrl(url)
                .title(post.getTitle())
                .description(description)
                .build();
    }

    void checkUserStatus(User user) {
        String s = user.getStatus();
        if ("RESTRICTED".equals(s) || "BLOCKED".equals(s)) {
            throw new CommunityException(CommunityErrorCode.FORBIDDEN_USER_STATUS);
        }
    }

    private PostResponse toResponse(Post post) {
        return PostResponse.builder()
                .postId(post.getPostId())
                .userId(post.getUser().getUserId())
                .authorUsername(post.getUser().getUsername())
                .title(post.getTitle())
                .content(post.getContent())
                .viewCount(post.getViewCount())
                .likeCount(post.getLikeCount())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .build();
    }

    private PostListItemResponse toListItemResponse(Post post) {
        return PostListItemResponse.builder()
                .postId(post.getPostId())
                .userId(post.getUser().getUserId())
                .authorUsername(post.getUser().getUsername())
                .title(post.getTitle())
                .viewCount(post.getViewCount())
                .likeCount(post.getLikeCount())
                .createdAt(post.getCreatedAt())
                .build();
    }
}
