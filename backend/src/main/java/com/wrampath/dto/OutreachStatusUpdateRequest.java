package com.wrampath.dto;

import com.wrampath.entity.OutreachStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class OutreachStatusUpdateRequest {
    @NotNull(message = "Status is required")
    private OutreachStatus status;
    private String notes;
    private LocalDate followUpDate;

    public OutreachStatus getStatus() { return status; }
    public void setStatus(OutreachStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public LocalDate getFollowUpDate() { return followUpDate; }
    public void setFollowUpDate(LocalDate followUpDate) { this.followUpDate = followUpDate; }
}
