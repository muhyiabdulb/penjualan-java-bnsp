package com.bnsp.penjualan.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "barang")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Barang {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nama_barang", nullable = false)
    private String namaBarang;

    private String kategori;
    
    @Column(nullable = false)
    private BigDecimal harga;

    @Column(nullable = false)
    private Integer stok;

    @ManyToOne
    @JoinColumn(name = "distributor_id")
    private Distributor distributor;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Override
    public String toString() {
        return namaBarang + " (" + harga + ")";
    }
}
