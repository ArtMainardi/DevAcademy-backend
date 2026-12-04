
package com.example.trabalho.like.service;

import com.example.trabalho.interaction.service.InteractionService;
import com.example.trabalho.like.dto.LikeToggleResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class LikeService {

    private final InteractionService interactionService;

    @Transactional
    public LikeToggleResponseDTO toggleLike(
            Long userId,
            Long targetId,
            String targetType,
            Long targetOwnerId) {

        validateTargetType(targetType);

        boolean alreadyLiked =
                interactionService.hasUserLiked(userId, targetId);

        boolean liked;

        if (alreadyLiked) {
            interactionService.unlikeDocument(userId, targetId);
            liked = false;
        } else {
            interactionService.likeDocument(userId, targetId);
            liked = true;
        }

        return LikeToggleResponseDTO.builder()
                .liked(liked)
                .totalLikes(interactionService.countLikes(targetId))
                .build();
    }

    @Transactional(readOnly = true)
    public long countLikes(Long targetId, String targetType) {
        validateTargetType(targetType);

        return interactionService.countLikes(targetId);
    }

    @Transactional(readOnly = true)
    public boolean hasUserLiked(
            Long userId,
            Long targetId,
            String targetType) {

        validateTargetType(targetType);

        return interactionService.hasUserLiked(userId, targetId);
    }

    private void validateTargetType(String targetType) {
        if (targetType == null ||
                !"POST".equals(targetType.trim().toUpperCase(Locale.ROOT))) {

            throw new IllegalArgumentException(
                    "Tipo de curtida inválido. Utilize POST."
            );
        }
    }
}
