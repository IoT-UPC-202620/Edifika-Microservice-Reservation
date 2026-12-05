package com.edifika.reservation.interfaces.rest;

import com.edifika.reservation.application.internal.commandservices.CommonAreaCommandServiceImpl;
import com.edifika.reservation.domain.model.entities.CommonArea;
import com.edifika.reservation.domain.services.CommonAreaQueryService;
import com.edifika.reservation.interfaces.rest.resources.CommonAreaResource;
import com.edifika.reservation.interfaces.rest.resources.CreateCommonAreaResource;
import com.edifika.reservation.interfaces.rest.resources.LinkDoorResource;
import com.edifika.reservation.interfaces.rest.resources.UpdateCommonAreaResource;
import org.springframework.security.access.prepost.PreAuthorize;
import com.edifika.reservation.interfaces.rest.transform.CommonAreaResourceFromEntityAssembler;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/common-areas")
@RequiredArgsConstructor
@Validated
@Tag(name = "Common Areas")
public class CommonAreaController {

    private final CommonAreaCommandServiceImpl commonAreaCommandService;
    private final CommonAreaQueryService commonAreaQueryService;

    @PostMapping
    public ResponseEntity<CommonAreaResource> createCommonArea(@RequestBody @Validated CreateCommonAreaResource resource) {
        CommonArea newCommonArea = commonAreaCommandService.handleCreateCommonArea(resource);
        CommonAreaResource commonAreaResource = CommonAreaResourceFromEntityAssembler.toResourceFromEntity(newCommonArea);
        return new ResponseEntity<>(commonAreaResource, HttpStatus.CREATED);
    }

    /** Edita datos, estado y reglas del area. Solo ADMIN. */
    @PutMapping("/{commonAreaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CommonAreaResource> updateCommonArea(@PathVariable Long commonAreaId,
                                                               @RequestBody @Validated UpdateCommonAreaResource resource) {
        CommonArea updated = commonAreaCommandService.handleUpdateCommonArea(commonAreaId, resource);
        return ResponseEntity.ok(CommonAreaResourceFromEntityAssembler.toResourceFromEntity(updated));
    }

    /** Vincula (o desvincula) la puerta IoT/ESP32 que controla el area. Solo ADMIN. */
    @PutMapping("/{commonAreaId}/door")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CommonAreaResource> linkDoor(@PathVariable Long commonAreaId,
                                                       @RequestBody LinkDoorResource resource) {
        CommonArea updated = commonAreaCommandService.handleLinkDoor(commonAreaId, resource.doorDeviceId());
        return ResponseEntity.ok(CommonAreaResourceFromEntityAssembler.toResourceFromEntity(updated));
    }

    @GetMapping
    public ResponseEntity<List<CommonAreaResource>> getAllCommonAreas() {
        List<CommonArea> commonAreas = commonAreaQueryService.handleGetAllCommonAreas();
        List<CommonAreaResource> resources = commonAreas.stream()
                .map(CommonAreaResourceFromEntityAssembler::toResourceFromEntity)
                .collect(Collectors.toList());
        return ResponseEntity.ok(resources);
    }

}
