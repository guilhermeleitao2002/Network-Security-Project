package pt.tecnico.sirs.A31.backend.domain;

import java.time.Instant;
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
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.MapKeyJoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;


@Entity
@Table(name = "app_users")
public class User extends ReceivingEntity {

    @Id
    private String istid;

    private String pub_key;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private Session session;

    @ManyToMany
    @JoinTable(
        name = "user_groups",
        joinColumns = @JoinColumn(name = "istid"),
        inverseJoinColumns = @JoinColumn(name = "group_name")
    )
    private Set<Group> current_groups = new HashSet<>();

    @ManyToMany
    @JoinTable(
        name = "all_user_groups",
        joinColumns = @JoinColumn(name = "istid"),
        inverseJoinColumns = @JoinColumn(name = "group_name")
    )
    private Set<Group> all_groups = new HashSet<>();

    @OneToMany(mappedBy = "receiver")
    private List<Message> received_messages = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "sequence_numbers",
        joinColumns = @JoinColumn(name = "istid"))
    @MapKeyJoinColumn(name = "user_id")
    @Column(name = "sequence_number_users")
    private Map<User, Integer> sequence_numbers_users = new HashMap<>();

    @ElementCollection
    @CollectionTable(name = "sequence_numbers_groups",
        joinColumns = @JoinColumn(name = "id"))
    @MapKeyJoinColumn(name = "group_id")
    @Column(name = "sequence_number_groups")
    private Map<Group, Integer> sequence_numbers_groups = new HashMap<>();

    @Column(name = "last_time_pulled")
    private Instant last_time_pulled;

    public User() {
    }

    public User(String istid, String pub_key) {
        this.istid = istid;
        this.pub_key = pub_key;
        this.last_time_pulled = Instant.now();
    }

    // Getters and Setters
    public String getIstId() {
        return istid;
    }

    public void setIstid(String istid) {
        this.istid = istid;
    }

    public String getPublicKey() {
        return pub_key;
    }

    public void setPublicKey(String pub_key) {
        this.pub_key = pub_key;
    }

    public Session getSession() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public Set<Group> getCurrentGroups() {
        return new HashSet<>(current_groups);
    }

    public void addCurrentGroup(Group group) {
        this.current_groups.add(group);
    }

    public void removeCurrentGroup(Group group) {
        this.current_groups.remove(group);
    }

    public Set<Group> getAllGroups() {
        return new HashSet<>(all_groups);
    }

    public void addAllGroup(Group group) {
        this.all_groups.add(group);
    }

    public void removeAllGroup(Group group) {
        this.all_groups.remove(group);
    }

    public List<Message> getReceived_messages() {
        return received_messages;
    }

    public void addReceivedMessage(Message message) {
        this.received_messages.add(message);
    }

    public void removeReceivedMessage(Message message) {
        this.received_messages.remove(message);
    }

    public Map<User, Integer> getSequenceNumbersUsers() {
        return sequence_numbers_users;
    }

    public void addSequenceNumbersUsers(User user, Integer sequence_number) {
        this.sequence_numbers_users.put(user, sequence_number);
    }

    public List<Message> pull() {
        List<Message> messages = new ArrayList<>();
        for (Group group : this.all_groups) {
            messages.addAll(group.getLastReceivedMessagesByUser(this));
        }
        for (Message message : received_messages) {
            if (message.getTimestamp().isAfter(this.last_time_pulled)) {
                messages.add(message);
            }
        }
        System.out.println("DEBUG: Pulled messages: " + messages.size());
        this.last_time_pulled = Instant.now();
        return messages;
    }

    public Integer getSequenceNumberUser(User user) {
        if (!sequence_numbers_users.containsKey(user)) {
            sequence_numbers_users.put(user, 0);
        }
        return sequence_numbers_users.get(user);
    }

    public Integer getSequenceNumberGroup(Group group) {
        if (!sequence_numbers_groups.containsKey(group)) {
            sequence_numbers_groups.put(group, 0);
        }
        return sequence_numbers_groups.get(group);
    }

    public void receiveMessage(Message message) {
        addReceivedMessage(message);
    }

    public void incSequenceNumberUser(User user) {
        Integer sequence_number = sequence_numbers_users.get(user);
        sequence_numbers_users.put(user, sequence_number + 1);
    }

    public void incSequenceNumberGroup(Group group) {
        Integer sequence_number = sequence_numbers_groups.get(group);
        sequence_numbers_groups.put(group, sequence_number + 1);
    }
 
    public Instant getLastTimePulled() {
        return this.last_time_pulled;
    }
}
