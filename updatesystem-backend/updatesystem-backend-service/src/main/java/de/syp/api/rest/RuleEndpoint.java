package de.syp.api.rest;

import de.syp.domain.service.RuleService;
import de.syp.spec.api.RuleApi;
import de.syp.spec.dto.Rule;
import de.syp.spec.dto.RuleInput;
import de.syp.spec.dto.ToggleRuleActiveRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import java.net.URI;
import java.util.UUID;

/**
 * REST-Controller (Endpoint) für die Verwaltung von Regeln.
 * Implementiert die OpenAPI-Spezifikation {@link RuleApi}.
 * Diese Klasse delegiert die Geschäftslogik an den {@link RuleService} und
 * mappt die Ergebnisse auf entsprechende HTTP-Responses.
 */
@ApplicationScoped
public class RuleEndpoint implements RuleApi {

    private final RuleService ruleService;

    @Inject
    public RuleEndpoint(final RuleService ruleService){
        this.ruleService = ruleService;
    }

    /**
     * Erstellt eine neue Regel für ein Modell und eine Softwareversion.
     *
     * @param modelId   Die ID des Modells.
     * @param buildNr   Die Build-Nummer der Softwareversion.
     * @param ruleInput Das DTO mit den Daten der neuen Regel.
     * @return HTTP 201 (Created) mit der erstellten Regel und Location-Header,
     * oder HTTP 400 (Bad Request), wenn die Erstellung fehlschlug.
     */
    @Override
    public Response createRule(Integer modelId, Integer buildNr, RuleInput ruleInput) {

        Rule ruleCreated = ruleService.createRule(modelId, buildNr, ruleInput);

        if(ruleCreated == null)
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .build();

        return Response
                .created(URI.create("/models/" + modelId + "/software-versions/" + buildNr + "/rules/" + ruleCreated.getId()))
                .entity(ruleCreated)
                .build();
    }

    /**
     * Löscht eine vorhandene Regel.
     *
     * @param modelId Die ID des Modells.
     * @param buildNr Die Build-Nummer der Softwareversion.
     * @param id      Die UUID der zu löschenden Regel.
     * @return HTTP 204 (No Content) bei erfolgreichem Löschen,
     * oder HTTP 404 (Not Found), wenn die Regel nicht existiert oder nicht gelöscht werden konnte.
     */
    @Override
    public Response deleteRule(Integer modelId, Integer buildNr, UUID id) {

        if(ruleService.deleteRule(modelId, buildNr, id))
            return Response
                    .noContent()
                    .build();

        return Response
                .status(Response.Status.NOT_FOUND)
                .build();
    }

    /**
     * Ruft eine einzelne Regel anhand ihrer ID ab.
     *
     * @param modelId Die ID des Modells.
     * @param buildNr Die Build-Nummer der Softwareversion.
     * @param id      Die UUID der gesuchten Regel.
     * @return HTTP 200 (OK) mit der gefundenen Regel,
     * oder HTTP 404 (Not Found), wenn keine passende Regel gefunden wurde.
     */
    @Override
    public Response getRuleById(Integer modelId, Integer buildNr, UUID id) {

        Rule rule = ruleService.findRuleById(modelId, buildNr, id);

        if(rule == null)
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .build();

        return Response
                .ok(rule)
                .build();
    }

    /**
     * Listet alle Regeln auf, optional gefiltert nach ihrem Aktiv-Status.
     *
     * @param modelId Die ID des Modells.
     * @param buildNr Die Build-Nummer der Softwareversion.
     * @param active  Optionaler Filter für den Aktiv-Status (true/false).
     * @return HTTP 200 (OK) mit einer Liste der Regeln.
     */
    @Override
    public Response listRules(Integer modelId, Integer buildNr, Boolean active) {
        return Response
                .ok(ruleService.listAllRules(modelId, buildNr, active))
                .build();
    }

    /**
     * Ändert den Aktiv-Status einer Regel (Aktivieren/Deaktivieren).
     *
     * @param modelId                 Die ID des Modells.
     * @param buildNr                 Die Build-Nummer der Softwareversion.
     * @param id                      Die UUID der zu ändernden Regel.
     * @param toggleRuleActiveRequest Request-Body mit dem neuen Status.
     * @return HTTP 200 (OK) mit der aktualisierten Regel,
     * HTTP 404 (Not Found), wenn die Regel-ID nicht existiert,
     * oder HTTP 400 (Bad Request), wenn die Änderung fehlschlug (z.B. ungültiger Request).
     */
    @Override
    public Response toggleRuleActive(Integer modelId, Integer buildNr, UUID id, ToggleRuleActiveRequest toggleRuleActiveRequest) {

        Rule ruleToggled = ruleService.toggleRuleActive(modelId, buildNr, id, toggleRuleActiveRequest);

        if(ruleService.findRuleById(modelId, buildNr, id) == null)
            return Response
                    .status(Response.Status.NOT_FOUND)
                    .build();

        if(ruleToggled == null)
            return Response
                    .status(Response.Status.BAD_REQUEST)
                    .build();

        return Response
                .ok(ruleToggled)
                .build();
    }
}