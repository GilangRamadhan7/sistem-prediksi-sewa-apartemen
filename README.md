# Sistem Prediksi Keterlambatan Pembayaran Sewa Unit Apartemen
Decision Tree (C4.5) + MySQL | NetBeans 8.0.2 | JDK 8 | Java Swing

## Struktur Package (src/)
```
src/
├── main/
│   └── Main.java                titik masuk aplikasi (Main Class)
├── config/
│   ├── KoneksiDatabase.java     konfigurasi & pembuka koneksi MySQL (Connector 8.0.33 / 5.1.23)
│   └── Konstanta.java           konstanta atribut, label kelas, warna tema
├── model/
│   ├── Penyewa.java             entitas data penyewa
│   └── Node.java                simpul pohon keputusan
├── algorithm/
│   ├── DecisionTree.java        algoritma C4.5 (entropy, gain, gain ratio, prediksi, aturan)
│   └── EvaluasiModel.java       confusion matrix, akurasi, presisi, recall, F1
├── service/
│   └── ModelService.java        alur pelatihan (split data latih/uji) & evaluasi
├── dao/
│   └── PenyewaDAO.java          akses tabel penyewa di MySQL
├── util/
│   ├── CsvUtil.java             impor/ekspor CSV
│   ├── DataContoh.java          pembangkit data simulasi
│   └── Format.java              helper format angka/teks
└── view/
    ├── MainFrame.java           jendela utama (header, tab, status bar)
    ├── DataPanel.java           tab 1: data penyewa + CSV + MySQL
    ├── TrainPanel.java          tab 2: pelatihan & pohon keputusan
    ├── EvalPanel.java           tab 3: evaluasi model
    ├── PredictPanel.java        tab 4: prediksi penyewa baru
    ├── TreePanel.java           penggambar pohon keputusan
    ├── PenyewaDialog.java       dialog tambah/ubah penyewa
    └── KoneksiDialog.java       dialog pengaturan koneksi MySQL
```
Alur dependensi: `view` → `service` → `algorithm` → `model`; `view` → `dao` → `config`.

## Folder Lain
```
nbproject/   file project NetBeans 8.0.2
lib/         TARUH 2 file JAR MySQL di sini
sql/         skema database (opsional, dibuat otomatis oleh aplikasi)
data/        data_contoh.csv (100 baris)
docs/        ALGORITMA.md
```

## Langkah Pemasangan
1. Salin ke folder `lib/`:
   - `mysql-connector-j-8.0.33.jar`
   - `mysql-connector-java-5.1.23-bin.jar`
2. NetBeans: File > Open Project > pilih folder `SistemPrediksiSewa_Pro`.
3. Jika Libraries bertanda seru merah: klik kanan Libraries > Add JAR/Folder > pilih kedua JAR.
4. Pastikan Java Platform project = JDK 8, lalu Run (F6). Main class: `main.Main`.

## Memakai MySQL
1. Jalankan MySQL (XAMPP/Laragon/MySQL Server).
2. Tab **Data Penyewa** > **Koneksi MySQL...**, isi host, port, user, password, dan pilih driver:
   - Connector/Java 5.1.23: untuk MySQL 5.x
   - Connector/J 8.0.33: untuk MySQL 5.7 / 8.x
3. Database `db_sewa_apartemen` dan tabel `penyewa` dibuat otomatis.
4. **Simpan ke MySQL** (data lama di DB diganti) dan **Muat dari MySQL**.

## Alur Penggunaan
Data Penyewa > Pelatihan (Latih Model) > Evaluasi > Prediksi.

## Jika NetBeans tidak mau membuka project
Buat project baru: File > New Project > Java Application (JDK 8), hapus kelas bawaan, salin semua package
dari `src/` ke project tersebut, tambahkan kedua JAR lewat Libraries > Add JAR/Folder, atur Main Class `main.Main`.


## Pembagian Modul & Kolaborasi
- **Anggota 1:** Validasi input & utilitas format penyewa
- **Anggota 2:** Validasi input & ringkasan risiko pada `PredictPanel`
- **Anggota 3:** Ringkasan evaluasi model pada `EvalPanel` & dokumentasi proyek