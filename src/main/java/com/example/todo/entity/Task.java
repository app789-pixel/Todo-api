package com.example.todo.entity;

import lombok.*;

import javax.persistence.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "owner")    // Exclude owner from toString to avoid circular reference with User.tasks
public class Task {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private boolean done;   // false by default; only admins are allowed to set this to true (enforced in TaskService)

    // Many tasks can belong to one user.
    // LAZY loading: the owner User object is only fetched from the DB when explicitly accessed.
    @ManyToOne(fetch = FetchType.LAZY)
    private User owner;
}