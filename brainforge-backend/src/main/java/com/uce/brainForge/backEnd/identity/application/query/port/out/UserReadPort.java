package com.uce.brainForge.backEnd.identity.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserReadPort {
    Optional<UserView> findById(UUID id);

    List<UserView> findAllByIds(Collection<UUID> ids);

    boolean existsById(UUID id);

    PageResult<UserView> search(String query, UserRole role, Boolean active, PageQuery pageQuery);
}
