package pt.tecnico.sirs.A31.backend.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.MapKeyJoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "chat_group")
public class Group extends ReceivingEntity {
    @Id
    private String id;

    @OneToOne(cascade=CascadeType.ALL)
    @JoinColumn(name = "current_key_id")
    private GroupKey current_key;

    @ManyToMany(mappedBy = "current_groups", cascade = CascadeType.ALL)
    private Set<User> current_users = new HashSet<>();

    @ManyToMany(mappedBy = "all_groups", cascade = CascadeType.ALL)
    private Set<User> all_users = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "received_messages",
        joinColumns = @JoinColumn(name = "group_name"))
    @MapKeyColumn(name = "message_number")
    @Column(name = "message_id")
    private Map<Integer, Message> received_messages = new HashMap<>();
    
    @OneToMany(cascade=CascadeType.ALL)
    @JoinColumn(name = "group_name")
    @MapKeyColumn(name = "message_number")
    private Map<Integer, GroupKey> message_keys = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "allowed_messages",
        joinColumns = @JoinColumn(name = "group_name"))
    @MapKeyJoinColumn(name = "user_id")
    @Column(name = "allowed_count")
    private Map<User, List<Integer>> allowed_messsages = new HashMap<>();

    private Integer message_counter = 0;

    // Default constructor
    public Group() {}

    // Parameterized constructor
    public Group(String id) {
        this.id = id;
    }

    // Getters and setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public GroupKey getCurrentKey() {
        return current_key;
    }

    public void setCurrentKey(GroupKey current_key) {
        this.current_key = current_key;
    }

    public Set<User> getCurrentUsers() {
        return this.current_users;
    }

    public void addUser(User user) {
        System.out.println("DEBUG: Adding user to group: ");
        //print all current users
        for (User currentUser : this.current_users) {
            System.out.println("DEBUG: Current user: " + currentUser.getIstId());
        }
        user.addCurrentGroup(this);
        user.addAllGroup(this);
        if (!this.all_users.contains(user)) {
            this.all_users.add(user);
        }
        this.current_users.add(user);
        if (!allowed_messsages.containsKey(user)) {
            allowed_messsages.put(user, new ArrayList<>());
        }
    }

    public void addUsers(List<User> users) {
        this.current_users.addAll(users);
        for (User user : users) {
            user.addCurrentGroup(this);
            user.addAllGroup(this);
            if (!this.all_users.contains(user)) {
                this.all_users.add(user);
            }
        }
        for (User user : users) {
            if (!allowed_messsages.containsKey(user)) {
                allowed_messsages.put(user, new ArrayList<>());
            }
        }
    }

    public void removeUser(User user) {
        System.out.println("DEBUG: Remove user to group: ");
        //print all current users
        for (User currentUser : this.current_users) {
            System.out.println("DEBUG: Current user: " + currentUser.getIstId());
        }
        this.current_users.remove(user);
        user.removeCurrentGroup(this);
    }

    public void receiveMessage (Message message) {
        int n_message = message_counter;
        received_messages.put(n_message, message);
        this.message_counter++;
        System.out.println("DEBUG: Received Message number: " + n_message);
        for (User currentUser: this.current_users) {
            this.allowed_messsages.get(currentUser).add(n_message);
        }
        System.out.println("DEBUG: Message number: " + n_message);
        System.out.println("DEBUG: Current key: " + this.current_key);
        if (this.current_key == null) {
            System.out.println(",,,,,,,,,,,,,,,,DEBUG: Current key is null,,,,,,,,,,,,,,,,");
        }
        this.message_keys.put(n_message, getGroupKeyCopy());
    }

    public List<Message> getReceivedMessagesByUser(User user) {
        List<Message> messages = new ArrayList<>();
        List<Integer> user_allowed_messsages = this.allowed_messsages.get(user);
        for (Integer message_number : user_allowed_messsages) {
            Message message = received_messages.get(message_number);
            GroupKey key = message_keys.get(message_number);
            String encrypted_key = key.getKey(user);
            message.setSymKeyEncrypted(encrypted_key);
        }
        return messages;
    }

    public List<Message> getLastReceivedMessagesByUser(User user) {
        List<Message> messages = new ArrayList<>();
        List<Integer> user_allowed_messsages = this.allowed_messsages.get(user);
        for (Integer message_number : user_allowed_messsages) {
            System.out.println("ALLOWED Message number: " + message_number);
            Message message = received_messages.get(message_number);
            if (message.getTimestamp().isAfter(user.getLastTimePulled())) {
                System.out.println("DEBUG: Message Number: " + message_number);
                GroupKey key = this.message_keys.get(message_number);
                String encrypted_key = key.getKey(user);
                message.setSymKeyEncrypted(encrypted_key);
                messages.add(message);
            }
        }
        return messages;
    }

    public void updateKey(Map<User, String> new_keys) {
        GroupKey new_key = new GroupKey();
        new_key.setGroup(this);
        for (Map.Entry<User, String> entry : new_keys.entrySet()) {
            new_key.addKey(entry.getKey(), entry.getValue());
        }
        this.current_key = new_key;
    }

    public GroupKey getGroupKeyCopy () {
        GroupKey new_key = new GroupKey();
        new_key.setGroup(this);
        for (Map.Entry<User, String> entry : this.current_key.getKeys().entrySet()) {
            new_key.addKey(entry.getKey(), entry.getValue());
        }
        return new_key;
    }

    public GroupKey getMessageKeys(Integer message) {
        return this.message_keys.get(message);
    }

    public void addMessageKey(GroupKey key) {
        this.message_keys.put(message_counter, key);
    }

    public String getCurrentKeyByUser(User user) {
        if (this.current_key == null) {
            return null;
        }
        return this.current_key.getKey(user);
    }

    public void removeCurrentKey() {
        this.current_key = null;
    }
}