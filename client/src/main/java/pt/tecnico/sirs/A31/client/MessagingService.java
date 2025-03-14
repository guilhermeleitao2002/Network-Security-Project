package pt.tecnico.sirs.A31.client;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import pt.tecnico.sirs.A31.communication.ChallengeRequestDto;
import pt.tecnico.sirs.A31.communication.ChallengeResponseDto;
import pt.tecnico.sirs.A31.communication.GroupAddRequestDto;
import pt.tecnico.sirs.A31.communication.GroupAddResponseDto;
import pt.tecnico.sirs.A31.communication.GroupCreateRequestDto;
import pt.tecnico.sirs.A31.communication.GroupCreateResponseDto;
import pt.tecnico.sirs.A31.communication.GroupGetKeyRequestDto;
import pt.tecnico.sirs.A31.communication.GroupGetKeyResponseDto;
import pt.tecnico.sirs.A31.communication.GroupMembersRequestDto;
import pt.tecnico.sirs.A31.communication.GroupMembersResponseDto;
import pt.tecnico.sirs.A31.communication.GroupRemoveRequestDto;
import pt.tecnico.sirs.A31.communication.GroupRemoveResponseDto;
import pt.tecnico.sirs.A31.communication.GroupSendRequestDto;
import pt.tecnico.sirs.A31.communication.GroupSendResponseDto;
import pt.tecnico.sirs.A31.communication.GroupUpdateKeyRequestDto;
import pt.tecnico.sirs.A31.communication.GroupUpdateKeyResponseDto;
import pt.tecnico.sirs.A31.communication.LoginRequestDto;
import pt.tecnico.sirs.A31.communication.LoginResponseDto;
import pt.tecnico.sirs.A31.communication.MessageDTO;
import pt.tecnico.sirs.A31.communication.PublicKeyRequestDto;
import pt.tecnico.sirs.A31.communication.PublicKeyResponseDto;
import pt.tecnico.sirs.A31.communication.PullRequestDto;
import pt.tecnico.sirs.A31.communication.PullResponseDto;
import pt.tecnico.sirs.A31.communication.RegisterRequestDto;
import pt.tecnico.sirs.A31.communication.RegisterResponseDto;
import pt.tecnico.sirs.A31.communication.SendRequestDto;
import pt.tecnico.sirs.A31.communication.SendResponseDto;
import pt.tecnico.sirs.A31.crypto.CryptoLibrary;

@Service
public class MessagingService {
    private final RestClient restClient;

    public MessagingService(RestClient restClient) {
        this.restClient = restClient;
    }

    public void register(String username, String publicKey) throws ClientException {
        String nonce = CryptoLibrary.generateNonce();
        RegisterRequestDto registerRequestDto = new RegisterRequestDto(username, publicKey, nonce);
        RegisterResponseDto response =  restClient.post()
                .uri("/api/user/register")
                .body(registerRequestDto)
                .retrieve()
                .body(RegisterResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("User " + username + " registered successfully!");
                return;
            case USER_ALREADY_EXISTS:
                System.out.println("User " + username + " already exists!");
                throw new ClientException(ClientException.Code.USER_ALREADY_EXISTS, "User already exists");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Registration failed");
        }
    }

    public String login(String username) throws ClientException {
        String nonce = CryptoLibrary.generateNonce();
        LoginRequestDto loginRequestDto = new LoginRequestDto(username, nonce);
        LoginResponseDto response = restClient.post()
                .uri("/api/user/login")
                .body(loginRequestDto)
                .retrieve()
                .body(LoginResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("User " + username + " logged in successfully!");
                return response.getChallenge();
            case USER_NOT_FOUND:
                System.out.println("User " + username + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Authentication failed");
            default:
                return null;
        }
    }

    public String sendChallenge(String username, String signedChallenge) throws ClientException {
        String nonce = CryptoLibrary.generateNonce();
        ChallengeRequestDto challengeRequestDto = new ChallengeRequestDto(nonce, username, signedChallenge);
        ChallengeResponseDto response = restClient.post()
                                                .uri("/api/user/challenge")
                                                .body(challengeRequestDto)
                                                .retrieve()
                                                .body(ChallengeResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("Challenge sent successfully!");
                return response.getToken();
            case USER_NOT_FOUND:
                System.out.println("User " + username + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case NO_SESSION_PENDING:
                System.out.println("No session pending for user " + username + "!");
                throw new ClientException(ClientException.Code.NO_SESSION_PENDING, "No session pending");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Challenge failed");
            default:
                return null;
        }
    }
    
    public String getPublicKey(String requester, String username, String token) {
        String nonce = CryptoLibrary.generateNonce();
        PublicKeyRequestDto publicKeyRequestDto = new PublicKeyRequestDto(requester, username, token, nonce);
        PublicKeyResponseDto response =  restClient.post()
                                            .uri("/api/user/getPublicKey")
                                            .body(publicKeyRequestDto)
                                            .retrieve()
                                            .body(PublicKeyResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("Public key received successfully!");
                return response.getPublicKey();
            case USER_NOT_FOUND:
                System.out.println("User " + username + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to get public key");
            default:
                return null;
        }
    }

    public void sendMessage(String sender, MessageDTO message, String token) {
        String nonce = CryptoLibrary.generateNonce();
        SendRequestDto sendRequestDto = new SendRequestDto(sender, message, token, nonce);
            SendResponseDto response =  restClient.post()
                                            .uri("/api/message/send")
                                            .body(sendRequestDto)
                                            .retrieve()
                                            .body(SendResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return ;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("Message sent successfully!");
                return ;
            case USER_NOT_FOUND:
                System.out.println("User " + message.getReceiver() + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case WRONG_SEQUENCE_NUMBER:
                System.out.println("Wrong sequence number!");
                throw new ClientException(ClientException.Code.WRONG_SEQUENCE_NUMBER, "Wrong sequence number");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to send message");
            default:
                return ;
        }
    }

    public List<MessageDTO> pullMessages(String username, String token) {
        String nonce = CryptoLibrary.generateNonce();
        PullRequestDto pullRequestDto = new PullRequestDto(username, token, nonce);
        PullResponseDto response = restClient.post()
                                        .uri("/api/message/pull")
                                        .body(pullRequestDto)
                                        .retrieve()
                                        .body(PullResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("Messages received successfully!");
                return response.getMessages();
            case USER_NOT_FOUND:
                System.out.println("User " + username + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to pull messages");
            default:
                return null;
        }
    }

    public List<String> createGroup(String username, String groupName, List<String> members, String token) {
        String nonce = CryptoLibrary.generateNonce();
        GroupCreateRequestDto groupCreateRequestDto = new GroupCreateRequestDto(username, groupName, members, token, nonce);
        GroupCreateResponseDto response = restClient.post()
                                                .uri("/api/group/create")
                                                .body(groupCreateRequestDto)
                                                .retrieve()
                                                .body(GroupCreateResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("Group " + groupName + " created successfully!");
                return response.getCurrentMembers();
            case USER_NOT_FOUND:
                System.out.println("User " + username + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case GROUP_ALREADY_EXISTS:
                System.out.println("Group " + groupName + " already exists!");
                throw new ClientException(ClientException.Code.GROUP_ALREADY_EXISTS, "Group already exists");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to create group");
            default:
                return null;
        }
    }

    public List<String> addMemberToGroup(String requester, String username, String groupName, String token) {
        String nonce = CryptoLibrary.generateNonce();
        GroupAddRequestDto groupAddRequestDto = new GroupAddRequestDto(requester, groupName, username, token, nonce);
        GroupAddResponseDto response =  restClient.post()
                                                .uri("/api/group/member/add")
                                                .body(groupAddRequestDto)
                                                .retrieve()
                                                .body(GroupAddResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("User " + username + " added to group " + groupName + " successfully!");
                return response.getCurrentMembers();
            case GROUP_NOT_FOUND:
                System.out.println("Group " + groupName + " not found!");
                throw new ClientException(ClientException.Code.GROUP_NOT_FOUND, "Group not found");
            case USER_NOT_FOUND:
                System.out.println("User not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case USER_DOES_NOT_BELONG_TO_GROUP:
                System.out.println("User " + requester + " does not belong to group " + groupName + "!");
                throw new ClientException(ClientException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User does not belong to group");
            case USER_ALREADY_BELONGS_TO_GROUP:
                System.out.println("User " + username + " already belongs to group " + groupName + "!");
                throw new ClientException(ClientException.Code.USER_ALREADY_BELONGS_TO_GROUP, "User already belongs to group");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to add user to group");
            default:
                return null;
        }
    }

    public List<String> removeMemberFromGroup(String requester, String username, String groupName, String token) {
        String nonce = CryptoLibrary.generateNonce();
        GroupRemoveRequestDto groupRemoveRequestDto = new GroupRemoveRequestDto(requester, groupName, username, token, nonce);
        GroupRemoveResponseDto response = restClient.post()
                                                .uri("/api/group/member/remove")
                                                .body(groupRemoveRequestDto)
                                                .retrieve()
                                                .body(GroupRemoveResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("User " + username + " removed from group " + groupName + " successfully!");
                return response.getCurrentMembers();
            case USER_NOT_FOUND:
                System.out.println("User not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case GROUP_NOT_FOUND:
                System.out.println("Group " + groupName + " not found!");
                throw new ClientException(ClientException.Code.GROUP_NOT_FOUND, "Group not found");
            case USER_DOES_NOT_BELONG_TO_GROUP:
                System.out.println("User does not belong to group " + groupName + "!");
                throw new ClientException(ClientException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User does not belong to group");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to remove user from group");
            default:
                return null;
        }
    }

    public void sendGroupMessage(String username, MessageDTO message, String token) {
        String nonce = CryptoLibrary.generateNonce();
        GroupSendRequestDto sendRequestDto = new GroupSendRequestDto(username, message, token, nonce);
        GroupSendResponseDto response = restClient.post()
                                                .uri("/api/message/send/group")
                                                .body(sendRequestDto)
                                                .retrieve()
                                                .body(GroupSendResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return ;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("Message sent successfully!");
                return ;
            case GROUP_NOT_FOUND:
                System.out.println("Group " + message.getReceiver() + " not found!");
                throw new ClientException(ClientException.Code.GROUP_NOT_FOUND, "Group not found");
            case USER_NOT_FOUND:
                System.out.println("User " + message.getReceiver() + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case USER_DOES_NOT_BELONG_TO_GROUP:
                System.out.println("User " + username + " does not belong to group " + message.getReceiver() + "!");
                throw new ClientException(ClientException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User does not belong to group");
            case WRONG_SEQUENCE_NUMBER:
                System.out.println("Wrong sequence number!");
                throw new ClientException(ClientException.Code.WRONG_SEQUENCE_NUMBER, "Wrong sequence number");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to send message");
            default:
                return ;
        }
        
    }

    public void updateGroupKey(String groupName, String requester, Map<String,String> groupKeys, String token) {
        String nonce = CryptoLibrary.generateNonce();
        GroupUpdateKeyRequestDto groupUpdateKeyRequestDto = new GroupUpdateKeyRequestDto(requester, groupName, groupKeys, token, nonce);
        GroupUpdateKeyResponseDto response = restClient.post()
                                                .uri("/api/group/updateKey")
                                                .body(groupUpdateKeyRequestDto)
                                                .retrieve()
                                                .body(GroupUpdateKeyResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return;
        }   
        switch (response.getStatus()) {
            case OK:
                System.out.println("Group key updated successfully!");
                return;
            case GROUP_NOT_FOUND:
                System.out.println("Group " + groupName + " not found!");
                throw new ClientException(ClientException.Code.GROUP_NOT_FOUND, "Group not found");
            case USER_NOT_FOUND:
                System.out.println("User " + requester + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case USER_DOES_NOT_BELONG_TO_GROUP:
                System.out.println("User " + requester + " does not belong to group " + groupName + "!");
                throw new ClientException(ClientException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User does not belong to group");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to update group key");
        }
    }

    public String getGroupKey(String requester, String groupName, String token) {
        String nonce = CryptoLibrary.generateNonce();
        GroupGetKeyRequestDto groupGetKeyRequestDto = new GroupGetKeyRequestDto(requester, groupName, token, nonce);
        GroupGetKeyResponseDto response =  restClient.post()
                                                    .uri("/api/group/getKey")
                                                    .body(groupGetKeyRequestDto)
                                                    .retrieve()
                                                    .body(GroupGetKeyResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("Group key received successfully!");
                return response.getEncryptedKey();
            case GROUP_HAS_NO_KEY:
                throw new ClientException(ClientException.Code.GROUP_HAS_NO_KEY, "Group has no key");
            case GROUP_NOT_FOUND:
                System.out.println("Group " + groupName + " not found!");
                throw new ClientException(ClientException.Code.GROUP_NOT_FOUND, "Group not found");
            case USER_NOT_FOUND:
                System.out.println("User " + requester + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case USER_DOES_NOT_BELONG_TO_GROUP:
                System.out.println("User " + requester + " does not belong to group " + groupName + "!");
                throw new ClientException(ClientException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User does not belong to group");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to get group key");
            default:
                return null;
        }
    }

    public List<String> getGroupMembers(String requester, String groupName, String token) {
        String nonce = CryptoLibrary.generateNonce();
        GroupMembersRequestDto membersKeysRequestDto = new GroupMembersRequestDto(requester, groupName, token, nonce);
        GroupMembersResponseDto response =  restClient.post()
                                                .uri("/api/group/member/list")
                                                .body(membersKeysRequestDto)
                                                .retrieve()
                                                .body(GroupMembersResponseDto.class);
        if (response == null || response.getNonce() == null || !response.getNonce().equals(nonce)) {
            System.out.println("Invalid nonce: server response does not match client request");
            return null;
        }
        switch (response.getStatus()) {
            case OK:
                System.out.println("Members keys received successfully!");
                return response.getMembers();
            case GROUP_NOT_FOUND:
                System.out.println("Group " + groupName + " not found!");
                throw new ClientException(ClientException.Code.GROUP_NOT_FOUND, "Group not found");
            case USER_NOT_FOUND:
                System.out.println("User " + requester + " not found!");
                throw new ClientException(ClientException.Code.USER_NOT_FOUND, "User not found");
            case AUTHENTICATION_FAILED:
                System.out.println("Authentication failed!");
                throw new ClientException(ClientException.Code.AUTHENTICATION_FAILED, "Authentication failed");
            case USER_DOES_NOT_BELONG_TO_GROUP:
                System.out.println("User " + requester + " does not belong to group " + groupName + "!");
                throw new ClientException(ClientException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User does not belong to group");
            case ERROR:
                throw new ClientException(ClientException.Code.ERROR, "Failed to get members keys");
            default:
                return null;
        }
    }
}