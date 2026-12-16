
package com.foodies.freshmeal.admin.constants;

/**
 * ============================================================================
 * Admin Application Review API Constants
 * ============================================================================
 *
 * <p>
 * Contains API endpoint paths for onboarding application review operations.
 * </p>
 *
 * @author Pankaj Kumar
 * @since 2.0
 */
public final class AdminApplicationReviewApiConstants {

    /**
     * Base URL for Admin application review APIs.
     */

    public static final String BASE_PATH = "/application-reviews";

    /**
     * Submit a new onboarding application.
     */
    public static final String SUBMIT_APPLICATION = "/submit";

    /**
     * Retrieve applications belonging to the authenticated applicant.
     */
    public static final String GET_MY_APPLICATIONS = "/my-applications";

    /**
     * Retrieve an application by its business application number.
     */
    public static final String GET_BY_APPLICATION_NUMBER = "/{applicationNumber}";

    /**
     * Search onboarding applications for administrative review.
     */
    public static final String SEARCH_APPLICATIONS = "/search";

    /**
     * Start reviewing an application.
     */
    public static final String START_REVIEW = "/start-review";

    /**
     * Approve an application.
     */
    public static final String APPROVE_APPLICATION = "/approve";

    /**
     * Reject an application.
     */
    public static final String REJECT_APPLICATION = "/reject";

    /**
     * Withdraw an application.
     */
    public static final String WITHDRAW_APPLICATION = "/withdraw";

    /**
     * Cancel an application.
     */
    public static final String CANCEL_APPLICATION = "/cancel";

    /**
     * Prevents instantiation.
     */
    private AdminApplicationReviewApiConstants() {
        throw new UnsupportedOperationException(
                "AdminApplicationReviewApiConstants is a utility class.");
    }
}
