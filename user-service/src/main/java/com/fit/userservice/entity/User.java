package com.fit.userservice.entity;

import com.fit.userservice.constant.UserLevel;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name="`user`")
public class User {
    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    UUID id;
    @Column(nullable=false, unique=true)
    String username;
    String password;

    @Column(name="full_name")
    String fullname;

    @Column(name = "avatar_url")
    String avatarurl;

    @Column(nullable=false,unique = true)
    String email;
    @Column(name="phone_number")
    String phoneNumber;
    @ColumnDefault("0")
    int points = 0;

    @Column(name = "date of birth")
    LocalDate dob;

    @CreationTimestamp
    LocalDateTime createdAt;

    @ManyToMany
    @Builder.Default
    Set<Role> roles = new HashSet<>();
    @UpdateTimestamp
    LocalDateTime updatedAt;

    @Enumerated(EnumType.STRING)
    private UserLevel userLevel;
}
