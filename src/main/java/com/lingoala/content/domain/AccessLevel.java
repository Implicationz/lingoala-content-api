package com.lingoala.content.domain;

import java.util.Arrays;
import java.util.List;

public enum AccessLevel {
    PRIVATE,
    FREE,
    PREMIUM;

    public boolean isVisibleTo(SubscriptionType subscriptionType) {
        return switch (this) {
            case PRIVATE -> false;
            case FREE -> true;
            case PREMIUM -> subscriptionType == SubscriptionType.PREMIUM;
        };
    }

    public static List<AccessLevel> visibleTo(SubscriptionType subscriptionType) {
        return Arrays.stream(values())
                .filter(level -> level.isVisibleTo(subscriptionType))
                .toList();
    }
}
