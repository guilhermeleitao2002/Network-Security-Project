package pt.tecnico.sirs.A31.client;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import pt.tecnico.sirs.A31.communication.MessageConverter;
import pt.tecnico.sirs.A31.communication.MessageDTO;
import pt.tecnico.sirs.A31.crypto.CryptoLibrary;

public class Client {
    
    private final MessagingService messagingService;

    private String username;

    private Map<String, PublicKey> publicKeys = new HashMap<>();

    private Map<String, PrivateKey> privateKeys = new HashMap<>();

    private String token;

    @Autowired
    private MessageSequenceManager messageSequenceManager;

    public Client(MessagingService messagingService, String username, String configPath) {
        this.messagingService = messagingService;
        this.username = username;
    }

    public Client(MessagingService messagingService, String configPath) {
        this.messagingService = messagingService;
        try {
            ClientParser.parseConfigFile(configPath, publicKeys, privateKeys);
        } catch (Exception e) {
            throw new RuntimeException("Failed to load keys", e);
        }
    }

    public void register(String username) {
        try {
            this.username = username;
            PublicKey userPubKey = this.publicKeys.get(username);
            String publicKeyString = CryptoLibrary.savePublicKey(userPubKey);
            messagingService.register(username, publicKeyString);
        } catch (ClientException e) {
            System.out.println("Failed to register: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to register: " + e.getMessage());
        }
    }

    public void login(String username) {
        try {
            this.username = username;
            String challenge = messagingService.login(username);
            if (challenge == null) {
                System.out.println("Failed to login: invalid challenge");
                return;
            }
            PrivateKey userPrivateKey = this.privateKeys.get(username);
            byte[] signedChallenge = CryptoLibrary.signData(challenge.getBytes(), userPrivateKey);
            String signedChallengeBase64 = Base64.getEncoder().encodeToString(signedChallenge);
            this.token = messagingService.sendChallenge(username, signedChallengeBase64);
        } catch (ClientException e) {
            System.out.println("Failed to login: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to login: " + e.getMessage());
        }
    }

    public void createGroup (String groupName, List<String> members) {
        try {
            members.add(username);
            List<String> currentMembers = messagingService.createGroup(username, groupName, members, token);
            Map<String,String> membersNewKeys = new HashMap<>();
            SecretKey secretKey = CryptoLibrary.generateSymmetricKey();
            for (String member : currentMembers) {
                PublicKey memberPublicKey = this.publicKeys.get(member);
                byte[] encryptedKey = CryptoLibrary.encryptSymmetricKey(secretKey, memberPublicKey);
                String encodedEncryptKey = Base64.getEncoder().encodeToString(encryptedKey);
                System.out.println("Encrypted Key: " + encodedEncryptKey);
                membersNewKeys.put(member, encodedEncryptKey);
            }
            messagingService.updateGroupKey(groupName, username, membersNewKeys, token);
        } catch (ClientException e) {
            System.out.println("Failed to create group: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to create group: " + e.getMessage());
        }
    }

    public void addMemberToGroup (String groupName, String member) {
        try {
            List<String> currentMembers = messagingService.addMemberToGroup(username, member, groupName, token);
            Map<String,String> membersNewKeys = new HashMap<>();
            SecretKey secretKey = CryptoLibrary.generateSymmetricKey();
            for (String currMember : currentMembers) {
                PublicKey memberPublicKey = this.publicKeys.get(currMember);
                byte[] encryptedKey = CryptoLibrary.encryptSymmetricKey(secretKey, memberPublicKey);
                String encodedEncryptKey = Base64.getEncoder().encodeToString(encryptedKey);
                System.out.println("Encrypted Key: " + encodedEncryptKey);
                membersNewKeys.put(currMember, encodedEncryptKey);
            }
            messagingService.updateGroupKey(groupName, username, membersNewKeys, token);
        } catch (ClientException e) {
            System.out.println("Failed to add member to group: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to add member to group: " + e.getMessage());
        }
    }

    public void removeMemberFromGroup (String groupName, String member) {
        try {
            List<String> currentMembers = messagingService.removeMemberFromGroup(username, member, groupName, token);
            if (!member.equals(this.username)) {
                Map<String,String> membersNewKeys = new HashMap<>();
                SecretKey secretKey = CryptoLibrary.generateSymmetricKey();
                for (String currMember : currentMembers) {
                    PublicKey memberPublicKey = this.publicKeys.get(currMember);
                    byte[] encryptedKey = CryptoLibrary.encryptSymmetricKey(secretKey, memberPublicKey);
                    String encodedEncryptKey = Base64.getEncoder().encodeToString(encryptedKey);
                    System.out.println("Encrypted Key: " + encodedEncryptKey);
                    membersNewKeys.put(currMember, encodedEncryptKey);
                }
                System.out.println("Updating group key");
                messagingService.updateGroupKey(groupName, username, membersNewKeys, token);
            }
        } catch (ClientException e) {
            System.out.println("Failed to remove member from group: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to remove member from group: " + e.getMessage());
        }
    }
    
    public void sendMessage (String recipient, String content) {
        try {
            PublicKey recipientPublicKey = this.publicKeys.get(recipient);
            Integer sequenceNumber = messageSequenceManager.getCurrentSequence(username, recipient);
            Instant timestamp = Instant.now();
            MessageDTO message = new MessageDTO(username, recipient, timestamp, content, sequenceNumber);
            String json = MessageConverter.convertToJson(message);
            JsonObject jsonObject = new Gson().fromJson(json, JsonObject.class);
            PrivateKey userPrivateKey = this.privateKeys.get(username);
            JsonObject protectedMessage = CryptoLibrary.protect(jsonObject, recipientPublicKey, userPrivateKey);
            MessageDTO protectedMessageDTO = MessageConverter.convertFromJson(protectedMessage.toString());
            System.out.println("Message Sent: " + protectedMessage.toString());
            messagingService.sendMessage(username, protectedMessageDTO, token);
            messageSequenceManager.incSequence(username, recipient);
        } catch (ClientException e) {
            System.out.println("Failed to send message: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to send message: " + e.getMessage());
        }
    }

    public void sendMessageGroup (String group, String content) {
        try {
            byte[] encryptedGroupKey = Base64.getDecoder().decode(messagingService.getGroupKey(username, group, token));
            PrivateKey userPrivateKey = this.privateKeys.get(username);
            SecretKey groupSecretKey = CryptoLibrary.decryptSymmetricKey(encryptedGroupKey, userPrivateKey);
            Integer sequenceNumber = messageSequenceManager.getCurrentSequence(username, group);
            Instant timestamp = Instant.now();
            MessageDTO message = new MessageDTO(username, group, timestamp, content, sequenceNumber);
            String json = MessageConverter.convertToJson(message);
            JsonObject jsonObject = new Gson().fromJson(json, JsonObject.class);
            JsonObject protectedMessage = CryptoLibrary.protectGroup(jsonObject, groupSecretKey, userPrivateKey);
            MessageDTO protectedMessageDTO = MessageConverter.convertFromJson(protectedMessage.toString());
            messagingService.sendGroupMessage(username, protectedMessageDTO, token);
            messageSequenceManager.incSequence(username, group);
        } catch (ClientException e) {
            if (e.getCode() == ClientException.Code.GROUP_HAS_NO_KEY) {
                // Group has no key, create one
                List<String> currentMembers = messagingService.getGroupMembers(username, group, token);
                createGroupKey(group, currentMembers);
                sendMessageGroup(group, content);
            } else {
                System.out.println("Failed to send message: " + e.getMessage());
            }
        } catch (Exception e) {
            System.out.println("Failed to send message: " + e.getMessage());
        }
    }

    public void pullMessages () {
        try {
            PrivateKey userPrivateKey = this.privateKeys.get(username);
            List<MessageDTO> messages = messagingService.pullMessages(username, token);
            for (MessageDTO message : messages) {
                if (message.getIsGroupMessage()) {
                    PublicKey senderPublicKey = this.publicKeys.get(message.getSender());
                    String messageString = MessageConverter.convertToJson(message);
                    JsonObject jsonObject = new Gson().fromJson(messageString, JsonObject.class);
                    JsonObject unprotectedMessage = CryptoLibrary.unprotect(jsonObject, userPrivateKey, senderPublicKey);
                    MessageDTO unprotectedMessageDTO = MessageConverter.convertFromJson(unprotectedMessage.toString());
                    printMessage(unprotectedMessageDTO, true);
                } else {
                    PublicKey senderPublicKey = this.publicKeys.get(message.getSender());
                    String messageString = MessageConverter.convertToJson(message);
                    JsonObject jsonObject = new Gson().fromJson(messageString, JsonObject.class);
                    JsonObject unprotectedMessage = CryptoLibrary.unprotect(jsonObject, userPrivateKey, senderPublicKey);
                    MessageDTO unprotectedMessageDTO = MessageConverter.convertFromJson(unprotectedMessage.toString());
                    printMessage(unprotectedMessageDTO, false);
                }
            }
        } catch (ClientException e) {
            System.out.println("Failed to pull messages: 1 " + e.getMessage());
            return ;
        } catch (Exception e) {
            System.out.println("Failed to pull messages: 2" + e.getMessage());
            return ;
        }
    }

    public void createGroupKey(String groupName, List<String> currentMembers) {
        try {
            Map<String,String> membersNewKeys = new HashMap<>();
            SecretKey secretKey = CryptoLibrary.generateSymmetricKey();
            System.out.println("Secret Key: " + CryptoLibrary.saveSymmetricKey(secretKey));
            for (String currMember : currentMembers) {
                PublicKey memberPublicKey = this.publicKeys.get(currMember);
                byte[] encryptedKey = CryptoLibrary.encryptSymmetricKey(secretKey, memberPublicKey);
                String encodedEncryptKey = Base64.getEncoder().encodeToString(encryptedKey);
                System.out.println("Encrypted Key: " + encodedEncryptKey);
                membersNewKeys.put(currMember, encodedEncryptKey);
            }
            messagingService.updateGroupKey(groupName, username, membersNewKeys, token);
        } catch (ClientException e) {
            System.out.println("Failed to create group key: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Failed to create group key: " + e.getMessage());
        }
    }

    private void printMessage (MessageDTO message, boolean isGroup) {
        System.out.println("------------------------------------------------------------------");
        System.out.println("Sender: " + message.getSender());
        if (isGroup) {
            System.out.println("Group: " + message.getReceiver());
        }
        System.out.println("Timestamp: " + message.getTimestamp());
        System.out.println("Content: " + message.getContent());
        System.out.println("Sequence Number: " + message.getSequenceNumber());
        System.out.println("------------------------------------------------------------------");
    }
}
