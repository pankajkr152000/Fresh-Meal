package com.foodies.freshmeal.common.constants;

import com.foodies.freshmeal.common.contract.IDisplayOption;

public enum ModuleType implements IDisplayOption {

    AUTH("Authentication"),
    USER("User"),
    FOOD("Food"),
    CART("Cart"),
    RESTAURANT("Restaurant"),
    CATEGORY("Category"),
    IMAGE("Image"),
    ORDER("Order"),
    PAYMENT("Payment"),
    COUPON("Coupon"),
    REVIEW("Review"),
    ADDRESS("Address"),
    PINCODE("Pincode"),
    NOTIFICATION("Notification"),
    AUTHENTICATION("Authentication"),
    AUTHORIZATION("Authorization"),
    DELIVERY_PARTNER("Delivery Partner"),
    ADMIN("Admin"),;

    private final String displayName;

    ModuleType(String displayName) {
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
