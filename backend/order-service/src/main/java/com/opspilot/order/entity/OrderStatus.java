
package com.opspilot.order.entity;

public enum OrderStatus {

    CREATED,
    CONFIRMED,
    PROCESSING,
    COMPLETED,
    CANCELLED;

    public boolean canTransitionTo(OrderStatus target) {
        return switch (this) {
            case CREATED ->
                    target == CONFIRMED || target == CANCELLED;

            case CONFIRMED ->
                    target == PROCESSING || target == CANCELLED;

            case PROCESSING ->
                    target == COMPLETED || target == CANCELLED;

            case COMPLETED, CANCELLED -> false;
        };
    }
}
