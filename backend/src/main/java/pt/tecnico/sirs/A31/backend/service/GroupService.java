package pt.tecnico.sirs.A31.backend.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pt.tecnico.sirs.A31.backend.domain.Group;
import pt.tecnico.sirs.A31.backend.domain.User;
import pt.tecnico.sirs.A31.backend.repository.GroupRepository;
import pt.tecnico.sirs.A31.backend.repository.UserRepository;





@Service
public class GroupService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupRepository groupRepository;

    public void createGroup(String requester, String groupName, List<String> members) {
        User requesterUser = userRepository.findByIstid(requester).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        if (groupRepository.existsById(groupName)) {
            throw new ServiceException(ServiceException.Code.GROUP_ALREADY_EXISTS, "Group already exists");
        }

        List<User> users = new ArrayList<>();
        for (String member : members) {
            User user = userRepository.findByIstid(member).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
            users.add(user);
        }
        Group group = new Group(groupName);
        group.addUser(requesterUser);
        group.addUsers(users);

        groupRepository.save(group);
    }

    public void addUserToGroup(String requesterId, String groupName, String username) {
        User requester = userRepository.findByIstid(requesterId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        Group group = groupRepository.findById(groupName).orElseThrow(() -> new ServiceException(ServiceException.Code.GROUP_NOT_FOUND, "Group not found"));
        if (!group.getCurrentUsers().contains(requester)) {
            throw new ServiceException(ServiceException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User not in group");
        }
        if (group.getCurrentUsers().stream().anyMatch(user -> user.getIstId().equals(username))) {
            throw new ServiceException(ServiceException.Code.USER_ALREADY_BELONGS_TO_GROUP, "User already in group");
        }
        User user = userRepository.findByIstid(username).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        group.addUser(user);
        groupRepository.save(group);
    }

    public void removeUserFromGroup(String requesterId, String groupName, String username) {
        Group group = groupRepository.findById(groupName).orElseThrow(() -> new ServiceException(ServiceException.Code.GROUP_NOT_FOUND, "Group not found"));
        //print all current users
        for (User currentUser : group.getCurrentUsers()) {
            System.out.println("DEBUG: Current user: " + currentUser.getIstId());
        }
        User requester = userRepository.findByIstid(requesterId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        System.out.println("Requester: " + requester.getIstId());
        if (!group.getCurrentUsers().contains(requester)) {
            System.out.println("Requester not in group");
            throw new ServiceException(ServiceException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User not in group");
        }
        User user = userRepository.findByIstid(username).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        if (!group.getCurrentUsers().contains(user)) {
            System.out.println("User not in group");
            throw new ServiceException(ServiceException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User not in group");
        }
        group.removeUser(user);

        if (requesterId.equals(username)) {
            group.removeCurrentKey();
        } 

        groupRepository.save(group);
    }

    public void updateGroupKey(String requesterId, String groupName, Map<String, String> keys) {
        User requester = userRepository.findByIstid(requesterId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        Group group = groupRepository.findById(groupName).orElseThrow(() -> new ServiceException(ServiceException.Code.GROUP_NOT_FOUND, "Group not found"));    
        if (!group.getCurrentUsers().contains(requester)) {
            System.out.println("UpdateKey: Requester not in group");
            throw new ServiceException(ServiceException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User not in group");
        } else {
            Map<User, String> newKeys = new HashMap<>();
            for (Map.Entry<String, String> entry : keys.entrySet()) {
                User user = userRepository.findByIstid(entry.getKey()).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
                newKeys.put(user, entry.getValue());
            }
            group.updateKey(newKeys);
        }
        //groupKeyRepository.save(group.getCurrentKey());
        groupRepository.save(group);
    }

    public String getGroupKey(String requesterId, String groupName) {
        User requester = userRepository.findByIstid(requesterId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        Group group = groupRepository.findById(groupName).orElseThrow(() -> new ServiceException(ServiceException.Code.GROUP_NOT_FOUND, "Group not found"));
        if (!group.getCurrentUsers().contains(requester)) {
            throw new ServiceException(ServiceException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User not in group");
        } else {
            if (group.getCurrentKeyByUser(requester) == null) {
                throw new ServiceException(ServiceException.Code.GROUP_HAS_NO_KEY, "User does not have key");
            }
            return group.getCurrentKeyByUser(requester);
        }
    }

    public Map<String, String> getMembersPublicKeys(String requesterId, String groupName) {
        User requester = userRepository.findByIstid(requesterId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        Group group = groupRepository.findById(groupName).orElseThrow(() -> new ServiceException(ServiceException.Code.GROUP_NOT_FOUND, "Group not found"));
        if (!group.getCurrentUsers().contains(requester)) {
            throw new ServiceException(ServiceException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User not in group");
        } else {
            Map<String, String> publicKeys = new HashMap<>();
            for (User user : group.getCurrentUsers()) {
                publicKeys.put(user.getIstId(), user.getPublicKey());
            }
            return publicKeys;
        }
    }

    public List<String> getCurrentMembers(String requesterId, String groupName) {
        User requester = userRepository.findByIstid(requesterId).orElseThrow(() -> new ServiceException(ServiceException.Code.USER_NOT_FOUND, "User not found"));
        Group group = groupRepository.findById(groupName).orElseThrow(() -> new ServiceException(ServiceException.Code.GROUP_NOT_FOUND, "Group not found"));
        if (!group.getCurrentUsers().contains(requester)) {
            throw new ServiceException(ServiceException.Code.USER_DOES_NOT_BELONG_TO_GROUP, "User not in group");
        } else {
            List<String> members = new ArrayList<>();
            for (User user : group.getCurrentUsers()) {
                members.add(user.getIstId());
            }
            return members;
        }
    }
}
