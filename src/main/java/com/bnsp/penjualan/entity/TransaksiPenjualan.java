package com.bnsp.penjualan.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transaksi_penjualan")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransaksiPenjualan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime tanggal = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "konsumen_id")
    private Konsumen konsumen;

    @ManyToOne
    @JoinColumn(name = "barang_id")
    private Barang barang;

    @Column(nullable = false)
    private Integer jumlah;

    @Column(name = "total_harga", nullable = false)
    private BigDecimal totalHarga;
}
