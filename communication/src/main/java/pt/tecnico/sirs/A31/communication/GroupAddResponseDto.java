package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GroupAddResponseDto implements Serializable {

    public enum Status {
        OK,
        USER_NOT_FOUND,
        AUTHENTICATION_FAILED,
        USER_DOES_NOT_BELONG_TO_GROUP,
        USER_ALREADY_BELONGS_TO_GROUP,
        GROUP_NOT_FOUND,
        ERROR
    }

    @JsonProperty("status")
    private Status status;

    @JsonProperty("nonce")
    private String nonce;

    @JsonProperty("groupPublicKeys")
    private List<String> currentMembers = new ArrayList<>();

    public GroupAddResponseDto() {
    }

    public GroupAddResponseDto(Status status, String nonce) {
        this.status = status;
        this.nonce = nonce;
    }

    public GroupAddResponseDto(Status status) {
        this.status = status;
    }

    public Status getStatus() {
        return status;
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
