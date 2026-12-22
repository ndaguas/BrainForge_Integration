package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request;

import com.uce.brainForge.backEnd.common.shared.UserRole;

public record UpdatePrivilegesRequest(
        UserRole role,
        Boolean active
) {
}
