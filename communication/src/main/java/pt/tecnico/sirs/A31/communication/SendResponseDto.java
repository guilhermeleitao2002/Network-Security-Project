package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SendResponseDto implements Serializable {
    
    @JsonProperty("status")
    private Status status;

    public enum Status {
        OK,
        USER_NOT_FOUND,
        AUTHENTICATION_FAILED,
        WRONG_SEQUENCE_NUMBER,
        ERROR
    }

    @JsonProperty("nonce")
    private String nonce;

    public SendResponseDto(Status status, String nonce) {
        this.status = status;
        this.nonce = nonce;
    }

    public SendResponseDto() {
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }
}
