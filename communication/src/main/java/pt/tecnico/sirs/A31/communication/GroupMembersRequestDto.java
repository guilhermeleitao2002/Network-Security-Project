package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GroupMembersRequestDto implements Serializable {
    
    @JsonProperty("requesterId")
    private String requesterId;

    @JsonProperty("groupId")
    private String groupId;

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    public GroupMembersRequestDto() {
    }

    public GroupMembersRequestDto(String requesterId, String groupId, String token, String nonce) {
        this.requesterId = requesterId;
        this.groupId = groupId;
        this.token = token;
        this.nonce = nonce;
    }

    public String getRequesterId() {
        return requesterId;
    }

    public void setRequesterId(String requesterId) {
        this.requesterId = requesterId;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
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
