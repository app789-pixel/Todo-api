package com.example.todo.entity;

import lombok.*;

import javax.persistence.*;
import java.util.*;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)   // Equality based only on fields explicitly annotated @EqualsAndHashCode.Include
@ToString(exclude = "tasks")                        // Exclude tasks list from toString to avoid triggering lazy loading / infinite loop
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;            // Username must be unique and non-null at DB level

    @Column(nullable = false)
    private String password;            // Password is stored as a BCrypt hash, never plain text

    // Roles are stored in a separate join table as strings (e.g. "ROLE_USER")
    // EAGER loading ensures roles are always available without an extra query
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    private Set<Role> roles = new HashSet<>();

    // One user can have many tasks
    // CascadeType.ALL: all persistence operations (save, delete, etc.) are propagated to tasks.
    // orphanRemoval: deleting the user also deletes their orphaned tasks.
    @OneToMany(mappedBy = "owner", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Task> tasks = new ArrayList<>();
}