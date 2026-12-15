
package com.foodies.freshmeal.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO used by an applicant to withdraw an application.
 *
 * @author FreshMeal
 */
@Schema(description = "Request to withdraw an application")
public class ApplicationWithdrawalRequest {

    /**
     * Unique application number.
     */
    @NotBlank(message = "Application number is required.")
    @Schema(description = "Unique application number", example = "APP-2026-000001")
    private String applicationNumber;

    /**
     * Optional reason for withdrawing the application.
     */
    @Schema(description = "Optional reason for withdrawal", example = "I no longer wish to continue with this application.")
    private String withdrawalReason;

    /**
     * Default constructor.
     */
    public ApplicationWithdrawalRequest() {
    }

    /**
     * Parameterized constructor.
     *
     * @param applicationNumber unique application number
     * @param withdrawalReason  optional withdrawal reason
     */
    public ApplicationWithdrawalRequest(
            final String applicationNumber,
            final String withdrawalReason) {
        this.applicationNumber = applicationNumber;
        this.withdrawalReason = withdrawalReason;
    }

    public String getApplicationNumber() {
        return applicationNumber;
    }

    public void setApplicationNumber(final String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }

    public String getWithdrawalReason() {
        return withdrawalReason;
    }

    public void setWithdrawalReason(final String withdrawalReason) {
        this.withdrawalReason = withdrawalReason;
    }
}
