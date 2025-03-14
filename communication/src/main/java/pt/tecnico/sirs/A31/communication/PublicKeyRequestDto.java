package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PublicKeyRequestDto implements Serializable {

    @JsonProperty("requesterId")
    private String requesterId;

    @JsonProperty("keyId")
    private String keyId;

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    public PublicKeyRequestDto() {
    }
    
    public PublicKeyRequestDto(String requesterId, String keyId, String token, String nonce) {
        this.requesterId = requesterId;
        this.keyId = keyId;
        this.token = token;
        this.nonce = nonce;
    }

    public String getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(String requesterId) {
        this.requesterId = requesterId;
    }

    public String getKeyId() {
        return keyId;
    }

    public void setKeyId(String keyId) {
        this.keyId = keyId;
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

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }
}
