package com.edifika.reservation.interfaces.rest.resources;

/**
 * Puerta IoT (id del IotDevice DOOR en IoT Access Management) que controla un area comun.
 * Enviar null para desvincularla.
 */
public record LinkDoorResource(Long doorDeviceId) {
}
