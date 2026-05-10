package com.bnsp.penjualan.repository;

import com.bnsp.penjualan.entity.Konsumen;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KonsumenRepository extends JpaRepository<Konsumen, Long> {
    boolean existsByEmail(String email);
    boolean existsByTelepon(String telepon);
}
