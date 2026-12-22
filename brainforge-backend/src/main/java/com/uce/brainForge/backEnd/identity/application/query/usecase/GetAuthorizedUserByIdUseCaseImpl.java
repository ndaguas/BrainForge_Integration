package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetAuthorizedUserByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetAuthorizedUserByIdUseCaseImpl implements GetAuthorizedUserByIdUseCase {

    private final UserReadPort userReadPort;

    public GetAuthorizedUserByIdUseCaseImpl(UserReadPort userReadPort) {
        this.userReadPort = userReadPort;
    }

    @Override
    public UserView execute(UUID targetUserId, AuthenticatedUser requester) {
        UserView user = userReadPort.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + targetUserId));
        if (requester.isAdmin() || requester.userId().equals(targetUserId)) {
            return user;
        }
        if (requester.isProfessor() && user.role() == UserRole.STUDENT) {
            return user;
        }
        throw new ForbiddenException("USER_ACCESS_DENIED", "You do not have permission to view this user");
    }
}
