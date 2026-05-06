package de.syp.api.rest;

import de.syp.spec.api.AdminApi;
import de.syp.spec.dto.AdminInput;
import jakarta.ws.rs.core.Response;

public class AdminEndpoint implements AdminApi {
    @Override
    public Response createAdmin(AdminInput adminInput) {
        return null;
    }

    @Override
    public Response deleteAdmin(String username) {
        return null;
    }

    @Override
    public Response getAdminByUsername(String username) {
        return null;
    }

    @Override
    public Response listAdmins(String username) {
        return null;
    }

    @Override
    public Response updateAdmin(String username, AdminInput adminInput) {
        return null;
    }
}
