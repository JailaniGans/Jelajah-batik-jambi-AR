# Jelajah Batik Jambi

Aplikasi Android berbasis **Augmented Reality** untuk mengenal, menjelajah, dan belajar tentang budaya batik Jambi.

Pengguna mengarahkan kamera ke foto motif batik, lalu aplikasi **mendeteksi motif tersebut secara langsung**, menampilkan **model 3D** di atasnya, membuka **informasi motif**, dan menawarkan **kuis** singkat. Setiap motif yang berhasil dipindai otomatis tercatat sebagai **"ditemukan"** dan terbuka di menu Koleksi.

> **Status konten:** aplikasi membawa **6 motif batik Jambi bawaan** di `assets/data/batik.json` — Angso Duo, Bungo Kaco Piring, Bungo Melati, Tampuk Manggis, Kapal Sanggat, dan Durian Pecah — lengkap dengan foto target AR, model 3D `.glb`, deskripsi, filosofi, bahan dasar, dan jenis pewarnaan. Pengguna tetap dapat menambah, mengedit, dan menghapus motif sendiri lewat alur Tambah/Edit Motif. Motif buatan pengguna yang belum diisi makna/sejarahnya memakai *placeholder* jujur yang menyatakan belum diverifikasi.

---

## Daftar Isi

- [Penjelasan Aplikasi untuk Sidang Skripsi](#penjelasan-aplikasi-untuk-sidang-skripsi)
- [Fitur Utama](#fitur-utama)
- [Diagram Alur Aplikasi](#diagram-alur-aplikasi)
- [Alur Penggunaan](#alur-penggunaan)
- [Tumpukan Teknologi](#tumpukan-teknologi)
- [Persyaratan Sistem](#persyaratan-sistem)
- [Cara Menjalankan](#cara-menjalankan)
- [Perintah Build Umum](#perintah-build-umum)
- [Struktur Proyek](#struktur-proyek)
- [Arsitektur](#arsitektur)
- [Pipeline AR](#pipeline-ar)
- [Konten dan Aset](#konten-dan-aset)
- [Menambah Motif](#menambah-motif)
- [Penyimpanan Data](#penyimpanan-data)
- [Navigasi](#navigasi)
- [Pengujian](#pengujian)
- [Metode Pengembangan](#metode-pengembangan)
- [Catatan dan Batasan](#catatan-dan-batasan)
- [Lisensi](#lisensi)

---

## Penjelasan Aplikasi untuk Sidang Skripsi

Bagian ini merangkum aplikasi secara padat sebagai bahan pemaparan di hadapan dosen penguji. Rincian teknis tersedia di [Arsitektur](#arsitektur), [Pipeline AR](#pipeline-ar), [Penyimpanan Data](#penyimpanan-data), dan [Metode Pengembangan](#metode-pengembangan).

### Ringkasan satu paragraf

**Jelajah Batik Jambi** adalah aplikasi Android berbasis *Augmented Reality* sebagai media edukasi budaya batik Jambi. Pengguna mengarahkan kamera ke foto motif batik — **tanpa marker cetak terpisah** — lalu aplikasi mengenali motif tersebut secara langsung, menampilkan **model 3D** di atasnya, dan membuka **informasi motif** beserta **kuis singkat**. Setiap motif yang berhasil dipindai tercatat sebagai **ditemukan** dan terbuka di menu Koleksi, sehingga terbentuk alur **pindai → temukan → pelajari → uji**. Aplikasi berjalan **sepenuhnya offline** tanpa backend, dan pengguna dapat **menambah serta mengedit motif sendiri**, sehingga konten dapat tumbuh tanpa memperbarui aplikasi.

### Posisi aplikasi terhadap masalah

| Elemen | Uraian |
|---|---|
| **Masalah** | Media edukasi batik yang umum berupa foto dan teks statis kurang mendorong pengguna mengenal motif satu per satu dan mengingatnya kembali. |
| **Solusi** | Mengubah motif menjadi titik pindai AR: motif asli dikenali kamera, ditampilkan dalam 3D, lalu pengguna diajak mengumpulkan motif dan menguji pemahamannya lewat kuis. |
| **Sasaran pengguna** | Siswa/pelajar, pengunjung museum atau pameran, dan umum yang ingin mengenal batik Jambi. |
| **Model konten** | **6 motif bawaan** di `assets/data/batik.json` (Angso Duo, Bungo Kaco Piring, Bungo Melati, Tampuk Manggis, Kapal Sanggat, Durian Pecah) **plus** motif buatan pengguna (foto → model 3D dibuat on-device → target AR) yang dapat ditambah/diedit langsung dari aplikasi dan tersimpan permanen di perangkat. |

### Fitur dan kebutuhan yang dijawab

| # | Fitur | Kebutuhan yang dijawab | Bukti di kode |
|---|---|---|---|
| 1 | Pemindaian AR langsung ke foto motif (ORB + homography), tanpa marker cetak | §7, §16 — pengenalan motif lewat kamera | `ar/ImageTargetDetector.kt` |
| 2 | Model 3D mengikuti motif, dengan gestur putar, geser, cubit-zoom | §27 — interaksi objek 3D | `render/TransformController.kt`, `ui/ar/ArScreen.kt` |
| 3 | Panel informasi, halaman detail, dan kuis (10 soal acak dari bank bawaan + soal pengguna, buat soal sendiri) | §9–§14 — penyajian pengetahuan dan evaluasi | `ui/ar/ArInformationPanel.kt`, `ui/detail/`, `ui/quiz/` |
| 4 | Koleksi motif "ditemukan" vs terkunci | §15–§16 — motivasi mengumpulkan | `ui/collection/`, `database/DiscoveryEntity.kt` |
| 5 | Tambah dan **edit** motif oleh pengguna (teks + foto), tersimpan permanen | konten partisipatif tanpa update aplikasi | `ui/addmotif/`, `ui/editmotif/`, `data/repository/MotifRepository.kt` |
| 6 | Offline-first, tanpa backend dan biaya server | §45–§46 | `data/repository/BatikRepository.kt` |
| 7 | Konten budaya jujur: placeholder bila belum diverifikasi, tidak dikarang | §38 | `data/model/BatikData.kt` |
| 8 | 70 unit test terpetakan ke spesifikasi | §52 — validasi | `app/src/test`, `app/src/androidTest` |

### Alur demo di hadapan penguji (±5 menit)

1. **Instal APK** dari halaman [Rilis](https://github.com/JailaniGans/Jelajah-batik-jambi-AR/releases) (ikuti catatan Play Protect di catatan rilis).
2. Buka aplikasi → **Mulai Jelajah** → berikan izin kamera.
3. Arahkan ke salah satu foto motif di `batik_collections/` → pill berubah **Motif ditemukan**, model 3D muncul → demonstrasi gestur putar, geser, zoom.
4. Dari panel informasi, buka **Lihat Detail** → tunjukkan deskripsi dan informasi motif.
5. Buka **Koleksi → Kelola Motif** → tekan **Edit** → ubah deskripsi atau ganti foto → **Simpan** → kembali: detail, koleksi, dan deteksi AR langsung memakai data baru.
6. Kembali ke layar AR dan pindai motif yang sama dengan **foto yang baru diganti** → terdeteksi **tanpa restart aplikasi**.
7. Tekan **Kembalikan ke asli** + konfirmasi → motif kembali ke data bawaan.
8. Buka **Koleksi** → motif ditemukan terbuka, motif lain terkunci → **Mulai Kuis** → kerjakan → kembali, lalu buka **Kelola Soal Kuis** untuk menunjukkan pembuatan soal sendiri.

### Pertanyaan sidang yang lazim dan jawaban singkat

| Pertanyaan | Jawaban singkat |
|---|---|
| Memakai ARCore/ARKit? | Tidak. Deteksi dibangun sendiri dengan CameraX + OpenCV (ORB, Lowe ratio, RANSAC homography) dan pose dari solvePnP; render memakai Google Filament. Ringan, offline, dan tidak bergantung pada Play Services for AR. |
| Butuh marker cetak? | Tidak — foto motif asli langsung menjadi target. Jalur marker ArUco tetap tersedia sebagai alternatif (`ArucoDetector.kt`). |
| Butuh internet? | Tidak. Aset dibundel di APK, penyimpanan lewat Room, tanpa backend. |
| Bagaimana model 3D bisa muncul di atas motif? | Foto dikenali → homography → solvePnP → pose dihaluskan → Filament merender `.glb` di atas preview kamera, mengikuti gerakan perangkat. |
| Data disimpan di mana? | Room (`jelajah_batik_jambi.db`): penemuan, motif custom, soal kuis, dan override hasil edit. Berkas foto/model tersimpan di `filesDir` internal. |
| Kapan deteksi bisa gagal? | Pada cahaya rendah, blur, atau motif bertekstur sangat berulang. Tersedia kontrol senter, debounce konfirmasi 2 frame, masa tenggang 5 frame, dan pill status agar tampilan tidak berkedip. |
| Kenapa field makna dan sejarah masih placeholder? | Komitmen konten jujur (§38): teks kultural tidak diisi dengan dugaan sebelum diverifikasi dengan referensi sahih. |
| Seberapa akurat skala 3D-nya? | Sisi terpanjang motif diasumsikan 0,20 m; hasil akurat secara **relatif** terhadap motif, bukan ukuran dunia nyata, karena foto tidak membawa metadata skala. |
| Bagaimana performanya? | Deteksi dibatasi 10 FPS dengan metrik debug (`detectionMs`, `poseMs`, `processingFps`) yang dapat ditampilkan di layar AR. |
| Kenapa APK-nya besar? | Sekitar 200 MB karena 4 ABI OpenCV + Filament dalam satu APK. Rencana tindak lanjut: ABI split atau `.aab`. |

### Status dan batasan yang perlu disampaikan

- Build rilis masih memakai **debug keystore** — cukup untuk sidang dan uji coba, tetapi belum layak distribusi publik.
- Konten `meaning` dan `history` masih **placeholder** sampai diverifikasi dengan referensi budaya Jambi.
- Rincian batasan teknis lain tersedia di [Catatan dan Batasan](#catatan-dan-batasan).

---

## Fitur Utama

### 🔍 Jelajah AR (Pemindai Motif)

| Fitur | Keterangan |
|---|---|
| Deteksi motif langsung | Mendeteksi **foto motif batik asli** melalui kamera (ORB + homography), bukan harus mencetak marker terpisah |
| Ketahanan deteksi | Foto referensi dinormalisasi sebelum ORB: rotasi **EXIF diterapkan** saat foto dipilih dan referensi **di-downscale** (maks. 1600 px/sisi) agar sejalan dengan skala frame kamera — foto HP resolusi tinggi tetap bisa dicocokkan |
| Pendaftaran saat simpan | Motif baru **didaftarkan ke detektor AR saat disimpan** (ORB dihitung sekali di `registerDetectorTarget`) — begitu selesai, motif langsung bisa dipindai tanpa menunggu layar AR memuat ulang |
| Model 3D | Menampilkan model `.glb` bertekstur di atas motif, mengikuti gerakan dan sudut pandang pengguna. Model **hilang otomatis dari layar** ketika motif sudah tidak terdeteksi |
| Reticle pemindaian | Kotak siku yang "bernapas" saat mencari, lalu berubah menjadi kotak 4-sudut yang menempel pada motif terdeteksi |
| Panel informasi | Bottom sheet berisi nama, kategori, dan deskripsi motif, plus tombol **Mulai Kuis** dan **Lihat Detail** |
| Indikator status | Pill status: Mencari / Mengunci / **Motif ditemukan** / Hilang / Error. Setelah motif pertama ditemukan dalam sesi AR, pill tetap menampilkan **Motif ditemukan** walau kamera menjauh |
| Interaksi objek | 1 jari = putar, 2 jari = geser, cubit-zoom = ubah skala, ketuk dua kali = reset |
| Lampu senter | Kontrol torch untuk pencahayaan saat memindai motif gelap |
| Ketahanan | Debounce konfirmasi/hilang marker dan smoothing pose. Objek 3D bertahan selama **masa tenggang singkat** (5 frame) agar tidak berkedip saat tracking sesaat terputus, lalu **dihapus dari scene** setelah motif benar-benar hilang. Panel info dan status temuan tetap "sticky" |

### 📚 Koleksi Batik

- Daftar motif **bawaan dan buatan pengguna** — aplikasi sudah membawa 6 motif bawaan; pengguna dapat menambah motif sendiri lewat tombol **Tambah Motif**.
- Motif yang sudah dipindai ditandai **ditemukan**; grid Koleksi hanya menampilkan motif yang sudah ditemukan, sedangkan **Kelola Motif** menampilkan semua motif termasuk yang belum dipindai.
- Navigasi ke halaman detail, dan akses kuis umum — tombol **Mulai Kuis** selalu tersedia, tidak menunggu motif ditemukan.
- Ikon kelola di bilah atas membuka **Kelola Motif**: daftar **semua** motif (termasuk yang belum ditemukan AR) dengan tombol **Edit** (membuka layar edit) dan **Hapus** (dialog konfirmasi, dengan aturan "motif terakhir tidak bisa dihapus").
- Tombol **Kelola Soal Kuis** di bawah **Mulai Kuis** membuka layar kelola soal (tambah/edit/hapus). Bersama Kelola Motif, inilah **satu-satunya pintu masuk** untuk mengedit motif dan soal — layar Kuis dan Detail kini murni mode tampil (§ user request: "edit motif dan soal hanya bisa di akses lewat kelola koleksi").

### 🎓 Kuis

- Aplikasi membawa **bank soal bawaan** di `assets/data/quiz_questions.json` — saat ini **30 soal (Paket 1–3, 5 soal per motif)** untuk enam motif bawaan — dan pengguna tetap dapat **menulis soal sendiri** lewat **Koleksi → Kelola Soal Kuis**, layar Edit Motif, atau saat **Tambah Motif**. Layar Kuis tidak punya tombol buat/kelola soal.
- Setiap sesi kuis (dari AR maupun dari Koleksi) menampilkan **maksimal 10 soal acak** dari gabungan bank bawaan + soal buatan pengguna. Urutan dan pilihan soalnya di-*shuffle* ulang di setiap sesi, jadi pemindaian berikutnya bisa mendapat susunan berbeda.
- Kuis dari AR memakai **10 soal campuran** dari seluruh bank, bukan hanya soal yang terikat ke motif yang dipindai (pilihan perilaku yang diminta pengguna).
- Setiap soal tetap menyimpan `batikId` motif asalnya. Saat membuat/mengedit soal sendiri, motif wajib dipilih lewat dropdown (bawaan + custom); soal lama tanpa motif wajib memilih motif saat diedit berikutnya.
- **Kelola soal**: daftar **soal buatan pengguna** tampil di layar **Kelola Soal Kuis** (dari **Koleksi → Kelola Soal Kuis**) dan di **Edit Motif** — lengkap dengan Edit, Hapus (dialog konfirmasi), dan Tambah Soal untuk motif tersebut. Tombol **Hapus Semua Soal** hanya menghapus soal buatan pengguna; bank soal bawaan tetap tersedia.
- Umpan balik benar/salah lewat **ikon + warna** (bukan warna saja), dilengkapi efek suara; layar hasil punya tombol **Main Lagi**.

### 🖼️ Tambah Motif

- Pilih foto dari galeri (tanpa izin penyimpanan, memakai `ActivityResultContracts.GetContent`); **rotasi EXIF diterapkan** agar foto tersimpan sama seperti yang dilihat kamera di dunia nyata.
- Isi nama, kategori, dan deskripsi singkat.
- Saat disimpan, form diganti **panel proses langkah demi langkah**: *Memproses foto → Membuat model 3D (GLB) → Menyimpan motif → Mendaftarkan ke detektor AR → Menyimpan soal kuis* — bukan sekadar spinner.
- Aplikasi **membuat model 3D kubus bertekstur secara on-device** dari foto tersebut, lalu **mendaftarkan foto ke detektor AR saat itu juga** (ORB dihitung, referensi di-downscale) — target siap dipindai begitu selesai.
- Bagian **Buat soal kuis untuk motif ini** **tercentang otomatis** — setiap motif baru diiringi soal yang ditulis pengguna; lepas centang untuk melewatinya.
- Motif baru langsung menjadi target yang dapat dipindai di AR **tanpa perlu restart**.

### ✏️ Edit Motif

- Ikon **pensil** tidak lagi ada di layar Detail — form edit motif (bawaan maupun buatan pengguna) hanya dibuka lewat **Koleksi → Kelola Motif → Edit**.
- Field yang bisa diedit: nama, unsur motif/kategori, deskripsi singkat, filosofi, sejarah, bahan dasar, jenis pewarnaan, dan **foto motif**. Kolom yang dikosongkan dianggap "tidak diedit", sehingga nilai asli dipertahankan.
- **Kelola soal motif ini**: layar edit menampilkan daftar soal kuis yang terikat ke motif tersebut (live dari Room) — tiap baris bisa **Edit** (membuka layar Edit Soal), **Hapus** (dialog konfirmasi), dan ada tombol **Tambah Soal** yang membuka Buat Soal dengan motif sudah terpilih.
- **Hapus motif custom**: tombol merah **Hapus Motif** khusus motif buatan pengguna, hanya muncul bila jumlah motif lebih dari 1, dan berdialog konfirmasi. Penghapusan berantai: soal terikat, catatan penemuan, berkas foto/GLB, baris `custom_motifs`, sampai target deteksi AR ikut hilang.
- Motif bawaan diedit lewat tabel overlay `batik_overrides` — `batik.json` tetap utuh sebagai cadangan, dan ada tombol **Kembalikan ke asli** dengan dialog konfirmasi.
- Foto edit disimpan di penyimpanan internal (`edited_images/`), foto motif custom ditimpa di tempat (tanpa berkas yatim), dan model GLB custom digenerate ulang.
- Perubahan langsung terlihat di Detail, Koleksi, Kuis, dan **target deteksi AR** diperbarui tanpa restart aplikasi.
- Semua hasil edit dan tambahan motif **tersimpan permanen** di perangkat (Room + berkas internal) dan bertahan setelah aplikasi ditutup.

### 🎨 Antarmuka

- Jetpack Compose + Material 3 dengan palet bernuansa Jambi (marun, emas, cokelat tua, krem, hijau).
- Mode terang dan gelap mengikuti pengaturan sistem.
- Transisi layar halus (fade + slide 200 ms).
- Efek suara sintetis lewat `ToneGenerator`, tanpa berkas audio yang perlu disertakan.

---

## Diagram Alur Aplikasi

Diagram berikut memakai **Mermaid** dan otomatis dirender oleh GitHub maupun editor yang mendukung Mermaid.

### 1. Alur Startup Aplikasi

```mermaid
flowchart TD
    A["Pengguna membuka aplikasi"] --> B["JelajahBatikJambiApp.onCreate"]
    B --> C["OpenCvSupport.initialize"]
    C --> D["FilamentRenderer.ensureNativeLibraryLoaded"]
    D --> E["ModelLoader.ensureNativeLibraryLoaded"]
    E --> F["MainActivity.onCreate — enableEdgeToEdge"]
    F --> G["JelajahBatikJambiTheme — light atau dark"]
    G --> H["AppNavHost — startDestination = home"]
```

### 2. Alur Navigasi Utama

```mermaid
flowchart TD
    HOME["Home Screen"] -->|Mulai Jelajah| PERM{"Izin kamera diberikan?"}
    HOME -->|Koleksi Batik| COL["Collection Screen"]
    HOME -->|Tentang| ABOUT["About Screen"]

    PERM -->|Belum| DENY["CameraPermissionContent — minta izin atau arahkan ke Pengaturan"]
    DENY --> PERM
    PERM -->|Ya| AR["AR Scanner"]

    AR -->|Lihat Detail| DET["Detail Screen"]
    AR -->|Mulai Kuis| QUIZM["Quiz — 10 soal acak"]
    AR -->|Kembali| HOME

    COL -->|Lihat Detail| DET
    COL -->|Mulai Kuis| QUIZG["Quiz — 10 soal acak"]
    COL -->|Tambah Motif| ADD["Add Motif Screen"]
    COL -->|Kelola Motif| MG["Kelola Motif"]
    COL -->|Kelola Soal Kuis| MQ["Kelola Soal Kuis"]
    COL -->|Kembali| HOME

    DET --> HOME
    MQ -->|Tambah soal| CQ["Create Quiz Screen"]
    MQ -->|Edit soal| EQ["Edit Soal Kuis"]
    MG -->|Edit| RUTE["edit_motif/{batikId}"]
    CQ -->|Simpan| MQ
    EQ -->|Simpan| MQ
    QUIZM --> AR
    QUIZG --> COL
    ADD --> COL
    ABOUT --> HOME
```

### 3. Alur Pemindaian AR (satu siklus deteksi)

```mermaid
flowchart TD
    S["Buka layar AR"] --> BIND["CameraController.bindToLifecycle — 640x480, KEEP_ONLY_LATEST"]
    BIND --> LOOP{"Frame masuk dari CameraX"}
    LOOP --> CONV["OpenCvImageConverter.toGrayscaleMat — salin plane Y"]
    CONV --> DET["ImageTargetDetector.detect — ORB, Lowe ratio test, RANSAC homography"]
    DET --> HIT{"Motif cocok?"}

    HIT -->|Tidak| MISS["MarkerConfirmationTracker.onMarkerMissing"]
    HIT -->|Ya| SEEN["MarkerConfirmationTracker.onMarkerSeen"]

    MISS --> CNT{"Sudah 5 frame hilang?"}
    CNT -->|Belum| LOST["ArState.MarkerLost — pose terakhir dipertahankan, objek 3D masih tampil"]
    CNT -->|Ya| SEARCH["ArState.Searching — pose dihapus, objek 3D hilang dari layar"]

    SEEN --> CONF{"Sudah 2 frame berturut-turut sama?"}
    CONF -->|Belum| CAND["ArState.MarkerDetected"]
    CONF -->|Ya| PNP["PoseEstimator.estimate — solvePnP IPPE_SQUARE atau IPPE"]

    PNP --> VALID{"Pose valid?"}
    VALID -->|Tidak| CAND
    VALID -->|Ya| SMOOTH["PoseSmoother.smooth — lerp posisi dan slerp rotasi"]
    SMOOTH --> TRACK["ArState.Tracking — Filament menampilkan model 3D"]
    TRACK --> SAVE{"Motif ini pernah ditemukan?"}
    SAVE -->|Belum| SAVE2["Simpan DiscoveryEntity ke Room — sekali saja"]
    SAVE2 --> LOOP
    SAVE -->|Sudah| LOOP

    SEARCH --> LOOP
    CAND --> LOOP
    LOST --> LOOP
```

### 4. Alur Kuis

```mermaid
flowchart TD
    Q0["QuizScreen"] --> POOL["Gabungkan bank bawaan quiz_questions.json + soal buatan pengguna dari Room"]
    POOL --> SH["Shuffle lalu ambil maksimal 10 soal"]
    SH --> EMPTY{"Ada soal?"}
    EMPTY -->|Kosong| ES["Empty state — arahkan ke Koleksi → Kelola Soal Kuis"]
    EMPTY -->|Ada| ANS["Tampilkan soal — progres X dari Y"]
    ANS --> PICK["Pengguna memilih opsi"]
    PICK --> SUB["submitAnswer — bandingkan correctOptionIndex"]
    SUB --> SCORE["Skor bertambah atau tetap — playSuccess atau playError"]
    SCORE --> MORE{"Masih ada soal?"}
    MORE -->|Ya| ANS
    MORE -->|Tidak| RES["Result Screen — tampilkan skor akhir + Main Lagi"]
    RES -->|Main Lagi| POOL
```

### 5. Alur Tambah Motif (Milik Pengguna)

```mermaid
flowchart TD
    A["Koleksi — Tambah Motif"] --> B["Pilih foto — GetContent image tanpa izin penyimpanan"]
    B --> PREV["Tampilkan preview bitmap — rotasi EXIF diterapkan"]
    PREV --> FORM["Isi nama, kategori, deskripsi singkat"]
    FORM --> CAN{"canSave — semua kolom terisi?"}
    CAN -->|Belum| FORM
    CAN -->|Ya| PANEL["Panel proses tampil — tiap langkah diperlihatkan"]
    PANEL --> IMG["Memproses foto — JPEG ke filesDir/custom_images/uuid.jpg — quality 90"]
    IMG --> GLB["Membuat model 3D (GLB) — TexturedCubeGlbGenerator — kubus 5 cm, tekstur 512 px"]
    GLB --> MDL["Tulis GLB ke filesDir/custom_models/uuid.glb"]
    MDL --> DB["Menyimpan motif — insert CustomMotifEntity — id dan markerId memakai offset 1000"]
    DB --> REG["Mendaftarkan ke detektor AR — registerDetectorTarget; ORB dihitung saat ini juga, referensi di-downscale maks. 1600 px"]
    REG --> Q["Menyimpan soal kuis (bila dicentang) — batikId = combined id"]
    Q --> DONE["Bunyi sukses — popBackStack ke Koleksi"]
    DONE --> AR["Motif langsung bisa dipindai di AR tanpa restart"]
```

### 6. Alur Edit Motif (Bawaan dan Custom)

```mermaid
flowchart TD
    MG["Kelola Motif — tombol Edit"] --> RUTE["Navigasi ke edit_motif/{batikId}"]
    RUTE --> LOAD["MotifRepository — muat nilai saat ini, bawaan atau custom"]
    LOAD --> FORM["EditMotifScreen — nama, kategori, deskripsi singkat, makna, sejarah, foto"]
    FORM --> FILLED{"Kolom terisi?"}
    FILLED -->|Kosong| KEEP["Nilai asli dipertahankan — aturan applyBatikOverride"]
    FILLED -->|Terisi| SAVE{"Motif bawaan atau custom?"}
    SAVE -->|Bawaan| OVR["Tulis baris ke tabel batik_overrides — batik.json tidak diubah"]
    SAVE -->|Custom| UPD["Update custom_motifs — timpa foto dan GLB di tempat"]
    OVR --> IMG["Bila foto diganti, tulis ke filesDir/edited_images/batikId.jpg"]
    UPD --> REF["MotifRepository — merge Flow: bawaan + override + custom"]
    IMG --> REF
    REF --> UI["Detail, Koleksi, dan Kuis ikut diperbarui otomatis"]
    REF --> DET2["ImageTargetDetector.updateReferenceImages — target AR memakai foto baru"]
    RESET["Kembalikan ke asli — dialog konfirmasi"] --> DEL["Hapus baris override dan berkas foto edit"]
    DEL --> REF

    FORM --> QLIST["Daftar soal terkait motif — Flow Room"]
    QLIST --> QEDIT["Edit — buka edit_quiz_question/{questionId}"]
    QLIST --> QDEL["Hapus soal — dialog konfirmasi"]
    QLIST --> QADD["Tambah Soal — buka create_quiz?batikId={batikId}"]

    DELMOTIF["Hapus Motif — tombol merah, custom saja, jumlah motif > 1, dialog konfirmasi"] --> CASC["deleteCustomMotif — hapus soal terikat, catatan penemuan, berkas foto/GLB, baris custom_motifs"]
    CASC --> NODEREF["ImageTargetDetector.removeReferenceImages — foto motif berhenti jadi target"]
```

### 7. State Machine Pipeline AR

```mermaid
stateDiagram-v2
    [*] --> Initializing
    Initializing --> Searching: OpenCV siap
    Searching --> MarkerDetected: motif terlihat, konfirmasi belum terpenuhi
    MarkerDetected --> Tracking: 2 frame berturut-turut + pose valid
    Tracking --> MarkerLost: motif hilang sementara
    MarkerLost --> Tracking: motif kembali, pose terakhir dipertahankan
    MarkerLost --> Searching: 5 frame hilang berturut-turut — pose dihapus, model 3D hilang
    MarkerDetected --> Searching: motif hilang sebelum terkonfirmasi
    Searching --> Error: OpenCV tidak tersedia atau deteksi gagal
    Tracking --> Error: exception pada pipeline
    Error --> Searching:Pulih
```

---

## Alur Penggunaan

### Skenario 1 — Menjelajah dan Memindai Motif

1. Buka aplikasi, Anda akan langsung sampai di **Home**.
2. Tekan **Mulai Jelajah**.
3. Berikan izin kamera saat diminta.
4. Arahkan kamera ke foto motif batik, atau cetak dari folder `batik_collections/`.
5. Tunggu reticle berubah menjadi kotak 4-sudut yang menempel pada motif, lalu indikator berubah menjadi **Mengikuti**.
6. Model 3D muncul di atas motif.
7. Interaksi model sesuai kebutuhan:
   - geser satu jari untuk memutar,
   - geser dua jari untuk menggeser,
   - cubit untuk memperbesar atau memperkecil,
   - ketuk dua kali untuk mengembalikan ke posisi awal.
8. Gunakan tombol senter jika pencahayaan kurang.
9. Panel informasi di bawah menampilkan nama, kategori, dan deskripsi motif.

### Skenario 2 — Menuju Detail atau Kuis dari AR

1. Dari panel informasi, tekan **Lihat Detail** untuk membuka halaman detail motif lengkap.
2. Atau tekan **Mulai Kuis** untuk mengerjakan **10 soal acak** dari bank soal (bawaan + buatan pengguna).
3. Setelah selesai, tekan **Kembali** untuk kembali ke layar AR. Panel info dan status temuan tetap tersedia; model 3D tetap tampil hanya selama motif masih terdeteksi, dan hilang otomatis saat motif tidak lagi terlihat kamera.

### Skenario 3 — Melihat Koleksi

1. Dari Home, tekan **Koleksi Batik**.
2. Grid Koleksi hanya menampilkan motif yang sudah pernah dipindai; motif bawaan atau buatan pengguna yang belum ditemukan tetap terlihat di **Kelola Motif**.
3. Tekan salah satu motif untuk membuka detailnya.
4. Tekan **Mulai Kuis** untuk mengerjakan **10 soal acak** dari bank soal (bawaan + buatan pengguna) — tombol selalu tersedia walau belum ada motif ditemukan.
5. Tekan ikon **+** untuk menambah motif sendiri.

### Skenario 4 — Menambah Motif Sendiri

1. Dari **Koleksi**, tekan **Tambah Motif**.
2. Pilih foto motif dari galeri.
3. Isi nama, kategori, dan deskripsi singkat. Bagian **Buat soal kuis untuk motif ini** sudah tercentang — isi pertanyaan, 4 pilihan, dan tandai jawaban yang benar (bisa dilepas centang untuk melewati).
4. Tekan **Simpan**; aplikasi membuat model 3D secara otomatis.
5. Motif baru langsung muncul di Koleksi dan dapat langsung dipindai di AR.

### Skenario 5 — Mengedit Motif

1. Dari **Koleksi**, buka **Kelola Motif**, lalu tekan **Edit** pada baris motif mana pun (bawaan atau buatan pengguna).
2. Ubah nama, kategori, deskripsi singkat, makna, sejarah, dan/atau ganti foto. Kolom yang dibiarkan kosong tetap memakai nilai asli.
3. Gulir ke bagian **Soal Kuis untuk Motif Ini**: tekan **Edit** pada salah satu baris untuk membuka layar Edit Soal, **Hapus** untuk menghapusnya (dialog konfirmasi), atau **Tambah Soal** untuk membuat soal baru dengan motif sudah terpilih otomatis.
4. Tekan **Simpan**. Perubahan langsung terlihat di Detail, Koleksi, dan target deteksi AR, tanpa restart.
5. Untuk motif bawaan, tersedia tombol **Kembalikan ke asli** dengan dialog konfirmasi untuk menghapus hasil edit.
6. Untuk motif custom, tersedia tombol merah **Hapus Motif** — hanya bila jumlah motif lebih dari 1 — dengan dialog konfirmasi; soal terikat, catatan penemuan, berkas foto/model, dan target AR ikut terhapus.

### Skenario 6 — Membuat Soal Kuis Sendiri

1. Dari **Koleksi → Kelola Soal Kuis**, tekan **Tambah Soal** — atau lewat **Tambah Soal** di layar Edit Motif (dari Kelola Motif).
2. Pilih motif tujuan soal pada dropdown **Motif terkait** (wajib; berisi motif bawaan dan custom).
3. Tulis pertanyaan.
4. Isi tepat empat pilihan jawaban.
5. Pilih jawaban yang benar memakai `RadioButton`.
6. Tekan **Simpan**; soal langsung masuk ke pool kuis berikutnya.

### Skenario 7 — Menghemat Baterai

1. AR adalah fitur yang paling boros daya. Gunakan kontrol senter seperlunya.
2. Jangan biarkan aplikasi terbuka di layar AR saat tidak dipakai.
3. Kuis dan Koleksi tidak memakai kamera sama sekali.

---

## Tumpukan Teknologi

| Kategori | Teknologi | Versi |
|---|---|---|
| Bahasa | Kotlin | 2.4.20 |
| Build | Android Gradle Plugin | 9.4.1 |
| Build | Gradle Wrapper | 9.6.0 |
| UI | Jetpack Compose (BOM) | 2026.02.01 |
| UI | Material 3, Animation, Icons Extended | - |
| Navigasi | Navigation Compose | 2.9.7 |
| Lifecycle | Lifecycle runtime, viewmodel, compose | 2.11.0 |
| Kamera | CameraX core, camera2, lifecycle, view | 1.5.1 |
| Computer Vision | OpenCV Android AAR | 5.0.0.1 |
| Render 3D | Google Filament + glTFIO | 1.77.1 |
| Persistensi | Room runtime + KSP compiler | 2.8.5 |
| Async | Kotlin Coroutines | 1.11.0 |
| Testing | JUnit 4, Espresso, Compose UI Test | 4.13.2 / 3.5.1 / - |

Versi dependency dikelola terpusat melalui **version catalog** di `gradle/libs.versions.toml`.

### Konfigurasi modul `app`

| Properti | Nilai |
|---|---|
| `namespace` dan `applicationId` | `com.jelajahbatikjambi` |
| `minSdk` | 26 (Android 8.0 Oreo) |
| `compileSdk` dan `targetSdk` | 37 |
| `versionCode` dan `versionName` | 12 / 1.6.0 |
| Target bytecode Java | 11 |
| Build features | `compose = true`, `buildConfig = true` |

### Izin Android

```
android.permission.CAMERA
android.hardware.camera           (required)
android.hardware.camera.autofocus (optional)
```

Kamera ditandai **required**, sehingga aplikasi tidak dapat diinstal pada perangkat tanpa kamera.

### Library yang Juga Dipakai di Ekosistem Unity

Aplikasi ini **tidak memakai Unity** dan tidak memuat satu pun library bawaan Unity. Namun sebagian teknologi yang dipakai di sini juga muncul di proyek-proyek Unity — lewat plugin Asset Store atau package Unity terpisah. Tabel berikut memetakan kesamaan tersebut beserta perannya di aplikasi ini dan fitur mana yang memakainya.

| Teknologi di proyek ini | Bentuk padanannya di Unity | Dipakai di sini untuk | Fitur terkait |
|---|---|---|---|
| **OpenCV** (`org.opencv:opencv`) | **OpenCV for Unity** (`OpenCVForUnity`, Enox Software) dari Asset Store | Deteksi motif: ORB, Lowe ratio test, RANSAC homography, dan `solvePnP` untuk estimasi pose | **Jelajah AR (Pemindai Motif)** — mencocokkan foto motif, pill "Motif ditemukan", dan objek 3D mengikuti motif |
| **glTF 2.0 / `.glb`** (via Filament glTFIO) | **Unity glTFast** (`com.unity.cloud.gltfast`), **Khronos UnityGLTF** | Memuat model kubus bertekstur `.glb` melalui glTFIO milik Filament | **Jelajah AR** — render model 3D; **Tambah Motif** & **Edit Motif** — model dibuat on-device (`TexturedCubeGlbGenerator`) |
| **Vulkan / OpenGL ES** | API grafis yang sama dipakai Unity di Android | Backend grafis Filament untuk menggambar overlay 3D di atas preview kamera | **Jelajah AR** — komposisi render 3D, animasi masuk model, gestur putar/geser/zoom |
| **SQLite** (via Room) | Umumnya SQLite / `sqlite-net` di Unity | Mesin database di balik Room | **Koleksi Batik**, penemuan motif, motif custom, soal kuis |
| **JSON** (`org.json`) | `Newtonsoft.Json` / `JsonUtility` di Unity | Parsing `assets/data/batik.json` | **Konten motif** (bawaan maupun yang disuntikkan developer) |
| **Coroutines / async** | Coroutine Unity atau `UniTask` | Kotlin Coroutines untuk alur async dan `StateFlow` | **Seluruh alur data aplikasi** (AR, Koleksi, Detail, Kuis, Tambah/Edit Motif) |

Catatan penting agar tidak menimbulkan salah paham:

- Yang **benar-benar tumpang tindih** hanya **OpenCV** (library sama, binding berbeda) dan **format glTF/GLB** (loader berbeda: Filament glTFIO di sini, glTFast/UnityGLTF di Unity). Sisanya hanya kesamaan **kategori atau API**, bukan library yang sama.
- **Tidak ada kesamaan engine fisika.** Unity memakai NVIDIA PhysX (fisika 3D) dan Box2D (fisika 2D); aplikasi ini **tidak memakai engine fisika apa pun**. Penempatan objek sepenuhnya matematika transform — quaternion menjadi matriks 4×4 di `render/TransformController.kt`, dengan pose dari `solvePnP` di `ar/PoseEstimator.kt`.
- **Filament bukan bagian dari Unity.** Unity memakai renderer-nya sendiri (URP/HDRP/Built-in). Filament dipilih di sini karena ringan, langsung mendukung Android, dan mendukung glTF secara bawaan.
- **CameraX, Jetpack Compose, Room, dan Kotlin tidak ada di Unity** (Unity memakai C#, `WebCamTexture`/AR Foundation, dan `UnityEngine.UI`/UI Toolkit).

---

## Persyaratan Sistem

- **JDK 17 atau lebih baru** untuk menjalankan Gradle 9.x. Android Studio dengan JBR bawaan sudah memenuhi.
- **Android SDK Platform 37** terpasang, beserta Build Tools yang sesuai.
- Perangkat atau emulator berkamera untuk menguji modul AR. Emulator sebaiknya memakai skin dengan kamera virtual.

---

## Cara Menjalankan

1. **Buka proyek**

   ```bash
   git clone <url-repo>
   ```

   atau buka folder ini langsung di Android Studio.

2. **Pastikan `local.properties` menunjuk ke SDK Android Anda**

   ```properties
   sdk.dir=C\:\\Users\\<nama-user>\\AppData\\Local\\Android\\Sdk
   ```

   File ini **tidak** di-*commit* karena sudah ada di `.gitignore`.

3. **Jalankan di perangkat**

   ```bash
   ./gradlew installDebug
   ```

   atau gunakan `./gradlew app:run` dari Android Studio pada perangkat atau emulator yang aktif.

4. **Saat aplikasi dibuka**
   - Tekan **Mulai Jelajah**, berikan izin kamera, lalu arahkan ke foto motif batik.
   - Tekan **Koleksi Batik** untuk melihat motif yang sudah ditemukan.
   - Buka **Koleksi → Kelola Soal Kuis** untuk membuat soal sendiri.

### Instalasi build `release` via adb (opsional)

Versi rilis yang sudah ditandatangani tersedia di halaman
[**Releases**](https://github.com/JailaniGans/Jelajah-batik-jambi-AR/releases)
beserta catatan pemasangannya. Untuk membangun sendiri:

Build `release` sengaja memakai **keystore debug** dan **optimasi dimatikan** agar bisa langsung di-*install* untuk pengujian lokal:

```bash
./gradlew assembleRelease
adb install -r app/build/outputs/apk/release/app-release.apk
```

> Ganti dengan konfigurasi signing asli sebelum distribusi apa pun.

---

## Perintah Build Umum

```bash
./gradlew build                 # build dan jalankan semua test
./gradlew assembleDebug         # APK debug
./gradlew test                  # unit test di JVM
./gradlew connectedAndroidTest  # instrumentation test, butuh perangkat
./gradlew lint                  # Android Lint
./gradlew clean
```

Di Windows gunakan `gradlew.bat`, atau `./gradlew` bila Git Bash atau WSL aktif.

---

## Struktur Proyek

```
JelajahBatikJambi/
├── app/
│   ├── build.gradle.kts            # konfigurasi modul app
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/
│       │   │   ├── data/batik.json         # metadata 6 motif bawaan
│       │   │   ├── data/quiz_questions.json # bank soal bawaan (Paket 1–3, 30 soal)
│       │   │   ├── images/                 # foto motif bawaan, sekaligus target deteksi
│       │   │   └── models/                 # model 3D .glb per motif
│       │   ├── java/com/jelajahbatikjambi/
│       │   │   ├── JelajahBatikJambiApp.kt  # Application, init OpenCV dan Filament
│       │   │   ├── MainActivity.kt         # activity tunggal
│       │   │   ├── ar/                     # engine deteksi dan pose, bebas Compose
│       │   │   │   ├── ArController.kt     # orkestrator pipeline per frame
│       │   │   │   ├── ArState.kt          # status Searching, Tracking, dan lainnya
│       │   │   │   ├── ArRenderPose.kt     # aturan pose => objek 3D tampil/hilang
│       │   │   │   ├── ImageTargetDetector.kt  # detektor ORB, jalur aktif
│       │   │   │   ├── ArucoDetector.kt        # detektor ArUco, jalur alternatif
│       │   │   │   ├── MarkerConfirmationTracker.kt # debounce konfirmasi dan hilang
│       │   │   │   ├── PoseEstimator.kt     # solvePnP menjadi RawPose
│       │   │   │   ├── PoseSmoother.kt      # lerp posisi dan slerp rotasi
│       │   │   │   ├── CameraIntrinsics.kt  # fx, fy, cx, cy
│       │   │   │   ├── CoordinateConverter.kt
│       │   │   │   ├── MarkerResult.kt, MotifDetector.kt, Pose.kt
│       │   │   │   └── DetectedRegion.kt, DebugMetrics.kt, OpenCvSupport.kt
│       │   │   ├── camera/                # binding CameraX dan konversi YUV ke Mat
│       │   │   ├── render/                # Filament: renderer, model, transform
│       │   │   │   ├── FilamentRenderer.kt
│       │   │   │   ├── ModelLoader.kt
│       │   │   │   ├── RenderLifecycle.kt
│       │   │   │   ├── SceneController.kt
│       │   │   │   ├── TexturedCubeGlbGenerator.kt
│       │   │   │   └── TransformController.kt
│       │   │   ├── data/
│       │   │   │   ├── model/              # BatikData, QuizQuestion
│       │   │   │   └── repository/         # MotifRepository (gabungan), BatikRepository, Custom*, Discovery
│       │   │   ├── database/               # Room: AppDatabase, Entity (termasuk BatikOverride), Dao
│       │   │   └── ui/
│       │   │       ├── navigation/         # AppRoutes, AppNavHost
│       │   │       ├── theme/              # Color, Theme, Type, Shapes, Dimensions
│       │   │       ├── common/             # AssetImage, SoundEffects
│       │   │       └── home, ar, collection, detail, quiz, addmotif, editmotif, about
│       │   └── res/
│       ├── test/                            # unit test di JVM
│       └── androidTest/                     # instrumentation dan Compose UI test
├── gradle/libs.versions.toml                 # version catalog
├── batik_collections/                        # foto motif sumber
├── markers_for_printing/                     # marker ArUco siap cetak, alternatif
├── build.gradle.kts, settings.gradle.kts, gradle.properties
└── gradlew, gradlew.bat
```

---

## Arsitektur

Arsitektur **single-activity + Compose Navigation**, dengan pemisahan tegas antara *engine* dan *UI*:

```
┌────────────────────────────────────────────────┐
│  UI  (Jetpack Compose, ui/*)                   │
│  Screen · ViewModel (StateFlow) · Overlay AR   │
└────────────────┬───────────────────────────────┘
                 │ StateFlow: state, pose, debugMetrics
                 │ ImageProxy: frame kamera
┌────────────────▼───────────────────────────────┐
│  ENGINE  (ar/*, camera/*, render/*)             │
│  Tanpa referensi ke Compose, Activity, Context │
└────────────────┬───────────────────────────────┘
                 │
┌────────────────▼───────────────────────────────┐
│  DATA  (data/*, database/*, assets/*)          │
│  Repository sebagai sumber kebenaran, lalu Room│
└────────────────────────────────────────────────┘
```

Prinsip yang dipegang:

- **`ar/`, `camera/`, dan `render/` tidak mengimpor Compose.** Semua keluar-masuk melalui `StateFlow` dan fungsi biasa, sehingga logika inti dapat diuji tanpa Android.
- **Konten punya satu sumber kebenaran.** `MotifRepository` menggabungkan motif bawaan (`assets/data/batik.json`), hasil edit pengguna (tabel `batik_overrides`), dan motif custom (tabel `custom_motifs`) menjadi satu `Flow<List<BatikData>>`. Semua konsumen — AR, Koleksi, Detail, dan Kuis — mengamati aliran yang sama, sehingga edit dan motif baru langsung terlihat di seluruh aplikasi. Target deteksi AR dibangun dari `imagePath` serta `markerId` pada daftar tersebut, bukan dari daftar gambar hardcoded kedua.
- **UI hanya mengamati, bukan memutuskan.** ViewModel mengekspos `StateFlow`, dan keputusan bisnis seperti kapan menyimpan penemuan terjadi di ViewModel.
- **State komposit tetap di screen.** Rotasi, offset, dan skala yang dapat diubah pengguna di AR sengaja disimpan di `ArScreen` agar bertahan saat tracking sesaat terputus. `detectedBatik` di ViewModel tetap *sticky* agar panel dan tombol kuis tidak hilang, tetapi `pose` **tidak** sticky: `poseForRendering` hanya meneruskan pose saat `Tracking` atau `MarkerLost`, sehingga model 3D dihapus dari scene begitu motif benar-benar tidak terdeteksi.

---

## Pipeline AR

Alur satu frame kamera:

```
CameraX ImageAnalysis (640x480, KEEP_ONLY_LATEST)
   │
   ▼
OpenCvImageConverter.toGrayscaleMat()      hanya menyalin plane Y atau luminansi,
   │                                       dengan menghormati rowStride
   ▼
ArController.onFrame()                      gate FPS, default 10 FPS untuk
   │                                       deteksi berbasis gambar
   ▼
ImageTargetDetector.detect(gray)            ORB 500 fitur, lalu BFMatcher Hamming
   │                                       kNN k=2
   │                                       Lowe ratio test 0.75
   │                                       findHomography RANSAC, 5 px, 2000 iterasi,
   │                                       confidence 0.995
   │                                       perlu minimal 15 inlier dan rasio 0.4
   ▼
MarkerConfirmationTracker                   2 frame berturut-turut berarti konfirmasi,
   │                                       5 frame berarti masa tenggang hilang
   ▼
PoseEstimator.estimate()                    solvePnP dengan IPPE_SQUARE atau IPPE,
   │                                       tanpa koreksi distorsi
   ▼
CoordinateConverter.toPose()                ruang kamera OpenCV ke ruang render
   ▼
PoseSmoother.smooth()                       lerp posisi dan slerp rotasi, faktor 0.35
   ▼
StateFlow<Pose>  ---> ArViewModel.poseForRendering ---> FilamentView, overlay 3D
                                               (null saat Searching/Error => model hilang)
StateFlow<ArState> ------------------------->  Reticle, StatusPill, InfoPanel
```

Detail penting:

- **Deteksi langsung ke foto motif, bukan marker cetak.** Gambar referensi di-precompute ORB 1000 fitur sekali, dan setiap frame hanya mengekstrak 500 fitur lalu mencocokkannya. Motif milik pengguna yang baru ditambahkan dan hasil edit foto langsung masuk lewat `updateReferenceImages()` (referensi diganti berdasarkan id, tanpa membangun ulang detektor dan tanpa restart).
- **Ukuran dunia diasumsikan** panjang sisi terpanjang 0,20 meter, sebagai perkiraan kain atau print terlipat, karena foto tidak membawa metadata skala.
- **Intrinsics kamera** diambil dari karakteristik Camera2 berupa focal length dan ukuran sensor bila tersedia. Bila tidak, sistem memakai fallback estimasi HFOV sekitar 53 derajat, dan hasilnya selalu di-*cache* per resolusi analisis.
- **Debounce dan smoothing** mencegah objek berkedip saat pencahayaan berubah atau marker terputus sesaat.
- **Model di-cache berdasarkan path**, sehingga berpindah motif tidak memuat ulang `.glb` yang sama. Model baru masuk dengan animasi skala 0,8 ke 1,0 memakai ease-out cubic selama 250 ms.
- **Render dikomposisikan di atas kamera** dengan `BlendMode.TRANSLUCENT` dan clear color transparan, memakai dua lampu directional, yaitu key hangat 110k lux dan fill dingin 30k lux, sebagai pengganti IBL.
- **ArucoDetector** dengan `DICT_4X4_50` dan `useAruco3Detection` tersedia sebagai alternatif untuk alur cetak marker, namun jalur default adalah foto motif langsung.
- **Metrik debug** berupa `detectionMs`, `poseMs`, dan `processingFps` tersedia via `StateFlow` untuk keperluan aided.

### Interaksi objek di AR

| Gestur | Efek |
|---|---|
| 1 jari atau drag | Rotasi lewat quaternion axis-angle pada yaw dan pitch, sekitar 0,01 rad per piksel |
| 2 jari atau lebih | Translasi sekitar 0,0008 meter per piksel |
| Cubit | Skala, dibatasi 0,3 kali sampai 3,0 kali |
| Ketuk dua kali | Reset rotasi, offset, dan skala |

Transformasi pengguna dikomposisikan **di atas** pose hasil tracking dengan rumus `userRotation * pose.rotation`, sehingga objek tetap menempel pada marker sambil tetap bisa dilihat dari sisi lain.

---

## Konten dan Aset

### Struktur `assets/data/batik.json`

Berisi **6 motif batik Jambi bawaan**, masing-masing dengan foto target AR dan model 3D `.glb`-nya:

| `id` | `markerId` | Nama | Unsur motif | Bahan dasar | Pewarnaan |
|---|---|---|---|---|---|
| 1 | 1 | Angso Duo | Fauna | Katun Primisima | Alami |
| 2 | 2 | Bungo Kaco Piring | Flora | Katun Primisima | Kimia |
| 3 | 3 | Bungo Melati | Flora | Katun Primisima | Kimia |
| 4 | 4 | Tampuk Manggis | Flora | Semi Sutra | Kimia |
| 5 | 5 | Kapal Sanggat | Flora dan Kapal | Katun Primisima | Alami |
| 6 | 6 | Durian Pecah | Flora | Katun Primisima | Kimia |

Setiap entri memakai skema berikut (sama dengan yang dipakai motif custom):

| Field | Tipe | Keterangan |
|---|---|---|
| `id` | int | Identitas motif untuk navigasi, detail, dan kuis |
| `markerId` | int | Kunci yang memetakan motif ke hasil deteksi AR |
| `name`, `category`, `shortDescription` | string | Nama, unsur motif, dan deskripsi yang ditampilkan di UI |
| `meaning`, `history` | string | Filosofi dan sejarah. `history` dikosongkan untuk 6 motif bawaan karena belum ada sumber terverifikasi, sehingga bagian Sejarah tidak ditampilkan |
| `material`, `coloring` | string | "Bahan Dasar" dan "Jenis Pewarnaan" yang tampil di halaman Detail |
| `imagePath` | string nullable | Relatif terhadap `assets/`, dipakai sebagai gambar 2D sekaligus target deteksi |
| `modelPath` | string nullable | Relatif terhadap `assets/`, dimuat oleh Filament |

Pengguna tetap dapat menambah motif sendiri lewat alur **Tambah Motif**.

### Struktur `assets/data/quiz_questions.json`

Bank soal bawaan untuk motif bawaan. Saat ini berisi **30 soal (Paket 1–3, 5 soal per motif)**. Setiap sesi kuis menggabungkan bank ini dengan soal buatan pengguna, lalu menampilkan **maksimal 10 soal acak**:

| Field | Tipe | Keterangan |
|---|---|---|
| `id` | int | Identitas soal di dalam bank; konvensi `paket × 100 + nomor` (Paket 1 = 101–110, Paket 2 = 201–210, Paket 3 = 301–310) |
| `package` | int | Nomor paket (1, 2, atau 3) — hanya untuk pengelompokan, tidak dibaca aplikasi |
| `batikId` | int | Motif asal soal; memakai `id` motif bawaan (1–6) |
| `prompt` | string | Pertanyaan yang ditampilkan |
| `options` | array of 4 string | Empat pilihan jawaban, urut A–D |
| `correctOptionIndex` | int | Indeks jawaban benar (0–3) |

Untuk menambahkan paket berikutnya, cukup tambahkan entri baru ke array yang sama dengan `id` unik (konvensi `paket × 100 + nomor`). Tidak ada kode yang perlu diubah.

### Folder di luar modul `app`

| Folder | Isi | Peran |
|---|---|---|
| `batik_collections/` | 6 foto motif sumber | Referensi dan dokumentasi materi visual |
| `markers_for_printing/` | Marker ArUco cetak dari era motif bawaan (tidak lagi didaftarkan aplikasi) | Peninggalan dari iterasi awal, kini tidak terpakai |

---

## Menambah Motif

### Menambah motif bawaan (opsional, sebagai developer)

1. Taruh foto motif ke `app/src/main/assets/images/` dan model 3D `.glb` ke `app/src/main/assets/models/`.
2. Tambahkan entri baru di `app/src/main/assets/data/batik.json`. `id` dan `markerId` **1–6 sudah dipakai** enam motif bawaan, dan motif custom memakai offset `1000+`, jadi gunakan nilai unik di luar rentang tersebut.
3. Build ulang. Tidak ada kode yang perlu diubah, karena deteksi AR, Koleksi, Detail, dan Kuis membaca daftar yang sama.

> Enam motif bawaan saat ini sudah terisi lengkap. Contoh entri ada di berkas `batik.json`; `history` boleh dikosongkan bila belum ada sumber terverifikasi, dan halaman Detail akan menyembunyikan bagian tersebut.

> **Tips:** foto target sebaiknya beresolusi wajar, pencahayaan merata, dan tidak terlalu ramai agar ORB dan RANSAC menghasilkan cukup inlier. Motif dengan tekstur sangat berulang, misalnya garis tipis rapat, lebih sulit terdeteksi.

### Menambah motif dari aplikasi sebagai pengguna

Pengguna memilih foto melalui **Koleksi lalu Tambah Motif**. Alurnya:

1. Foto dipilih lewat `ActivityResultContracts.GetContent`, lalu **rotasi EXIF diterapkan** (`decodePickedImage`) — foto tersimpan dalam orientasi yang sama seperti dilihat kamera di dunia nyata.
2. Saat **Simpan Motif** ditekan, form diganti panel proses; tiap langkah di bawah ditampilkan satu per satu (`SaveStage`).
3. Foto disalin ke `filesDir/custom_images/<uuid>.jpg` dengan JPEG quality 90.
4. `TexturedCubeGlbGenerator` membuat model kubus 5 cm bertekstur secara on-device, berupa glTF 2.0/GLB valid dengan 6 sisi, tekstur 512 px yang di-center-crop, JPEG quality 85, material `metallic 0.0` dan `roughness 0.8`, serta sampler clamp dengan filtering linear satu tingkat; keluarannya ditulis ke `filesDir/custom_models/<uuid>.glb`. (Saat dimuat di AR, tekstur diikat runtime dari foto sumber — lihat [Perbaikan kubus hitam](#perbaikan-kubus-hitam-ikatan-tekstur-runtime-definitif) — sehingga rendering tidak bergantung decode gambar embedded.)
5. Baris `CustomMotifEntity` ditambahkan ke Room.
6. Foto didaftarkan sebagai target deteksi AR **saat itu juga** (`MotifRepository.registerDetectorTarget`) — ORB dihitung sekali, dan referensi **di-downscale ke maks. 1600 px/sisi** agar sejalan dengan skala frame kamera.
7. Bila bagian soal tercentang, soal kuis ditautkan ke `batikId` = combined id motif.

Motif bawaan dan motif custom tidak akan pernah bentrok. Repository custom memakai offset ID `CUSTOM_ID_OFFSET = 1000` untuk kedua field, yaitu `id` maupun `markerId`.

### Perbaikan kubus hitam: ikatan tekstur runtime (definitif)

GLB custom yang dibuat on-device ternyata **strukturnya sah** (sampler satu tingkat, tekstur JPEG valid dan berwarna) — namun pada sebagian perangkat jalur **decode gambar embedded gltfio** (stb_image) gagal menghasilkan tekstur yang terpakai, sehingga kubus di-render **hitam polos** meski geometri/materi di dalam GLB identik dengan yang tampil benar (terbukti on-device: dua GLB berstruktur identik, satu tampil, satu hitam; tekstur embedded keduanya berwarna normal). Perbaikan berlapis:

1. **Ikatan tekstur runtime** (`ModelLoader` → `bindSourceTexture`): saat GLB custom dimuat, foto sumber di `custom_images/<uuid>.jpg` di-decode, di-center-crop kotak 512 px (persis mapping UV kubus), di-upload sebagai tekstur GPU RGBA8, lalu **diikat langsung ke material** (`baseColorMap` + `baseColorIndex`, parameter ubershader gltfio yang diverifikasi di binary versi terpasang). Rendering tidak lagi bergantung decode embedded sama sekali — menentukan untuk motif baru **dan** GLB lama yang sudah tersimpan (tanpa perlu regenerate).
2. **Generator menulis sampler satu tingkat** (`minFilter 9729`, tanpa mipmap) — laik untuk alat/browser GLB apa pun.
3. **Migrasi sekali-per-upgrade** (`JelajahBatikJambiApp` → `MotifRepository.repairLegacyCustomGlbs()`): pada peluncuran pertama setelah update, GLB custom yang masih membawa sampler mipmapped (dideteksi `render/GlbSampler.kt`, murni, diuji di JVM) di-generate ulang dari foto sumber dengan generator yang sudah diperbaiki, ditimpa secara atomik; berkas yang sudah benar (9728/9729) tidak disentuh.

### Mengedit motif dari aplikasi

**Kelola Motif** (dari Koleksi) membuka `edit_motif/{batikId}` untuk motif bawaan maupun custom — layar Detail dan Kuis tidak lagi punya akses edit. Cara kerjanya:

1. Nilai saat ini dimuat dari `MotifRepository` dan mengisi form. Kolom yang dibiarkan kosong dianggap tidak diedit, sehingga nilai asli dipertahankan (`applyBatikOverride`).
2. **Motif bawaan** ditulis sebagai baris di tabel overlay `batik_overrides` dengan `batikId` sebagai primary key — `assets/data/batik.json` tidak pernah diubah. `id` dan `markerId` tidak dapat diedit agar deteksi AR, `DiscoveryEntity`, dan kuis tetap konsisten.
3. **Motif custom** di-update langsung di `custom_motifs`; bila foto diganti, berkas `custom_images/<uuid>.jpg` ditimpa dan GLB digenerate ulang, sehingga tidak ada berkas yatim.
4. Foto hasil edit motif bawaan ditulis ke `filesDir/edited_images/{batikId}.jpg` dan ditimpa pada setiap edit.
5. `ImageTargetDetector.updateReferenceImages()` mengganti referensi berdasarkan id, sehingga foto baru langsung menjadi target deteksi **tanpa restart**.
6. Tombol **Kembalikan ke asli** (motif bawaan saja) menghapus baris override beserta berkas foto edit, lalu nilai bawaan kembali dipakai.
7. Bagian **Soal Kuis untuk Motif Ini** memuat daftar soal lewat `CustomQuizQuestionDao.observeByBatikId()` (Flow, jadi perubahan dari layar lain langsung terlihat): **Edit** membuka `edit_quiz_question/{questionId}`, **Hapus** menghapus baris soal lewat dialog konfirmasi, dan **Tambah Soal** membuka `create_quiz?batikId={batikId}` dengan motif sudah terpilih.

### Menghapus motif custom

Tombol merah **Hapus Motif** (di layar Edit Motif maupun **Kelola Motif**) hanya muncul/aktif untuk motif buatan pengguna **dan** hanya bila jumlah motif (bawaan + custom) lebih dari 1 — `EditMotifUiState.canDelete` / `ManageMotifRow.canDelete` menjaga aplikasi tidak pernah kehabisan motif. Setelah dialog konfirmasi, `MotifRepository.deleteCustomMotif()` meniadakan semuanya dalam satu berkas masuk:

1. Baris `custom_motifs` (dan otomatis seluruh override/identitas custom).
2. Seluruh soal kuis terikat (`deleteByBatikId` pada `custom_quiz_questions`) — tidak ada soal yatim.
3. Catatan penemuan (`deleteByBatikId` pada `discoveries`) — motif langsung hilang dari Koleksi.
4. Berkas foto dan GLB — hanya dihapus bila berada di direktori upload milik aplikasi (`custom_images/`, `custom_models/`), aturan yang sama dengan reset foto edit.
5. `removeDetectorReferenceImages()` pada detektor bersama (dimiliki `MotifRepository`) — foto motif berhenti menjadi target deteksi di sesi AR mana pun, dan `ArViewModel` membuang entri referensi usangnya.

---

## Penyimpanan Data

Database bernama **`jelajah_batik_jambi.db`**, versi **6**, dengan `exportSchema = false`.

| Entity | DAO | Fungsi |
|---|---|---|
| `DiscoveryEntity` | `DiscoveryDao` | Motif yang sudah pernah dipindai, dengan `batikId` sebagai primary key dan `discoveredAt`. Memakai `OnConflictStrategy.IGNORE`, sehingga pemindaian ulang tidak menimpa waktu penemuan asli. |
| `CustomMotifEntity` | `CustomMotifDao` | Motif buatan pengguna, berupa path gambar dan model GLB di storage internal, plus kolom `meaning`, `history`, `material`, dan `coloring` untuk hasil edit. |
| `CustomQuizQuestionEntity` | `CustomQuizQuestionDao` | Soal kuis buatan pengguna, dengan `optionA` sampai `optionD` plus indeks jawaban benar dan `batikId` yang menautkan soal ke motif (`DEFAULT -1` untuk soal lama sebelum keterikatan motif jadi wajib). |
| `BatikOverrideEntity` | `BatikOverrideDao` | Overlay hasil edit motif bawaan, dengan `batikId` sebagai primary key. Kolom kosong berarti "tidak diedit", sehingga nilai dari `batik.json` tetap dipakai. |

Migrasi eksplisit disediakan lewat **`MIGRATION_3_4`** (membuat tabel `batik_overrides` dan menambah kolom `meaning`/`history` pada `custom_motifs`), **`MIGRATION_4_5`** (menambah kolom `batikId` pada `custom_quiz_questions`, dengan `DEFAULT -1` agar soal lama tetap dianggap tidak terikat motif), dan **`MIGRATION_5_6`** (menambah kolom `material`/`coloring` pada `custom_motifs` dan `batik_overrides`, dengan `DEFAULT ''` pada tabel override agar baris lama tetap memakai nilai bawaan), sehingga data penemuan, motif custom, dan soal kuis pengguna **tetap bertahan** saat naik dari versi 3 ke 6. `fallbackToDestructiveMigration(true)` masih dipertahankan sebagai jaring pengaman untuk versi berikutnya, tetapi **setiap kenaikan versi wajib menyertai migrasi eksplisit**, lihat [Catatan dan Batasan](#catatan-dan-batasan).

Hasil edit motif bawaan disimpan sebagai berkas terpisah di `filesDir/edited_images/{batikId}.jpg`, sehingga reset "Kembalikan ke asli" cukup menghapus baris override dan berkas tersebut.

---

## Navigasi

**Dua belas rute**, ditransisikan dengan fade dan slide horizontal selama 200 ms.

| Rute | Layar | Tujuan |
|---|---|---|
| `home` | Home | Titik masuk: Mulai Jelajah, Koleksi Batik, Tentang |
| `ar` | AR Scanner | Kamera dengan overlay 3D, mendasarui navigasi ke detail dan kuis |
| `collection` | Koleksi | Daftar motif, mendasarui navigasi ke detail, kuis, tambah motif, kelola motif, dan kelola soal kuis |
| `detail/{batikId}` | Detail | Informasi lengkap satu motif (mode tampil saja — tanpa ikon edit, khusus kelola) |
| `edit_motif/{batikId}` | Edit Motif | Form edit teks dan foto, kelola soal terkait, dan hapus motif custom |
| `quiz?batikId={id}` | Kuis | `batikId` hanya menandai asal scan; setiap sesi menampilkan maksimal 10 soal acak dari bank bawaan + soal pengguna |
| `create_quiz?batikId={id}` | Buat Soal | Menambah soal milik pengguna; `batikId` opsional untuk pre-select motif |
| `manage_custom_quiz` | Kelola Soal Kuis | Daftar semua soal milik pengguna: edit, hapus, tambah |
| `edit_quiz_question/{questionId}` | Edit Soal Kuis | Mengubah satu soal, termasuk motif terkaitnya |
| `add_motif` | Tambah Motif | Menambah motif milik pengguna |
| `manage_motifs` | Kelola Motif | Daftar semua motif (termasuk yang belum ditemukan): edit, hapus |
| `about` | Tentang | Informasi aplikasi |

Parameter opsional pada rute kuis dan buat soal memakai `defaultValue = -1` dan bukan `null`, karena `NavType.IntType` tidak dapat dideklarasikan nullable.

---

## Pengujian

### Unit test di `app/src/test`

| Berkas | Cakupan |
|---|---|
| `MarkerConfirmationTrackerTest` | State machine konfirmasi dan hilang marker |
| `ArRenderPoseTest` | Aturan tampil/hilangnya objek 3D: Tracking dan MarkerLost memakai pose, Searching/Error/MarkerDetected/Initializing menyembunyikannya |
| `PoseSmootherTest` | Lerp posisi, slerp rotasi, quaternion double-cover, dan reset |
| `BatikJsonParsingTest` | Parsing `batik.json`, dengan parser dipisah sebagai fungsi murni |
| `BatikOverrideMergeTest` | Aturan merge motif bawaan + override + custom: field kosong mempertahankan nilai asli, dan reset mengembalikan data bawaan utuh |
| `BuiltInQuizParsingTest` | Parsing bank soal bawaan: field lengkap, indeks jawaban, serta penolakan entri dengan jumlah opsi salah atau indeks di luar rentang |
| `QuizSessionTest` | Aturan sesi kuis: maksimal 10 soal, tanpa duplikat, seluruh pool bila kurang dari 10, dan urutan/subset berbeda tiap sesi |
| `GlbSamplerTest` | Parser sampler GLB untuk perbaikan kubus hitam: membedakan `minFilter` mipmapped lama (9987) dari satu tingkat (9729), dan aman terhadap berkas rusak |
| `NativeSupportTest` | Kontrak inisialisasi Filament/gltfio: kegagalan pustaka native ditangkap dan dicatat, tidak pernah dilempar atau diulang |
| `EditMotifUiStateTest` | State form edit: validasi isian, konversi nilai, dan guard hapus motif (bawaan tak bisa dihapus, motif terakhir aman) |
| `CreateQuizUiStateTest` | Gerbang simpan Buat Soal: prompt, empat opsi, dan motif wajib terpilih |
| `EditQuizQuestionUiStateTest` | Gerbang simpan Edit Soal: sama, plus soal lama tanpa motif wajib memilih dulu |
| `ArStatusIndicatorTest` | Pill status sticky "Motif ditemukan" setelah temuan pertama, dan Error tetap ditampilkan apa adanya |
| `ExampleUnitTest` | Smoke test bawaan template |

Total **70 unit test**.

### Instrumentation test di `app/src/androidTest`

| Berkas | Cakupan |
|---|---|
| `AppNavHostTest` | Navigasi end-to-end dari Home ke Tentang dan kembali |
| `HomeScreenTest` | Elemen dan aksi layar Home |
| `QuizScreenComposablesTest` | State kuis dan empty state, memakai state yang dibangun manual agar tidak bergantung pada data Room tersimpan |
| `ExampleInstrumentedTest.kt` | Smoke test bawaan template |

Menjalankan:

```bash
./gradlew test                     # unit test
./gradlew connectedAndroidTest     # butuh perangkat atau emulator aktif
./gradlew test connectedAndroidTest # keduanya
```

---

## Metode Pengembangan

### Model yang Digunakan

Proyek ini dikembangkan dengan model **Agile dan Incremental (pengembangan iteratif) yang diperkuat prototyping**, dengan urutan fase yang menyerupai Waterfall. Alasan penilaian ini bukan asumsi, melainkan dapat ditelusuri langsung dari artefak di repositori.

### Bukti dari Repositori

| Observasi | Lokasi | Kesimpulan |
|---|---|---|
| Kode merujuk ke spesifikasi bernomor §1 sampai §59 | `§7`, `§9-13`, `§14`, `§15`, `§16`, `§25`, `§26`, `§27`, `§29`, `§30`, `§31`, `§33`, `§35`, `§36-37`, `§38`, `§45-46`, `§49`, `§50`, `§52`, `§53`, `§56`, `§59` di seluruh `*.kt` | Ada dokumen spesifikasi bernomor yang menjadi sumber kebutuhan |
| Sejumlah fitur berasal dari permintaan pengguna yang sangat spesifik dan dikutip verbatim | "tambahkan motif dengan upload .jpg", "opsi untuk buat kuis nya", "ketika klik mulai kuis pertanyaan sesuai dengan motif", "tambah suara saat tombol di..." | Fitur ditambahkan **bertahap** dari feedback stakeholder, ciri khas Agile |
| Keputusan teknis berubah setelah pengujian di lapangan | `ArViewModel.kt`: "per explicit user request, after repeated testing showed that's what's actually wanted, rather than a separate printed ArUco marker" | **Prototyping** menghasilkan umpan balik yang mengubah desain |
| Artefak dari versi prototyping lama masih dipertahankan | `ArucoDetector.kt` masih ada meski jalur aktif kini `ImageTargetDetector.kt` | Evolusi iteratif yang tidak menghapus jejak eksperimen |
| Cakupan fitur secara eksplisit dilingkupi sebagai MVP | `BatikRepository.kt` §45, `AppDatabase.kt` §56, `AssetImage.kt` §56 | Pengiriman bertahap dengan batas ruang lingkup yang jelas |
| Test dipetakan eksplisit ke item spesifikasi | `AppNavHostTest.kt` "Covers §52's 'Navigation' instrumentation item", `HomeScreenTest.kt` "Covers §52's 'Home screen'" | **Requirement traceability**, tahap validasi yang terukur |
| Logika murni dipisah agar bisa diuji tanpa Android | `parseBatikJson`, `MotifDetector`, `MarkerConfirmationTracker`, `Vector3` dan `Quaternion` | Fase pengujian spanned sejak awal desain |
| Metrik kinerja dan instrumentasi tersedia | `DebugMetrics.kt` §50 dengan `detectionMs`, `poseMs`, `processingFps`, plus FPS cap di §35 | Fase **evaluasi kinerja** sebagai bagian dari validasi |
| Konten budaya tidak dikarang | §38 di `BatikData.kt`, `QuizQuestion.kt`, `CustomMotifRepository.kt` | **Validasi konten** dengan gerbang rilis yang jelas |
| Utang teknis dan risiko dicatat, bukan disembunyikan | §56 "revisit before any release", catatan signing `release` di `app/build.gradle.kts` | Fase **pemeliharaan** sudah disiapkan sejak awal |

### Pemetaan Fase MDLC ke Aktivitas dan Bukti

```mermaid
flowchart TD
    A["1. Analisis Kebutuhan"] --> A1["Identifikasi tujuan: edukasi budaya Jambi via AR"]
    A1 --> A2["Spesifikasi bernomor §1-§59"]
    A2 --> B["2. Desain Sistem"]
    B --> B1["Pipeline AR: deteksi, pose, render"]
    B --> B2["Skema Room dan repository"]
    B --> B3["Pemisahan engine dan UI, logika murni untuk test"]
    B --> C["3. Prototyping"]
    C --> C1["ArUco dicoba lebih dulu"]
    C1 --> C2["Evaluasi di lapangan: kurang memuaskan"]
    C2 --> C3["Pivot ke ORB image-target detection"]
    C3 --> D["4. Implementasi Bertahap"]
    D --> D1["Iterasi 1: alur AR dasar dan model 3D"]
    D1 --> D2["Iterasi 2: kuis dan detail"]
    D2 --> D3["Iterasi 3: tambah motif, soal kuis, suara, gestur"]
    D3 --> E["5. Validasi dan Pengujian"]
    E --> E1["Unit test logika murni"]
    E --> E2["Instrumentation test dipetakan ke §52"]
    E --> E3["Evaluasi kinerja lewat DebugMetrics"]
    E --> E4["Validasi kontenbudaya ditandai belum terverifikasi"]
    E --> F["6. Pemeliharaan dan Persiapan Rilis"]
    F --> F1["Backlog utas: migrasi Room, signing produksi, verifikasi konten"]
```

### Matriks Keterlacakan Kebutuhan

| Sec | Topik | Bukti Implementasi |
|---|---|---|
| §7 | Layar AR dan panel informasi | `ArScreen.kt`, `ArControls.kt` |
| §9-13 | Panel ringkasan motif, tombol kuis dan detail | `ArInformationPanel.kt`, `ArViewModel.kt` |
| §14 | Detail motif | `DetailScreen.kt` |
| §15 | Koleksi menampilkan motif yang ditemukan | `CollectionViewModel.kt` |
| §16 | Simpan penemuan saat motif terkonfirmasi | `DiscoveryRepository.kt`, `DiscoveryEntity.kt`, `ArViewModel.kt` |
| §25 | Pencahayaan, IBL belum tersedia | `SceneController.kt` |
| §26 | Hapus model dari scene saat hilang | `RenderLifecycle.kt` |
| §27 | Interaksi 3D, putar, geser, zoom | `Pose.kt`, `ObjectGestures.kt`, `ArScreen.kt` |
| §29 | Pill status | `ArStatusIndicator.kt` |
| §30 | Reticle area pindai | `MarkerReticle.kt` |
| §31 | Kontrol senter | `ArControls.kt` |
| §33 | Filament gagal inisialisasi, deteksi tetap jalan | `FilamentView.kt`, `RenderLifecycle.kt` |
| §35 | Pembatasan FPS pemrosesan | `ArController.kt` |
| §36-37 | Debounce konfirmasi dan kehilangan marker | `MarkerConfirmationTracker.kt` |
| §38 | Konten belum diverifikasi memakai placeholder jujur | `BatikData.kt`, `QuizQuestion.kt`, `CustomMotifRepository.kt` |
| §45-46 | Offline-first tanpa backend, konten bawaan | `BatikRepository.kt` |
| §49 | Animasi masuk model | `RenderLifecycle.kt` |
| §50 | Overlay metrik debug | `DebugMetrics.kt` |
| §52 | Instrumentation test navigasi dan Home | `AppNavHostTest.kt`, `HomeScreenTest.kt` |
| §53 | Frame loop mengikuti lifecycle aplikasi | `RenderLifecycle.kt` |
| §56 | Trade-off MVP: destructive migration dan tanpa library gambar | `AppDatabase.kt`, `AssetImage.kt`, `BatikRepository.kt` |
| §59 | Penyempurnaan UI, transisi layar | `AppNavHost.kt` |

### Mengapa Bukan Waterfall Murni

Waterfall murni akan mengunci kebutuhan di awal. Faktanya, fitur besar seperti **tambah motif**, **buat soal kuis**, **efek suara**, dan **geser serta zoom objek** seluruhnya berasal dari permintaan midway, dan keputusan deteksi pun berubah setelah evaluasi. Namun proyek ini **bukan** Agile tanpa disiplin, karena:

- Kebutuhan tetap didokumentasikan di spesifikasi bernomor, bukan hanya di kepala atau obrolan.
- Setiap item spesifikasi ditelusuri ke kode dan, bila memungkinkan, ke test.
- Batas lingkup MVP ditegaskan eksplisit untuk mencegah feature creep.

Kesimpulannya: **incremental delivery dengan traceability**, aided oleh prototyping pada keputusan teknis berisiko tinggi.

### Catatan Metodologis

Dokumen spesifikasi asli bernomor §1 sampai §59 **tidak disertakan** dalam repositori ini. Seluruh uraian metode di atas adalah rekonstruksi berdasarkan bukti yang tertinggal di komentar kode dan struktur berkas. Menyertakan dokumen spesifikasi tersebut ke dalam repositori akan membuat penjelasan ini dapat diverifikasi secara penuh.

---

## Catatan dan Batasan

- **Konten budaya sebagian belum diverifikasi.** Enam motif bawaan sudah memakai nama, unsur motif, bahan dasar, pewarnaan, deskripsi, dan filosofi yang diberikan; bagian **Sejarah** sengaja dikosongkan karena belum ada sumber terverifikasi. Untuk motif buatan pengguna, `meaning` dan `history` masih *placeholder* sampai pengguna mengisinya di layar Edit. Soal bawaan menguji pemahaman motif (filosofi, unsur, dan perilaku), sedangkan soal buatan pengguna dapat menguji apa pun yang ditulis pengguna.
- **Signing `release` belum produksi.** Build `release` memakai keystore debug dan optimasi dimatikan, hanya agar bisa di-*install* lokal via `adb`. Ganti dengan konfigurasi signing asli sebelum distribusi.
- **Migrasi Room sebagian eksplisit.** `MIGRATION_3_4` (v3 → v4), `MIGRATION_4_5` (v4 → v5), dan `MIGRATION_5_6` (v5 → v6) sudah tersedia dan menjaga data pengguna, tetapi `fallbackToDestructiveMigration(true)` masih aktif sebagai fallback. Kenaikan versi berikutnya **wajib** menyertai migrasi eksplisit agar data penemuan, motif custom, dan soal kuis tidak terhapus.
- **Ukuran fisik diasumsikan konstan 0,20 meter.** Posesi 3D akurat secara relatif, tetapi proporsi terhadap dunia nyata hanya pendekatan karena foto tidak membawa metadata ukuran.
- **Asumsi geometri kamera.** `solvePnP` dijalankan tanpa koreksi distorsi lens. Pada kamera dengan distorsi kuat, akurasi pose menurun.
- **Reticle adalah aproksimasi.** Kotak 4-sudut mengasumsikan preview memenuhi frame secara seragam, sehingga dapat sedikit menyimpang dari tepi motif.
- **Kamera bersifat wajib.** `android.hardware.camera` ditandai `required`, sehingga aplikasi tidak bisa dipasang di perangkat tanpa kamera.
- **Pemindaian butuh cahaya yang baik.** Deteksi ORB dan RANSAC sensitif terhadap pencahayaan rendah, blur, dan motif dengan tekstur berulang sangat rapat. Gunakan kontrol senter yang tersedia di layar AR.
- **Hak cipta aset.** `batik_collections/` dan aset 3D digunakan untuk keperluan edukasi. Pastikan hak penggunaan sudah sesuai sebelum publikasi.

---

## Lisensi

Hak cipta dilindungi. Aset 3D dan data motif digunakan untuk keperluan **edukasi**. Penggunaan, modifikasi, dan distribusi mengikuti ketentuan lisensi yang berlaku.
