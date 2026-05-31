package com.espe.espe_plus.persistence.repository;

import com.espe.espe_plus.persistence.entity.HardwareEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HardwareRepository extends JpaRepository<HardwareEntity, Long> {
}
