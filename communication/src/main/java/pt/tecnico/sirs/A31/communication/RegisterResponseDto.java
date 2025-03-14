package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;

public class RegisterResponseDto implements Serializable {
    
    @JsonProperty("nonce")
    private String nonce;

    @JsonProperty("status")
    private Status status;

    public enum Status {
        OK,
        USER_ALREADY_EXISTS,
        ERROR
    }

    public RegisterResponseDto() {
    }

    public RegisterResponseDto(String nonce, Status status) {
        this.nonce = nonce;
        this.status = status;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
