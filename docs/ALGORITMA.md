# Algoritma Decision Tree (C4.5)

1. **Entropy**: Entropy(S) = -p1·log2(p1) - p2·log2(p2)
2. **Information Gain**: Gain(S,A) = Entropy(S) - Σ (|Sv|/|S|)·Entropy(Sv)
3. **Split Info**: SplitInfo = -Σ (|Sv|/|S|)·log2(|Sv|/|S|)
4. **Gain Ratio**: GainRatio = Gain / SplitInfo
5. Atribut dengan Gain Ratio tertinggi (Gain > 0) menjadi simpul pemecah.
   - Kategorikal: satu cabang per nilai.
   - Numerik: dua cabang (≤ ambang, > ambang); ambang = titik tengah dua nilai berurutan terbaik.
6. Rekursi berhenti jika: data murni (entropy = 0), kedalaman maksimum tercapai,
   sampel < minimum, atau tidak ada atribut dengan gain berarti.
7. Daun diberi label mayoritas kelas.

## Atribut
| Atribut | Tipe | Nilai |
|---|---|---|
| Tipe Unit | Kategorikal | Studio, 1/2/3 Kamar |
| Pekerjaan | Kategorikal | Karyawan Tetap, Karyawan Kontrak, Wiraswasta |
| Metode Bayar | Kategorikal | Auto-debit, Transfer, Tunai |
| Lama Tinggal (bln) | Numerik | |
| Rasio Sewa/Penghasilan (%) | Numerik | |
| Riwayat Terlambat (x/12 bln) | Numerik | |
| **Status Pembayaran (label)** | Kelas | Terlambat / Tepat Waktu |
