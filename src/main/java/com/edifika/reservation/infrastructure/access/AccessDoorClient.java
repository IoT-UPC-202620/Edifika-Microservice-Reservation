package com.edifika.reservation.infrastructure.access;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Optional;

/**
 * Cliente de IoT Access Management: sincroniza las reservas de areas comunes con las
 * reservas de la puerta IoT (ESP32) que controla el area.
 *
 * <p>Reenvia el JWT de la peticion en curso, asi Access aplica sus propias reglas
 * (titular = quien reserva, o el residente indicado si quien llama es ADMIN).
 * Es de mejor esfuerzo: si Access falla, la reserva del area se conserva y se registra
 * el error en el log.</p>
 */
@Component
public class AccessDoorClient {

    private static final Logger LOGGER = LoggerFactory.getLogger(AccessDoorClient.class);

    private final RestClient restClient;
    private final boolean enabled;
    private final ZoneId zone;

    public AccessDoorClient(
            @Value("${services.access.url:}") String accessUrl,
            @Value("${reservation.timezone:America/Lima}") String timezone) {
        this.enabled = StringUtils.hasText(accessUrl);
        this.restClient = enabled ? RestClient.builder().baseUrl(accessUrl).build() : null;
        this.zone = ZoneId.of(timezone);
    }

    record CreateDoorReservationRequest(Long holderUserId, Instant startsAt, Instant endsAt) {
    }

    record DoorReservationResponse(Long id) {
    }

    /** Inicio de la franja (hora local del edificio) como Instant. */
    public Instant slotStart(LocalDate date, int timeSlot) {
        return date.atTime(LocalTime.of(timeSlot, 0)).atZone(zone).toInstant();
    }

    /**
     * Crea la reserva de la puerta para la franja de una hora. Si la franja ya empezo
     * (reserva para la hora en curso), inicia ahora para pasar la validacion de Access.
     *
     * @return id de la DoorReservation creada, o vacio si no se pudo crear.
     */
    public Optional<Long> createDoorReservation(Long doorDeviceId, Long holderUserId, LocalDate date, int timeSlot) {
        if (!enabled) {
            LOGGER.warn("services.access.url no configurado: no se reserva la puerta {}", doorDeviceId);
            return Optional.empty();
        }
        Instant start = slotStart(date, timeSlot);
        Instant end = start.plusSeconds(3600);
        Instant now = Instant.now();
        if (!end.isAfter(now)) {
            return Optional.empty();
        }
        if (start.isBefore(now)) {
            start = now;
        }
        try {
            DoorReservationResponse created = restClient.post()
                    .uri("/api/v1/iot/devices/{id}/reservations", doorDeviceId)
                    .headers(this::forwardAuthorization)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new CreateDoorReservationRequest(holderUserId, start, end))
                    .retrieve()
                    .body(DoorReservationResponse.class);
            return Optional.ofNullable(created).map(DoorReservationResponse::id);
        } catch (Exception e) {
            LOGGER.error("No se pudo reservar la puerta {} para el usuario {} ({} {}:00): {}",
                    doorDeviceId, holderUserId, date, timeSlot, e.getMessage());
            return Optional.empty();
        }
    }

    /** Cancela la reserva de la puerta; los errores solo se registran. */
    public void cancelDoorReservation(Long doorReservationId) {
        if (!enabled || doorReservationId == null) {
            return;
        }
        try {
            restClient.delete()
                    .uri("/api/v1/access/reservations/{id}", doorReservationId)
                    .headers(this::forwardAuthorization)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            LOGGER.error("No se pudo cancelar la reserva de puerta {}: {}", doorReservationId, e.getMessage());
        }
    }

    private void forwardAuthorization(HttpHeaders headers) {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            String authorization = attributes.getRequest().getHeader(HttpHeaders.AUTHORIZATION);
            if (StringUtils.hasText(authorization)) {
                headers.set(HttpHeaders.AUTHORIZATION, authorization);
            }
        }
    }
}
