package de.syp.api.rest;

import de.syp.spec.api.AuthenticationApi;
import de.syp.spec.dto.LoginRequest;
import jakarta.ws.rs.core.Response;

public class AuthenticationEndpoint implements AuthenticationApi {
    @Override
    public Response login(LoginRequest loginRequest) {
        return null;
    }
}
