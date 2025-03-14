package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PullRequestDto implements Serializable {
    
    @JsonProperty("username")
    private String username;

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    public PullRequestDto() {
    }

    public PullRequestDto(String username, String token, String nonce) {
        this.username = username;
        this.token = token;
        this.nonce = nonce;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }
}
