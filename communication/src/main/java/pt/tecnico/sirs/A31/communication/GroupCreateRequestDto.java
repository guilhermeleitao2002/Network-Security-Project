package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GroupCreateRequestDto implements Serializable {

    @JsonProperty("requesterId")
    private String requesterId;
    
    @JsonProperty("groupId")
    private String groupId;

    @JsonProperty("members")
    private List<String> members;

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    public GroupCreateRequestDto() {
    }

    public GroupCreateRequestDto(String requesterId, String groupId, List<String> members, String token, String nonce) {
        this.requesterId = requesterId;
        this.groupId = groupId;
        this.members = members;
        this.token = token;
        this.nonce = nonce;
    }

    public String getRequesterID() {
        return requesterId;
    }

    public void setRequesterID(String requesterID) {
        this.requesterId = requesterID;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public List<String> getMembers() {
        return members;
    }

    public void setMembers(List<String> members) {
        this.members = members;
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
