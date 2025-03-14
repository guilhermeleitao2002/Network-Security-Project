package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;

public class GroupUpdateKeyRequestDto implements Serializable {

    @JsonProperty("requesterId")
    private String requesterId;

    @JsonProperty("groupId")
    private String groupId;

    @JsonProperty("encryptedKeys")
    private Map<String, String> encryptedKeys = new HashMap<>();

    @JsonProperty("token")
    private String token;

    @JsonProperty("nonce")
    private String nonce;

    public GroupUpdateKeyRequestDto() {
    }

    public GroupUpdateKeyRequestDto(String requesterId, String groupId, Map<String,String> keys, String token, String nonce) {
        this.requesterId = requesterId;
        this.groupId = groupId;
        this.encryptedKeys = keys;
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

    public Map<String, String> getEncryptedKeys() {
        return encryptedKeys;
    }

    public void setEncryptedKeys(Map<String, String> encryptedKeys) {
        this.encryptedKeys = encryptedKeys;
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

    public void addEncryptedKey(String userId, String encryptedKey) {
        this.encryptedKeys.put(userId, encryptedKey);
    }
}
