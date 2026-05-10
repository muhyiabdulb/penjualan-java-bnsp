package com.bnsp.penjualan.service;

import com.bnsp.penjualan.entity.*;
import com.bnsp.penjualan.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalesService {

    private final KonsumenRepository konsumenRepository;
    private final DistributorRepository distributorRepository;
    private final BarangRepository barangRepository;
    private final TransaksiPenjualanRepository transaksiRepository;

    // Konsumen CRUD
    public List<Konsumen> getAllKonsumen() { return konsumenRepository.findAll(); }
    public Konsumen saveKonsumen(Konsumen k) { return konsumenRepository.save(k); }
    public boolean existsByEmail(String email) { return konsumenRepository.existsByEmail(email); }
    public boolean existsByTelepon(String telepon) { return konsumenRepository.existsByTelepon(telepon); }
    public void deleteKonsumen(Long id) { konsumenRepository.deleteById(id); }
    public Konsumen getKonsumenById(Long id) { return konsumenRepository.findById(id).orElse(null); }

    // Distributor CRUD
    public List<Distributor> getAllDistributor() { return distributorRepository.findAll(); }
    public Distributor saveDistributor(Distributor d) { return distributorRepository.save(d); }
    public void deleteDistributor(Long id) { distributorRepository.deleteById(id); }
    public Distributor getDistributorById(Long id) { return distributorRepository.findById(id).orElse(null); }

    // Barang CRUD
    public List<Barang> getAllBarang() { return barangRepository.findAll(); }
    public Barang saveBarang(Barang b) { return barangRepository.save(b); }
    public void deleteBarang(Long id) { barangRepository.deleteById(id); }
    public Barang getBarangById(Long id) { return barangRepository.findById(id).orElse(null); }

    // Transaksi CRUD
    public List<TransaksiPenjualan> getAllTransaksi() { return transaksiRepository.findAll(); }
    
    @Transactional
    public TransaksiPenjualan saveTransaksi(TransaksiPenjualan t) {
        Barang b = barangRepository.findById(t.getBarang().getId()).orElseThrow();
        t.setTotalHarga(b.getHarga().multiply(new BigDecimal(t.getJumlah())));
        b.setStok(b.getStok() - t.getJumlah());
        barangRepository.save(b);
        return transaksiRepository.save(t);
    }
    
    public void deleteTransaksi(Long id) { transaksiRepository.deleteById(id); }
    public boolean isKonsumenInTransaksi(Long konsumenId) {
        return transaksiRepository.existsByKonsumenId(konsumenId);
    }
    public boolean isDistributorInBarang(Long distributorId) {
        return barangRepository.existsByDistributorId(distributorId);
    }
    public boolean isBarangInTransaksi(Long barangId) {
        return transaksiRepository.existsByBarangId(barangId);
    }
}