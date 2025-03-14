package pt.tecnico.sirs.A31.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.tecnico.sirs.A31.backend.domain.Message;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
}
