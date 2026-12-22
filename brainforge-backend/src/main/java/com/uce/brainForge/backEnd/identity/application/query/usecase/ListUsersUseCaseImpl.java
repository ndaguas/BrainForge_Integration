package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.ListUsersUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserReadPort;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class ListUsersUseCaseImpl implements ListUsersUseCase {

    private final UserReadPort userReadPort;

    public ListUsersUseCaseImpl(UserReadPort userReadPort) {
        this.userReadPort = userReadPort;
    }

    @Override
    public PageResult<UserView> execute(String query,
                                        UserRole role,
                                        Boolean active,
                                        PageQuery pageQuery,
                                        AuthenticatedUser requester) {
        UserRole effectiveRole = role;
        if (requester.isProfessor()) {
            effectiveRole = UserRole.STUDENT;
        } else if (!requester.isAdmin()) {
            throw new ForbiddenException("USER_LIST_FORBIDDEN", "Students cannot list other users");
        }
        String normalizedQuery = (query != null && !query.isBlank()) ? query.trim() : null;
        return userReadPort.search(normalizedQuery, effectiveRole, active, pageQuery);
    }
}
