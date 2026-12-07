package com.wrampath.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "outreach_history")
public class OutreachHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, foreignKey = @ForeignKey(name = "fk_outreach_user"))
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "founder_id", nullable = false, foreignKey = @ForeignKey(name = "fk_outreach_founder"))
    private Founder founder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "startup_id", nullable = false, foreignKey = @ForeignKey(name = "fk_outreach_startup"))
    private Startup startup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "email_draft_id", foreignKey = @ForeignKey(name = "fk_outreach_draft"))
    private EmailDraft emailDraft;

    @Column(name = "recipient_email", nullable = false, length = 190)
    private String recipientEmail;

    @Column(name = "intended_founder_email", length = 190)
    private String intendedFounderEmail;

    @Column(nullable = false, length = 255)
    private String subject;

    @Lob
    @Column(name = "body_snapshot", columnDefinition = "LONGTEXT")
    private String bodySnapshot;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private OutreachStatus status = OutreachStatus.DRAFT;

    @Column(name = "test_mode_only", nullable = false)
    private boolean testModeOnly = true;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "follow_up_date")
    private LocalDate followUpDate;

    @Column(name = "sent_at")
    private LocalDateTime sentAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Founder getFounder() { return founder; }
    public void setFounder(Founder founder) { this.founder = founder; }

    public Startup getStartup() { return startup; }
    public void setStartup(Startup startup) { this.startup = startup; }

    public EmailDraft getEmailDraft() { return emailDraft; }
    public void setEmailDraft(EmailDraft emailDraft) { this.emailDraft = emailDraft; }

    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }

    public String getIntendedFounderEmail() { return intendedFounderEmail; }
    public void setIntendedFounderEmail(String intendedFounderEmail) { this.intendedFounderEmail = intendedFounderEmail; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBodySnapshot() { return bodySnapshot; }
    public void setBodySnapshot(String bodySnapshot) { this.bodySnapshot = bodySnapshot; }

    public OutreachStatus getStatus() { return status; }
    public void setStatus(OutreachStatus status) { this.status = status; }

    public boolean isTestModeOnly() { return testModeOnly; }
    public void setTestModeOnly(boolean testModeOnly) { this.testModeOnly = testModeOnly; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDate getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
