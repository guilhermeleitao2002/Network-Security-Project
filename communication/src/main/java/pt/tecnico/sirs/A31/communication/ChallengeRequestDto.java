package pt.tecnico.sirs.A31.communication;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;


public class ChallengeRequestDto implements Serializable{

    @JsonProperty("istId")
    private String istId;

    @JsonProperty("signedChallenge")
    private String signedChallenge;

    @JsonProperty("nonce")
    private String nonce;

    public ChallengeRequestDto() {
    }

    public ChallengeRequestDto(String nonce, String istId, String signedChallenge) {
        this.nonce = nonce;
        this.istId = istId;
        this.signedChallenge = signedChallenge;
    }

    public String getNonce() {
        return nonce;
    }

    public void setNonce(String nonce) {
        this.nonce = nonce;
    }

    public String getIstId() {
        return istId;
    }

    public void setIstId(String istId) {
        this.istId = istId;
    }

    public String getSignedChallenge() {
        return signedChallenge;
    }

    public void setSignedChallenge(String signedChallenge) {
        this.signedChallenge = signedChallenge;
    }
}
