package com.example.entity;
import jakarta.persistence.*;
import org.springframework.data.redis.core.RedisHash;

@Entity
public class Teacher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String designation;
    @Column(name = "user_id", nullable = false)
    private Long userId;
//    @OneToOne(cascade = CascadeType.ALL)
//    @JoinColumn(name = "user_id")
//    private User user;


    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDesignation() {return designation;}
    public void setDesignation(String designation) {this.designation = designation;}

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
    //    public User getUser() { return user; }
//    public void setUser(User user) { this.user = user; }
}
