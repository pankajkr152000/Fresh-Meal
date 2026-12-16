
package com.foodies.freshmeal.admin.constants;

/**
 * ============================================================================
 * Admin Application Review API Message Constants
 * ============================================================================
 *
 * <p>
 * Contains success messages returned by Admin application review APIs.
 * </p>
 *
 * @author Pankaj Kumar
 * @since 2.0
 */
public final class AdminApplicationReviewApiMessageConstants {

    public static final String APPLICATION_SUBMITTED = "Application submitted successfully.";

    public static final String MY_APPLICATIONS_RETRIEVED = "Your applications retrieved successfully.";

    public static final String APPLICATION_RETRIEVED = "Application retrieved successfully.";

    public static final String APPLICATIONS_RETRIEVED = "Applications retrieved successfully.";

    public static final String APPLICATION_REVIEW_STARTED = "Application review started successfully.";

    public static final String APPLICATION_APPROVED = "Application approved successfully.";

    public static final String APPLICATION_REJECTED = "Application rejected successfully.";

    public static final String APPLICATION_WITHDRAWN = "Application withdrawn successfully.";

    public static final String APPLICATION_CANCELLED = "Application cancelled successfully.";

    /**
     * Prevents instantiation.
     */
    private AdminApplicationReviewApiMessageConstants() {
        throw new UnsupportedOperationException(
                "AdminApplicationReviewApiMessageConstants is a utility class.");
    }
}
