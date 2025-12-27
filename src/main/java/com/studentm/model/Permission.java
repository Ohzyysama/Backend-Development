package com.studentm.model;

import lombok.Data;
import jakarta.persistence.*;

@Entity
@Table(name = "permissions")
@Data
public class Permission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    private String description;

    @Column(name = "method")
    private String httpMethod;

    @Column(name = "url_pattern")
    private String urlPattern;
}
