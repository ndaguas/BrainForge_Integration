package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserReadPort;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.UserEntity;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository.UserJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

@Repository
public class UserQueryAdapter implements UserReadPort {

    private final UserJpaRepository readJpaRepository;

    public UserQueryAdapter(UserJpaRepository readJpaRepository) {
        this.readJpaRepository = readJpaRepository;
    }

    @Override
    public Optional<UserView> findById(UUID id) {
        return readJpaRepository.findById(id).map(this::toView);
    }

    @Override
    public List<UserView> findAllByIds(Collection<UUID> ids) {
        return readJpaRepository.findAllByIdIn(ids).stream().map(this::toView).toList();
    }

    @Override
    public boolean existsById(UUID id) {
        return readJpaRepository.existsById(id);
    }

    @Override
    public PageResult<UserView> search(String query, UserRole role, Boolean active, PageQuery pageQuery) {
        String pattern = (query != null && !query.isBlank())
                ? "%" + query.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
        String roleDb = role != null ? role.toDbValue() : null;
        Page<UserEntity> page = readJpaRepository.search(pattern, roleDb, active,
                PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    private UserView toView(UserEntity e) {
        return new UserView(
                e.getId(), e.getEmail(), e.getFullName(), UserRole.fromDbValue(e.getRole()),
                e.getInstitutionId(), e.getDepartmentId(), e.getFotoPerfil(), e.getBirthDate(),
                e.getGenero(), e.isActive(), e.isEmailVerified(), e.isPasswordChangeRequired(),
                e.getLastLogin(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
