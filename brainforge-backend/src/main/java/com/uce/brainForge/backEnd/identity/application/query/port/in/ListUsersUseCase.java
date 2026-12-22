package com.uce.brainForge.backEnd.identity.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;

public interface ListUsersUseCase {
    PageResult<UserView> execute(String query, UserRole role, Boolean active, PageQuery pageQuery, AuthenticatedUser requester);
}
