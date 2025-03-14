package pt.tecnico.sirs.A31.communication;


import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GroupCreateResponseDto implements Serializable {
    public enum Status {
        OK,
        USER_NOT_FOUND,
        AUTHENTICATION_FAILED,
        GROUP_ALREADY_EXISTS,
        ERROR
    }

    @JsonProperty("status")
    private Status status;

    @JsonProperty("nonce")
    private String nonce;

    @JsonProperty("groupPublicKeys")
    private List<String> currentMembers = new ArrayList<>();

    public GroupCreateResponseDto() {
    }

    public GroupCreateResponseDto(Status status, String nonce) {
        this.status = status;
        this.nonce = nonce;
    }

    public GroupCreateResponseDto(Status status) {
        this.status = status;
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

    public List<String> getCurrentMembers() {
        return currentMembers;
    }

    public void setCurrentMembers(List<String> currentMembers) {
        this.currentMembers = currentMembers;
    }

    public void addCurrentMember(String member) {
        currentMembers.add(member);
    }
}
