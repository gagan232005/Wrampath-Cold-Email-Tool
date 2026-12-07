package com.wrampath.service;

import com.wrampath.dto.OutreachRequest;
import com.wrampath.dto.OutreachResponse;
import com.wrampath.dto.OutreachStatusUpdateRequest;
import com.wrampath.entity.*;
import com.wrampath.exception.ApiException;
import com.wrampath.repository.EmailDraftRepository;
import com.wrampath.repository.FounderRepository;
import com.wrampath.repository.OutreachHistoryRepository;
import com.wrampath.security.CurrentUserService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OutreachService {

    private final OutreachHistoryRepository outreachHistoryRepository;
    private final FounderRepository founderRepository;
    private final EmailDraftRepository emailDraftRepository;
    private final CurrentUserService currentUserService;

    public OutreachService(OutreachHistoryRepository outreachHistoryRepository,
                           FounderRepository founderRepository,
                           EmailDraftRepository emailDraftRepository,
                           CurrentUserService currentUserService) {
        this.outreachHistoryRepository = outreachHistoryRepository;
        this.founderRepository = founderRepository;
        this.emailDraftRepository = emailDraftRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<OutreachResponse> listOutreach(OutreachStatus status, String q) {
        User user = currentUserService.getCurrentUser();
        List<OutreachHistory> records = status != null
                ? outreachHistoryRepository.findByUserIdAndStatusOrderByUpdatedAtDesc(user.getId(), status)
                : outreachHistoryRepository.findByUserIdOrderByUpdatedAtDesc(user.getId());

        return records.stream()
                .filter(r -> q == null || q.isBlank()
                        || r.getFounder().getFounderName().toLowerCase().contains(q.toLowerCase())
                        || r.getStartup().getName().toLowerCase().contains(q.toLowerCase())
                        || r.getSubject().toLowerCase().contains(q.toLowerCase()))
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OutreachResponse createOutreach(OutreachRequest request) {
        User user = currentUserService.getCurrentUser();
        Founder founder = founderRepository.findById(request.getFounderId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Founder not found: " + request.getFounderId()));

        EmailDraft draft = null;
        if (request.getEmailDraftId() != null) {
            draft = emailDraftRepository.findByIdAndUserId(request.getEmailDraftId(), user.getId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Email draft not found: " + request.getEmailDraftId()));
        }

        OutreachHistory record = new OutreachHistory();
        record.setUser(user);
        record.setFounder(founder);
        record.setStartup(founder.getStartup());
        record.setEmailDraft(draft);
        // Never allow non-test external recipients automatically; default to user's own test email
        record.setRecipientEmail(user.getEmail());
        record.setIntendedFounderEmail(founder.getPublicEmail());
        record.setSubject(request.getSubject() != null && !request.getSubject().isBlank()
                ? request.getSubject().trim()
                : (draft != null ? draft.getSubject() : "Outreach to " + founder.getFounderName()));
        record.setBodySnapshot(request.getBodySnapshot() != null
                ? request.getBodySnapshot()
                : (draft != null ? draft.getBody() : null));
        record.setStatus(request.getStatus() != null ? request.getStatus() : OutreachStatus.DRAFT);
        record.setTestModeOnly(true);
        record.setNotes(request.getNotes());
        record.setFollowUpDate(request.getFollowUpDate());

        return toResponse(outreachHistoryRepository.save(record));
    }

    @Transactional
    public OutreachResponse updateStatus(Long id, OutreachStatusUpdateRequest request) {
        User user = currentUserService.getCurrentUser();
        OutreachHistory record = outreachHistoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Outreach record not found: " + id));
        record.setStatus(request.getStatus());
        if (request.getNotes() != null) {
            record.setNotes(request.getNotes());
        }
        record.setFollowUpDate(request.getFollowUpDate());
        return toResponse(outreachHistoryRepository.save(record));
    }

    public OutreachResponse toResponse(OutreachHistory o) {
        OutreachResponse r = new OutreachResponse();
        r.setId(o.getId());
        r.setFounderId(o.getFounder().getId());
        r.setFounderName(o.getFounder().getFounderName());
        r.setFounderDesignation(o.getFounder().getDesignation());
        r.setStartupId(o.getStartup().getId());
        r.setStartupName(o.getStartup().getName());
        r.setStartupIndustry(o.getStartup().getIndustry());
        r.setEmailDraftId(o.getEmailDraft() != null ? o.getEmailDraft().getId() : null);
        r.setRecipientEmail(o.getRecipientEmail());
        r.setIntendedFounderEmail(o.getIntendedFounderEmail());
        r.setSubject(o.getSubject());
        r.setBodySnapshot(o.getBodySnapshot());
        r.setStatus(o.getStatus().name());
        r.setTestModeOnly(o.isTestModeOnly());
        r.setErrorMessage(o.getErrorMessage());
        r.setNotes(o.getNotes());
        r.setFollowUpDate(o.getFollowUpDate());
        r.setSentAt(o.getSentAt());
        r.setCreatedAt(o.getCreatedAt());
        r.setUpdatedAt(o.getUpdatedAt());
        return r;
    }
}
