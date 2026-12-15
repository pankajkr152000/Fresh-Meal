
package com.foodies.freshmeal.admin.mapper;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.foodies.freshmeal.admin.dto.ApplicationApprovalDTO;
import com.foodies.freshmeal.admin.dto.ApplicationApprovalRequest;
import com.foodies.freshmeal.admin.dto.ApplicationCancellationDTO;
import com.foodies.freshmeal.admin.dto.ApplicationCancellationRequest;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationReviewHistoryResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewResponse;
import com.foodies.freshmeal.admin.dto.ApplicationReviewSearchDTO;
import com.foodies.freshmeal.admin.dto.ApplicationReviewSearchRequest;
import com.foodies.freshmeal.admin.dto.ApplicationSubmissionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationSubmissionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationWithdrawalDTO;
import com.foodies.freshmeal.admin.dto.ApplicationWithdrawalRequest;
import com.foodies.freshmeal.admin.entity.ApplicationReviewEntity;
import com.foodies.freshmeal.admin.valueObject.ApplicationReviewHistory;

/**
 * ============================================================================
 * Mapper : Admin Application Review
 * ============================================================================
 *
 * <p>
 * Provides object transformations between Application Review API requests,
 * internal service input DTOs, entities, and API response representations.
 * </p>
 *
 * <p>
 * This mapper performs only object transformations. It does not perform
 * repository access, business validation, authorization, service-context
 * resolution, or application lifecycle operations.
 * </p>
 *
 * ============================================================================
 *
 * @author Pankaj Kumar
 * @since 2.0
 */
@Component
public class ApplicationReviewMapper {

    // =========================================================================
    // Request to Service DTO Mappings
    // =========================================================================

    /**
     * Maps an application submission request to its service input DTO.
     *
     * @param request application submission request
     * @return application submission service DTO
     */
    public ApplicationSubmissionDTO toSubmissionDTO(
            final ApplicationSubmissionRequest request) {

        if (request == null) {
            return null;
        }

        return new ApplicationSubmissionDTO(
                request.getApplicationType(),
                request.getDomainEntityId(),
                request.getDomainReferenceNumber(),
                request.getPreviousApplicationNumber());
    }

    /**
     * Maps an application decision request to its service input DTO.
     *
     * @param request application decision request
     * @return application decision service DTO
     */
    public ApplicationDecisionDTO toDecisionDTO(
            final ApplicationDecisionRequest request) {

        if (request == null) {
            return null;
        }

        return new ApplicationDecisionDTO(
                request.getApplicationNumber(),
                request.getRemarks());
    }

    /**
     * Maps an application approval request to its service input DTO.
     *
     * @param request application approval request
     * @return application approval service DTO
     */
    public ApplicationApprovalDTO toApprovalDTO(
            final ApplicationApprovalRequest request) {

        if (request == null) {
            return null;
        }

        return new ApplicationApprovalDTO(
                request.getApplicationNumber(),
                request.getRemarks());
    }

    /**
     * Maps an application rejection request to its service input DTO.
     *
     * @param request application rejection request
     * @return application rejection service DTO
     */
    public ApplicationRejectionDTO toRejectionDTO(
            final ApplicationRejectionRequest request) {

        if (request == null) {
            return null;
        }

        return new ApplicationRejectionDTO(
                request.getApplicationNumber(),
                request.getRejectionReason());
    }

    /**
     * Maps an application withdrawal request to its service input DTO.
     *
     * @param request application withdrawal request
     * @return application withdrawal service DTO
     */
    public ApplicationWithdrawalDTO toWithdrawalDTO(
            final ApplicationWithdrawalRequest request) {

        if (request == null) {
            return null;
        }

        return new ApplicationWithdrawalDTO(
                request.getApplicationNumber(),
                request.getWithdrawalReason());
    }

    /**
     * Maps an application cancellation request to its service input DTO.
     *
     * @param request application cancellation request
     * @return application cancellation service DTO
     */
    public ApplicationCancellationDTO toCancellationDTO(
            final ApplicationCancellationRequest request) {

        if (request == null) {
            return null;
        }

        return new ApplicationCancellationDTO(
                request.getApplicationNumber(),
                request.getCancellationReason());
    }

    /**
     * Maps an application review search request to its service input DTO.
     *
     * @param request application review search request
     * @return application review search service DTO
     */
    public ApplicationReviewSearchDTO toSearchDTO(
            final ApplicationReviewSearchRequest request) {

        if (request == null) {
            return null;
        }

        return new ApplicationReviewSearchDTO(
                request.getApplicationType(),
                request.getApplicationStatus(),
                request.getSearchKeyword(),
                request.getPageNumber(),
                request.getPageSize(),
                request.getSortBy(),
                request.getSortDirection());
    }

    // =========================================================================
    // Entity to Response Mappings
    // =========================================================================

    /**
     * Maps an application review entity to its API response representation.
     *
     * <p>
     * Persistence-specific fields such as the internal database identifier,
     * active application flag, and audit information are intentionally
     * excluded.
     * </p>
     *
     * @param entity application review entity
     * @return application review response
     */
    public ApplicationReviewResponse toResponse(
            final ApplicationReviewEntity entity) {

        if (entity == null) {
            return null;
        }

        ApplicationReviewResponse response = new ApplicationReviewResponse();

        response.setApplicationNumber(entity.getApplicationNumber());
        response.setApplicationType(entity.getApplicationType());
        response.setApplicantUserNumber(entity.getApplicantUserNumber());
        response.setApplicationStatus(entity.getApplicationStatus());
        response.setDomainEntityId(entity.getDomainEntityId());
        response.setDomainReferenceNumber(entity.getDomainReferenceNumber());
        response.setPreviousApplicationNumber(entity.getPreviousApplicationNumber());
        response.setSubmittedAt(entity.getSubmittedAt());
        response.setDecisionAt(entity.getDecisionAt());
        response.setReviewHistory(toHistoryResponseList(entity.getReviewHistory()));

        return response;
    }

    /**
     * Maps application review history value objects to response DTOs.
     *
     * @param historyList application review history entries
     * @return mapped history response list
     */
    private List<ApplicationReviewHistoryResponse> toHistoryResponseList(
            final List<ApplicationReviewHistory> historyList) {

        if (historyList == null || historyList.isEmpty()) {
            return Collections.emptyList();
        }

        return historyList.stream()
                .map(this::toHistoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Maps an application review history value object to its response DTO.
     *
     * @param history application review history value object
     * @return application review history response
     */
    public ApplicationReviewHistoryResponse toHistoryResponse(
            final ApplicationReviewHistory history) {

        if (history == null) {
            return null;
        }

        ApplicationReviewHistoryResponse response = new ApplicationReviewHistoryResponse();

        response.setAction(history.getAction());
        response.setPerformedByUserNumber(history.getPerformedByUserNumber());
        response.setPerformedAt(history.getPerformedAt());
        response.setRemarks(history.getRemarks());

        return response;
    }
}
