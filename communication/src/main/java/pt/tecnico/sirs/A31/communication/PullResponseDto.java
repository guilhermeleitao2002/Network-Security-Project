package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PullResponseDto implements Serializable {

    @JsonProperty("status")
    private Status status;

    public enum Status {
        OK,
        USER_NOT_FOUND,
        AUTHENTICATION_FAILED, 
        ERROR
    }
    
    @JsonProperty("messages")
    private List<MessageDTO> messages = new ArrayList<>();

    @JsonProperty("nonce")
    private String nonce;

    public PullResponseDto() {
    }

    public PullResponseDto(Status status, String nonce) {
        this.status = status;
        this.nonce = nonce;
    }

    public PullResponseDto(List<MessageDTO> messages) {
        this.messages = messages;
    }

    public void addMessage(MessageDTO message) {
        messages.add(message);
    }

    public void setMessages(List<MessageDTO> messages) {
        this.messages = messages;
    }

    public List<MessageDTO> getMessages() {
        return messages;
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
