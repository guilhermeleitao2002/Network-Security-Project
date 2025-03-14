package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonProperty;

public class RegisterRequestDto implements Serializable {

    @JsonProperty("istId")
    private String istId;

    @JsonProperty("publicKey")
    private String publicKey;
    
    @JsonProperty("nonce")
    private String nonce;

    public RegisterRequestDto() {
    }

    public RegisterRequestDto(String istId, String publicKey, String nonce) {
        this.istId = istId;
        this.publicKey = publicKey;
        this.nonce = nonce;
    }

    public String getIstId() {
        return istId;
    }

    public void setIstId(String istId) {
        this.istId = istId;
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
}