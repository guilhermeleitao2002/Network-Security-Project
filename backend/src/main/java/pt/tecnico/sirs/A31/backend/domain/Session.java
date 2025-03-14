package pt.tecnico.sirs.A31.backend.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;


@Entity
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sessionId;

    @OneToOne
    @JoinColumn(name = "istid")
    private User user;

    private String challenge;

    private Status status;

    public enum Status {
        PENDING,
        ACTIVE
    }

    public Session() {
    }

    public Session(User user) {
        this.user = user;
        this.status = Status.PENDING;
        
        user.setSession(this);
    }

    public void activateSession() {           
        this.status = Status.ACTIVE;
    }

    public boolean isPending() {
        return status.equals(Status.PENDING);
    }

    public boolean isActive() {
        return status.equals(Status.ACTIVE);
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getChallenge() {
        return challenge;
    }

    public void setChallenge(String challenge) {
        this.challenge = challenge;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
