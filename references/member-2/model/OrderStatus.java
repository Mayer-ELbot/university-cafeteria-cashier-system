package com.mycompany.cafeteria.model;

import com.mycompany.cafeteria.exception.InvalidOrderStateException;

public enum OrderStatus {
    NEW, QUEUED, PREPARING, READY, COMPLETED;

    public boolean canTransitionTo(OrderStatus next) {
        switch (this) {
            case NEW:
                return next == QUEUED;
            case QUEUED:
                return next == PREPARING;
            case PREPARING:
                return next == READY;
            case READY:
                return next == COMPLETED;
            default:
                return false;
        }
    }

    public OrderStatus nextActiveStatus() {
        switch (this) {
            case QUEUED:
                return PREPARING;
            case PREPARING:
                return READY;
            case READY:
                return COMPLETED;
            default:
                throw new InvalidOrderStateException("No next active status after " + this);
        }
    }
}
