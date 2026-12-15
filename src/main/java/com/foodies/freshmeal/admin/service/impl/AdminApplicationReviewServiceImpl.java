package com.foodies.freshmeal.admin.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.foodies.freshmeal.admin.constants.AdminErrorConstants;
import com.foodies.freshmeal.admin.constants.ApplicationReviewActionConstant;
import com.foodies.freshmeal.admin.constants.ApplicationReviewConstants;
import com.foodies.freshmeal.admin.constants.ApplicationStatusConstant;
import com.foodies.freshmeal.admin.constants.ApplicationType;
import com.foodies.freshmeal.admin.dto.ApplicationApprovalDTO;
import com.foodies.freshmeal.admin.dto.ApplicationCancellationDTO;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationNumberRequestDTO;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationReviewHistoryResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewPageResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewSearchDTO;
import com.foodies.freshmeal.admin.dto.ApplicationStatusTransitionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationSubmissionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationWithdrawalDTO;
import com.foodies.freshmeal.admin.entity.ApplicationReviewEntity;
import com.foodies.freshmeal.admin.repo.IApplicationReviewRepository;
import com.foodies.freshmeal.admin.service.IAdminApplicationReviewService;
import com.foodies.freshmeal.admin.valueObject.ApplicationReviewHistory;
import com.foodies.freshmeal.authentication.constants.AuthenticationErrorConstants;
import com.foodies.freshmeal.common.constants.EntityFieldConstants;
import com.foodies.freshmeal.common.constants.RepositoryConstants;
import com.foodies.freshmeal.common.constants.RoleType;
import com.foodies.freshmeal.common.constants.SequenceConstants;
import com.foodies.freshmeal.common.date.AppCalendar;
import com.foodies.freshmeal.common.enums.EntityName;
import com.foodies.freshmeal.common.exception.BusinessException;
import com.foodies.freshmeal.common.factory.EntityFactory;
import com.foodies.freshmeal.common.io.service.IServiceContext;
import com.foodies.freshmeal.common.io.service.IServiceInput;
import com.foodies.freshmeal.common.io.service.IServiceOutput;
import com.foodies.freshmeal.common.io.service.impl.ServiceInput;
import com.foodies.freshmeal.common.io.service.impl.ServiceOutput;
import com.foodies.freshmeal.common.sequence.service.IDatabaseSequenceService;
import com.foodies.freshmeal.user.dto.UserRoleAssignmentDTO;
import com.foodies.freshmeal.user.entity.UserEntity;
import com.foodies.freshmeal.user.entity.UserProfile;
import com.foodies.freshmeal.user.service.IUserService;

/**
 * ============================================================================
 * Service : AdminApplicationReviewServiceImpl
 * ============================================================================
 *
 * <p>
 * Implements the Admin application-review business operations.
 * </p>
 *
 * <p>
 * Application submission is implemented in this version. The remaining
 * interface methods are explicit implementation placeholders so this class
 * satisfies the service contract while the lifecycle operations are developed
 * incrementally.
 * </p>
 *
 * @author Pankaj Kumar
 * @since 2.0
 */
@Service
public class AdminApplicationReviewServiceImpl implements IAdminApplicationReviewService {

    /**
     * Logger.
     */
    private static final Logger LOGGER = LoggerFactory.getLogger(AdminApplicationReviewServiceImpl.class);

    /**
     * Application review repository.
     */
    private final IApplicationReviewRepository applicationReviewRepository;

    /**
     * Database sequence service.
     */
    private final IDatabaseSequenceService databaseSequenceService;

    private final IUserService userService;

    /**
     * Creates the Admin application-review service.
     *
     * @param applicationReviewRepository application review repository
     * @param databaseSequenceService     database sequence service
     */
    public AdminApplicationReviewServiceImpl(
            final IApplicationReviewRepository applicationReviewRepository,
            final IDatabaseSequenceService databaseSequenceService, final IUserService userService) {

        this.applicationReviewRepository = Objects.requireNonNull(
                applicationReviewRepository,
                "Application review repository must not be null.");

        this.databaseSequenceService = Objects.requireNonNull(
                databaseSequenceService,
                "Database sequence service must not be null.");

        this.userService = Objects.requireNonNull(
                userService,
                "User service must not be null.");
    }

    // =========================================================================
    // Application Submission
    // =========================================================================

    /**
     * {@inheritDoc}
     *
     * <p>
     * The applicant identity is resolved from the authenticated service
     * context. The partial unique MongoDB index on applicant and application
     * type remains the final concurrency safeguard against duplicate active
     * applications.
     * </p>
     */
    @Override
    @Transactional
    public IServiceOutput<ApplicationReviewResponse> submitApplication(
            final IServiceInput<ApplicationSubmissionDTO> input) {

        // 1. Validate the service input and resolve the authenticated context.
        if (input == null || input.getServiceContext() == null || input.getInput() == null) {
            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_SUBMISSION_FAILED);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationSubmissionDTO submission = input.getInput();

        // 2. Resolve the applicant from the authenticated identity.
        final String applicantUserNumber = resolveApplicantUserNumber(context);

        // 3. Validate the required submission references.
        validateSubmissionReferences(submission);

        // 4. Validate the previous application when this is a reapplication.
        final String previousApplicationNumber = normalizeOptionalValue(submission.getPreviousApplicationNumber());

        if (previousApplicationNumber != null) {
            validatePreviousApplication(
                    previousApplicationNumber,
                    applicantUserNumber,
                    submission.getApplicationType());
        }

        // 5. Perform the preliminary active-application check.
        ensureNoActiveApplicationExists(
                applicantUserNumber,
                submission.getApplicationType());

        // 6. Generate the database ID and business application number.
        final long sequence = databaseSequenceService.generateSequence(
                context,
                SequenceConstants.APPLICATION_REVIEW_SEQUENCE);

        final String applicationId = String.format(
                Locale.ROOT,
                SequenceConstants.APPLICATION_REVIEW_DB_ID_PATTERN,
                sequence);

        final String applicationNumber = String.format(
                Locale.ROOT,
                SequenceConstants.APPLICATION_REVIEW_NUMBER_PATTERN,
                sequence);

        // 7. Create the application entity with its initial review history.
        final LocalDateTime submittedAt = AppCalendar.getBusinessLocalDateTime();

        final ApplicationReviewEntity application = createApplicationEntity(
                submission,
                applicantUserNumber,
                previousApplicationNumber,
                applicationId,
                applicationNumber,
                submittedAt);

        // 8. Persist the application.
        // The partial unique index remains the concurrency safeguard.
        // Unexpected duplicate-key violations are deliberately not translated
        // into an active-application business error.
        final ApplicationReviewEntity savedApplication = applicationReviewRepository.save(application);

        // 9. Map the persisted application to the response.
        final ApplicationReviewResponse response = mapApplicationToResponse(savedApplication);

        LOGGER.info(
                "Application submitted. applicationNumber=[{}], "
                        + "applicantUserNumber=[{}], applicationType=[{}]",
                savedApplication.getApplicationNumber(),
                applicantUserNumber,
                savedApplication.getApplicationType());

        return new ServiceOutput<>(response);
    }

    /**
     * Validates that a referenced previous application is a rejected
     * application belonging to the same applicant and of the same type.
     *
     * @param previousApplicationNumber previous application business number
     * @param applicantUserNumber       authenticated applicant user number
     * @param requestedApplicationType  requested application type
     */
    private void validatePreviousApplication(
            final String previousApplicationNumber,
            final String applicantUserNumber,
            final ApplicationType requestedApplicationType) {

        final Query previousApplicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                        .is(previousApplicationNumber));

        final ApplicationReviewEntity previousApplication = applicationReviewRepository
                .findOne(previousApplicationQuery)
                .orElseThrow(() -> new BusinessException(
                        AdminErrorConstants.PREVIOUS_APPLICATION_NOT_FOUND));

        if (!applicantUserNumber.equals(previousApplication.getApplicantUserNumber())) {
            throw new BusinessException(
                    AdminErrorConstants.PREVIOUS_APPLICATION_APPLICANT_MISMATCH);
        }

        if (requestedApplicationType != previousApplication.getApplicationType()) {
            throw new BusinessException(
                    AdminErrorConstants.PREVIOUS_APPLICATION_TYPE_MISMATCH);
        }

        if (previousApplication.getApplicationStatus() != ApplicationStatusConstant.REJECTED) {
            throw new BusinessException(
                    AdminErrorConstants.PREVIOUS_APPLICATION_NOT_REJECTED);
        }
    }

    /**
     * Maps an application entity to its response DTO.
     *
     * @param application persisted application entity
     * @return application response
     */
    private ApplicationReviewResponse mapApplicationToResponse(
            final ApplicationReviewEntity application) {

        final ApplicationReviewResponse response = new ApplicationReviewResponse();

        response.setApplicationNumber(application.getApplicationNumber());
        response.setApplicationType(application.getApplicationType());
        response.setApplicantUserNumber(application.getApplicantUserNumber());
        response.setApplicationStatus(application.getApplicationStatus());
        response.setDomainEntityId(application.getDomainEntityId());
        response.setDomainReferenceNumber(application.getDomainReferenceNumber());
        response.setPreviousApplicationNumber(application.getPreviousApplicationNumber());
        response.setSubmittedAt(application.getSubmittedAt());
        response.setDecisionAt(application.getDecisionAt());

        final List<ApplicationReviewHistoryResponse> historyResponses = application.getReviewHistory() == null
                ? List.of()
                : application.getReviewHistory().stream()
                        .filter(Objects::nonNull)
                        .map(this::mapHistoryToResponse)
                        .collect(Collectors.toList());

        response.setReviewHistory(historyResponses);

        return response;
    }

    /**
     * Maps an embedded history value object to its response DTO.
     *
     * @param history application history value object
     * @return history response
     */
    private ApplicationReviewHistoryResponse mapHistoryToResponse(
            final ApplicationReviewHistory history) {

        return new ApplicationReviewHistoryResponse(
                history.getAction(),
                history.getPerformedByUserNumber(),
                history.getPerformedAt(),
                history.getRemarks());
    }

    /**
     * Checks whether a string is null, empty or whitespace-only.
     *
     * @param value value to inspect
     * @return true when the value is blank
     */
    private boolean isBlank(final String value) {
        return value == null || value.isBlank();
    }

    /**
     * Converts an optional string to null when it is empty or whitespace-only.
     *
     * @param value optional value
     * @return trimmed value or null
     */
    private String normalizeOptionalValue(final String value) {
        return isBlank(value) ? null : value.trim();
    }

    /**
     * Resolves the authenticated applicant's user number from the service context.
     *
     * @param context authenticated service context
     * @return authenticated applicant user number
     */
    private String resolveApplicantUserNumber(final IServiceContext context) {

        final UserProfile userProfile = context.getUserProfile();

        if (userProfile == null
                || userProfile.getUserNumber() == null
                || userProfile.getUserNumber().isBlank()) {

            LOGGER.warn(
                    "Application submission rejected because applicant identity is unavailable.");

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_SUBMISSION_FAILED);
        }

        return userProfile.getUserNumber();
    }

    /**
     * Validates the mandatory fields required to submit an application.
     *
     * @param submission application submission details
     */
    private void validateSubmissionReferences(
            final ApplicationSubmissionDTO submission) {

        if (submission.getApplicationType() == null
                || isBlank(submission.getDomainEntityId())
                || isBlank(submission.getDomainReferenceNumber())) {

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_SUBMISSION_FAILED);
        }
    }

    /**
     * Ensures that the applicant does not already have an active application
     * of the requested type.
     *
     * <p>
     * This check provides a user-friendly response for an existing application.
     * It is not the concurrency guarantee; the partial unique MongoDB index
     * provides that guarantee.
     * </p>
     *
     * @param applicantUserNumber authenticated applicant user number
     * @param applicationType     requested application type
     */
    private void ensureNoActiveApplicationExists(
            final String applicantUserNumber,
            final com.foodies.freshmeal.admin.constants.ApplicationType applicationType) {

        final Query activeApplicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICANT_USER_NUMBER)
                        .is(applicantUserNumber)
                        .and(ApplicationReviewConstants.FIELD_APPLICATION_TYPE)
                        .is(applicationType)
                        .and(ApplicationReviewConstants.FIELD_IS_ACTIVE_APPLICATION)
                        .is(true));

        if (applicationReviewRepository.exists(activeApplicationQuery)) {
            throw new BusinessException(
                    AdminErrorConstants.ACTIVE_APPLICATION_ALREADY_EXISTS);
        }
    }

    /**
     * Creates and populates a new application-review entity.
     *
     * @param submission                validated application submission details
     * @param applicantUserNumber       authenticated applicant user number
     * @param previousApplicationNumber previous rejected application number, if any
     * @param applicationId             generated database identifier
     * @param applicationNumber         generated business application number
     * @param submittedAt               application submission timestamp
     * @return populated application-review entity
     */
    private ApplicationReviewEntity createApplicationEntity(
            final ApplicationSubmissionDTO submission,
            final String applicantUserNumber,
            final String previousApplicationNumber,
            final String applicationId,
            final String applicationNumber,
            final LocalDateTime submittedAt) {

        final ApplicationReviewHistory initialHistory = ApplicationReviewHistory.create(
                ApplicationReviewActionConstant.SUBMITTED,
                applicantUserNumber,
                submittedAt,
                null);

        final ApplicationReviewEntity application = (ApplicationReviewEntity) EntityFactory.createEntity(
                EntityName.APPLICATION_REVIEW_ENTITY);

        application.setId(applicationId);
        application.setApplicationNumber(applicationNumber);
        application.setApplicationType(submission.getApplicationType());
        application.setApplicantUserNumber(applicantUserNumber);
        application.setApplicationStatus(ApplicationStatusConstant.SUBMITTED);
        application.setDomainEntityId(submission.getDomainEntityId().trim());
        application.setDomainReferenceNumber(
                submission.getDomainReferenceNumber().trim());
        application.setPreviousApplicationNumber(previousApplicationNumber);
        application.setSubmittedAt(submittedAt);
        application.setActiveApplication(true);
        application.setReviewHistory(new ArrayList<>(List.of(initialHistory)));

        // Populate the common audit fields inherited from ABaseEntity.
        application.setCreatedAt(submittedAt);
        application.setCreatedBy(applicantUserNumber);
        application.setUpdatedAt(submittedAt);
        application.setUpdatedBy(applicantUserNumber);

        return application;
    }

    // =========================================================================
    // Remaining operations
    // =========================================================================
    // These methods are intentionally not implemented yet. They are explicit
    // placeholders to keep the concrete Spring service aligned with its
    // interface while each business operation is implemented and reviewed
    // individually. Replace each placeholder with its real business logic
    // before exposing that operation for use.

    /**
     * {@inheritDoc}
     *
     * <p>
     * Starts the administrative review only when the application is currently
     * submitted. The repository performs the status transition atomically.
     * </p>
     */
    @Override
    @Transactional
    public IServiceOutput<ApplicationReviewResponse> startReview(
            final IServiceInput<ApplicationDecisionDTO> input) {

        if (input == null || input.getServiceContext() == null || input.getInput() == null) {
            throw new BusinessException(AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationDecisionDTO decision = input.getInput();

        // Resolve the reviewer from the authenticated request context.
        final UserProfile userProfile = context.getUserProfile();

        if (userProfile == null
                || userProfile.getUserNumber() == null
                || userProfile.getUserNumber().isBlank()) {

            LOGGER.warn("Application review start rejected because reviewer identity is unavailable.");

            throw new BusinessException(AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final String reviewerUserNumber = userProfile.getUserNumber();
        final String applicationNumber = normalizeOptionalValue(decision.getApplicationNumber());

        if (applicationNumber == null) {
            throw new BusinessException(AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        /*
         * Perform an initial read to provide a precise not-found / invalid-state
         * response. This read does not perform the transition; the atomic repository
         * operation below remains the concurrency boundary.
         */
        final Query applicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                        .is(applicationNumber)
                        .and(EntityFieldConstants.DELETED_FLAG)
                        .is(RepositoryConstants.ACTIVE));

        final ApplicationReviewEntity currentApplication = applicationReviewRepository
                .findOne(applicationQuery)
                .orElseThrow(() -> new BusinessException(
                        AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

        if (currentApplication.getApplicationStatus() != ApplicationStatusConstant.SUBMITTED
                || !currentApplication.isActiveApplication()) {

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final LocalDateTime reviewStartedAt = AppCalendar.getBusinessLocalDateTime();
        final String remarks = normalizeOptionalValue(decision.getRemarks());

        final ApplicationReviewHistory reviewHistory = ApplicationReviewHistory.create(
                ApplicationReviewActionConstant.REVIEW_STARTED,
                reviewerUserNumber,
                reviewStartedAt,
                remarks);

        final ApplicationStatusTransitionDTO transitionDTO = new ApplicationStatusTransitionDTO();
        transitionDTO.setApplicationNumber(applicationNumber);
        transitionDTO.setExpectedStatus(ApplicationStatusConstant.SUBMITTED);
        transitionDTO.setTargetStatus(ApplicationStatusConstant.UNDER_REVIEW);
        transitionDTO.setReviewHistory(reviewHistory);

        final ApplicationReviewEntity updatedApplication = applicationReviewRepository
                .transitionStatus(transitionDTO)
                .orElseGet(() -> {

                    /*
                     * The application may have been changed after the initial read.
                     * Re-read only to distinguish deletion/not-found from a concurrent
                     * modification. Never save this entity to perform the transition.
                     */
                    final ApplicationReviewEntity latestApplication = applicationReviewRepository
                            .findOne(applicationQuery)
                            .orElseThrow(() -> new BusinessException(
                                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

                    if (latestApplication.getApplicationStatus() != ApplicationStatusConstant.SUBMITTED
                            || !latestApplication.isActiveApplication()) {

                        throw new BusinessException(
                                AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
                    }

                    throw new BusinessException(
                            AdminErrorConstants.APPLICATION_CONCURRENT_MODIFICATION);
                });

        final ApplicationReviewResponse response = mapApplicationToResponse(updatedApplication);

        LOGGER.info(
                "Application review started. applicationNumber=[{}], reviewerUserNumber=[{}]",
                updatedApplication.getApplicationNumber(),
                reviewerUserNumber);

        return new ServiceOutput<>(response);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Requests corrections for an application currently under administrative
     * review. The application status and review history are updated atomically.
     * </p>
     */
    // @Override
    // @Transactional
    // public IServiceOutput<ApplicationReviewResponse> requestCorrections(
    // final IServiceInput<ApplicationCorrectionRequestDTO> input) {

    // if (input == null || input.getServiceContext() == null || input.getInput() ==
    // null) {
    // throw new BusinessException(
    // AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
    // }

    // final IServiceContext context = input.getServiceContext();
    // final ApplicationCorrectionRequestDTO correctionRequest = input.getInput();

    // // Resolve the reviewer from the authenticated request context.
    // final UserProfile userProfile = context.getUserProfile();

    // if (userProfile == null
    // || userProfile.getUserNumber() == null
    // || userProfile.getUserNumber().isBlank()) {

    // LOGGER.warn("Correction request rejected because reviewer identity is
    // unavailable.");

    // throw new BusinessException(
    // AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
    // }

    // final String reviewerUserNumber = userProfile.getUserNumber();
    // final String applicationNumber = normalizeOptionalValue(
    // correctionRequest.getApplicationNumber());
    // final String correctionInstructions = normalizeOptionalValue(
    // correctionRequest.getCorrectionInstructions());

    // if (applicationNumber == null) {
    // throw new
    // BusinessException(AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
    // }

    // if (correctionInstructions == null) {
    // throw new BusinessException(
    // AdminErrorConstants.APPLICATION_CORRECTION_INSTRUCTIONS_REQUIRED);
    // }

    // /*
    // * Read the current state to return a meaningful error when the application
    // * is missing or is not eligible for a correction request. This read does
    // * not perform the status transition.
    // */
    // final Query applicationQuery = Query.query(
    // Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
    // .is(applicationNumber)
    // .and(EntityFieldConstants.DELETED_FLAG)
    // .is(RepositoryConstants.ACTIVE));

    // final ApplicationReviewEntity currentApplication =
    // applicationReviewRepository
    // .findOne(applicationQuery)
    // .orElseThrow(() -> new BusinessException(
    // AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

    // if (currentApplication.getApplicationStatus() !=
    // ApplicationStatusConstant.UNDER_REVIEW
    // || !currentApplication.isActiveApplication()) {
    // throw new BusinessException(
    // AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
    // }

    // final LocalDateTime correctionRequestedAt =
    // AppCalendar.getBusinessLocalDateTime();

    // final ApplicationReviewHistory reviewHistory =
    // ApplicationReviewHistory.create(
    // ApplicationReviewActionConstant.CORRECTION_REQUESTED,
    // reviewerUserNumber,
    // correctionRequestedAt,
    // correctionInstructions);

    // final ApplicationStatusTransitionDTO transitionDTO = new
    // ApplicationStatusTransitionDTO();
    // transitionDTO.setApplicationNumber(applicationNumber);
    // transitionDTO.setExpectedStatus(ApplicationStatusConstant.UNDER_REVIEW);
    // transitionDTO.setTargetStatus(ApplicationStatusConstant.NEEDS_CORRECTION);
    // transitionDTO.setReviewHistory(reviewHistory);

    // final ApplicationReviewEntity updatedApplication =
    // applicationReviewRepository
    // .transitionStatus(transitionDTO)
    // .orElseGet(() -> {

    // /*
    // * Another operation may have changed the application after the
    // * initial read. Re-read for error classification only; never
    // * perform a read-modify-save transition here.
    // */
    // final ApplicationReviewEntity latestApplication = applicationReviewRepository
    // .findOne(applicationQuery)
    // .orElseThrow(() -> new BusinessException(
    // AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

    // if (latestApplication.getApplicationStatus() !=
    // ApplicationStatusConstant.UNDER_REVIEW
    // || !latestApplication.isActiveApplication()) {

    // throw new BusinessException(
    // AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
    // }

    // throw new BusinessException(
    // AdminErrorConstants.APPLICATION_CONCURRENT_MODIFICATION);
    // });

    // final ApplicationReviewResponse response =
    // mapApplicationToResponse(updatedApplication);

    // LOGGER.info(
    // "Application correction requested. applicationNumber=[{}],
    // reviewerUserNumber=[{}]",
    // updatedApplication.getApplicationNumber(),
    // reviewerUserNumber);

    // return new ServiceOutput<>(response);
    // }

    /*
     * @Override
     * public IServiceOutput<ApplicationReviewResponse> resubmitApplication(
     * final IServiceInput<ApplicationResubmissionDTO> input) {
     * throw new
     * UnsupportedOperationException("resubmitApplication() is not implemented yet."
     * );
     * }
     */

    /**
     * {@inheritDoc}
     *
     * <p>
     * Approves an application currently under administrative review and grants
     * the corresponding platform role to the applicant.
     * </p>
     *
     * <p>
     * Application approval and role assignment participate in the same
     * transaction. If role assignment fails, the application approval must
     * also roll back.
     * </p>
     */
    @Override
    @Transactional
    public IServiceOutput<ApplicationReviewResponse> approveApplication(
            final IServiceInput<ApplicationApprovalDTO> input) {

        if (input == null || input.getServiceContext() == null || input.getInput() == null) {
            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationApprovalDTO approvalDTO = input.getInput();

        // Resolve the approving Admin from the authenticated request context.
        final UserProfile userProfile = context.getUserProfile();

        if (userProfile == null
                || userProfile.getUserNumber() == null
                || userProfile.getUserNumber().isBlank()) {

            LOGGER.warn("Application approval rejected because reviewer identity is unavailable.");

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final String reviewerUserNumber = userProfile.getUserNumber();
        final String applicationNumber = normalizeOptionalValue(
                approvalDTO.getApplicationNumber());

        if (applicationNumber == null) {
            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        /*
         * Read the current application to validate its existence and eligibility.
         * The actual status transition remains an atomic repository operation.
         */
        final Query applicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                        .is(applicationNumber)
                        .and(EntityFieldConstants.DELETED_FLAG)
                        .is(RepositoryConstants.ACTIVE));

        final ApplicationReviewEntity currentApplication = applicationReviewRepository
                .findOne(applicationQuery)
                .orElseThrow(() -> new BusinessException(
                        AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

        if (currentApplication.getApplicationStatus() != ApplicationStatusConstant.UNDER_REVIEW
                || !currentApplication.isActiveApplication()) {

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        /*
         * Resolve the platform role corresponding to the application type.
         */
        final RoleType approvedRole = switch (currentApplication.getApplicationType()) {

            case RESTAURANT -> RoleType.RESTAURANT_OWNER;

            case DELIVERY_PARTNER -> RoleType.DELIVERY_PARTNER;

            default -> throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        };

        final LocalDateTime approvedAt = AppCalendar.getBusinessLocalDateTime();

        final String remarks = normalizeOptionalValue(
                approvalDTO.getRemarks());

        /*
         * Create the approval history entry.
         */
        final ApplicationReviewHistory reviewHistory = ApplicationReviewHistory.create(
                ApplicationReviewActionConstant.APPROVED,
                reviewerUserNumber,
                approvedAt,
                remarks);

        /*
         * Atomically transition the application from UNDER_REVIEW to APPROVED.
         */
        final ApplicationStatusTransitionDTO transitionDTO = new ApplicationStatusTransitionDTO();

        transitionDTO.setApplicationNumber(applicationNumber);
        transitionDTO.setExpectedStatus(ApplicationStatusConstant.UNDER_REVIEW);
        transitionDTO.setTargetStatus(ApplicationStatusConstant.APPROVED);
        transitionDTO.setReviewHistory(reviewHistory);

        final ApplicationReviewEntity updatedApplication = applicationReviewRepository
                .transitionStatus(transitionDTO)
                .orElseGet(() -> {

                    /*
                     * Re-read only to classify the failed transition.
                     * Never perform a read-modify-save status update here.
                     */
                    final ApplicationReviewEntity latestApplication = applicationReviewRepository
                            .findOne(applicationQuery)
                            .orElseThrow(() -> new BusinessException(
                                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

                    if (latestApplication.getApplicationStatus() != ApplicationStatusConstant.UNDER_REVIEW
                            || !latestApplication.isActiveApplication()) {

                        throw new BusinessException(
                                AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
                    }

                    throw new BusinessException(
                            AdminErrorConstants.APPLICATION_CONCURRENT_MODIFICATION);
                });

        /*
         * Grant the approved role to the applicant.
         *
         * The applicant is the target user. The service context identifies
         * the Admin performing the approval and is used for audit information.
         */
        final UserRoleAssignmentDTO roleAssignmentDTO = new UserRoleAssignmentDTO();

        roleAssignmentDTO.setUserNumber(updatedApplication.getApplicantUserNumber());
        roleAssignmentDTO.setRole(approvedRole);

        userService.assignApprovedRole(
                new ServiceInput<>(roleAssignmentDTO, context));

        final ApplicationReviewResponse response = mapApplicationToResponse(
                updatedApplication);

        LOGGER.info(
                "Application approved successfully. applicationNumber=[{}], applicantUserNumber=[{}], reviewerUserNumber=[{}], role=[{}]",
                updatedApplication.getApplicationNumber(),
                updatedApplication.getApplicantUserNumber(),
                reviewerUserNumber,
                approvedRole);

        return new ServiceOutput<>(response);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Rejects an application currently under administrative review.
     * The rejection reason, reviewer identity and decision timestamp
     * are recorded in the application review history.
     * </p>
     *
     * <p>
     * The application status transition is performed atomically through
     * the repository to prevent concurrent decisions.
     * </p>
     */
    @Override
    @Transactional
    public IServiceOutput<ApplicationReviewResponse> rejectApplication(
            final IServiceInput<ApplicationRejectionDTO> input) {

        // ---------------------------------------------------------------------
        // 1. Validate service input
        // ---------------------------------------------------------------------

        if (input == null
                || input.getServiceContext() == null
                || input.getInput() == null) {

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationRejectionDTO rejectionDTO = input.getInput();

        // ---------------------------------------------------------------------
        // 2. Resolve the authenticated Admin identity
        // ---------------------------------------------------------------------

        final UserProfile userProfile = context.getUserProfile();

        if (userProfile == null
                || userProfile.getUserNumber() == null
                || userProfile.getUserNumber().isBlank()) {

            LOGGER.warn(
                    "Application rejection rejected because reviewer identity is unavailable.");

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final String reviewerUserNumber = userProfile.getUserNumber();

        // ---------------------------------------------------------------------
        // 3. Normalize and validate request fields
        // ---------------------------------------------------------------------

        final String applicationNumber = normalizeOptionalValue(
                rejectionDTO.getApplicationNumber());

        final String rejectionReason = normalizeOptionalValue(
                rejectionDTO.getRejectionReason());

        if (applicationNumber == null) {
            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        if (rejectionReason == null) {
            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REJECTION_REASON_REQUIRED);
        }

        // ---------------------------------------------------------------------
        // 4. Retrieve the active application
        // ---------------------------------------------------------------------

        final Query applicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                        .is(applicationNumber)
                        .and(EntityFieldConstants.DELETED_FLAG)
                        .is(RepositoryConstants.ACTIVE));

        final ApplicationReviewEntity currentApplication = applicationReviewRepository
                .findOne(applicationQuery)
                .orElseThrow(() -> new BusinessException(
                        AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

        // ---------------------------------------------------------------------
        // 5. Validate application eligibility
        // ---------------------------------------------------------------------

        if (currentApplication.getApplicationStatus() != ApplicationStatusConstant.UNDER_REVIEW
                || !currentApplication.isActiveApplication()) {

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        // ---------------------------------------------------------------------
        // 6. Prepare rejection history
        // ---------------------------------------------------------------------

        final LocalDateTime rejectedAt = AppCalendar.getBusinessLocalDateTime();

        final ApplicationReviewHistory reviewHistory = ApplicationReviewHistory.create(
                ApplicationReviewActionConstant.REJECTED,
                reviewerUserNumber,
                rejectedAt,
                rejectionReason);

        // ---------------------------------------------------------------------
        // 7. Atomically transition UNDER_REVIEW -> REJECTED
        // ---------------------------------------------------------------------

        final ApplicationStatusTransitionDTO transitionDTO = new ApplicationStatusTransitionDTO();

        transitionDTO.setApplicationNumber(applicationNumber);
        transitionDTO.setExpectedStatus(ApplicationStatusConstant.UNDER_REVIEW);
        transitionDTO.setTargetStatus(ApplicationStatusConstant.REJECTED);
        transitionDTO.setReviewHistory(reviewHistory);

        final ApplicationReviewEntity updatedApplication = applicationReviewRepository
                .transitionStatus(transitionDTO)
                .orElseGet(() -> {

                    /*
                     * Re-read only to classify the failed transition.
                     * Never perform a read-modify-save status update here.
                     */
                    final ApplicationReviewEntity latestApplication = applicationReviewRepository
                            .findOne(applicationQuery)
                            .orElseThrow(() -> new BusinessException(
                                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

                    if (latestApplication.getApplicationStatus() != ApplicationStatusConstant.UNDER_REVIEW
                            || !latestApplication.isActiveApplication()) {

                        throw new BusinessException(
                                AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
                    }

                    throw new BusinessException(
                            AdminErrorConstants.APPLICATION_CONCURRENT_MODIFICATION);
                });

        // ---------------------------------------------------------------------
        // 8. Map updated application to response
        // ---------------------------------------------------------------------

        final ApplicationReviewResponse response = mapApplicationToResponse(updatedApplication);

        // ---------------------------------------------------------------------
        // 9. Log successful rejection
        // ---------------------------------------------------------------------

        LOGGER.info(
                "Application rejected successfully. applicationNumber=[{}], "
                        + "applicantUserNumber=[{}], reviewerUserNumber=[{}]",
                updatedApplication.getApplicationNumber(),
                updatedApplication.getApplicantUserNumber(),
                reviewerUserNumber);

        return new ServiceOutput<>(response);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Cancels an application before it reaches a terminal state. Cancellation
     * can be initiated by an authorized Admin or by the System.
     * </p>
     *
     * <p>
     * System-initiated cancellation uses the configured system actor and does
     * not require an authenticated service context.
     * </p>
     */
    @Override
    @Transactional
    public IServiceOutput<ApplicationReviewResponse> cancelApplication(
            final IServiceInput<ApplicationCancellationDTO> input) {

        // 1. Validate the service input and cancellation request.
        if (input == null || input.getInput() == null) {
            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_CANCELLATION_NOT_ALLOWED);
        }

        final ApplicationCancellationDTO cancellationDTO = input.getInput();
        final IServiceContext context = input.getServiceContext();

        // 2. Resolve the cancellation actor.
        final String performedByUserNumber;

        if (context == null || context.getUserProfile() == null) {

            performedByUserNumber = RepositoryConstants.SYSTEM_USER;

        } else {

            final UserProfile userProfile = context.getUserProfile();

            if (isBlank(userProfile.getUserNumber())) {
                throw new BusinessException(
                        AdminErrorConstants.APPLICATION_CANCELLATION_NOT_ALLOWED);
            }

            performedByUserNumber = userProfile.getUserNumber();
        }

        // 3. Validate the application number.
        final String applicationNumber = normalizeOptionalValue(
                cancellationDTO.getApplicationNumber());

        if (applicationNumber == null) {
            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        // 4. Normalize the optional cancellation reason.
        final String cancellationReason = normalizeOptionalValue(
                cancellationDTO.getCancellationReason());

        // 5. Retrieve the active application.
        final Query applicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                        .is(applicationNumber)
                        .and(EntityFieldConstants.DELETED_FLAG)
                        .is(RepositoryConstants.ACTIVE));

        final ApplicationReviewEntity currentApplication = applicationReviewRepository
                .findOne(applicationQuery)
                .orElseThrow(() -> new BusinessException(
                        AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

        // 6. Validate cancellation eligibility.
        final ApplicationStatusConstant currentStatus = currentApplication.getApplicationStatus();

        if (!currentApplication.isActiveApplication()
                || (currentStatus != ApplicationStatusConstant.SUBMITTED
                        && currentStatus != ApplicationStatusConstant.UNDER_REVIEW)) {

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_CANCELLATION_NOT_ALLOWED);
        }

        // 7. Create cancellation history.
        final LocalDateTime cancelledAt = AppCalendar.getBusinessLocalDateTime();

        final ApplicationReviewHistory reviewHistory = ApplicationReviewHistory.create(
                ApplicationReviewActionConstant.CANCELLED,
                performedByUserNumber,
                cancelledAt,
                cancellationReason);

        // 8. Prepare the atomic status transition.
        final ApplicationStatusTransitionDTO transitionDTO = new ApplicationStatusTransitionDTO();

        transitionDTO.setApplicationNumber(applicationNumber);
        transitionDTO.setExpectedStatus(currentStatus);
        transitionDTO.setTargetStatus(ApplicationStatusConstant.CANCELLED);
        transitionDTO.setReviewHistory(reviewHistory);

        // 9. Perform the atomic transition.
        final ApplicationReviewEntity updatedApplication = applicationReviewRepository
                .transitionStatus(transitionDTO)
                .orElseGet(() -> {

                    /*
                     * Re-read only to classify a failed transition.
                     * Never perform a read-modify-save operation.
                     */
                    final ApplicationReviewEntity latestApplication = applicationReviewRepository
                            .findOne(applicationQuery)
                            .orElseThrow(() -> new BusinessException(
                                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

                    if (!latestApplication.isActiveApplication()
                            || (latestApplication.getApplicationStatus() != ApplicationStatusConstant.SUBMITTED
                                    && latestApplication
                                            .getApplicationStatus() != ApplicationStatusConstant.UNDER_REVIEW)) {

                        throw new BusinessException(
                                AdminErrorConstants.APPLICATION_CANCELLATION_NOT_ALLOWED);
                    }

                    throw new BusinessException(
                            AdminErrorConstants.APPLICATION_CONCURRENT_MODIFICATION);
                });

        // 10. Map the updated application.
        final ApplicationReviewResponse response = mapApplicationToResponse(
                updatedApplication);

        LOGGER.info(
                "Application cancelled. applicationNumber=[{}], "
                        + "performedByUserNumber=[{}], previousStatus=[{}]",
                updatedApplication.getApplicationNumber(),
                performedByUserNumber,
                currentStatus);

        return new ServiceOutput<>(response);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Allows an authenticated applicant to voluntarily withdraw their own
     * active onboarding application. The application status and review
     * history are updated atomically.
     * </p>
     */
    @Override
    @Transactional
    public IServiceOutput<ApplicationReviewResponse> withdrawApplication(
            final IServiceInput<ApplicationWithdrawalDTO> input) {

        if (input == null || input.getServiceContext() == null || input.getInput() == null) {
            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationWithdrawalDTO withdrawalDTO = input.getInput();

        /*
         * Resolve the applicant exclusively from the authenticated context.
         * Never trust an applicant identity supplied by the request.
         */
        final UserProfile userProfile = context.getUserProfile();

        if (userProfile == null
                || userProfile.getUserNumber() == null
                || userProfile.getUserNumber().isBlank()) {

            LOGGER.warn("Application withdrawal rejected because applicant identity is unavailable.");

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final String applicantUserNumber = userProfile.getUserNumber();
        final String applicationNumber = normalizeOptionalValue(
                withdrawalDTO.getApplicationNumber());

        final String withdrawalReason = normalizeOptionalValue(
                withdrawalDTO.getWithdrawalReason());

        if (applicationNumber == null) {
            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        /*
         * Fetch only an active application record.
         */
        final Query applicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                        .is(applicationNumber)
                        .and(EntityFieldConstants.DELETED_FLAG)
                        .is(RepositoryConstants.ACTIVE));

        final ApplicationReviewEntity currentApplication = applicationReviewRepository
                .findOne(applicationQuery)
                .orElseThrow(() -> new BusinessException(
                        AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

        /*
         * Verify ownership before allowing the withdrawal.
         * Return NOT_FOUND for a non-owner to avoid exposing another
         * applicant's application information.
         */
        if (!applicantUserNumber.equals(currentApplication.getApplicantUserNumber())) {

            LOGGER.warn(
                    "Application withdrawal rejected because the applicant does not own the application. applicationNumber=[{}]",
                    applicationNumber);

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        /*
         * Only non-terminal applications can be withdrawn.
         */
        final ApplicationStatusConstant currentStatus = currentApplication.getApplicationStatus();

        if (!currentApplication.isActiveApplication()
                || (currentStatus != ApplicationStatusConstant.SUBMITTED
                        && currentStatus != ApplicationStatusConstant.UNDER_REVIEW
                /* && currentStatus != ApplicationStatusConstant.NEEDS_CORRECTION */)) {

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final LocalDateTime withdrawnAt = AppCalendar.getBusinessLocalDateTime();

        /*
         * Preserve the applicant's withdrawal reason in the lifecycle history.
         */
        final ApplicationReviewHistory reviewHistory = ApplicationReviewHistory.create(
                ApplicationReviewActionConstant.WITHDRAWN,
                applicantUserNumber,
                withdrawnAt,
                withdrawalReason);

        /*
         * Atomically transition from the status observed during the initial read.
         */
        final ApplicationStatusTransitionDTO transitionDTO = new ApplicationStatusTransitionDTO();

        transitionDTO.setApplicationNumber(applicationNumber);
        transitionDTO.setExpectedStatus(currentStatus);
        transitionDTO.setTargetStatus(ApplicationStatusConstant.WITHDRAWN);
        transitionDTO.setReviewHistory(reviewHistory);

        final ApplicationReviewEntity updatedApplication = applicationReviewRepository
                .transitionStatus(transitionDTO)
                .orElseGet(() -> {

                    /*
                     * Re-read only to classify a failed transition.
                     * Never perform a read-modify-save status update here.
                     */
                    final ApplicationReviewEntity latestApplication = applicationReviewRepository
                            .findOne(applicationQuery)
                            .orElseThrow(() -> new BusinessException(
                                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

                    if (!applicantUserNumber.equals(
                            latestApplication.getApplicantUserNumber())) {

                        throw new BusinessException(
                                AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
                    }

                    if (!latestApplication.isActiveApplication()
                            || latestApplication.getApplicationStatus() != currentStatus) {

                        throw new BusinessException(
                                AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
                    }

                    throw new BusinessException(
                            AdminErrorConstants.APPLICATION_CONCURRENT_MODIFICATION);
                });

        final ApplicationReviewResponse response = mapApplicationToResponse(updatedApplication);

        LOGGER.info(
                "Application withdrawn successfully. applicationNumber=[{}], applicantUserNumber=[{}], previousStatus=[{}]",
                updatedApplication.getApplicationNumber(),
                applicantUserNumber,
                currentStatus);

        return new ServiceOutput<>(response);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Retrieves an application using its business application number.
     * </p>
     *
     * <p>
     * Access is permitted to:
     * </p>
     * <ul>
     * <li>The applicant who owns the application.</li>
     * <li>An authenticated user with the ADMIN role.</li>
     * </ul>
     *
     * <p>
     * Unauthorized callers receive the same not-found error as callers
     * requesting a non-existent application, preventing application
     * existence disclosure.
     * </p>
     */
    @Override
    @Transactional(readOnly = true)
    public IServiceOutput<ApplicationReviewResponse> getApplicationByNumber(
            final IServiceInput<ApplicationNumberRequestDTO> input) {

        // =========================================================================
        // 1. Validate request and authenticated context
        // =========================================================================

        if (input == null
                || input.getServiceContext() == null
                || input.getInput() == null) {

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationNumberRequestDTO request = input.getInput();

        final UserProfile userProfile = context.getUserProfile();

        if (userProfile == null
                || isBlank(userProfile.getUserNumber())) {

            LOGGER.warn(
                    "Application retrieval rejected because authenticated identity is unavailable.");

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        final String currentUserNumber = userProfile.getUserNumber();

        // =========================================================================
        // 2. Validate application number
        // =========================================================================

        final String applicationNumber = normalizeOptionalValue(
                request.getApplicationNumber());

        if (applicationNumber == null) {

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        // =========================================================================
        // 3. Retrieve the application
        // =========================================================================

        /*
         * Only deleted applications are excluded.
         *
         * Historical applications must remain retrievable even when
         * activeApplication is false.
         */
        final Query applicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                        .is(applicationNumber)
                        .and(EntityFieldConstants.DELETED_FLAG)
                        .is(RepositoryConstants.ACTIVE));

        final ApplicationReviewEntity application = applicationReviewRepository
                .findOne(applicationQuery)
                .orElseThrow(() -> new BusinessException(
                        AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND));

        // =========================================================================
        // 4. Validate applicant ownership or Admin authorization
        // =========================================================================

        final boolean isApplicant = Objects.equals(
                currentUserNumber,
                application.getApplicantUserNumber());

        final UserEntity userEntity = userProfile.getUserEntity();

        final boolean isAdmin = userEntity != null
                && userEntity.getRoles() != null
                && userEntity.getRoles().contains(RoleType.ADMIN);

        if (!isApplicant && !isAdmin) {

            LOGGER.warn(
                    "Application retrieval denied. applicationNumber=[{}], userNumber=[{}]",
                    applicationNumber,
                    currentUserNumber);

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        // =========================================================================
        // 5. Map application to response
        // =========================================================================

        final ApplicationReviewResponse response = mapApplicationToResponse(
                application);

        LOGGER.info(
                "Application retrieved successfully. applicationNumber=[{}], requestedBy=[{}], accessType=[{}]",
                application.getApplicationNumber(),
                currentUserNumber,
                isAdmin && !isApplicant ? "ADMIN" : "APPLICANT");

        return new ServiceOutput<>(response);
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Retrieves the authenticated applicant's non-deleted application history
     * with optional application type, status and keyword filters.
     * </p>
     *
     * <p>
     * Applicant identity is always resolved from the authenticated service
     * context. The request DTO cannot be used to access another applicant's
     * applications.
     * </p>
     */
    @Override
    @Transactional(readOnly = true)
    public IServiceOutput<ApplicationReviewPageResponse> getMyApplications(
            final IServiceInput<ApplicationReviewSearchDTO> input) {

        // 1. Validate the service input.
        if (input == null
                || input.getServiceContext() == null
                || input.getInput() == null) {

            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationReviewSearchDTO searchDTO = input.getInput();

        // 2. Resolve the authenticated applicant.
        final String applicantUserNumber = resolveApplicantUserNumber(context);

        // 3. Normalize pagination values.
        // Page numbers are zero-based.
        final int pageNumber = Math.max(0, searchDTO.getPageNumber());

        // Default page size is 20; maximum page size is 100.
        final int pageSize = searchDTO.getPageSize() <= 0
                ? 20
                : Math.min(searchDTO.getPageSize(), 100);

        // 4. Build the applicant-scoped query.
        final Query applicationQuery = Query.query(
                Criteria.where(ApplicationReviewConstants.FIELD_APPLICANT_USER_NUMBER)
                        .is(applicantUserNumber));

        // 5. Apply optional application type filter.
        if (searchDTO.getApplicationType() != null) {
            applicationQuery.addCriteria(
                    Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_TYPE)
                            .is(searchDTO.getApplicationType()));
        }

        // 6. Apply optional application status filter.
        if (searchDTO.getApplicationStatus() != null) {
            applicationQuery.addCriteria(
                    Criteria.where("applicationStatus")
                            .is(searchDTO.getApplicationStatus()));
        }

        // 7. Apply optional keyword filter.
        // Search is case-insensitive and matches application number or
        // domain reference number.
        final String searchKeyword = normalizeOptionalValue(
                searchDTO.getSearchKeyword());

        if (searchKeyword != null) {

            final String escapedKeyword = Pattern.quote(searchKeyword);

            applicationQuery.addCriteria(
                    new Criteria().orOperator(
                            Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                                    .regex(escapedKeyword, "i"),
                            Criteria.where("domainReferenceNumber")
                                    .regex(escapedKeyword, "i")));
        }

        // 8. Count all matching active applications before pagination.
        final long totalElements = applicationReviewRepository.count(
                applicationQuery);

        // 9. Apply safe sorting.
        final String sortField = resolveApplicationSortField(
                searchDTO.getSortBy());

        final Sort.Direction sortDirection = resolveApplicationSortDirection(
                searchDTO.getSortDirection());

        applicationQuery.with(
                Sort.by(sortDirection, sortField));

        // Add a deterministic secondary sort.
        applicationQuery.with(
                Sort.by(Sort.Direction.ASC, "_id"));

        // 10. Apply pagination.
        applicationQuery.skip((long) pageNumber * pageSize);
        applicationQuery.limit(pageSize);

        // 11. Retrieve the requested page.
        final List<ApplicationReviewResponse> applications = applicationReviewRepository
                .findAll(applicationQuery)
                .stream()
                .map(this::mapApplicationToResponse)
                .collect(Collectors.toList());

        // 12. Calculate pagination metadata.
        final int totalPages = totalElements == 0
                ? 0
                : (int) Math.ceil((double) totalElements / pageSize);

        final ApplicationReviewPageResponse response = new ApplicationReviewPageResponse();

        response.setApplications(applications);
        response.setPageNumber(pageNumber);
        response.setPageSize(pageSize);
        response.setTotalElements(totalElements);
        response.setTotalPages(totalPages);
        response.setHasPrevious(pageNumber > 0 && totalElements > 0);
        response.setHasNext(pageNumber + 1 < totalPages);

        LOGGER.info(
                "Applicant applications retrieved. applicantUserNumber=[{}], "
                        + "pageNumber=[{}], pageSize=[{}], totalElements=[{}]",
                applicantUserNumber,
                pageNumber,
                pageSize,
                totalElements);

        return new ServiceOutput<>(response);
    }

    /**
     * Resolves an API-level application sort field to an approved MongoDB field.
     *
     * @param sortBy requested sort field
     * @return approved MongoDB field
     */
    private String resolveApplicationSortField(final String sortBy) {

        if (isBlank(sortBy)) {
            return "submittedAt";
        }

        return switch (sortBy.trim()) {

            case "applicationNumber" -> "applicationNumber";

            case "applicationType" -> "applicationType";

            case "applicationStatus" -> "applicationStatus";

            case "submittedAt" -> "submittedAt";

            case "decisionAt" -> "decisionAt";

            default -> "submittedAt";
        };
    }

    /**
     * Resolves the requested application sort direction.
     *
     * @param sortDirection requested direction
     * @return resolved sort direction
     */
    private Sort.Direction resolveApplicationSortDirection(
            final String sortDirection) {

        if (isBlank(sortDirection)) {
            return Sort.Direction.DESC;
        }

        return switch (sortDirection.trim().toUpperCase(Locale.ROOT)) {

            case "ASC" -> Sort.Direction.ASC;

            case "DESC" -> Sort.Direction.DESC;

            default -> Sort.Direction.DESC;
        };
    }

    /**
     * {@inheritDoc}
     *
     * <p>
     * Retrieves onboarding applications across all applicants.
     * Access is restricted to authenticated users having the ADMIN role.
     * </p>
     *
     * <p>
     * Supports optional application type, status and keyword filters,
     * together with pagination and sorting.
     * </p>
     */
    @Override
    @Transactional(readOnly = true)
    public IServiceOutput<ApplicationReviewPageResponse> getApplications(
            final IServiceInput<ApplicationReviewSearchDTO> input) {

        // 1. Validate service input.
        if (input == null
                || input.getServiceContext() == null
                || input.getInput() == null) {

            throw new BusinessException(
                    AuthenticationErrorConstants.AUTHORIZATION_FAILED);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationReviewSearchDTO searchDTO = input.getInput();

        // 2. Validate Admin authorization.
        final UserProfile userProfile = context.getUserProfile();

        if (userProfile == null
                || userProfile.getUserEntity() == null
                || userProfile.getUserNumber() == null
                || userProfile.getUserNumber().isBlank()) {

            LOGGER.warn("Application listing rejected because authenticated Admin context is unavailable.");

            throw new BusinessException(
                    AuthenticationErrorConstants.AUTHORIZATION_FAILED);
        }

        final List<RoleType> roles = userProfile.getUserEntity().getRoles();

        if (roles == null || !roles.contains(RoleType.ADMIN)) {

            LOGGER.warn(
                    "Application listing access denied. userNumber=[{}]",
                    userProfile.getUserNumber());

            throw new BusinessException(
                    AuthenticationErrorConstants.AUTHORIZATION_FAILED);
        }

        final String adminUserNumber = userProfile.getUserNumber();

        // 3. Normalize pagination.
        final int pageNumber = Math.max(0, searchDTO.getPageNumber());

        final int pageSize = searchDTO.getPageSize() <= 0
                ? 20
                : Math.min(searchDTO.getPageSize(), 100);

        // 4. Build the base query.
        // No applicant restriction is applied because this is an Admin operation.
        // findAll(Query) and count(Query) automatically exclude soft-deleted records.
        final Query applicationQuery = new Query();

        // 5. Apply application type filter.
        if (searchDTO.getApplicationType() != null) {

            applicationQuery.addCriteria(
                    Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_TYPE)
                            .is(searchDTO.getApplicationType()));
        }

        // 6. Apply application status filter.
        if (searchDTO.getApplicationStatus() != null) {

            applicationQuery.addCriteria(
                    Criteria.where("applicationStatus")
                            .is(searchDTO.getApplicationStatus()));
        }

        // 7. Apply keyword filter.
        final String searchKeyword = normalizeOptionalValue(
                searchDTO.getSearchKeyword());

        if (searchKeyword != null) {

            final String escapedKeyword = Pattern.quote(searchKeyword);

            applicationQuery.addCriteria(
                    new Criteria().orOperator(
                            Criteria.where(ApplicationReviewConstants.FIELD_APPLICATION_NUMBER)
                                    .regex(escapedKeyword, "i"),
                            Criteria.where("domainReferenceNumber")
                                    .regex(escapedKeyword, "i")));
        }

        // 8. Count matching applications before pagination.
        final long totalElements = applicationReviewRepository.count(
                applicationQuery);

        // 9. Apply safe sorting.
        final String sortField = resolveApplicationSortField(
                searchDTO.getSortBy());

        final Sort.Direction sortDirection = resolveApplicationSortDirection(
                searchDTO.getSortDirection());

        applicationQuery.with(
                Sort.by(sortDirection, sortField));

        // Deterministic secondary sorting.
        applicationQuery.with(
                Sort.by(Sort.Direction.ASC, "_id"));

        // 10. Apply pagination.
        applicationQuery.skip((long) pageNumber * pageSize);
        applicationQuery.limit(pageSize);

        // 11. Retrieve and map applications.
        final List<ApplicationReviewResponse> applications = applicationReviewRepository
                .findAll(applicationQuery)
                .stream()
                .map(this::mapApplicationToResponse)
                .collect(Collectors.toList());

        // 12. Build pagination metadata.
        final int totalPages = totalElements == 0
                ? 0
                : (int) Math.ceil((double) totalElements / pageSize);

        final ApplicationReviewPageResponse response = new ApplicationReviewPageResponse();

        response.setApplications(applications);
        response.setPageNumber(pageNumber);
        response.setPageSize(pageSize);
        response.setTotalElements(totalElements);
        response.setTotalPages(totalPages);
        response.setHasPrevious(pageNumber > 0 && totalElements > 0);
        response.setHasNext(pageNumber + 1 < totalPages);

        LOGGER.info(
                "Admin application listing completed. adminUserNumber=[{}], "
                        + "pageNumber=[{}], pageSize=[{}], totalElements=[{}]",
                adminUserNumber,
                pageNumber,
                pageSize,
                totalElements);

        return new ServiceOutput<>(response);
    }
}
