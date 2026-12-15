
package com.foodies.freshmeal.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO used by an Admin to reject an application.
 *
 * @author FreshMeal
 */
@Schema(description = "Request to reject an application")
public class ApplicationRejectionRequest {

    /**
     * Unique application number.
     */
    @NotBlank(message = "Application number is required.")
    @Schema(description = "Unique application number", example = "APP-2026-000001")
    private String applicationNumber;

    /**
     * Reason for rejecting the application.
     */
    @NotBlank(message = "Rejection reason is required.")
    @Schema(description = "Reason for rejecting the application", example = "Required documents could not be verified.")
    private String rejectionReason;

    /**
     * Default constructor.
     */
    public ApplicationRejectionRequest() {
    }

    /**
     * Parameterized constructor.
     *
     * @param applicationNumber unique application number
     * @param rejectionReason   reason for rejection
     */
    public ApplicationRejectionRequest(
            final String applicationNumber,
            final String rejectionReason) {
        this.applicationNumber = applicationNumber;
        this.rejectionReason = rejectionReason;
    }

    public String getApplicationNumber() {
        return applicationNumber;
    }

    public void setApplicationNumber(final String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public void setRejectionReason(final String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }
}
