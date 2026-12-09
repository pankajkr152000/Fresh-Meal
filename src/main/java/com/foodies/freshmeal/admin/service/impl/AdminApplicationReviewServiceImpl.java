package com.foodies.freshmeal.admin.service.impl;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import com.foodies.freshmeal.admin.dto.ApplicationCorrectionRequestDTO;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationNumberRequestDTO;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationResubmissionDTO;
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
import com.foodies.freshmeal.common.constants.EntityFieldConstants;
import com.foodies.freshmeal.common.constants.RepositoryConstants;
import com.foodies.freshmeal.common.constants.SequenceConstants;
import com.foodies.freshmeal.common.date.AppCalendar;
import com.foodies.freshmeal.common.enums.EntityName;
import com.foodies.freshmeal.common.exception.BusinessException;
import com.foodies.freshmeal.common.factory.EntityFactory;
import com.foodies.freshmeal.common.io.service.IServiceContext;
import com.foodies.freshmeal.common.io.service.IServiceInput;
import com.foodies.freshmeal.common.io.service.IServiceOutput;
import com.foodies.freshmeal.common.io.service.impl.ServiceOutput;
import com.foodies.freshmeal.common.sequence.service.IDatabaseSequenceService;
import com.foodies.freshmeal.user.entity.UserProfile;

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

    /**
     * Creates the Admin application-review service.
     *
     * @param applicationReviewRepository application review repository
     * @param databaseSequenceService     database sequence service
     */
    public AdminApplicationReviewServiceImpl(
            final IApplicationReviewRepository applicationReviewRepository,
            final IDatabaseSequenceService databaseSequenceService) {

        this.applicationReviewRepository = Objects.requireNonNull(
                applicationReviewRepository,
                "Application review repository must not be null.");

        this.databaseSequenceService = Objects.requireNonNull(
                databaseSequenceService,
                "Database sequence service must not be null.");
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
    @Override
    @Transactional
    public IServiceOutput<ApplicationReviewResponse> requestCorrections(
            final IServiceInput<ApplicationCorrectionRequestDTO> input) {

        if (input == null || input.getServiceContext() == null || input.getInput() == null) {
            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final IServiceContext context = input.getServiceContext();
        final ApplicationCorrectionRequestDTO correctionRequest = input.getInput();

        // Resolve the reviewer from the authenticated request context.
        final UserProfile userProfile = context.getUserProfile();

        if (userProfile == null
                || userProfile.getUserNumber() == null
                || userProfile.getUserNumber().isBlank()) {

            LOGGER.warn("Correction request rejected because reviewer identity is unavailable.");

            throw new BusinessException(
                    AdminErrorConstants.INVALID_APPLICATION_STATUS_TRANSITION);
        }

        final String reviewerUserNumber = userProfile.getUserNumber();
        final String applicationNumber = normalizeOptionalValue(
                correctionRequest.getApplicationNumber());
        final String correctionInstructions = normalizeOptionalValue(
                correctionRequest.getCorrectionInstructions());

        if (applicationNumber == null) {
            throw new BusinessException(AdminErrorConstants.APPLICATION_REVIEW_NOT_FOUND);
        }

        if (correctionInstructions == null) {
            throw new BusinessException(
                    AdminErrorConstants.APPLICATION_CORRECTION_INSTRUCTIONS_REQUIRED);
        }

        /*
         * Read the current state to return a meaningful error when the application
         * is missing or is not eligible for a correction request. This read does
         * not perform the status transition.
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

        final LocalDateTime correctionRequestedAt = AppCalendar.getBusinessLocalDateTime();

        final ApplicationReviewHistory reviewHistory = ApplicationReviewHistory.create(
                ApplicationReviewActionConstant.CORRECTION_REQUESTED,
                reviewerUserNumber,
                correctionRequestedAt,
                correctionInstructions);

        final ApplicationStatusTransitionDTO transitionDTO = new ApplicationStatusTransitionDTO();
        transitionDTO.setApplicationNumber(applicationNumber);
        transitionDTO.setExpectedStatus(ApplicationStatusConstant.UNDER_REVIEW);
        transitionDTO.setTargetStatus(ApplicationStatusConstant.NEEDS_CORRECTION);
        transitionDTO.setReviewHistory(reviewHistory);

        final ApplicationReviewEntity updatedApplication = applicationReviewRepository
                .transitionStatus(transitionDTO)
                .orElseGet(() -> {

                    /*
                     * Another operation may have changed the application after the
                     * initial read. Re-read for error classification only; never
                     * perform a read-modify-save transition here.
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

        final ApplicationReviewResponse response = mapApplicationToResponse(updatedApplication);

        LOGGER.info(
                "Application correction requested. applicationNumber=[{}], reviewerUserNumber=[{}]",
                updatedApplication.getApplicationNumber(),
                reviewerUserNumber);

        return new ServiceOutput<>(response);
    }

    @Override
    public IServiceOutput<ApplicationReviewResponse> resubmitApplication(
            final IServiceInput<ApplicationResubmissionDTO> input) {
        throw new UnsupportedOperationException("resubmitApplication() is not implemented yet.");
    }

    @Override
    public IServiceOutput<ApplicationReviewResponse> approveApplication(
            final IServiceInput<ApplicationApprovalDTO> input) {
        throw new UnsupportedOperationException("approveApplication() is not implemented yet.");
    }

    @Override
    public IServiceOutput<ApplicationReviewResponse> rejectApplication(
            final IServiceInput<ApplicationRejectionDTO> input) {
        throw new UnsupportedOperationException("rejectApplication() is not implemented yet.");
    }

    @Override
    public IServiceOutput<ApplicationReviewResponse> cancelApplication(
            final IServiceInput<ApplicationCancellationDTO> input) {
        throw new UnsupportedOperationException("cancelApplication() is not implemented yet.");
    }

    @Override
    public IServiceOutput<ApplicationReviewResponse> withdrawApplication(
            final IServiceInput<ApplicationWithdrawalDTO> input) {
        throw new UnsupportedOperationException("withdrawApplication() is not implemented yet.");
    }

    @Override
    public IServiceOutput<ApplicationReviewResponse> getApplicationByNumber(
            final IServiceInput<ApplicationNumberRequestDTO> input) {
        throw new UnsupportedOperationException("getApplicationByNumber() is not implemented yet.");
    }

    @Override
    public IServiceOutput<ApplicationReviewPageResponse> getMyApplications(
            final IServiceInput<ApplicationReviewSearchDTO> input) {
        throw new UnsupportedOperationException("getMyApplications() is not implemented yet.");
    }

    @Override
    public IServiceOutput<ApplicationReviewPageResponse> getApplications(
            final IServiceInput<ApplicationReviewSearchDTO> input) {
        throw new UnsupportedOperationException("getApplications() is not implemented yet.");
    }
}
