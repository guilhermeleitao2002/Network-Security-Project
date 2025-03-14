package pt.tecnico.sirs.A31.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.tecnico.sirs.A31.backend.domain.Session;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
}
