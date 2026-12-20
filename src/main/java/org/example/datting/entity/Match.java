package org.example.datting.entity;

import jakarta.persistence.*;

@Entity
@Table( name = "matches", uniqueConstraints = {
        @UniqueConstraint(
                name = "uk_match_users",
                columnNames = {"user_one_id", "user_two_id"}
}
))
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_one_Id", nullable = false)
    private Long userOneId;

    @Column(name = "user_two_Id", nullable = false)
    private Long userTwoId;

}
