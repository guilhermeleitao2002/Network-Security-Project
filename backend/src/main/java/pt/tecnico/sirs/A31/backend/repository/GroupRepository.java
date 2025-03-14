package pt.tecnico.sirs.A31.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

import pt.tecnico.sirs.A31.backend.domain.Group;

public interface GroupRepository extends JpaRepository<Group, Long> {
    Optional<Group> findById(String id);
    boolean existsById(String id);
}
