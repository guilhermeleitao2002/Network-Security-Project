package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GroupSendRequestDto implements  Serializable {
        
    @JsonProperty("requesterId")
    private String requesterId;

    @JsonProperty("message")
    private MessageDTO message;

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    public GroupSendRequestDto() {
    }

    public GroupSendRequestDto(String nonce) {
        this.nonce = nonce;
    }

    public GroupSendRequestDto(String requesterId, MessageDTO message, String token, String nonce) {
        this.requesterId = requesterId;
        this.message = message;
        this.token = token;
        this.nonce = nonce;
    }

    public String getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(String requesterId) {
        this.requesterId = requesterId;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public MessageDTO getMessage() {
        return message;
    }

    public void setMessage(MessageDTO message) {
        this.message = message;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }
}
