package com.foodies.freshmeal.common.constants;

import com.foodies.freshmeal.common.contract.IDisplayOption;

/**
 * ============================================================================
 * Action Types
 * ============================================================================
 *
 * Represents the business operation performed by an API.
 *
 * Unlike MethodType, ActionType describes the exact business
 * use case executed within a module.
 *
 * ============================================================================
 *
 * @author Pankaj Kumar
 * @since 1.0
 */
public enum ActionType implements IDisplayOption {

    // =========================================================================
    // Food Operations
    // =========================================================================

    ADD_FOOD("Add Food"),
    VIEW_FOOD("View Food"),
    READ_ALL_FOODS("Read All Foods"),
    UPDATE_FOOD("Update Food"),
    UPDATE_FOOD_STATUS("Update Food Status"),
    ARCHIVE_FOOD("Archive Food"),
    RESTORE_FOOD("Restore Food"),
    READ_ARCHIVED_FOODS("Read Archived Foods"),
    PERMANENT_DELETE_FOOD("Permanent Delete Food"),

    VIEW_FOOD_METADATA("View Food Metadata"),
    VIEW_FOOD_CUISINE_METADATA("View Food Cuisine Metadata"),
    VIEW_FOOD_CATEGORY_METADATA("View Food Category Metadata"),
    VIEW_FOOD_DIET_METADATA("View Food Diet Metadata"),
    VIEW_FOOD_CATEGORY_GROUP_METADATA("View Food Category Group Metadata"),

    // =========================================================================
    // Category Operations
    // =========================================================================

    ADD_CATEGORY("Add Category"),
    UPDATE_CATEGORY("Update Category"),
    DELETE_CATEGORY("Delete Category"),

    // =========================================================================
    // Image Operations
    // =========================================================================

    UPLOAD_IMAGE("Upload Image"),
    DELETE_IMAGE("Delete Image"),

    // =========================================================================
    // Order Operations
    // =========================================================================

    PLACE_ORDER("Place Order"),
    CANCEL_ORDER("Cancel Order"),

    // =========================================================================
    // Authentication
    // =========================================================================

    LOGIN("Login"),
    LOGOUT("Logout"),
    REGISTER("Register"),
    VERIFY_EMAIL_OTP("Verify Email OTP"),
    RESEND_EMAIL_OTP("Resend Email OTP"),
    REFRESH_TOKEN("Refresh Token"),
    CHANGE_PASSWORD("Change Password"),
    FORGOT_PASSWORD("Forgot Password"),
    RESET_PASSWORD("Reset Password"),

    // =========================================================================
    // Restaurant Operations
    // =========================================================================

    CREATE_RESTAURANT("Create Restaurant"),
    VIEW_RESTAURANT("View Restaurant"),
    READ_ALL_RESTAURANTS("Read All Restaurants"),
    UPDATE_RESTAURANT("Update Restaurant"),
    UPDATE_RESTAURANT_STATUS("Update Restaurant Status"),
    UPDATE_RESTAURANT_AVAILABILITY("Update Restaurant Availability"),
    VIEW_RESTAURANT_STATUS("View Restaurant Status"),

    // =========================================================================
    // Restaurant Branch Operations
    // =========================================================================

    CREATE_RESTAURANT_BRANCH("Create Restaurant Branch"),

    VIEW_RESTAURANT_BRANCH("View Restaurant Branch"),

    READ_ALL_RESTAURANT_BRANCHES("Read All Restaurant Branches"),

    READ_RESTAURANT_BRANCHES_BY_RESTAURANT("Read Restaurant Branches By Restaurant"),

    UPDATE_RESTAURANT_BRANCH("Update Restaurant Branch"),

    // =========================================================================
    // Pincode Operations
    // =========================================================================

    PINCODE_LOOKUP("Pincode Lookup"),

    // =========================================================================
    // Address Operations
    // =========================================================================

    ADD_ADDRESS("Add Address"),
    VIEW_ADDRESS("View Address"),
    UPDATE_ADDRESS("Update Address"),
    SET_DEFAULT_ADDRESS("Set Default Address"),
    DELETE_ADDRESS("Delete Address"),

    // =========================================================================
    // User Operations
    // =========================================================================

    ADD_USER("Add User"),
    VIEW_USER("View User"),
    UPDATE_USER("Update User"),
    DELETE_USER("Delete User"),
    ENABLE_USER("Enable User"),
    DISABLE_USER("Disable User"),
    LOCK_USER("Lock User"),
    UNLOCK_USER("Unlock User"),

    // =========================================================================
    // Delivery Partner Operations
    // =========================================================================

    REGISTER_DELIVERY_PARTNER("Register Delivery Partner"),
    VIEW_DELIVERY_PARTNER("View Delivery Partner"),
    UPDATE_DELIVERY_PARTNER("Update Delivery Partner"),
    UPDATE_DELIVERY_PARTNER_VERIFICATION_STATUS("Update Delivery Partner Verification Status"),
    UPDATE_DELIVERY_PARTNER_STATUS("Update Delivery Partner Status"),
    UPDATE_DELIVERY_PARTNER_AVAILABILITY("Update Delivery Partner Availability"),

    // =========================================================================
    // Cart Operations
    // =========================================================================

    ADD_CART_ITEM("Add Cart Item"),
    UPDATE_CART_ITEM("Update Cart Item"),
    REMOVE_CART_ITEM("Remove Cart Item"),
    CLEAR_CART("Clear Cart"),
    READ_ACTIVE_CART("Read Active Cart"),
    READ_CART_SUMMARY("Read Cart Summary"),

    // =========================================================================
    // Admin Application Review Operations
    // =========================================================================

    SUBMIT_APPLICATION("Submit Application"),
    VIEW_MY_APPLICATIONS("View My Applications"),
    VIEW_APPLICATION("View Application"),
    SEARCH_APPLICATIONS("Search Applications"),
    START_APPLICATION_REVIEW("Start Application Review"),
    APPROVE_APPLICATION("Approve Application"),
    REJECT_APPLICATION("Reject Application"),
    WITHDRAW_APPLICATION("Withdraw Application"),
    CANCEL_APPLICATION("Cancel Application"),;

    /**
     * Display name.
     */
    private final String displayName;

    ActionType(final String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String getLabel() {
        return displayName;
    }

    @Override
    public String getValue() {
        return name();
    }
}