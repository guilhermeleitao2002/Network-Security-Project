package pt.tecnico.sirs.A31.communication;
import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PublicKeyResponseDto implements Serializable {

    @JsonProperty("status")
    private Status status;

    public enum Status {
        OK,
        USER_NOT_FOUND,
        AUTHENTICATION_FAILED,
        ERROR
    }
    
    @JsonProperty("publicKey")
    private String publicKey;

    @JsonProperty("nonce")
    private String nonce;

    public PublicKeyResponseDto(String publicKey) {
        this.publicKey = publicKey;
    }

    public PublicKeyResponseDto() {
    }

    public String getPublicKey() {
        return publicKey;
    }

    public void setPublicKey(String publicKey) {
        this.publicKey = publicKey;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }
}
