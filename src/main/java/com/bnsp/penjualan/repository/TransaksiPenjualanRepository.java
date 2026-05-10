package com.bnsp.penjualan.repository;

import com.bnsp.penjualan.entity.TransaksiPenjualan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransaksiPenjualanRepository extends JpaRepository<TransaksiPenjualan, Long> {
    boolean existsByKonsumenId(Long konsumenId);
    boolean existsByBarangId(Long barangId);
}
