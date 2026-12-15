
package com.foodies.freshmeal.admin.dto;

import com.foodies.freshmeal.admin.constants.ApplicationStatusConstant;
import com.foodies.freshmeal.admin.constants.ApplicationType;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Request DTO used to search and filter application-review records.
 *
 * <p>
 * Supports application type, status, keyword, pagination and sorting filters.
 * </p>
 *
 * @author FreshMeal
 */
@Schema(description = "Application review search and filter request")
public class ApplicationReviewSearchRequest {

    /**
     * Optional application type filter.
     */
    @Schema(description = "Filter by application type")
    private ApplicationType applicationType;

    /**
     * Optional application status filter.
     */
    @Schema(description = "Filter by application status")
    private ApplicationStatusConstant applicationStatus;

    /**
     * Optional keyword to search application number or domain reference number.
     */
    @Schema(description = "Search keyword")
    private String searchKeyword;

    /**
     * Zero-based page number.
     */
    @Schema(description = "Zero-based page number", example = "0", defaultValue = "0")
    private int pageNumber = 0;

    /**
     * Number of records per page.
     */
    @Schema(description = "Number of records per page", example = "20", defaultValue = "20")
    private int pageSize = 20;

    /**
     * Field used for sorting.
     */
    @Schema(description = "Sort field", example = "submittedAt", defaultValue = "submittedAt")
    private String sortBy = "submittedAt";

    /**
     * Sort direction: ASC or DESC.
     */
    @Schema(description = "Sort direction", example = "DESC", defaultValue = "DESC")
    private String sortDirection = "DESC";

    /**
     * Default constructor.
     */
    public ApplicationReviewSearchRequest() {
    }

    public ApplicationType getApplicationType() {
        return applicationType;
    }

    public void setApplicationType(final ApplicationType applicationType) {
        this.applicationType = applicationType;
    }

    public ApplicationStatusConstant getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(final ApplicationStatusConstant applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public String getSearchKeyword() {
        return searchKeyword;
    }

    public void setSearchKeyword(final String searchKeyword) {
        this.searchKeyword = searchKeyword;
    }

    public int getPageNumber() {
        return pageNumber;
    }

    public void setPageNumber(final int pageNumber) {
        this.pageNumber = pageNumber;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(final int pageSize) {
        this.pageSize = pageSize;
    }

    public String getSortBy() {
        return sortBy;
    }

    public void setSortBy(final String sortBy) {
        this.sortBy = sortBy;
    }

    public String getSortDirection() {
        return sortDirection;
    }

    public void setSortDirection(final String sortDirection) {
        this.sortDirection = sortDirection;
    }
}
