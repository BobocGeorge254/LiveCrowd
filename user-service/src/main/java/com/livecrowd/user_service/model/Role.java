package com.livecrowd.user_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "roles")
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String name;

    public static final String ADMIN = "ADMIN";
    public static final String DOCTOR = "DOCTOR";
    public static final String VOLUNTEER = "VOLUNTEER";
    public static final String ORGANIZER = "ORGANIZER";
    public static final String PARTICIPANT = "PARTICIPANT";
    public static final String MODERATOR = "MODERATOR";
}
