package kz.webmarket.dto;

import jakarta.validation.constraints.NotNull;
import kz.webmarket.model.OrderStatus;

public record OrderStatusUpdateRequest(
        @NotNull OrderStatus status
) {}
