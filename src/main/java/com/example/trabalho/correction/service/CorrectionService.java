package com.example.trabalho.correction.service;

import com.example.trabalho.content.model.Content;
import com.example.trabalho.content.repository.ContentRepository;
import com.example.trabalho.correction.dto.CorrectionHistoryResponseDTO;
import com.example.trabalho.correction.dto.CorrectionRequestResponseDTO;
import com.example.trabalho.correction.enums.CorrectionStatus;
import com.example.trabalho.correction.model.CorrectionHistory;
import com.example.trabalho.correction.model.CorrectionRequest;
import com.example.trabalho.correction.repository.CorrectionHistoryRepository;
import com.example.trabalho.correction.repository.CorrectionRequestRepository;
import com.example.trabalho.notification.model.NotificationType;
import com.example.trabalho.notification.service.NotificationService;
import com.example.trabalho.user.model.User;
import com.example.trabalho.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CorrectionService {

    private static final List<CorrectionStatus> PENDING_STATUSES = List.of(
            CorrectionStatus.PENDENTE, CorrectionStatus.ADIADO, CorrectionStatus.ACEITO);

    private static final Map<CorrectionStatus, Set<CorrectionStatus>> TRANSITIONS = Map.of(
            CorrectionStatus.PENDENTE, EnumSet.of(CorrectionStatus.ACEITO, CorrectionStatus.ADIADO, CorrectionStatus.RECUSADO),
            CorrectionStatus.ADIADO, EnumSet.of(CorrectionStatus.ACEITO, CorrectionStatus.RECUSADO, CorrectionStatus.PENDENTE),
            CorrectionStatus.ACEITO, EnumSet.of(CorrectionStatus.CONCLUÍDO, CorrectionStatus.ADIADO, CorrectionStatus.PENDENTE),
            CorrectionStatus.RECUSADO, EnumSet.noneOf(CorrectionStatus.class),
            CorrectionStatus.CONCLUÍDO, EnumSet.noneOf(CorrectionStatus.class));

    private final CorrectionRequestRepository requestRepository;
    private final CorrectionHistoryRepository historyRepository;
    private final ContentRepository contentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    @Transactional
    public CorrectionRequestResponseDTO create(Long contentId, String requesterEmail, String description) {
        if (description == null || description.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A descrição da correção é obrigatória.");
        }
        User requester = findUserByEmail(requesterEmail);
        Content content = contentRepository.findById(contentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Documento não encontrado."));
        if (content.getOwner().getId().equals(requester.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O proprietário não pode solicitar correção do próprio documento.");
        }

        CorrectionRequest request = new CorrectionRequest();
        request.setContent(content);
        request.setRequester(requester);
        request.setDescription(description.trim());
        request.setStatus(CorrectionStatus.PENDENTE);
        request.setCreatedAt(LocalDateTime.now());
        request.setUpdatedAt(request.getCreatedAt());
        request = requestRepository.save(request);
        recordHistory(request, null, CorrectionStatus.PENDENTE, requester, "Solicitação criada.");
        notificationService.createNotification(
                content.getOwner(),
                "Nova solicitação de correção",
                requester.getName() + " solicitou uma correção em \"" + content.getTitle() + "\".",
                NotificationType.CORRECTION_REQUEST,
                "CORRECTION_REQUEST",
                request.getId());
        return toRequestDTO(request);
    }

    @Transactional(readOnly = true)
    public CorrectionRequestResponseDTO get(Long id, String email) {
        CorrectionRequest request = findRequest(id);
        assertCanView(request, findUserByEmail(email).getId());
        return toRequestDTO(request);
    }

    @Transactional(readOnly = true)
    public List<CorrectionRequestResponseDTO> listReceived(String email, CorrectionStatus status) {
        Long ownerId = findUserByEmail(email).getId();
        List<CorrectionRequest> requests = status == null
                ? requestRepository.findByContentOwnerIdOrderByCreatedAtDesc(ownerId)
                : requestRepository.findByContentOwnerIdAndStatusOrderByCreatedAtDesc(ownerId, status);
        return requests.stream().map(this::toRequestDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<CorrectionRequestResponseDTO> listSent(String email) {
        Long requesterId = findUserByEmail(email).getId();
        return requestRepository.findByRequesterIdOrderByCreatedAtDesc(requesterId)
                .stream().map(this::toRequestDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<CorrectionHistoryResponseDTO> history(Long id, String email) {
        CorrectionRequest request = findRequest(id);
        assertCanView(request, findUserByEmail(email).getId());
        return historyRepository.findByCorrectionRequestIdOrderByChangedAtAsc(id)
                .stream().map(this::toHistoryDTO).toList();
    }

    @Transactional(readOnly = true)
    public long countPending(String email) {
        Long ownerId = findUserByEmail(email).getId();
        return requestRepository.countByContentOwnerIdAndStatusIn(ownerId, PENDING_STATUSES);
    }

    @Transactional
    public CorrectionRequestResponseDTO accept(Long id, String email, String note) {
        return transition(id, email, CorrectionStatus.ACEITO, note);
    }

    @Transactional
    public CorrectionRequestResponseDTO postpone(Long id, String email, String note) {
        return transition(id, email, CorrectionStatus.ADIADO, note);
    }

    @Transactional
    public CorrectionRequestResponseDTO reject(Long id, String email, String reason) {
        if (reason == null || reason.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O motivo da recusa é obrigatório.");
        }
        return transition(id, email, CorrectionStatus.RECUSADO, reason);
    }

    @Transactional
    public CorrectionRequestResponseDTO resume(Long id, String email, String note) {
        CorrectionRequest request = findRequest(id);
        assertOwner(request, findUserByEmail(email).getId());
        if (request.getStatus() != CorrectionStatus.ADIADO && request.getStatus() != CorrectionStatus.ACEITO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Somente solicitações adiadas ou aceitas podem ser retomadas.");
        }
        return applyTransition(request, findUserByEmail(email), CorrectionStatus.PENDENTE, note);
    }

    @Transactional
    public CorrectionRequestResponseDTO complete(Long id, String email, String note) {
        return transition(id, email, CorrectionStatus.CONCLUÍDO, note);
    }

    private CorrectionRequestResponseDTO transition(Long id, String email, CorrectionStatus target, String note) {
        User actor = findUserByEmail(email);
        CorrectionRequest request = findRequest(id);
        assertOwner(request, actor.getId());
        return applyTransition(request, actor, target, note);
    }

    private CorrectionRequestResponseDTO applyTransition(
            CorrectionRequest request, User actor, CorrectionStatus target, String note) {
        CorrectionStatus previous = request.getStatus();
        if (!TRANSITIONS.getOrDefault(previous, Set.of()).contains(target)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Transição inválida: " + previous + " -> " + target + ".");
        }
        request.setStatus(target);
        request.setUpdatedAt(LocalDateTime.now());
        requestRepository.save(request);
        recordHistory(request, previous, target, actor, note);
        if (!request.getRequester().getId().equals(actor.getId())) {
            notificationService.createNotification(
                    request.getRequester(),
                    "Atualização na solicitação de correção",
                    "Sua solicitação em \"" + request.getContent().getTitle() + "\" agora está: " + target.name() + ".",
                    NotificationType.CORRECTION_UPDATE,
                    "CORRECTION_REQUEST",
                    request.getId());
        }
        return toRequestDTO(request);
    }

    private void recordHistory(CorrectionRequest request, CorrectionStatus previous,
                               CorrectionStatus next, User actor, String note) {
        CorrectionHistory history = new CorrectionHistory();
        history.setCorrectionRequest(request);
        history.setPreviousStatus(previous);
        history.setNewStatus(next);
        history.setActor(actor);
        history.setChangedAt(LocalDateTime.now());
        history.setNote(note == null || note.isBlank() ? null : note.trim());
        historyRepository.save(history);
    }

    private CorrectionRequest findRequest(Long id) {
        return requestRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Solicitação de correção não encontrada."));
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuário autenticado não encontrado."));
    }

    private void assertOwner(CorrectionRequest request, Long userId) {
        if (!request.getContent().getOwner().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Somente o proprietário do documento pode gerenciar esta solicitação.");
        }
    }

    private void assertCanView(CorrectionRequest request, Long userId) {
        if (!request.getContent().getOwner().getId().equals(userId)
                && !request.getRequester().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não tem acesso a esta solicitação.");
        }
    }

    private CorrectionRequestResponseDTO toRequestDTO(CorrectionRequest request) {
        return new CorrectionRequestResponseDTO(
                request.getId(), request.getContent().getId(),
                request.getContent().getOwner().getId(), request.getRequester().getId(),
                request.getRequester().getName(), request.getContent().getTitle(),
                request.getDescription(), request.getStatus(),
                request.getCreatedAt(), request.getUpdatedAt());
    }

    private CorrectionHistoryResponseDTO toHistoryDTO(CorrectionHistory history) {
        return new CorrectionHistoryResponseDTO(
                history.getId(), history.getCorrectionRequest().getId(),
                history.getPreviousStatus(), history.getNewStatus(),
                history.getActor().getId(), history.getActor().getName(), history.getChangedAt(), history.getNote());
    }
}