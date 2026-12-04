package com.example.trabalho.like.controller;

import com.example.trabalho.like.dto.LikeToggleResponseDTO;
import com.example.trabalho.like.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping("/toggle")
    public ResponseEntity<LikeToggleResponseDTO> toggleLike(
            @RequestParam Long userId,
            @RequestParam Long targetId,
            @RequestParam(defaultValue = "POST") String targetType,
            @RequestParam(required = false) Long targetOwnerId
    ) {
        return ResponseEntity.ok(likeService.toggleLike(userId, targetId, targetType, targetOwnerId));
    }

    @GetMapping("/count")
    public ResponseEntity<Long> countLikes(
            @RequestParam Long targetId,
            @RequestParam(defaultValue = "POST") String targetType
    ) {
        return ResponseEntity.ok(likeService.countLikes(targetId, targetType));
    }

    @GetMapping("/check")
    public ResponseEntity<Boolean> checkLike(
            @RequestParam Long userId,
            @RequestParam Long targetId,
            @RequestParam(defaultValue = "POST") String targetType
    ) {
        return ResponseEntity.ok(likeService.hasUserLiked(userId, targetId, targetType));
    }
}