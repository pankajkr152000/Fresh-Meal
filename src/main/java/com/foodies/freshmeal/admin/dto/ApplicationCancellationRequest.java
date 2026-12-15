
package com.foodies.freshmeal.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO used to cancel an application.
 *
 * @author FreshMeal
 */
@Schema(description = "Request to cancel an application")
public class ApplicationCancellationRequest {

    /**
     * Unique application number.
     */
    @NotBlank(message = "Application number is required.")
    @Schema(description = "Unique application number", example = "APP-2026-000001")
    private String applicationNumber;

    /**
     * Optional reason for cancellation.
     */
    @Schema(description = "Optional cancellation reason", example = "Application cancelled due to an administrative decision.")
    private String cancellationReason;

    /**
     * Default constructor.
     */
    public ApplicationCancellationRequest() {
    }

    /**
     * Parameterized constructor.
     *
     * @param applicationNumber  unique application number
     * @param cancellationReason optional cancellation reason
     */
    public ApplicationCancellationRequest(
            final String applicationNumber,
            final String cancellationReason) {
        this.applicationNumber = applicationNumber;
        this.cancellationReason = cancellationReason;
    }

    public String getApplicationNumber() {
        return applicationNumber;
    }

    public void setApplicationNumber(final String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(final String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }
}
