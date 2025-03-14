package pt.tecnico.sirs.A31.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import pt.tecnico.sirs.A31.backend.domain.GroupKey;

public interface GroupKeyRepository extends JpaRepository<GroupKey, String> {
}
