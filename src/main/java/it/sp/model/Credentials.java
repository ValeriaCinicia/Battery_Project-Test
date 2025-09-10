package it.sp.model;

import java.util.Objects;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Credentials {

    public static final String USER = "USER";
    public static final String ADMIN = "ADMIN";    

    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @NotBlank(message = "username must not be blank")
    @Column(nullable = false, unique = true)
    private String username;

    @NotBlank(message = "password must not be blank")
    @Column(nullable = false)
    private String password;
    
    @Column(nullable = false)
    private String role;

    @OneToOne(fetch = FetchType.EAGER /*, cascade = CascadeType.PERSIST*/)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public Credentials() {}

    // Getter & Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    // equals & hashCode basati solo su id (corretti per JPA)
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Credentials other = (Credentials) obj;
        return Objects.equals(id, other.id);
    }
}
