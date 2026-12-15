
package com.foodies.freshmeal.admin.dto;

import com.foodies.freshmeal.admin.constants.ApplicationType;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * ============================================================================
 * Application Submission Request
 * ============================================================================
 *
 * <p>
 * Represents the client request for submitting a new onboarding application.
 * </p>
 *
 * <p>
 * The authenticated applicant identity is resolved from the security context
 * and must never be supplied by the client.
 * </p>
 *
 * @author Pankaj Kumar
 * @since 2.0
 */
@Schema(description = "Request for submitting a restaurant or delivery partner application.")
public class ApplicationSubmissionRequest {

    /**
     * Type of onboarding application.
     */
    @NotNull(message = "Application type is required.")
    @Schema(description = "Type of application.", requiredMode = Schema.RequiredMode.REQUIRED)
    private ApplicationType applicationType;

    /**
     * Identifier of the associated restaurant or delivery partner entity.
     */
    @NotBlank(message = "Domain entity ID is required.")
    @Schema(description = "Identifier of the onboarding domain entity.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String domainEntityId;

    /**
     * Business reference number of the associated domain entity.
     */
    @NotBlank(message = "Domain reference number is required.")
    @Schema(description = "Business reference number of the onboarding entity.", requiredMode = Schema.RequiredMode.REQUIRED)
    private String domainReferenceNumber;

    /**
     * Previous rejected application number when submitting a reapplication.
     */
    @Schema(description = "Previous rejected application number, if this is a reapplication.")
    private String previousApplicationNumber;

    /**
     * Default constructor.
     */
    public ApplicationSubmissionRequest() {
        // Required for request deserialization.
    }

    /**
     * Creates an application submission request.
     *
     * @param applicationType           application type
     * @param domainEntityId            domain entity identifier
     * @param domainReferenceNumber     domain business reference number
     * @param previousApplicationNumber previous rejected application number
     */
    public ApplicationSubmissionRequest(
            final ApplicationType applicationType,
            final String domainEntityId,
            final String domainReferenceNumber,
            final String previousApplicationNumber) {

        this.applicationType = applicationType;
        this.domainEntityId = domainEntityId;
        this.domainReferenceNumber = domainReferenceNumber;
        this.previousApplicationNumber = previousApplicationNumber;
    }

    public ApplicationType getApplicationType() {
        return applicationType;
    }

    public void setApplicationType(final ApplicationType applicationType) {
        this.applicationType = applicationType;
    }

    public String getDomainEntityId() {
        return domainEntityId;
    }

    public void setDomainEntityId(final String domainEntityId) {
        this.domainEntityId = domainEntityId;
    }

    public String getDomainReferenceNumber() {
        return domainReferenceNumber;
    }

    public void setDomainReferenceNumber(final String domainReferenceNumber) {
        this.domainReferenceNumber = domainReferenceNumber;
    }

    public String getPreviousApplicationNumber() {
        return previousApplicationNumber;
    }

    public void setPreviousApplicationNumber(final String previousApplicationNumber) {
        this.previousApplicationNumber = previousApplicationNumber;
    }
}
