package pt.tecnico.sirs.A31.backend.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pt.tecnico.sirs.A31.backend.domain.Group;
import pt.tecnico.sirs.A31.backend.domain.Message;
import pt.tecnico.sirs.A31.backend.domain.User;
import pt.tecnico.sirs.A31.backend.repository.GroupRepository;
import pt.tecnico.sirs.A31.backend.repository.MessageRepository;
import pt.tecnico.sirs.A31.backend.repository.UserRepository;
import pt.tecnico.sirs.A31.communication.MessageDTO;



@Service
public class MessageService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private GroupRepository groupRepository;

    public void sendMessage(String sender, String receiver, String content, String signature, Instant timestamp,
            Integer sequenceNumber, String iv, String symKeyEncrypted) { 
        User senderUser = userRepository.findByIstid(sender).orElseThrow(() -> new  ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        User receiverUser = userRepository.findByIstid(receiver).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        //senderUser.getS
        if (senderUser.getSequenceNumberUser(receiverUser) != sequenceNumber) {
            System.out.println("Invalid sequence number " + senderUser.getSequenceNumberUser(receiverUser) + " " + sequenceNumber);
            throw new ServiceException(ServiceException.Code.WRONG_SEQUENCE_NUMBER, "Invalid sequence number");
        } else {
            Message message = new Message(senderUser, receiverUser, content, signature, timestamp, sequenceNumber, iv, symKeyEncrypted);
            senderUser.incSequenceNumberUser(receiverUser);
            receiverUser.addReceivedMessage(message);
            messageRepository.save(message);
        }
        userRepository.save(senderUser);
        userRepository.save(receiverUser);
    }

    public void sendGroupMessage(String sender, String groupId, String content, String signature, Instant timestamp,
            Integer sequenceNumber, String iv) {
        User senderUser = userRepository.findByIstid(sender).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        Group group = groupRepository.findById(groupId).orElseThrow(() -> new ServiceException(ServiceException.Code.GROUP_NOT_FOUND, "Group not found"));
        if (senderUser.getSequenceNumberGroup(group) != sequenceNumber) {
            throw new ServiceException(ServiceException.Code.WRONG_SEQUENCE_NUMBER, "Invalid sequence number");
        } else {
            Message message = new Message(senderUser, group, content, signature, timestamp, sequenceNumber, iv);
            senderUser.incSequenceNumberGroup(group);
            group.receiveMessage(message);
            messageRepository.save(message);
        }
        groupRepository.save(group);
    }

    public List<MessageDTO> pullMessages(String istId) {
        User receiver = userRepository.findByIstid(istId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        List<Message> messages = receiver.pull();
        List<MessageDTO> messageDTOs = new ArrayList<>();

        for (Message message : messages) {
            System.out.println("Message key: " + message.getSymKeyEncrypted());
            if (message.isMessageGroup()) {
                MessageDTO messageDTO = new MessageDTO(message.getSender().getIstId(), message.getGroupReceiver().getId(), message.getTimestamp(), message.getContent(), message.getSequenceNumber(), message.getIv(), message.getSymKeyEncrypted(), message.getSignature(), true);
                messageDTOs.add(messageDTO);
            } else {
                MessageDTO messageDTO = new MessageDTO(message.getSender().getIstId(), message.getUserReceiver().getIstId(), message.getTimestamp(), message.getContent(), message.getSequenceNumber(), message.getIv(), message.getSymKeyEncrypted(), message.getSignature(), false);
                messageDTOs.add(messageDTO);
            }
        }
        userRepository.save(receiver);
        return messageDTOs;
    }
}
