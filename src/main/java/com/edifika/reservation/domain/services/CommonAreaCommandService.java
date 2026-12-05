package com.edifika.reservation.domain.services;

import com.edifika.reservation.domain.model.entities.CommonArea;
import com.edifika.reservation.interfaces.rest.resources.CreateCommonAreaResource;
import com.edifika.reservation.interfaces.rest.resources.UpdateCommonAreaResource;

public interface CommonAreaCommandService {
    CommonArea handleCreateCommonArea(CreateCommonAreaResource resource);

    CommonArea handleUpdateCommonArea(Long commonAreaId, UpdateCommonAreaResource resource);

    /** Vincula la puerta IoT que controla el area; doorDeviceId null la desvincula. */
    CommonArea handleLinkDoor(Long commonAreaId, Long doorDeviceId);
}

