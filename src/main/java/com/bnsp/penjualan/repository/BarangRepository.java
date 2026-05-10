package com.bnsp.penjualan.repository;

import com.bnsp.penjualan.entity.Barang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BarangRepository extends JpaRepository<Barang, Long> {
    boolean existsByDistributorId(Long distributorId);
}
