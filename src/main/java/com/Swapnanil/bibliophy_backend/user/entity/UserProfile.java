package com.Swapnanil.bibliophy_backend.user.entity;


import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            unique = true
    )
    private User user;

    @Size(max = 100)
    @Column(length = 100)
    private String displayName;

    @Size(max = 500)
    @Column(length = 500)
    private String bio;

    @Column(length = 500)
    private String profilePictureUrl;

    @Column(length = 100)
    private String location;

    public void setUser(User user) {
        this.user = user;

        if (user != null) {
            user.setProfile(this);
        }
    }
}
