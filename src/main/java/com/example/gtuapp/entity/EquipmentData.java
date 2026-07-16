package com.example.gtuapp.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "equipment_data")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime timestamp;
    private String fileName;

    @Column(columnDefinition = "TEXT")
    private String parameters;
}