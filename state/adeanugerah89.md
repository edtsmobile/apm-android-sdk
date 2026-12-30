# State — adeanugerah89

> State kerja pribadimu. Satu file per orang. Cap ~100 baris. Selesai → rotasi ke archive/.

## Now

- **Objective:** sesi pengujian di emulator. **Blokir rilis terakhir (checklist no. 15) TUTUP**, dan
  dua cacat P0 ditemukan + diperbaiki + diverifikasi ulang di device (baris **A24**).
- **Active feature:** **A59 🔵 2026-12-18** (verification app → staging `mapm.sg-edts.com` via `local.properties`; see FEATURES.md A59 for the open items). Before it: **A58 ✅ 2026-12-17** (emulator uploads: stale global proxy, no SDK change; committed and pushed to `master`). Before it: **A57 ✅ 2026-12-16** (crash code names skip the PII patterns; committed and pushed to `master`, apm-docs `664c20c`). Before it: **A56 ✅** (`app_packages`, `db45ce0`). Before it: **A23 ✅ 2026-12-09** (`:app:uploadNativeSymbols`, checked end to end against apm-backend feat-031; commit `2c71569`, di-push ke `origin/master` 2026-12-09). Sebelumnya: A19/A50 (upload `mapping.txt` ke endpoint backend) — 🟠 2026-11-27: skrip CI diarahkan ke `POST /v1/apps/{id}/symbols?platform=android` + `X-APM-Upload-Token`, diuji ujung ke ujung terhadap `cmd/symbolupload` asli (upload, idempotent, 401, 409, server mati). **Belum di-commit** (aturan never auto-commit). Sisa: secret repo `APM_SYMBOL_UPLOAD_URL`/`APM_SYMBOL_UPLOAD_TOKEN`; retrace di backend (feat-029 separuh kedua); salin ulang `docs/01` dari apm-docs setelah perubahan §8 di sana di-commit.
- **Status:** A1–A22 ✅ kecuali **A19 🟠** · **A24 ✅** · **A30 ✅** · **A27 🟠** (JVM selesai + terbukti di device; native tanpa breadcrumbs menunggu keputusan) ·
  **A31 ✅** · **A35 ✅** · **A32 ✅** · **A33 ✅** · **A28 ✅** · **A29 ✅** · **A36 ✅** (2026-12-07) · **A40 ✅** · **A39 ✅** · **A23 ✅** (2026-12-09) · **A50 ✅** (2026-12-21) · **A60 ✅** (2026-12-21) · **A61 ✅** (2026-12-21, CI flake) · **A62 ✅** (2026-12-21, CI flake) · **A63 ✅** (2026-12-21) · **A64 ✅** (2026-12-21) · ⬜ **A34, A37, A42** · **A26 ✅** · **A38 ✅** · **A41 ✅** · **A43 ✅** (2026-10-22, `internal` + `explicitApi()`; di `origin/master` lewat `abf4166`) · **A49 ✅** (SEC-03b) · **A55 ✅** (2026-12-11, frame crash JVM dari `throwable.stackTrace`; cek device ulang belum). Checklist device (21 item): **18 ☑**, 1 separuh (no. 1, device fisik), 2 belum (no. 2 rooted, no. 6 OOM kill).
- **Last verify:** `HARNESS_VERIFY: PASS (all)` 2026-12-09 setelah A23, unit test 0 gagal. Sebelumnya: `HARNESS_VERIFY: PASS (all)` · 616 unit test, 0 gagal (2026-11-27, setelah A44; `ApmBootstrapMarkersTest` + `SyncSchedulerTest` gagal sekali di satu run penuh lalu lulus di 4 run berikutnya — flake belum dijelaskan) · `connectedDebugAndroidTest` 12/12 (AVD API 36) · run perangkat vs apm-ingest 2026-10-06: checklist 4, 8, 9, 12, 17, 18 ☑; 10 ☑ setelah A46 · **A46 ✅ · A48 ✅** (menunggu review); 19, 20, 21 ◨; 6 tak bisa dibuat di AVD. Envelope sungguhan
  terakhir diterima dari device 2026-09-11 (`schema_version:1`, gzip).

Dua cacat P0 sesi 2026-09-11 (A24) dan detailnya: [archive/sessions/2026-09-11-device-testing.md](../archive/sessions/2026-09-11-device-testing.md).

## Next step

**Sesi 2026-09-30 (review vs apm-docs):** `docs/00,01,02` disalin dari `apm-docs` (sekarang identik;
belum di-commit). Dua gap SDK ditemukan dan dicatat sebagai baris baru, **belum dikerjakan**:

- **A30 ✅** (MOB-03) — selesai, menunggu review. Baris baru hasil verifikasi vs docs: **A29** (SEC-07 backup,
  butuh keputusan Anda: `noBackupFilesDir` vs perbaiki path + dokumentasi), **A31** (config `max_batch`/
  `upload_interval_s`/sampling tidak dipakai), **A32** (cold start `lifecycle` iOS vs `performance` Android,
  tanya backend), **A33** (`error_domain`/`error_code` konstan). Urutan usulan berikutnya: A27 → A31.
- **A27 🟠** — sisi JVM **selesai** (351 test, `PASS (all)`); event `crash` kini membawa `breadcrumbs` + `breadcrumbs_dropped:"0"`.
  Sisa: (1) **native tanpa breadcrumbs, sengaja** — butuh keputusan Anda (persist snapshot sebelum crash vs terima kosong);
  (2) **uji di device** (checklist no. 17) — tidak ada emulator terhubung hari ini.
- **A31 ✅** — `max_batch` dan `upload_interval_s` kini dipakai (device: no. 18). **A34 ⬜** sampling: butuh field sample-rate di kontrak.
- **Cross-check repo backend (2026-10-02)** — hasil lengkap di `FEATURES.md`: **A35 ✅** (ts_client crash native), **A31** diperbaiki
  (interval `Double`), **A28** terjawab (backend: `session_id` per envelope), **A32** terjawab (tak ada yang membaca; ikut iOS = `lifecycle`),
  baru **A36** (nama SDK `apmkit-android` vs `apm-android-sdk`, butuh keputusan) dan **A37** (SEC-14 butuh field kontrak).
  **A32 ✅** (cold start `lifecycle`), **A33 ✅** (error_domain/code asli, `tls_version`, `reused_connection`). Baru **A38** (iOS kirim `req_headers`
  tak berdokumen). **A28 ✅** (session per event; keputusan di CONSTITUTION 2026-10-02) — mengubah **format file antrean di disk**
  (`{"event","session_id"}`, file lama tetap terbaca) dan menambah stempel session di `ApmBootstrap`. Baru **A39**: `app.version`, `user_id`,
  OS version juga di-stempel saat upload (kasus `user_id` = pertanyaan privasi). Butuh keputusan Anda: **A29** (backup), **A36** (nama SDK),
  **A27 native**. (A38 dan A39 `user_id` sudah diputuskan.)
- **A29 🟠** — antrean + cache config pindah ke `noBackupFilesDir` (keputusan saya, rekomendasi sebelumnya; koreksi bila salah), dengan migrasi dari
  `filesDir`. Dokumen resmi Android dicek. **A36 🟠**: nama tetap `apm-android-sdk` (keputusan Anda); `SdkIdentity.NAME` jadi satu sumber.
  Yang tersisa ada di repo lain (read-only): `apm-ingest/readapi.py:488` perlu key `"apm-android-sdk"`. **A40 🟠**: state SDK (`install_id`, dll.) pindah ke `noBackupFilesDir/apm-state.json` (opsi b; koreksi bila salah), migrasi hanya pada update asli.
  Asumsi belum terbukti di device: install hasil restore punya `firstInstallTime` ≈ `lastUpdateTime` (checklist 20).
- **A28 ⬜ (tunggu jawaban backend)** — `session_id` di-stamp saat envelope dibangun, jadi crash native
  dan backlog offline tercatat di sesi pelapor. Tanya tim backend/`apm-ingest`: per envelope atau per event?
- Belum diperiksa: apakah CONSTITUTION/INTEGRATION perlu memuat koreksi cakupan MOB-01 (hanya
  `OkHttpClient` yang dipasangi `networkEventListener()`) — di `02` baru tertulis untuk iOS.

**Tidak ada blokir rilis tersisa.** Yang terbuka sebelumnya:

- **A26 ⬜** (baru, kecil) — upload memakai chunked tanpa `Content-Length`; sebagian gateway
  menolaknya dan backend tidak bisa menilai `413` (`01` §7). Perbaikannya: gzip sekali ke ByteArray
  lalu laporkan panjangnya — sekaligus berhenti mengompresi ulang tiap retry.
- **A19 🟠** — butuh `APM_SYMBOLS_URL` + `APM_CI_TOKEN` sebagai repo secret (dari Anda).
- **A23 ✅** (2026-12-09, di-push `2c71569`) — upload `.so` dari CI; arming CI menunggu secret yang sama dengan A19.
- Checklist device sisa: rooted device (2), OOM kill (6), API 24–29, dan device fisik untuk no. 1.

**Harness pengujian device sekarang bisa diulang:** `TESTING-ON-DEVICE.md` +
`tools/device-testing/local_ingest_server.py`. Emulator **wajib** berjaringan tervalidasi —
dua percobaan sebelumnya salah menyimpulkan "SyncWorker tidak jalan" padahal itu lingkungannya.

## Parked

- **PELAJARAN (sudah jadi aturan di CONSTITUTION 2026-09-07 A17):** komponen yang bergantung
  pada layanan sistem yang tidak dimiliki Robolectric (Keystore, dll) **wajib** punya
  instrumented test. A14 dan A16 sempat ✅ dengan 304 unit test hijau sementara SDK-nya
  sebenarnya tidak menangkap apa pun di device. Unit test hijau bukan bukti untuk komponen
  semacam itu.
- **Emulator `Medium_Phone_API_36.1` mungkin masih berjalan** — saya yang menyalakannya.
  Matikan dengan `adb emu kill` kalau tidak dipakai.
- **Dua keputusan menunggu pemilik proyek** (dari A12, detail di CONSTITUTION 2026-09-07 A12):
  1. **WorkManager memaksa 4 permission ke app host** — `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`,
     `FOREGROUND_SERVICE`, `REORDER_TASKS`. Bertegangan dengan `02` §5 "tanpa wakeup khusus", dan
     akan terlihat di store listing app host. Sudah dikunci test supaya tidak bertambah diam-diam;
     keputusan (terima & dokumentasikan vs tinjau ulang WorkManager) belum diambil.
  2. **`androidx.benchmark:benchmark-macro-junit4` + runner ber-emulator di CI** — tanpa itu
     4 baris budget sisanya tidak akan pernah bisa ditegakkan dan A12 tidak bisa jadi ✅.
- **MOB-22 (sampling per tipe event)** — P1, di luar scope A10. `RemoteConfig.sampling` sudah
  di-decode tapi belum ada yang membacanya. Jadikan baris `FEATURES.md` sendiri.
- **KDoc `DiskEventQueue` salah** soal mtime di-set sebelum rename — kodenya tidak.
  `DiskEventQueueTest` menutupinya dengan `Thread.sleep(5)`. Flake yang menunggu terjadi.
- **`okhttp-tls`** belum diputuskan sebagai dependency test; tanpa itu penolakan pin salah (A15)
  tidak akan pernah terbukti di CI.

## Blockers

- A9b butuh sampel crash native asli untuk validasi parsing tombstone xCrash — tidak tersedia di
  lingkungan ini (tidak ada device/emulator dengan NDK crash trigger). Sudah didiskusikan &
  disetujui user untuk ditunda. Juga perlu approval sebelum menambah dependency
  `com.iqiyi.xcrash:xcrash-android-lib` ke `gradle/libs.versions.toml`.
- Manual checklist device-only bertambah 2 baris dari A10 (no. 10 cold start frame sungguhan,
  no. 11 kill switch end-to-end) — tidak memblokir apa pun, tapi belum bisa dicentang tanpa device.
- Checklist no. 4 (TLS fail-closed) sudah terbukti di unit test A11 (`TlsFailClosedTest`, dengan
  handshake TLS yang benar-benar gagal), tapi tetap ☐ sampai dijalankan terhadap ingest host asli.

## Changes

Sesi sebelumnya dirotasi ke [2026-09-11-device-testing.md](../archive/sessions/2026-09-11-device-testing.md) dan
[2026-10-02-review-vs-apm-docs.md](../archive/sessions/2026-10-02-review-vs-apm-docs.md) (A27/A30/A31).

| File | Change | Why |
|------|--------|-----|
| `SdkStorage.kt`, `UserIdProvider.kt`, `app/build.gradle.kts`, `.gitignore`, `ApmBootstrap.kt` (KDoc) | 5 temuan review ke-2 (CONSTITUTION 2026-10-06) | restore ≠ update untuk queue; handoff identitas di dalam lock; CA debug digenerate; `.kotlin/` di-ignore |
| `docs/00-Overview.md`, `docs/01-Kontrak-Data-API.md`, `docs/02-Mobile-SDK.md` | disalin dari apm-docs `258f681` (identik, `cmp` lolos) | tertinggal sejak 2026-10-05: SEC-03b + tabel vektor, `user_ref` 64-hex, ingest wajib chunked |
| `FEATURES.md` | baris A49 + baris fase "Spec drift (apm-docs 2026-10-12)" | `normalizePath` belum sesuai SEC-03b; belum dikerjakan |
| `Scrubber.kt` (`normalizePath`) | enam aturan SEC-03b berurutan + fallback PII di akhir | mengikuti `02` §6.1.1; sebelumnya hanya UUID / ≥5 digit / pola PII |
| `PathNormalizationVectorsTest.kt` (baru), `ScrubberTest.kt` | 23 vektor + edge; satu test lama yang bertentangan ditulis ulang | bukti A49; 6 negative control dijalankan |
| `CONSTITUTION.md`, `FEATURES.md` | entri keputusan A49; A49 ✅ + bukti | fallback PII dipertahankan (bisa dibalik) |
| `docs/01-Kontrak-Data-API.md`, `docs/02-Mobile-SDK.md` | disalin dari apm-docs `6c573ac` (`cmp` lolos, 00 identik; 01 terakhir berubah untuk basis `crash_info` iOS saja) | tertinggal: rumus `requests` network, `sdk_versions.installs/last_seen`, kontrak upload BE-10, adapter Alamofire (iOS saja) — tidak ada dampak kode ke Android |
| `FEATURES.md` | catatan cross-check 2026-10-14 (+ 10-21: A44, A50; baris A52) di A19/A23/A26/A36/A42/A44/A49; baris baru A50, A51; baris fase baru | hasil sinkron: kontrak symbol backend Mach-O-only, `is_fatal` filter + `drop_reasons` sudah di backend Go, PathNormalizer iOS tanpa fallback email |
| `SdkStorage.kt`, `ApmBootstrap.kt` | `deleteAbandonedNativeCrashDir` + satu panggilan setelah `migrateLegacy` | A47: sisa tombstone xCrash di `filesDir` ikut backup dan tak terbaca apa pun |
| `SdkStorageTest.kt` (+4), `ApmPublicApiTest.kt` (+1) | test hapus, idempoten, tak menyentuh no-backup root, graph `APM.start()` | bukti A47; 2 negative control dijalankan |
| `sdk/build.gradle.kts`, 60 file `sdk/src/main/**` | `internal` pada 91 deklarasi + `kotlin { explicitApi() }`; `public` eksplisit di 5 tipe | A43: compiler menegakkan daftar API yang didukung |
| `CallerSimulator.kt` (test), `RELEASING.md`, `CONSTITUTION.md`, `FEATURES.md` | helper test `internal`; teks RELEASING diperbarui; keputusan 2026-10-22; A43 ✅ + bukti | konsekuensi A43 + dokumentasi |
| `IngestUploader.kt`, `IngestUploaderTest.kt` (+2) | `gzip()` kompres sekali ke `Buffer` → body `ByteString` bertanda panjang; test: tanpa `Transfer-Encoding`, `Content-Length == bodySize`, panjang < JSON | A26: hilangkan chunked; 2 test gagal sebelum perubahan (negative control) |
| `CONSTITUTION.md`, `FEATURES.md` | entri keputusan A26 (2026-11-09); A26 ✅ + bukti | `413` lokal sengaja tidak dikerjakan |
| `MainActivity.kt` (app) | tombol `clearUser (item 21)` | checklist 21 butuh `clearUser()` di device; app uji belum punya tombolnya |
| `FEATURES.md` | A29/A39/A40 🟠→✅ + bukti; checklist 19/20/21 ◨→☑ | run device 2026-11-12 (backup→restore nyata, urutan setUser/clearUser); tidak ada kode SDK berubah |
| `CONSTITUTION.md` | entri 2026-11-12 (penutupan A29/A39/A40) | asumsi `firstInstallTime`≈`lastUpdateTime` kini teramati; catatan pembatas |
| `gradle.properties` | `org.gradle.java.home` → JBR 21 (`~/Library/Java/JavaVirtualMachines/jbr-21.0.11`) | JBR Android Studio kini JDK 25; Kotlin di Gradle 8.13 gagal parse `25.0.4`; `verify.sh build` PASS lagi (2026-11-27) |
| `docs/01-Kontrak-Data-API.md`, `docs/02-Mobile-SDK.md` | disalin dari apm-docs **HEAD `2d93cac`** (bukan worktree: apm-docs punya perubahan 01 yang belum di-commit; `cmp` 02 lolos) | tertinggal sejak `6c573ac`: MOB-12 aturan konektivitas, MOB-28 `clearUser`/atribusi saat capture/blank diabaikan, §4.3 definisi crash vs hang (backend saja) |
| `FEATURES.md` | baris A53 (MOB-12) + A54 (blank `setUser`); tabel Phase boundary diperbarui (A19→A50, A26, A27/A28); baris fase baru | docs usang + spec drift baru dari sinkron; belum dikerjakan |
| `INTEGRATION.md` §4, `README.md` Status | catatan: upload symbol belum bisa dipakai (A50); `0.1.0` sudah rilis | klaim lama "tinggal URL + token" tidak benar lagi sejak 2026-10-14 |
| `UserIdProvider.kt`, `ManualApi.kt`, `ApmBootstrap.kt`, `APM.kt` (KDoc) | `setUser` mengembalikan Boolean, abaikan blank; hook `debugLog` (hanya bila debug logging aktif, tanpa nilai) | A54: `02` MOB-28/SEC-06 |
| `UserIdProviderTest.kt` (+5), `ManualApiTest.kt` (+2), `INTEGRATION.md`, `FEATURES.md` | test + negative control (5 gagal tanpa perbaikan); A54 ✅ | bukti A54 |
| `ReportEventId.kt` (baru), `NativeCrashReporter.kt`, `TerminationDetector.kt` (`ExitInfo.timestamp`, `detect()`), `ApmBootstrap.kt` | `event_id` crash native + termination dari `(kind, package, pid, exit ts)`; JVM tetap acak | A52: crash/termination yang terkirim dua kali (marker hilang) di-dedup backend |
| `ReportEventIdTest` (4), `NativeCrashReporterTest` (+2), `TerminationDetectorTest` (+2), `BuildTerminationEventTest` (+1), `ApmPublicApiTest` (+1 assert), `CONSTITUTION.md`, `FEATURES.md` | test + negative control (2 gagal tanpa perbaikan); entri 2026-11-27; A52 ✅ | bukti A52 |
| `NetworkEventAttrs.kt` (baru), `ManualNetworkReporter.kt` (baru), `ApmEventListener.kt`, `FailureCategory.kt` (overload `Throwable`), `APM.kt` | `APM.reportNetworkRequest`; listener dipindah ke builder attrs bersama | A51: paritas `reportNetworkTask` iOS untuk stack non-OkHttp |
| `ManualNetworkReporterTest` (12, baru), `ApmPublicApiTest` (+1), `INTEGRATION.md`, `DATA-INVENTORY.md`, `CONSTITUTION.md`, `FEATURES.md` | test + negative control (7 gagal); doc: hanya OkHttpClient ber-listener yang tertangkap; A51 ✅ | bukti A51 |
| `SdkHealthWireTest.kt` (baru, 4), `FEATURES.md` | kunci wire `sdk.health` dikunci dari overflow antrean nyata sampai JSON; A44 ✅ tanpa kode produksi; negative control (rename `@SerialName`) 3 gagal | A44: permukaan baca sudah ada di apm-backend; celah yang tersisa di repo ini hanya kunci wire yang belum ada test-nya |
| `ConnectivityBreadcrumbSource.kt` (state machine), `BreadcrumbRingBuffer.kt` (`NETWORK_LIMIT`), `ConnectivityBreadcrumbSourceTest.kt` (3 → 24), `DATA-INVENTORY.md`, `CONSTITUTION.md`, `FEATURES.md` | A53: crumb hanya saat berubah, jendela 5 s, batas separuh buffer, pemetaan transport; 5 mutasi merah → identik → hijau; A53 ✅ | bukti A53 |
| `gradle/scripts/symbol-upload.gradle.kts`, `.github/workflows/ci.yml`, `INTEGRATION.md` §4, `RELEASING.md`, `FEATURES.md` (A19/A23/A34/A50), `CONSTITUTION.md` | upload ke endpoint backend bersama iOS; nama setting ikut APMKit; tanpa rilis placeholder; `Content-Length` + `Expect: 100-continue`; A34 ditunda | apm-backend feat-029 (upload half); uji e2e 2026-11-27 |
| `docs/01-Kontrak-Data-API.md` | disalin dari apm-docs **HEAD `da448cc`** (00 dan 02 sudah identik) | tertinggal sejak `2d93cac`: §4.3 metrik freeze (feat-033), §8 endpoint upload symbol (feat-029), §10 cursor scope dan `issue_moved` (feat-025/026); semuanya sisi backend. Temuan: ANR Android (`crash_type: anr`, `is_fatal: false`) tidak terhitung sebagai crash maupun hang/freeze di backend — perlu keputusan, belum dicatat sebagai baris |
| `FEATURES.md` (A36), state | A36 🟠 → ✅ atas instruksi Anda (2026-12-07); catatan penutup di depan sel Evidence | ingest `83cc017` + backend `93af2fb` sudah memakai `apm-android-sdk` dengan `0.1.0`; sisa satu kalimat doc di apm-docs `01` §2, tidak memblokir |
| `FEATURES.md` (A23, A34, A37), `docs/01-Kontrak-Data-API.md` | keputusan backend 2026-12-07 dicatat: A23 kontrak `.so` disepakati (dibangun setelah retrace feat-029), A34 dan A37 ditunda di kedua platform; docs/01 disalin dari apm-docs (catatan §8 native, §9 sampling dan rotasi; belum di-commit di apm-docs) | apm-backend CONSTITUTION 2026-12-07; dicek tidak menyentuh iOS |
| `FEATURES.md` (A50, A23), `docs/01-Kontrak-Data-API.md` | retrace JVM di apm-backend (feat-029) dicatat; A23 tidak lagi terblokir; docs/01 disalin dari apm-docs (§4.3.1 frame JVM ter-retrace, §8 status) | apm-backend CONSTITUTION 2026-12-08; tidak ada perubahan kode SDK |
| `FEATURES.md` (legenda, A27, Phase boundary) | 🟠 ditambahkan ke legenda; A27 tidak lagi bilang "not run on a device" (checklist 17 ☑ 2026-10-06); Phase boundary: A19 kini menunggu secret repo saja, A50 ⬜ → 🟠, A23 tidak lagi "folded into A50" | status yang ketinggalan dirapikan atas permintaan Anda (2026-12-08); hanya dokumen, tidak ada perubahan kode |
| `docs/01-Kontrak-Data-API.md`, `FEATURES.md` (A50) | docs/01 disalin dari apm-docs **HEAD `76f7bbf`** (00 dan 02 sudah identik): §4.3 ANR Android = hang (apm-backend feat-040); A50 menunjuk commit retrace `046db08` | apm-backend feat-029 dan feat-040 di-push 2026-12-08; tidak ada perubahan kode SDK |
| `FEATURES.md` (A42) | the stale "no `is_fatal` filter yet" sentence marked as 2026-10-05 history; cross-check 2026-12-08: backend `sessions` already counts `lifecycle` rows, an ANR is a hang (feat-040); A42 stays ⬜ on the product decision only | correction asked for 2026-12-08; docs only, no SDK code |
| `docs/01-Kontrak-Data-API.md`, `FEATURES.md` (A23, A50, phase table) | docs/01 disalin dari apm-docs **HEAD `cf86e52`** (00 dan 02 sudah identik; ikut terbawa draf §10 Devices/Releases/Performance dari Jovanes); A23/A50: backend `.so` live (feat-031, `92062e0`), sisa pekerjaan SDK hanya task CI upload | apm-backend feat-031 di-push 2026-12-08; tidak ada perubahan kode SDK |
| `gradle/scripts/symbol-upload.gradle.kts`, `app/build.gradle.kts`, `.github/workflows/ci.yml`, `INTEGRATION.md`, `RELEASING.md`, `CONSTITUTION.md`, `FEATURES.md` (A23, A50, phase table), `archive/features/A23.md` (baru) | task `uploadNativeSymbols` (dipanggil juga oleh `uploadSymbols`); release `debugSymbolLevel = "FULL"`; doc adopter + rilis; A23 ✅ dan detail dirotasi ke archive | A23: kontrak `.so` apm-backend feat-031; diuji ujung ke ujung ke `cmd/symbolupload` asli (uploaded, already_present, no_symbols dilewati, 409/401/server mati/zip hilang gagal) |
| `state/adeanugerah89.md` | A23 ditandai sudah di-commit dan di-push (`2c71569`, `origin/master`); baris "A23 ⬜" di Next step diperbarui | status usang setelah push 2026-12-09 |
| `gradle.properties` | `org.gradle.java.home` dihapus (path JBR 21 pindah ke `~/.gradle/gradle.properties` di mesin ini) | CI gagal di setiap push sejak commit pertama: path Mac `/Applications/Android Studio.app/...` tidak ada di runner ubuntu; `verify.sh build` lokal PASS 2026-12-10 lewat JBR 21 user-level |
| `JvmCrashHandler.kt`, `JvmCrashHandlerTest.kt` (+3), `FEATURES.md` (A55) | frame thread yang crash diambil dari `throwable.stackTrace`, bukan stack hidup handler | A55: backoffice menampilkan frame handler SDK alih-alih titik lempar (ditemukan di klikidm 2026-12-11) |

## 2026-12-16 A56 `app_packages`

| File | What | Why |
|---|---|---|
| `FEATURES.md` | A56 🔵 | started |
| `sdk/.../crash/AppPackages.kt` (new) | `resolve`, `isApp` | one list, one rule (= apm-backend `IsAppClass`) |
| `sdk/.../crash/JvmStackTraceMapper.kt`, `JvmCrashHandler.kt`, `stability/AnrWatchdog.kt`, `internal/ApmBootstrap.kt` | list instead of prefix; `app_packages` on both events | A56 |
| `sdk/.../ApmConfig.kt` | `extraAppPackages` (last, defaulted) | owner's decision: config adds packages |
| `sdk/src/test/...` (`AppPackagesTest` new; mapper, handler, watchdog tests) | 5 new tests + assertions | proof; 8 mutations red |
| `INTEGRATION.md`, `DATA-INVENTORY.md`, `CONSTITUTION.md` | how to add packages; new attr; decision | docs |
| `FEATURES.md`, `archive/features/A56.md` | A56 ✅; A57 also covers `app_packages` | close |

Last verify (2026-12-16, A56): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`, 643 unit tests, 0 failures. Emulator: ANR and
JVM crash queued; `app_packages` not seen on the wire (log line cut at ~800 chars; uploads never reached the local server:
every `SyncWorker` cancelled within ~0.5 s, 275 events queued; not diagnosed, see `archive/features/A56.md`).
`tools/device-testing/server.{crt,key}` regenerated (expired 2026-12-09; git-ignored).

## 2026-12-16 A57 code names in a crash skip the PII patterns

| File | What | Why |
|---|---|---|
| `sdk/.../scrub/Scrubber.kt` | `scrubCrashAttrs`, `scrubThreads`, `scrubFrame`, `keepIfCodeName` | the A57 exemption |
| `sdk/src/test/.../scrub/ScrubberTest.kt` | 4 tests | proof; 10 mutations red |
| `DATA-INVENTORY.md` §5, `CONSTITUTION.md`, `docs/02` SEC-05 | the exception and the reason | docs |
| `FEATURES.md`, `archive/features/A57.md` | A57 ✅ | close |
| apm-docs `02-Mobile-SDK.md` | SEC-05 exception | contract owner copy |
| APMKit `FEATURES.md` | 🟡 parity row | owner decision |

Last verify (2026-12-16, A57): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`, 647 unit tests, 0 failures, lint clean.

## 2026-12-17 A58 emulator uploads never reached the local ingest server

Root cause: `emulator-5554` had a global proxy `192.168.30.25:9090` (set with `adb` 2026-12-14, other network). OkHttp honours it,
so uploads went as `CONNECT 10.0.2.2:8443` to a proxy on the Mac, which cannot reach `10.0.2.2`. Not an SDK defect; no code change.
Proven on the device with a logging test proxy (502, 0 POSTs, queue 277), then with the same proxy routing `10.0.2.2` to `127.0.0.1`
(queue 277 → 0, 13 POSTs, 278 events). The proxy settings were restored to exactly their recorded values, and the test proxy and server were stopped.

| File | What | Why |
|---|---|---|
| `TESTING-ON-DEVICE.md` | proxy + DNS check; "was cancelled" each run is the self-`REPLACE` | so the next device session checks it first |
| `FEATURES.md` | A58 row | evidence |

Emulator still has the stale proxy and broken DNS (`10.0.2.3` times out): uploads need the proxy cleared (ask the owner first) and a cold boot.
~~Not done: the concurrency risk of `triggerNow` REPLACE during a running upload (two workers → duplicate batch). Unverified, follow-up.~~ Confirmed and fixed 2026-12-21 as **A60**.


Last verify (2026-12-17, A58): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`. Docs-only change; committed and pushed to `master`.

## 2026-12-18 A59 staging backend

| File | What | Why |
|---|---|---|
| `app/build.gradle.kts` | ingest URL, app key, backend app id, symbol upload URL/token from `local.properties` | point the verifier at staging without committing a key |
| `app/src/main/java/.../VerifierApplication.kt` | `ApmConfig` reads `BuildConfig.APM_INGEST_URL` / `APM_APP_KEY` | same |
| `FEATURES.md` | row A59 🔵 | started |
| `local.properties` (gitignored, this Mac only) | staging values from the server's `~/.apm_staging/` | not committed |

A59 progress 2026-12-18: emulator proxy cleared (owner OK), events from the verifier accepted by staging (ingest log + Read API, detail in FEATURES.md A59). Emulator must boot with `-dns-server 172.18.151.252,8.8.8.8` while the Mac is on the VPN. Next: release build crash + `:app:uploadSymbols` to staging, then a phone on the VPN; then close A59.
A59 2026-12-18 later: release build + `:app:uploadSymbols` to staging, crash retraced and grouped v2 in staging (FEATURES.md A59). Only a physical phone on the VPN left before closing A59.

## 2026-12-21 INTEGRATION.md: local AAR install

| File | What | Why |
|---|---|---|
| `INTEGRATION.md` | new subsection under §1 "Without registry access: a local AAR (trials and test branches)": `generateChecksums`, copy `.aar` + `.pom`, folder repo in `settings.gradle.kts`, updating, checksum check | the klikidm test branch (`apm-android-sdk-klikindomaret`) consumes the SDK this way; the guide only described GitHub Packages |

Docs-only; nothing committed. Steps match what was done on klikidm 2026-12-18 (AAR refreshed with A56/A57, events accepted by staging).

## 2026-12-21 A50 closed (status tidy, no code)

| File | What | Why |
|---|---|---|
| `archive/features/A50.md` (new) | row and evidence cell before close; the three backend items that closed it; staging evidence from A59 | written first, per the rotation rule |
| `FEATURES.md` | A50 🟠 → ✅, Evidence → link; Phase boundary "Spec drift 2026-10-14" row: A50 ✅ | the row still listed title/`is_app`/grouping as open; apm-backend closed them 2026-12-16 (feat-041 `e2071eb`, feat-043 `eff9bc8`, feat-048 `6826dc2`) and A59 saw them on a staging release crash |
| `README.md` | Status: symbol upload works against the backend, CI gate waits on its secrets (A19) | said "not usable yet … waits on a backend contract", stale since 2026-11-27 |

Last verify (2026-12-21, A50): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`, 0 test failures. Docs-only; committed (`docs: A50 …`) and pushed 2026-12-21 (`07b76d3`).

## 2026-12-21 A60 `triggerNow` race

| File | What | Why |
|---|---|---|
| `FEATURES.md` | row A60 🔵 → ✅, Evidence → link | follow-up from the A58 notes, confirmed |
| `sdk/.../sync/SyncEngine.kt` | `syncOnce()` runs the attempt under `attemptLock`; KDoc | REPLACE lets a replaced running worker finish while its replacement starts: two runs uploaded the same batch |
| `sdk/.../sync/SyncScheduler.kt` | KDoc: REPLACE collapses only a waiting run | the old text promised no duplicate work |
| `sdk/src/test/.../sync/SyncConcurrencyTest.kt` (new, 2) | engine-level and real-WorkManager race tests | red before the fix (every event twice), mutation red |
| `archive/features/A60.md` (new) | cause, fix, evidence | close |

Last verify (2026-12-21, A60): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`, 649 debug unit tests, 0 failures. Not run on a device. Committed (`fix: A60 …`) and pushed 2026-12-21 (`a14a9a8`); CI green on that run.

## 2026-12-21 A61 `SyncSchedulerTest` flake

| File | What | Why |
|---|---|---|
| `sdk/src/test/.../sync/SyncSchedulerTest.kt` | wait for the rescheduled run before asserting (`awaitCondition`) | the worker runs on its own executor thread; CI on `master` failed on this test in 7 runs since 2026-12-08 |
| `FEATURES.md`, `archive/features/A61.md` (new) | row A61 ✅ + detail | evidence |

Last verify (2026-12-21, A61): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`, 649 debug unit tests, 0 failures. Committed and pushed (`test: A61 …`).
CI on `a6bea00`: `SyncSchedulerTest` green; failed on `ApmBootstrapMarkersTest:88` instead → A62.

## 2026-12-21 A62 `ApmBootstrapMarkersTest` flake

| File | What | Why |
|---|---|---|
| `sdk/src/test/.../internal/ApmBootstrapMarkersTest.kt` | `startAndWaitForTheAttempt()`: run the failing start off the main thread and join it | `awaitStarted` returned on the brief `isStarted=true` between install and the throwing `scheduleNext`; CI red 2026-12-11 and on `a6bea00` |
| `FEATURES.md`, `archive/features/A62.md` (new) | row A62 ✅ + detail | evidence |

Last verify (2026-12-21, A62): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`, 649 debug + 649 release unit tests, 0 failures. Committed and pushed (`test: A62 …`).
Found while reading (not fixed, see `archive/features/A62.md`): a start that fails at `scheduleNext` leaves `ConnectivityWatcher` registered; with WorkManager uninitialized its `onAvailable` → `triggerNow` throws on the connectivity thread with no `try` (possible host crash). → fixed as **A63**.

## 2026-12-21 A63 connectivity callback after a failed start

CI on `master` green again from `267d25e` (A62's own run was cancelled by that push, `cancel-in-progress`). Pulled `267d25e` (README name, Mobile EDTS) and `20eae3e` (Maven repo moved to `edtsmobile/apm-android-sdk`).

| File | What | Why |
|---|---|---|
| `sdk/.../sync/SyncScheduler.kt` | `triggerNow` catches everything; KDoc | a failed start leaves `ConnectivityWatcher` registered; its `onAvailable` threw on the connectivity thread without WorkManager |
| `sdk/src/test/.../internal/FailedStartCallbacksTest.kt` (new, 2) | connectivity and background after a failed start | connectivity red before the fix; background was already safe (regression guard) |
| `FEATURES.md`, `archive/features/A63.md` (new) | row A63 ✅ + detail | evidence |

Last verify (2026-12-21, A63): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`, 651 debug + 651 release unit tests, 0 failures. Not run on a device. Committed and pushed (`fix: A63 …`).

## 2026-12-21 A64 queue FIFO by write order

CI green on `59c69ab` (A63).

| File | What | Why |
|---|---|---|
| `sdk/.../queue/DiskEventQueue.kt` | files `q<seq>_<uuid>.evt`, `nextSeq` from disk, `FIFO` comparator (older `<uuid>.evt` first by mtime); KDoc | mtime order broke on same-ms bursts and a clock moved back (upload order, eviction) |
| `sdk/src/test/.../queue/DiskEventQueueOrderTest.kt` (new, 5) | burst, clock back, eviction, next process, older-build files | 4 red on the old code |
| `sdk/src/test/.../queue/DiskEventQueueTest.kt` | `Thread.sleep(5)` removed (2 places) | they hid the defect |
| `CONSTITUTION.md` | 2026-12-21 A64 decision (name format, downgrade) | on-disk name change |
| `FEATURES.md`, `archive/features/A64.md` (new) | row A64 ✅ + detail | evidence |

Last verify (2026-12-21, A64): `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`, 656 debug + 656 release unit tests, 0 failures. Not run on a device. Committed and pushed (`fix: A64 …`).

## 2026-12-29 A19: CI app id and build number

A19 stays 🟠. Found while checking what arming the gate needs: on CI the symbol app id fell back to the `applicationId` and
`versionCode` was fixed at 1, so the backend's `409 mapping_conflict` would have failed every push after the first. Still open
outside the SDK: `mapm.sg-edts.com` is VPN-only, so a GitHub-hosted runner cannot reach it (self-hosted runner or public
endpoint), then an upload token and the secrets/variable from the `edtsmobile` owner. Not committed.

Verify 2026-12-29: `./verify.sh all` → `HARNESS_VERIFY: PASS (all)`. `APM_VERSION_CODE=1234` → `BuildConfig.VERSION_CODE = 1234`; unset → 1; `abc` → build fails with the range message. `:app:uploadSymbols` with `APM_SYMBOL_APP_ID=ci-test-app` against a local echo server: 4 × `POST /v1/apps/ci-test-app/symbols?platform=android-native` and `…?platform=android&version=1.0&build=1234` (6.4 MB).

| File | What | Why |
|---|---|---|
| `app/build.gradle.kts` | `versionCode` from `APM_VERSION_CODE` / `-PapmVersionCode` (default 1, validated 1..2100000000); symbol app id from `APM_SYMBOL_APP_ID` / `-PapmSymbolAppId` before `apm.backendAppId` | CI has no `local.properties`; a fixed build number makes the second upload a 409 |
| `.github/workflows/ci.yml` | job-level `APM_VERSION_CODE: github.run_number`; gate armed only when `vars.APM_SYMBOL_APP_ID` is set too; app id passed to the upload step; warning names the variable | each run is its own release; a gate without an app id would upload to a non-existent app |
| `RELEASING.md` | paragraph on the CI variable and the run-number build | document the new CI settings |
| `FEATURES.md` | A19 update 2026-12-29; Release row in Phase boundary | record what still blocks A19 |

## 2026-12-30 A19: credentials in place, gate seen to fail closed

Corrects the 2026-12-29 entry above: Write access is enough to manage this repository's Actions secrets and variables, so no
`edtsmobile` owner step is needed. Token id=2 `android-ci` (`staging-app`, expires 2027-03-29) and both secrets set 2026-12-29.
Run `52503455271`: attempt 2 with the variable → symbol step red (`could not reach … — mapm.sg-edts.com`); variable removed,
attempt 3 green. A19 stays 🟠, waiting only on a runner that reaches the VPN-only backend. Next step: that runner, then
`gh variable set APM_SYMBOL_APP_ID --body staging-app` and a green gate.

| File | What | Why |
|---|---|---|
| `FEATURES.md` | A19 update rewritten as 2026-12-30 (commit `ca75a30`, credentials, the armed run); Release row in Phase boundary | the 2026-12-29 text said the owner had to add the secrets and that the fix was not committed; both no longer true |

## 2026-12-30 docs/02 sync

`docs/02-Mobile-SDK.md` copied from apm-docs `664c20c`; it lacked `e5cfc2a` (§3.1b, HTTP-200 business errors in the host
adapter, 2026-12-14). Text only, about the iOS adapter; no SDK change. `docs/00`, `01`, `02` now identical to apm-docs.

| File | What | Why |
|---|---|---|
| `docs/02-Mobile-SDK.md` | sync with apm-docs `664c20c` (+2 lines, §3.1b) | the copy lagged one apm-docs commit (found while refreshing apm-docs HANDOVER) |
