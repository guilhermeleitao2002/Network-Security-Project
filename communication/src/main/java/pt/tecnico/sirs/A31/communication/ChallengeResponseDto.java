package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ChallengeResponseDto implements Serializable {

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    @JsonProperty("status")
    private Status status;

    public enum Status {
        OK,
        USER_NOT_FOUND,
        NO_SESSION_PENDING,
        AUTHENTICATION_FAILED,
        ERROR
    }

    public ChallengeResponseDto() {
    }

    public ChallengeResponseDto(String token, String nonce, Status status) {
        this.nonce = nonce;
        this.token = token;
        this.status = status;
    }

    public ChallengeResponseDto(Status status) {
        this.status = status;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNonce() {
        return nonce;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
