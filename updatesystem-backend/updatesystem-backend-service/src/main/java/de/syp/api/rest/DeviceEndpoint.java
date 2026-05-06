package de.syp.api.rest;

import de.syp.domain.service.DeviceService;
import de.syp.spec.api.DeviceApi;
import de.syp.spec.dto.PollForUpdatesRequest;
import de.syp.spec.dto.SoftwareVersion;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;

/**
 * REST-Endpunkt-Implementierung für gerätespezifische Operationen.
 * Dieser Endpunkt stellt Schnittstellen zur Verfügung, über die Geräte nach Software-Updates suchen können.
 */
@ApplicationScoped
public class DeviceEndpoint implements DeviceApi {
    private final DeviceService deviceService;

    /**
     * Konstruktor für die Dependency Injection.
     *
     * @param deviceService Der Service zur Verarbeitung der Update-Logik.
     */
    @Inject
    public DeviceEndpoint(final DeviceService deviceService){
        this.deviceService = deviceService;
    }

    /**
     * Verarbeitet die Anfrage eines Geräts nach verfügbaren Software-Updates.
     * * @param pollForUpdatesRequest das DTO, welches die aktuellen Geräteinformationen
     * (Modell, Version, Attribute) enthält.
     * @return Ein {@link Response}-Objekt:
     * - HTTP 200 (OK) inklusive der {@link SoftwareVersion}, falls ein Update gefunden wurde.
     * - HTTP 204 (No Content), falls kein passendes oder neueres Update verfügbar ist.
     */
    @Override
    public Response pollForUpdates(PollForUpdatesRequest pollForUpdatesRequest) {
        SoftwareVersion softwareVersion = deviceService.getSoftwareversion(pollForUpdatesRequest);

        if(softwareVersion == null)
            return Response
                    .noContent()
                    .build();

        return Response
                .ok(softwareVersion)
                .build();
    }
}