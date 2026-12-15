
package com.foodies.freshmeal.admin.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO used by an Admin to start reviewing an application.
 *
 * @author FreshMeal
 */
@Schema(description = "Request to start reviewing an application")
public class ApplicationDecisionRequest {

    /**
     * Unique application number.
     */
    @NotBlank(message = "Application number is required.")
    @Schema(description = "Unique application number", example = "APP-2026-000001")
    private String applicationNumber;

    /**
     * Optional remarks provided by the Admin.
     */
    @Schema(description = "Optional remarks from the Admin", example = "Application review started.")
    private String remarks;

    /**
     * Default constructor.
     */
    public ApplicationDecisionRequest() {
    }

    /**
     * Parameterized constructor.
     *
     * @param applicationNumber unique application number
     * @param remarks           optional review remarks
     */
    public ApplicationDecisionRequest(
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
