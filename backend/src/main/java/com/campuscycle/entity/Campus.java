package com.campuscycle.entity;

import lombok.Data;

import jakarta.persistence.*;

/**
 * 校区实体类
 */
@Data
@Entity
@Table(name = "campus")
public class Campus {
    
    /**
     * 校区ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    /**
     * 校区名称
     */
    @Column(name = "name", nullable = false, length = 50)
    private String name;
    
    /**
     * 校区描述
     */
    @Column(name = "description", length = 200)
    private String description;
}
