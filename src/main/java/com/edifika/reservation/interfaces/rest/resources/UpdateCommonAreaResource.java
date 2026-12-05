package com.edifika.reservation.interfaces.rest.resources;

import com.edifika.reservation.domain.model.valueobjects.CommonAreaType;
import com.edifika.reservation.domain.model.valueobjects.EBookingType;
import com.edifika.reservation.domain.model.valueobjects.ECommonAreaStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** Edicion de un area comun (datos, estado y reglas). La puerta IoT se cambia con PUT /{id}/door. */
public record UpdateCommonAreaResource(
        @NotBlank String name,
        @NotNull @Positive Integer maxCapacity,
        @NotNull EBookingType bookingType,
        @NotNull CommonAreaType type,
        ECommonAreaStatus status,
        CommonAreaRuleResource rules
) {
}
