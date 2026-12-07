package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Denda dihitung per hari terlambat. Tepat waktu atau lebih awal berarti tanpa denda.
public class DendaHarian implements PerhitunganDenda {
    @Override
    public long hitung(LocalDate jatuhTempo, LocalDate tanggalKembali) {
        long hariTerlambat = Math.max(0, ChronoUnit.DAYS.between(jatuhTempo, tanggalKembali));
        return hariTerlambat * DetailPeminjaman.DENDA_PER_HARI;
    }
}
