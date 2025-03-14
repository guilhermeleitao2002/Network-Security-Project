package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;
import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

public class MessageDTO implements Serializable {
    
    @JsonProperty("sender")
    private String sender;

    @JsonProperty("receiver")
    private String receiver;

    @JsonProperty("timestamp")
    private Instant timestamp;

    @JsonProperty("content")
    private String content;

    @JsonProperty("sequenceNumber")
    private Integer sequenceNumber;

    @JsonProperty("iv")
    private String iv;

    @JsonProperty("symKeyEncrypted")
    private String symKeyEncrypted;

    @JsonProperty("signature")
    private String signature;

    @JsonProperty("isGroupMessage")
    private Boolean isGroupMessage;


    public MessageDTO() {
    }

    public MessageDTO(String sender, String receiver, Instant timestamp, String content, Integer sequenceNumber) {
        this.sender = sender;
        this.receiver = receiver;
        this.timestamp = timestamp;
        this.content = content;
        this.sequenceNumber = sequenceNumber;
    }
    
    public MessageDTO(String sender, String receiver, Instant timestamp, String content, Integer sequenceNumber, String iv, String symKeyEncrypted, String signature, Boolean isGroupMessage) {
        this.sender = sender;
        this.receiver = receiver;
        this.timestamp = timestamp;
        this.content = content;
        this.sequenceNumber = sequenceNumber;
        this.iv = iv;
        this.symKeyEncrypted = symKeyEncrypted;
        this.signature = signature;
        this.isGroupMessage = isGroupMessage;
    }

    

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getReceiver() {
        return receiver;
    }

    public void setReceiver(String receiver) {
        this.receiver = receiver;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Integer getSequenceNumber() {
        return sequenceNumber;
    }

    public void setSequenceNumber(Integer sequenceNumber) {
        this.sequenceNumber = sequenceNumber;
    }

    public String getIv() {
        return iv;
    }

    public void setIv(String iv) {
        this.iv = iv;
    }

    public String getSymKeyEncrypted() {
        return symKeyEncrypted;
    }

    public void setSymKeyEncrypted(String symKeyEncrypted) {
        this.symKeyEncrypted = symKeyEncrypted;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public Boolean getIsGroupMessage() {
        return isGroupMessage;
    }

    @Override
    public String toString() {
        return "MessageDTO{" +
                "sender='" + sender + '\'' +
                ", receiver='" + receiver + '\'' +
                ", timestamp=" + timestamp +
                ", content='" + content + '\'' +
                ", sequenceNumber=" + sequenceNumber +
                ", iv='" + iv + '\'' +
                ", symKeyEncrypted='" + symKeyEncrypted + '\'' +
                ", signature='" + signature + '\'' +
                '}';
    }
}
