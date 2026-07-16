package com.example.gtuapp.repository;

import com.example.gtuapp.entity.EquipmentData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EquipmentDataRepository extends JpaRepository<EquipmentData, Long> {
    List<EquipmentData> findAllByOrderByTimestampDesc();
}