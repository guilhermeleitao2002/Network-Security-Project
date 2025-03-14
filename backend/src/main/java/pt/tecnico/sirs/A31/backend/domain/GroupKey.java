package pt.tecnico.sirs.A31.backend.domain;

import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapKeyJoinColumn;

@Entity
public class GroupKey {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "group_name", insertable = false, updatable = false)
    private Group group;

    @ElementCollection
    @CollectionTable(name = "encrypted_keys",
        joinColumns = @JoinColumn(name = "group_key_id"))
    @MapKeyJoinColumn(name = "user_id")
    @Column(name = "encrypted_key") 
    private Map<User, String> encrypted_keys = new HashMap<>();

    public GroupKey() {}

    public void addKey(User user, String key) {
        System.out.println("DEBUG: Adding key to group User: " + user.getIstId());
        encrypted_keys.put(user, key);
    }

    public void removeKey(User user) {
        encrypted_keys.remove(user);
    }

    public String getKey(User user) {
        return encrypted_keys.get(user);
    }

    public Map<User, String> getKeys() {
        return encrypted_keys;
    }

    public void setGroup(Group group) {
        this.group = group;
    }
}
