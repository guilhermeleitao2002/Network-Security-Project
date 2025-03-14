package pt.tecnico.sirs.A31.backend.api;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import pt.tecnico.sirs.A31.backend.service.GroupService;
import pt.tecnico.sirs.A31.backend.service.ServiceException;
import pt.tecnico.sirs.A31.backend.utils.JwtUtil;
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
import pt.tecnico.sirs.A31.communication.GroupUpdateKeyRequestDto;
import pt.tecnico.sirs.A31.communication.GroupUpdateKeyResponseDto;

@RestController
@RequestMapping("/api/group")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @Autowired
    private JwtUtil jwtUtil = new JwtUtil();

    @PostMapping("/create")
    public ResponseEntity<GroupCreateResponseDto> createGroup(@RequestBody GroupCreateRequestDto request) {
        GroupCreateResponseDto response;

        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterID())) {
            response = new GroupCreateResponseDto(GroupCreateResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            groupService.createGroup(request.getRequesterID(), request.getGroupId(), request.getMembers());
            List<String> currentMembers = groupService.getCurrentMembers(request.getRequesterID(), request.getGroupId());
            response = new GroupCreateResponseDto(GroupCreateResponseDto.Status.OK, request.getNonce());
            response.setCurrentMembers(currentMembers);
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new GroupCreateResponseDto(GroupCreateResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case GROUP_ALREADY_EXISTS:
                    response = new GroupCreateResponseDto(GroupCreateResponseDto.Status.GROUP_ALREADY_EXISTS, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new GroupCreateResponseDto(GroupCreateResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/member/add")
    public ResponseEntity<GroupAddResponseDto> addUserToGroup(@RequestBody GroupAddRequestDto request) {
        GroupAddResponseDto response;
        
        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterID())) {
            response = new GroupAddResponseDto(GroupAddResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            System.out.println("REQUESTER ID: " + request.getRequesterID());
            System.out.println("GROUP NAME: " + request.getGroupID());
            System.out.println("USER ID TO ADD: " + request.getUserID());
            groupService.addUserToGroup(request.getRequesterID(), request.getGroupID(), request.getUserID());
            List<String> currentMembers = groupService.getCurrentMembers(request.getRequesterID(), request.getGroupID());
            response = new GroupAddResponseDto(GroupAddResponseDto.Status.OK, request.getNonce());
            response.setCurrentMembers(currentMembers);
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new GroupAddResponseDto(GroupAddResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case GROUP_NOT_FOUND:
                    response = new GroupAddResponseDto(GroupAddResponseDto.Status.GROUP_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case USER_DOES_NOT_BELONG_TO_GROUP:
                    response = new GroupAddResponseDto(GroupAddResponseDto.Status.USER_DOES_NOT_BELONG_TO_GROUP, request.getNonce());
                    return ResponseEntity.ok(response);
                case USER_ALREADY_BELONGS_TO_GROUP:
                    response = new GroupAddResponseDto(GroupAddResponseDto.Status.USER_ALREADY_BELONGS_TO_GROUP, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new GroupAddResponseDto(GroupAddResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/member/remove")
    public ResponseEntity<GroupRemoveResponseDto> removeUserFromGroup(@RequestBody GroupRemoveRequestDto request) {
        GroupRemoveResponseDto response;

        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterID())) {
            response = new GroupRemoveResponseDto(GroupRemoveResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            System.out.println("REQUESTER ID: " + request.getRequesterID());
            System.out.println("GROUP NAME: " + request.getGroupID());
            System.out.println("USER ID TO REMOVE: " + request.getUserID());
            groupService.removeUserFromGroup(request.getRequesterID(), request.getGroupID(), request.getUserID());
            response = new GroupRemoveResponseDto(GroupRemoveResponseDto.Status.OK, request.getNonce());
            if (!request.getRequesterID().equals(request.getUserID())) {
                List<String> currentMembers = groupService.getCurrentMembers(request.getRequesterID(), request.getGroupID());
                response.setCurrentMembers(currentMembers);
            }
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new GroupRemoveResponseDto(GroupRemoveResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case GROUP_NOT_FOUND:
                    response = new GroupRemoveResponseDto(GroupRemoveResponseDto.Status.GROUP_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case USER_DOES_NOT_BELONG_TO_GROUP:
                    System.out.println("Remove user: User does not belong to group");
                    response = new GroupRemoveResponseDto(GroupRemoveResponseDto.Status.USER_DOES_NOT_BELONG_TO_GROUP, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new GroupRemoveResponseDto(GroupRemoveResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/updateKey")
    public ResponseEntity<GroupUpdateKeyResponseDto> updateGroupKey(@RequestBody GroupUpdateKeyRequestDto request) {
        GroupUpdateKeyResponseDto response;

        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterId())) {
            response = new GroupUpdateKeyResponseDto(GroupUpdateKeyResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            groupService.updateGroupKey(request.getRequesterId(), request.getGroupId(), request.getEncryptedKeys());
            response = new GroupUpdateKeyResponseDto(GroupUpdateKeyResponseDto.Status.OK, request.getNonce());
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new GroupUpdateKeyResponseDto(GroupUpdateKeyResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case GROUP_NOT_FOUND:
                    response = new GroupUpdateKeyResponseDto(GroupUpdateKeyResponseDto.Status.GROUP_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case USER_DOES_NOT_BELONG_TO_GROUP:
                    response = new GroupUpdateKeyResponseDto(GroupUpdateKeyResponseDto.Status.USER_DOES_NOT_BELONG_TO_GROUP, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new GroupUpdateKeyResponseDto(GroupUpdateKeyResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/getKey")
    public ResponseEntity<GroupGetKeyResponseDto> getGroupKey(@RequestBody GroupGetKeyRequestDto request) {
        GroupGetKeyResponseDto response;

        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterId())) {
            response = new GroupGetKeyResponseDto(GroupGetKeyResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            String key = groupService.getGroupKey(request.getRequesterId(), request.getGroupId());
            response = new GroupGetKeyResponseDto(GroupGetKeyResponseDto.Status.OK, request.getNonce());
            response.setEncryptedKey(key);
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new GroupGetKeyResponseDto(GroupGetKeyResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case GROUP_NOT_FOUND:
                    response = new GroupGetKeyResponseDto(GroupGetKeyResponseDto.Status.GROUP_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case USER_DOES_NOT_BELONG_TO_GROUP:
                    response = new GroupGetKeyResponseDto(GroupGetKeyResponseDto.Status.USER_DOES_NOT_BELONG_TO_GROUP, request.getNonce());
                    return ResponseEntity.ok(response);
                case GROUP_HAS_NO_KEY:
                    response = new GroupGetKeyResponseDto(GroupGetKeyResponseDto.Status.GROUP_HAS_NO_KEY, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new GroupGetKeyResponseDto(GroupGetKeyResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }

    @PostMapping("/member/list")
    public ResponseEntity<GroupMembersResponseDto> getGroupMembersPublicKeys(@RequestBody GroupMembersRequestDto request) {
        GroupMembersResponseDto response;

        // Validate token
        if (!jwtUtil.validateToken(request.getToken(), request.getRequesterId())) {
            response = new GroupMembersResponseDto(GroupMembersResponseDto.Status.AUTHENTICATION_FAILED, request.getNonce());
            return ResponseEntity.ok(response);
        }

        try {
            List<String> currentMembers = groupService.getCurrentMembers(request.getRequesterId(), request.getGroupId());
            response = new GroupMembersResponseDto(GroupMembersResponseDto.Status.OK, request.getNonce());
            response.setMembers(currentMembers);
        } catch (ServiceException e) {
            switch (e.getCode()) {
                case USER_NOT_FOUND:
                    response = new GroupMembersResponseDto(GroupMembersResponseDto.Status.USER_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case GROUP_NOT_FOUND:
                    response = new GroupMembersResponseDto(GroupMembersResponseDto.Status.GROUP_NOT_FOUND, request.getNonce());
                    return ResponseEntity.ok(response);
                case USER_DOES_NOT_BELONG_TO_GROUP:
                    response = new GroupMembersResponseDto(GroupMembersResponseDto.Status.USER_DOES_NOT_BELONG_TO_GROUP, request.getNonce());
                    return ResponseEntity.ok(response);
                default:
                    response = new GroupMembersResponseDto(GroupMembersResponseDto.Status.ERROR, request.getNonce());
                    return ResponseEntity.ok(response);
            }
        }

        return ResponseEntity.ok(response);
    }
}