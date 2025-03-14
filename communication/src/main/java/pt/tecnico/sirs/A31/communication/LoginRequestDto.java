package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class LoginRequestDto implements Serializable {

    @JsonProperty("istId")
    private String istId;
    
    @JsonProperty("nonce")
    private String nonce;

    public LoginRequestDto() {
    }

    public LoginRequestDto(String istId, String nonce) {
        this.istId = istId;
        this.nonce = nonce;
    }

    public String getIstId() {
        return istId;
    }

    public void setIstId(String istId) {
        this.istId = istId;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }
}
