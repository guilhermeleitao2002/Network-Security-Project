package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GroupMembersResponseDto implements Serializable{

    @JsonProperty("status")
    private Status status;

    public enum Status {
        OK,
        USER_NOT_FOUND,
        AUTHENTICATION_FAILED,
        GROUP_NOT_FOUND,
        USER_DOES_NOT_BELONG_TO_GROUP,
        ERROR
    }

    @JsonProperty("keys")
    private List<String> members;

    @JsonProperty("nonce")
    private String nonce;

    public GroupMembersResponseDto(Status status, List<String> members, String nonce) {
        this.status = status;
        this.members = members;
        this.nonce = nonce;
    }

    public GroupMembersResponseDto(Status status, String nonce) {
        this.status = status;
        this.nonce = nonce;
    }

    public GroupMembersResponseDto() {
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public List<String> getMembers() {
        return this.members;
    }

    public void setMembers(List<String> members) {
        this.members = members;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }
}
