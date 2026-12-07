package service;

import java.util.List;

// Satu baris hasil laporan. sel berisi teks per kolom, nilai dipakai untuk menghitung total.
public record BarisLaporan(List<String> sel, long nilai) {}
