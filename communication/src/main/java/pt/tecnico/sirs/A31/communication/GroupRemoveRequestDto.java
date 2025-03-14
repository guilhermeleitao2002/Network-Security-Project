package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GroupRemoveRequestDto implements Serializable {

    @JsonProperty("requesterID")
    private String requesterID;
    
    @JsonProperty("groupID")
    private String groupID;

    @JsonProperty("userID")
    private String userID;

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    public GroupRemoveRequestDto() {
    }

    public GroupRemoveRequestDto(String requesterID, String groupID, String userID, String token, String nonce) {
        this.requesterID = requesterID;
        this.groupID = groupID;
        this.userID = userID;
        this.token = token;
        this.nonce = nonce;
    }

    public String getGroupID() {
        return groupID;
    }

    public void setGroupID(String groupID) {
        this.groupID = groupID;
    }

    public String getRequesterID() {
        return requesterID;
    }

    public void setRequesterID(String requesterID) {
        this.requesterID = requesterID;
    }

    public String getUserID() {
        return userID;
    }

    public void setUserID(String userID) {
        this.userID = userID;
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
