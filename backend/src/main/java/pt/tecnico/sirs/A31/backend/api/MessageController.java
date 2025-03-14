package pt.tecnico.sirs.A31.backend.api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.tecnico.sirs.A31.backend.service.MessageService;
import pt.tecnico.sirs.A31.backend.service.ServiceException;
import pt.tecnico.sirs.A31.communication.GroupSendRequestDto;
import pt.tecnico.sirs.A31.communication.GroupSendResponseDto;
import pt.tecnico.sirs.A31.communication.PullRequestDto;
import pt.tecnico.sirs.A31.communication.PullResponseDto;
import pt.tecnico.sirs.A31.communication.SendRequestDto;
import pt.tecnico.sirs.A31.communication.SendResponseDto;

import pt.tecnico.sirs.A31.backend.utils.JwtUtil;

@RestController
@RequestMapping("/api/message")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private JwtUtil jwtUtil = new JwtUtil();

    @PostMapping("/send")
    public ResponseEntity<SendResponseDto> sendMessage(@RequestBody SendRequestDto request) {
        SendResponseDto response;
        
        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterID())) {
            response = new SendResponseDto(SendResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            messageService.sendMessage(request.getMessage().getSender(), request.getMessage().getReceiver(), 
                                request.getMessage().getContent(), request.getMessage().getSignature(), request.getMessage().getTimestamp(), 
                                    request.getMessage().getSequenceNumber(), request.getMessage().getIv(), request.getMessage().getSymKeyEncrypted());
            response = new SendResponseDto(SendResponseDto.Status.OK, request.getNonce());
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new SendResponseDto(SendResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case WRONG_SEQUENCE_NUMBER:
                    response = new SendResponseDto(SendResponseDto.Status.WRONG_SEQUENCE_NUMBER, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new SendResponseDto(SendResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/send/group")
    public ResponseEntity<GroupSendResponseDto> sendGroupMessage(@RequestBody GroupSendRequestDto request) {
        GroupSendResponseDto response;

        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterId())) {
            response = new GroupSendResponseDto(GroupSendResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            messageService.sendGroupMessage(request.getMessage().getSender(), request.getMessage().getReceiver(), 
                                request.getMessage().getContent(), request.getMessage().getSignature(), request.getMessage().getTimestamp(), 
                                    request.getMessage().getSequenceNumber(), request.getMessage().getIv());
            response = new GroupSendResponseDto(GroupSendResponseDto.Status.OK, request.getNonce());
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new GroupSendResponseDto(GroupSendResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case GROUP_NOT_FOUND:
                    response = new GroupSendResponseDto(GroupSendResponseDto.Status.GROUP_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case WRONG_SEQUENCE_NUMBER:
                    response = new GroupSendResponseDto(GroupSendResponseDto.Status.WRONG_SEQUENCE_NUMBER, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new GroupSendResponseDto(GroupSendResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/pull")
    public ResponseEntity<PullResponseDto> pullMessages(@RequestBody PullRequestDto request) {
        PullResponseDto response;
        
        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getUsername())) {
            response = new PullResponseDto(PullResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            response = new PullResponseDto(PullResponseDto.Status.OK, request.getNonce());
            response.setMessages(messageService.pullMessages(request.getUsername()));
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new PullResponseDto(PullResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new PullResponseDto(PullResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }
}