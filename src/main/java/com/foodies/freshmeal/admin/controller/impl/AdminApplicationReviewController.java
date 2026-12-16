
package com.foodies.freshmeal.admin.controller.impl;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.foodies.freshmeal.admin.constants.AdminApplicationReviewApiConstants;
import com.foodies.freshmeal.admin.constants.AdminApplicationReviewApiMessageConstants;
import com.foodies.freshmeal.admin.controller.IAdminApplicationReviewController;
import com.foodies.freshmeal.admin.dto.ApplicationApprovalDTO;
import com.foodies.freshmeal.admin.dto.ApplicationApprovalRequest;
import com.foodies.freshmeal.admin.dto.ApplicationCancellationDTO;
import com.foodies.freshmeal.admin.dto.ApplicationCancellationRequest;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationNumberRequestDTO;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationReviewPageResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewSearchDTO;
import com.foodies.freshmeal.admin.dto.ApplicationReviewSearchRequest;
import com.foodies.freshmeal.admin.dto.ApplicationSubmissionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationSubmissionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationWithdrawalDTO;
import com.foodies.freshmeal.admin.dto.ApplicationWithdrawalRequest;
import com.foodies.freshmeal.admin.mapper.ApplicationReviewMapper;
import com.foodies.freshmeal.admin.service.IAdminApplicationReviewService;
import com.foodies.freshmeal.common.audit.annotation.AuditApi;
import com.foodies.freshmeal.common.builder.ApiResponseBuilder;
import com.foodies.freshmeal.common.constants.ActionType;
import com.foodies.freshmeal.common.constants.ApiBaseConstants;
import com.foodies.freshmeal.common.constants.AuthorizationConstants;
import com.foodies.freshmeal.common.constants.MethodType;
import com.foodies.freshmeal.common.constants.ModuleType;
import com.foodies.freshmeal.common.dto.ApiResponse;
import com.foodies.freshmeal.common.io.service.IServiceContext;
import com.foodies.freshmeal.common.io.service.IServiceInput;
import com.foodies.freshmeal.common.io.service.IServiceOutput;
import com.foodies.freshmeal.common.io.service.impl.ServiceInput;

import jakarta.validation.Valid;

/**
 * ============================================================================
 * Controller : AdminApplicationReviewController
 * ============================================================================
 *
 * <p>
 * Handles REST API requests related to onboarding application submission,
 * retrieval, review, approval, rejection, withdrawal, and cancellation.
 * </p>
 *
 * <p>
 * The controller is responsible for request validation, authorization
 * boundaries, mapping API requests to service DTOs, and returning standardized
 * API responses.
 * </p>
 *
 * <p>
 * All application lifecycle and business rules remain in the service layer.
 * </p>
 *
 * @author Pankaj Kumar
 * @since 2.0
 */
@RestController
@RequestMapping(ApiBaseConstants.ADMIN_BASE_URL
        + AdminApplicationReviewApiConstants.BASE_PATH)
public class AdminApplicationReviewController implements IAdminApplicationReviewController {

    /**
     * Admin application review service.
     */
    private final IAdminApplicationReviewService applicationReviewService;

    /**
     * Application review request mapper.
     */
    private final ApplicationReviewMapper applicationReviewMapper;

    /**
     * Current request service context.
     */
    private final IServiceContext serviceContext;

    /**
     * Creates the Admin application review controller.
     *
     * @param applicationReviewService application review service
     * @param applicationReviewMapper  application review mapper
     * @param serviceContext           current request service context
     */
    public AdminApplicationReviewController(
            final IAdminApplicationReviewService applicationReviewService,
            final ApplicationReviewMapper applicationReviewMapper,
            final IServiceContext serviceContext) {

        this.applicationReviewService = applicationReviewService;
        this.applicationReviewMapper = applicationReviewMapper;
        this.serviceContext = serviceContext;
    }

    // =========================================================================
    // Applicant Operations
    // =========================================================================

    /**
     * Submits a new onboarding application.
     *
     * @param request application submission request
     * @return created application details
     */
    @Override
    @PreAuthorize(AuthorizationConstants.IS_AUTHENTICATED)
    @AuditApi(action = ActionType.SUBMIT_APPLICATION, module = ModuleType.ADMIN, method = MethodType.CREATE)
    @PostMapping(AdminApplicationReviewApiConstants.SUBMIT_APPLICATION)
    public ResponseEntity<ApiResponse<ApplicationReviewResponse>> submitApplication(
            @Valid @RequestBody final ApplicationSubmissionRequest request) {

        IServiceInput<ApplicationSubmissionDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationSubmissionDTO(request));

        IServiceOutput<ApplicationReviewResponse> output = applicationReviewService.submitApplication(input);

        return ApiResponseBuilder.created(
                AdminApplicationReviewApiMessageConstants.APPLICATION_SUBMITTED,
                output.getOutput());
    }

    /**
     * Retrieves the authenticated applicant's applications.
     *
     * @param request application search and pagination criteria
     * @return applicant application page
     */
    @Override
    @PreAuthorize(AuthorizationConstants.IS_AUTHENTICATED)
    @AuditApi(action = ActionType.VIEW_MY_APPLICATIONS, module = ModuleType.ADMIN, method = MethodType.READ)
    @PostMapping(AdminApplicationReviewApiConstants.GET_MY_APPLICATIONS)
    public ResponseEntity<ApiResponse<ApplicationReviewPageResponse>> getMyApplications(
            @Valid @RequestBody final ApplicationReviewSearchRequest request) {

        IServiceInput<ApplicationReviewSearchDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationReviewSearchDTO(request));

        IServiceOutput<ApplicationReviewPageResponse> output = applicationReviewService.getMyApplications(input);

        return ApiResponseBuilder.success(
                AdminApplicationReviewApiMessageConstants.MY_APPLICATIONS_RETRIEVED,
                output.getOutput());
    }

    /**
     * Withdraws an application owned by the authenticated applicant.
     *
     * @param request application withdrawal request
     * @return updated application details
     */
    @Override
    @PreAuthorize(AuthorizationConstants.IS_AUTHENTICATED)
    @AuditApi(action = ActionType.WITHDRAW_APPLICATION, module = ModuleType.ADMIN, method = MethodType.UPDATE)
    @PostMapping(AdminApplicationReviewApiConstants.WITHDRAW_APPLICATION)
    public ResponseEntity<ApiResponse<ApplicationReviewResponse>> withdrawApplication(
            @Valid @RequestBody final ApplicationWithdrawalRequest request) {

        IServiceInput<ApplicationWithdrawalDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationWithdrawalDTO(request));

        IServiceOutput<ApplicationReviewResponse> output = applicationReviewService.withdrawApplication(input);

        return ApiResponseBuilder.success(
                AdminApplicationReviewApiMessageConstants.APPLICATION_WITHDRAWN,
                output.getOutput());
    }

    /**
     * Retrieves an application by its business application number.
     *
     * <p>
     * The service validates whether the authenticated user is either the
     * applicant who owns the application or an authorized Admin.
     * </p>
     *
     * @param applicationNumber application business number
     * @return application details
     */
    @Override
    @PreAuthorize(AuthorizationConstants.IS_AUTHENTICATED)
    @AuditApi(action = ActionType.VIEW_APPLICATION, module = ModuleType.ADMIN, method = MethodType.READ)
    @GetMapping(AdminApplicationReviewApiConstants.GET_BY_APPLICATION_NUMBER)
    public ResponseEntity<ApiResponse<ApplicationReviewResponse>> getApplicationByNumber(
            @PathVariable("applicationNumber") final String applicationNumber) {

        IServiceInput<ApplicationNumberRequestDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationNumberRequestDTO(applicationNumber));

        IServiceOutput<ApplicationReviewResponse> output = applicationReviewService.getApplicationByNumber(input);

        return ApiResponseBuilder.success(
                AdminApplicationReviewApiMessageConstants.APPLICATION_RETRIEVED,
                output.getOutput());
    }

    // =========================================================================
    // Admin Operations
    // =========================================================================

    /**
     * Retrieves onboarding applications across all applicants.
     *
     * @param request application search and pagination criteria
     * @return matching application page
     */
    @Override
    @PreAuthorize(AuthorizationConstants.ADMIN_ONLY)
    @AuditApi(action = ActionType.SEARCH_APPLICATIONS, module = ModuleType.ADMIN, method = MethodType.READ)
    @PostMapping(AdminApplicationReviewApiConstants.SEARCH_APPLICATIONS)
    public ResponseEntity<ApiResponse<ApplicationReviewPageResponse>> getApplications(
            @Valid @RequestBody final ApplicationReviewSearchRequest request) {

        IServiceInput<ApplicationReviewSearchDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationReviewSearchDTO(request));

        IServiceOutput<ApplicationReviewPageResponse> output = applicationReviewService.getApplications(input);

        return ApiResponseBuilder.success(
                AdminApplicationReviewApiMessageConstants.APPLICATIONS_RETRIEVED,
                output.getOutput());
    }

    /**
     * Starts reviewing a submitted application.
     *
     * @param request application decision request
     * @return updated application details
     */
    @Override
    @PreAuthorize(AuthorizationConstants.ADMIN_ONLY)
    @AuditApi(action = ActionType.START_APPLICATION_REVIEW, module = ModuleType.ADMIN, method = MethodType.UPDATE)
    @PostMapping(AdminApplicationReviewApiConstants.START_REVIEW)
    public ResponseEntity<ApiResponse<ApplicationReviewResponse>> startReview(
            @Valid @RequestBody final ApplicationDecisionRequest request) {

        IServiceInput<ApplicationDecisionDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationDecisionDTO(request));

        IServiceOutput<ApplicationReviewResponse> output = applicationReviewService.startReview(input);

        return ApiResponseBuilder.success(
                AdminApplicationReviewApiMessageConstants.APPLICATION_REVIEW_STARTED,
                output.getOutput());
    }

    /**
     * Approves an application under review.
     *
     * @param request application approval request
     * @return approved application details
     */
    @Override
    @PreAuthorize(AuthorizationConstants.ADMIN_ONLY)
    @AuditApi(action = ActionType.APPROVE_APPLICATION, module = ModuleType.ADMIN, method = MethodType.UPDATE)
    @PostMapping(AdminApplicationReviewApiConstants.APPROVE_APPLICATION)
    public ResponseEntity<ApiResponse<ApplicationReviewResponse>> approveApplication(
            @Valid @RequestBody final ApplicationApprovalRequest request) {

        IServiceInput<ApplicationApprovalDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationApprovalDTO(request));

        IServiceOutput<ApplicationReviewResponse> output = applicationReviewService.approveApplication(input);

        return ApiResponseBuilder.success(
                AdminApplicationReviewApiMessageConstants.APPLICATION_APPROVED,
                output.getOutput());
    }

    /**
     * Rejects an application under review.
     *
     * @param request application rejection request
     * @return rejected application details
     */
    @Override
    @PreAuthorize(AuthorizationConstants.ADMIN_ONLY)
    @AuditApi(action = ActionType.REJECT_APPLICATION, module = ModuleType.ADMIN, method = MethodType.UPDATE)
    @PostMapping(AdminApplicationReviewApiConstants.REJECT_APPLICATION)
    public ResponseEntity<ApiResponse<ApplicationReviewResponse>> rejectApplication(
            @Valid @RequestBody final ApplicationRejectionRequest request) {

        IServiceInput<ApplicationRejectionDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationRejectionDTO(request));

        IServiceOutput<ApplicationReviewResponse> output = applicationReviewService.rejectApplication(input);

        return ApiResponseBuilder.success(
                AdminApplicationReviewApiMessageConstants.APPLICATION_REJECTED,
                output.getOutput());
    }

    /**
     * Cancels an eligible onboarding application.
     *
     * <p>
     * This public endpoint is restricted to Admin users. System-triggered
     * cancellation remains an internal service operation.
     * </p>
     *
     * @param request application cancellation request
     * @return cancelled application details
     */
    @Override
    @PreAuthorize(AuthorizationConstants.ADMIN_ONLY)
    @AuditApi(action = ActionType.CANCEL_APPLICATION, module = ModuleType.ADMIN, method = MethodType.UPDATE)
    @PostMapping(AdminApplicationReviewApiConstants.CANCEL_APPLICATION)
    public ResponseEntity<ApiResponse<ApplicationReviewResponse>> cancelApplication(
            @Valid @RequestBody final ApplicationCancellationRequest request) {

        IServiceInput<ApplicationCancellationDTO> input = new ServiceInput<>();

        input.setServiceContext(serviceContext);
        input.setInput(
                applicationReviewMapper.toApplicationCancellationDTO(request));

        IServiceOutput<ApplicationReviewResponse> output = applicationReviewService.cancelApplication(input);

        return ApiResponseBuilder.success(
                AdminApplicationReviewApiMessageConstants.APPLICATION_CANCELLED,
                output.getOutput());
    }
}
