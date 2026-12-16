
package com.foodies.freshmeal.admin.mapper;

import java.util.Objects;

import org.springframework.stereotype.Component;

import com.foodies.freshmeal.admin.dto.ApplicationApprovalDTO;
import com.foodies.freshmeal.admin.dto.ApplicationApprovalRequest;
import com.foodies.freshmeal.admin.dto.ApplicationCancellationDTO;
import com.foodies.freshmeal.admin.dto.ApplicationCancellationRequest;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationDecisionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationNumberRequestDTO;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationRejectionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationReviewSearchDTO;
import com.foodies.freshmeal.admin.dto.ApplicationReviewSearchRequest;
import com.foodies.freshmeal.admin.dto.ApplicationSubmissionDTO;
import com.foodies.freshmeal.admin.dto.ApplicationSubmissionRequest;
import com.foodies.freshmeal.admin.dto.ApplicationWithdrawalDTO;
import com.foodies.freshmeal.admin.dto.ApplicationWithdrawalRequest;

/**
 * ============================================================================
 * Mapper : ApplicationReviewMapper
 * ============================================================================
 *
 * <p>
 * Converts Admin Application Review API request DTOs into service-layer
 * input DTOs.
 * </p>
 *
 * <p>
 * This mapper is responsible only for data transformation. It must not
 * perform authorization, business validation, application status checks,
 * or lifecycle transitions.
 * </p>
 *
 * <p>
 * Authenticated user information is deliberately excluded from these
 * mappings. The service layer resolves the current user from
 * {@code IServiceContext}.
 * </p>
 *
 * @author Pankaj Kumar
 * @since 2.0
 */
@Component
public class ApplicationReviewMapper {

    /**
     * Maps an application submission request to its service DTO.
     *
     * @param request application submission request
     * @return mapped application submission DTO
     * @throws NullPointerException if the request is null
     */
    public ApplicationSubmissionDTO toApplicationSubmissionDTO(
            final ApplicationSubmissionRequest request) {

        Objects.requireNonNull(request, "Application submission request is required.");

        final ApplicationSubmissionDTO dto = new ApplicationSubmissionDTO();

        dto.setApplicationType(request.getApplicationType());
        dto.setDomainEntityId(request.getDomainEntityId());
        dto.setDomainReferenceNumber(request.getDomainReferenceNumber());
        dto.setPreviousApplicationNumber(request.getPreviousApplicationNumber());

        return dto;
    }

    /**
     * Maps an application decision request to its service DTO.
     *
     * @param request application decision request
     * @return mapped application decision DTO
     * @throws NullPointerException if the request is null
     */
    public ApplicationDecisionDTO toApplicationDecisionDTO(
            final ApplicationDecisionRequest request) {

        Objects.requireNonNull(request, "Application decision request is required.");

        final ApplicationDecisionDTO dto = new ApplicationDecisionDTO();

        dto.setApplicationNumber(request.getApplicationNumber());
        dto.setRemarks(request.getRemarks());

        return dto;
    }

    /**
     * Maps an application approval request to its service DTO.
     *
     * @param request application approval request
     * @return mapped application approval DTO
     * @throws NullPointerException if the request is null
     */
    public ApplicationApprovalDTO toApplicationApprovalDTO(
            final ApplicationApprovalRequest request) {

        Objects.requireNonNull(request, "Application approval request is required.");

        final ApplicationApprovalDTO dto = new ApplicationApprovalDTO();

        dto.setApplicationNumber(request.getApplicationNumber());
        dto.setRemarks(request.getRemarks());

        return dto;
    }

    /**
     * Maps an application rejection request to its service DTO.
     *
     * @param request application rejection request
     * @return mapped application rejection DTO
     * @throws NullPointerException if the request is null
     */
    public ApplicationRejectionDTO toApplicationRejectionDTO(
            final ApplicationRejectionRequest request) {

        Objects.requireNonNull(request, "Application rejection request is required.");

        final ApplicationRejectionDTO dto = new ApplicationRejectionDTO();

        dto.setApplicationNumber(request.getApplicationNumber());
        dto.setRejectionReason(request.getRejectionReason());

        return dto;
    }

    /**
     * Maps an application withdrawal request to its service DTO.
     *
     * @param request application withdrawal request
     * @return mapped application withdrawal DTO
     * @throws NullPointerException if the request is null
     */
    public ApplicationWithdrawalDTO toApplicationWithdrawalDTO(
            final ApplicationWithdrawalRequest request) {

        Objects.requireNonNull(request, "Application withdrawal request is required.");

        final ApplicationWithdrawalDTO dto = new ApplicationWithdrawalDTO();

        dto.setApplicationNumber(request.getApplicationNumber());
        dto.setWithdrawalReason(request.getWithdrawalReason());

        return dto;
    }

    /**
     * Maps an application cancellation request to its service DTO.
     *
     * @param request application cancellation request
     * @return mapped application cancellation DTO
     * @throws NullPointerException if the request is null
     */
    public ApplicationCancellationDTO toApplicationCancellationDTO(
            final ApplicationCancellationRequest request) {

        Objects.requireNonNull(request, "Application cancellation request is required.");

        final ApplicationCancellationDTO dto = new ApplicationCancellationDTO();

        dto.setApplicationNumber(request.getApplicationNumber());
        dto.setCancellationReason(request.getCancellationReason());

        return dto;
    }

    /**
     * Maps an application search request to its service DTO.
     *
     * @param request application search request
     * @return mapped application review search DTO
     * @throws NullPointerException if the request is null
     */
    public ApplicationReviewSearchDTO toApplicationReviewSearchDTO(
            final ApplicationReviewSearchRequest request) {

        Objects.requireNonNull(request, "Application review search request is required.");

        final ApplicationReviewSearchDTO dto = new ApplicationReviewSearchDTO();

        dto.setApplicationType(request.getApplicationType());
        dto.setApplicationStatus(request.getApplicationStatus());
        dto.setSearchKeyword(request.getSearchKeyword());
        dto.setPageNumber(request.getPageNumber());
        dto.setPageSize(request.getPageSize());
        dto.setSortBy(request.getSortBy());
        dto.setSortDirection(request.getSortDirection());

        return dto;
    }

    /**
     * Creates an application number service DTO.
     *
     * @param applicationNumber application business number
     * @return mapped application number request DTO
     */
    public ApplicationNumberRequestDTO toApplicationNumberRequestDTO(
            final String applicationNumber) {

        final ApplicationNumberRequestDTO dto = new ApplicationNumberRequestDTO();

        dto.setApplicationNumber(applicationNumber);

        return dto;
    }
}
