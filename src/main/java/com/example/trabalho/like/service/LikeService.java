package com.example.trabalho.like.service;

import com.example.trabalho.like.dto.LikeToggleResponseDTO;
import com.example.trabalho.like.model.Like;
import com.example.trabalho.like.repository.LikeRepository;
import com.example.trabalho.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final LikeRepository likeRepository;
    private final NotificationService notificationService;

    @Transactional
    public LikeToggleResponseDTO toggleLike(Long userId, Long targetId, String targetType, Long targetOwnerId) {
        Optional<Like> existing = likeRepository.findByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);

        boolean liked;
        if (existing.isPresent()) {
            likeRepository.delete(existing.get());
            liked = false;
        } else {
            Like newLike = Like.builder()
                    .userId(userId)
                    .targetId(targetId)
                    .targetType(targetType)
                    .build();
            likeRepository.save(newLike);
            liked = true;

            if (targetOwnerId != null && !targetOwnerId.equals(userId)) {
                notificationService.createNotification(
                        targetOwnerId,
                        "LIKE",
                        "Alguém curtiu seu " + targetType.toLowerCase() + "!"
                );
            }
        }

        long totalLikes = likeRepository.countByTargetIdAndTargetType(targetId, targetType);

        return LikeToggleResponseDTO.builder()
                .liked(liked)
                .totalLikes(totalLikes)
                .build();
    }

    public long countLikes(Long targetId, String targetType) {
        return likeRepository.countByTargetIdAndTargetType(targetId, targetType);
    }

    public boolean hasUserLiked(Long userId, Long targetId, String targetType) {
        return likeRepository.existsByUserIdAndTargetIdAndTargetType(userId, targetId, targetType);
    }
}