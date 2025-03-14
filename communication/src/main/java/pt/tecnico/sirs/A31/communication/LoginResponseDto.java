package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoginResponseDto implements Serializable {

    @JsonProperty("nonce")
    private String nonce;

    @JsonProperty("challenge")
    private String challenge;
    
    @JsonProperty("status")
    private Status status;

    public enum Status {
        OK,
        USER_NOT_FOUND,
        ERROR
    }

    public LoginResponseDto() {
    }

    public LoginResponseDto(String nonce, String challenge, Status status) {
        this.nonce = nonce;
        this.challenge = challenge;
        this.status = status;
    }

    public LoginResponseDto(String nonce, Status status) {
        this.nonce = nonce;
        this.status = status;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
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
