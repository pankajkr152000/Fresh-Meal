
package com.foodies.freshmeal.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO used by an Admin to approve an application.
 *
 * @author FreshMeal
 */
@Schema(description = "Request to approve an application")
public class ApplicationApprovalRequest {

    /**
     * Unique application number.
     */
    @NotBlank(message = "Application number is required.")
    @Schema(description = "Unique application number", example = "APP-2026-000001")
    private String applicationNumber;

    /**
     * Optional remarks provided by the Admin.
     */
    @Schema(description = "Optional approval remarks", example = "All application details have been verified.")
    private String remarks;

    /**
     * Default constructor.
     */
    public ApplicationApprovalRequest() {
    }

    /**
     * Parameterized constructor.
     *
     * @param applicationNumber unique application number
     * @param remarks           optional approval remarks
     */
    public ApplicationApprovalRequest(
            final String applicationNumber,
            final String remarks) {
        this.applicationNumber = applicationNumber;
        this.remarks = remarks;
    }

    public String getApplicationNumber() {
        return applicationNumber;
    }

    public void setApplicationNumber(final String applicationNumber) {
        this.applicationNumber = applicationNumber;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(final String remarks) {
        this.remarks = remarks;
    }
}
