
package com.foodies.freshmeal.admin.controller;

import org.springframework.http.ResponseEntity;

import com.foodies.freshmeal.admin.dto.ApplicationApprovalRequest;
import com.foodies.freshmeal.admin.dto.ApplicationCancellationRequest;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationReviewPageResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewSearchRequest;
import com.foodies.freshmeal.admin.dto.ApplicationSubmissionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationWithdrawalRequest;
import com.foodies.freshmeal.common.dto.ApiResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * ============================================================================
 * Admin Application Review Controller
 * ============================================================================
 *
 * <p>
 * Defines HTTP operations for Restaurant and Delivery Partner onboarding
 * application management.
 * </p>
 *
 * <p>
 * The controller exposes application submission, retrieval, administrative
 * review, decisions, and applicant withdrawal operations.
 * </p>
 *
 * <p>
 * The implementation is responsible for preparing IServiceInput objects,
 * resolving the current service context, and delegating business processing
 * to IAdminApplicationReviewService.
 * </p>
 *
 * ============================================================================
 *
 * @author Pankaj Kumar
 * @since 2.0
 */
@Tag(name = "Admin Application Review", description = "APIs for onboarding application submission and administrative review.")
public interface IAdminApplicationReviewController {

    // =========================================================================
    // Application Submission
    // =========================================================================

    /**
     * Submits a Restaurant or Delivery Partner onboarding application.
     *
     * @param request application submission request
     * @return submitted application details
     */
    @Operation(summary = "Submit application", description = "Submits an onboarding application for administrative review.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Application submitted successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid application submission request.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "An active application already exists.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
    })
    ResponseEntity<ApiResponse<ApplicationReviewResponse>> submitApplication(
            ApplicationSubmissionRequest request);

    // =========================================================================
    // Applicant Operations
    // =========================================================================

    /**
     * Retrieves applications belonging to the authenticated applicant.
     *
     * @param request application search and pagination criteria
     * @return paginated applicant applications
     */
    @Operation(summary = "Get my applications", description = "Retrieves the authenticated applicant's applications with optional filters and pagination.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Applicant applications retrieved successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid search or pagination criteria.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required.")
    })
    ResponseEntity<ApiResponse<ApplicationReviewPageResponse>> getMyApplications(
            ApplicationReviewSearchRequest request);

    /**
     * Withdraws an application belonging to the authenticated applicant.
     *
     * @param request application withdrawal request
     * @return withdrawn application details
     */
    @Operation(summary = "Withdraw application", description = "Withdraws an eligible application belonging to the authenticated applicant.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application withdrawn successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid withdrawal request or application status.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Application not found.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
    })
    ResponseEntity<ApiResponse<ApplicationReviewResponse>> withdrawApplication(
            ApplicationWithdrawalRequest request);

    // =========================================================================
    // Application Retrieval
    // =========================================================================

    /**
     * Retrieves an application using its business application number.
     *
     * @param applicationNumber business application number
     * @return application details including review history
     */
    @Operation(summary = "Get application by number", description = "Retrieves application details for its applicant or an authorized Admin.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application retrieved successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid application number.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Application not found.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
    })
    ResponseEntity<ApiResponse<ApplicationReviewResponse>> getApplicationByNumber(
            String applicationNumber);

    // =========================================================================
    // Administrative Application Retrieval
    // =========================================================================

    /**
     * Retrieves applications for administrative review.
     *
     * @param request application search and pagination criteria
     * @return paginated application results
     */
    @Operation(summary = "Search applications", description = "Retrieves onboarding applications for administrative review with filtering, sorting, and pagination.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Applications retrieved successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid search or pagination criteria.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Admin authorization required.")
    })
    ResponseEntity<ApiResponse<ApplicationReviewPageResponse>> getApplications(
            ApplicationReviewSearchRequest request);

    // =========================================================================
    // Administrative Review
    // =========================================================================

    /**
     * Starts reviewing a submitted application.
     *
     * @param request application review request
     * @return updated application details
     */
    @Operation(summary = "Start application review", description = "Transitions an eligible submitted application into administrative review.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application review started successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid application status transition.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Admin authorization required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Application not found.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
    })
    ResponseEntity<ApiResponse<ApplicationReviewResponse>> startReview(
            ApplicationDecisionRequest request);

    /**
     * Approves an application.
     *
     * @param request application approval request
     * @return approved application details
     */
    @Operation(summary = "Approve application", description = "Approves an eligible application and initiates the corresponding user-role grant.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application approved successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid application status transition.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Admin authorization required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Application not found.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Concurrent application modification or role assignment conflict.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
    })
    ResponseEntity<ApiResponse<ApplicationReviewResponse>> approveApplication(
            ApplicationApprovalRequest request);

    /**
     * Rejects an application.
     *
     * @param request application rejection request
     * @return rejected application details
     */
    @Operation(summary = "Reject application", description = "Rejects an application currently under administrative review.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application rejected successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid rejection request or application status.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Admin authorization required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Application not found.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
    })
    ResponseEntity<ApiResponse<ApplicationReviewResponse>> rejectApplication(
            ApplicationRejectionRequest request);

    /**
     * Cancels an eligible application through an Admin operation.
     *
     * @param request application cancellation request
     * @return cancelled application details
     */
    @Operation(summary = "Cancel application", description = "Cancels an eligible application through an authorized administrative operation.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Application cancelled successfully.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid cancellation request or application status.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Authentication required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Admin authorization required."),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Application not found.", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
    })
    ResponseEntity<ApiResponse<ApplicationReviewResponse>> cancelApplication(
            ApplicationCancellationRequest request);
}
