package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class SendRequestDto implements Serializable {

    @JsonProperty("requesterID")
    private String requesterID;
    
    @JsonProperty("message")
    private MessageDTO message;

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    public SendRequestDto() {
    }

    public SendRequestDto(String nonce) {
        this.nonce = nonce;
    }

    public SendRequestDto(String requesterId, MessageDTO message, String token, String nonce) {
        this.requesterID = requesterId;
        this.message = message;
        this.token = token;
        this.nonce = nonce;
    }

    public MessageDTO getMessage() {
        return message;
    }

    public void setMessage(MessageDTO message) {
        this.message = message;
    }

    public String getRequesterID() {
        return requesterID;
    }

    public void setRequesterID(String requesterID) {
        this.requesterID = requesterID;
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
