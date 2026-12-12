package com.example.data.catalog

import com.example.data.model.Episode
import com.example.data.model.Genre
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.PosterStyle
import com.example.data.model.SubtitleCue

object SampleCatalog {

    // Public open movie streams (Blender Foundation Open Movies & public sample MP4 streams)
    private const val STREAM_SINTEL =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
    private const val STREAM_TEARS_OF_STEEL =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
    private const val STREAM_BIG_BUCK_BUNNY =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
    private const val STREAM_ELEPHANTS_DREAM =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
    private const val STREAM_BLAZES =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
    private const val STREAM_ESCAPES =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
    private const val STREAM_FUN =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"
    private const val STREAM_JOYRIDES =
        "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4"

    private fun buildSubtitles(title: String, lead: String, themeLineId: String, themeLineEn: String): List<SubtitleCue> {
        return listOf(
            SubtitleCue(
                startMs = 1_000L,
                endMs = 6_500L,
                textId = "LayarKita Mempersembahkan: $title",
                textEn = "LayarKita Presents: $title"
            ),
            SubtitleCue(
                startMs = 7_500L,
                endMs = 14_000L,
                textId = "$lead: \"$themeLineId\"",
                textEn = "$lead: \"$themeLineEn\""
            ),
            SubtitleCue(
                startMs = 15_500L,
                endMs = 23_000L,
                textId = "Malam selalu menyimpan rahasia bagi mereka yang berani melangkah.",
                textEn = "The night always keeps secrets for those brave enough to step forward."
            ),
            SubtitleCue(
                startMs = 25_000L,
                endMs = 34_000L,
                textId = "Jangan menoleh ke belakang sekarang—waktu kita hampir habis.",
                textEn = "Don't look back now—we are running out of time."
            ),
            SubtitleCue(
                startMs = 36_000L,
                endMs = 46_000L,
                textId = "Setiap pilihan di persimpangan ini akan mengubah segalanya.",
                textEn = "Every choice at this crossroad will change everything."
            ),
            SubtitleCue(
                startMs = 48_000L,
                endMs = 60_000L,
                textId = "Dengarkan baik-baik. Cahaya di cakrawala baru saja menyala.",
                textEn = "Listen closely. The light on the horizon has just turned on."
            ),
            SubtitleCue(
                startMs = 62_000L,
                endMs = 80_000L,
                textId = "Kita bertahan bukan karena takut, melainkan karena janji yang kita jaga.",
                textEn = "We endure not out of fear, but because of the promise we keep."
            ),
            SubtitleCue(
                startMs = 82_000L,
                endMs = 110_000L,
                textId = "Jika ini babak terakhir, pastikan semua orang mengingat nama kita.",
                textEn = "If this is the final chapter, make sure everyone remembers our names."
            ),
            SubtitleCue(
                startMs = 112_000L,
                endMs = 150_000L,
                textId = "Langit fajar mulai terbuka, menandai perjalanan baru yang sesungguhnya.",
                textEn = "The dawn sky begins to open, marking the true beginning of our journey."
            )
        )
    }

    private fun buildEpisodes(
        seriesTitle: String,
        lead: String,
        episodeSpecs: List<Triple<String, Int, String>>,
        streams: List<String>
    ): List<Episode> {
        return episodeSpecs.mapIndexed { idx, (epTitle, duration, synopsis) ->
            Episode(
                number = idx + 1,
                title = epTitle,
                durationMinutes = duration,
                synopsis = synopsis,
                videoUrl = streams[idx % streams.size],
                subtitleCues = buildSubtitles(
                    title = "$seriesTitle — Ep. ${idx + 1}: $epTitle",
                    lead = lead,
                    themeLineId = synopsis.substringBefore(".") + ".",
                    themeLineEn = "Episode ${idx + 1} begins as new truths unfold in $seriesTitle."
                )
            )
        }
    }

    val items: List<MediaItem> = listOf(
        // 1. Featured Hero - Aksi / Drama Serial
        MediaItem(
            id = "pelabuhan-kabut",
            title = "Pelabuhan Kabut",
            tagline = "DI ANTARA KONTAINER DAN RAHASIA NEGARA",
            type = MediaType.SERIAL,
            genres = listOf(Genre.AKSI, Genre.DRAMA),
            year = 2026,
            rating = 9.2,
            ageRating = "17+",
            durationMinutes = 52,
            synopsis = "Seorang penyelidik maritim menemukan jalur penyelundupan kargo tersembunyi di pelabuhan tua Surabaya. Ketika saksi kuncinya menghilang di tengah badai malam, ia harus berpacu dengan waktu membongkar jaringan sindikat sebelum fajar menyingsing.",
            director = "Raka Pradipta",
            cast = listOf("Dimas Anggara Putra", "Nadia Larasati", "Bramantyo Wicaksono", "Sari Kusuma"),
            isFeatured = true,
            isTrending = true,
            posterColorStart = 0xFF0A3D4A,
            posterColorEnd = 0xFF071620,
            posterAccent = 0xFF14C8B8,
            posterStyle = PosterStyle.CINEMATIC_BOLD,
            videoUrl = STREAM_TEARS_OF_STEEL,
            episodes = buildEpisodes(
                seriesTitle = "Pelabuhan Kabut",
                lead = "Arga",
                episodeSpecs = listOf(
                    Triple("Dermaga Nomor Sembilan", 54, "Sebuah kapal kargo tanpa manifes berlabuh di tengah kabut tebal dan memicu penyelidikan rahasia."),
                    Triple("Sinyal di Gelombang Pendek", 50, "Nadia melacak transmisi radio terenkripsi yang mengarah ke gudang pendingin lama."),
                    Triple("Jejak Minyak di Teluk", 52, "Pengejaran perahu cepat di perairan gelap memaksa Arga membuat aliansi yang berbahaya."),
                    Triple("Daftar Nama Terakhir", 56, "Rahasia besar di balik otoritas pelabuhan terbongkar tepat saat badai mencapai puncaknya."),
                    Triple("Fajar di Ujung Mercusuar", 58, "Pertarungan penentuan di mercusuar tua menentukan nasib seluruh kota pesisir.")
                ),
                streams = listOf(STREAM_TEARS_OF_STEEL, STREAM_SINTEL, STREAM_ELEPHANTS_DREAM, STREAM_BIG_BUCK_BUNNY)
            )
        ),

        // 2. Featured - Drama / Romansa Film
        MediaItem(
            id = "senja-di-stasiun-tugu",
            title = "Senja di Stasiun Tugu",
            tagline = "DUA KERETA, SATU PERTEMUAN TAK TERDUGA",
            type = MediaType.FILM,
            genres = listOf(Genre.ROMANSA, Genre.DRAMA),
            year = 2025,
            rating = 8.9,
            ageRating = "13+",
            durationMinutes = 118,
            synopsis = "Dua arsitek muda yang gagal berangkat karena kereta malam tertunda hujan deras menghabiskan delapan jam menyusuri sudut-sudut hangat Yogyakarta. Percakapan sederhana tentang impian, luka lama, dan keberanian memulai lagi perlahan mengubah arah hidup keduanya.",
            director = "Lintang Maheswari",
            cast = listOf("Ayu Puspita", "Reza Mahendra", "Bagus Prakoso", "Sekar Wulandari"),
            isFeatured = true,
            isTrending = true,
            posterColorStart = 0xFF5D2A42,
            posterColorEnd = 0xFF141B2D,
            posterAccent = 0xFFF4A261,
            posterStyle = PosterStyle.EDITORIAL_SERIF,
            videoUrl = STREAM_SINTEL,
            subtitleCues = buildSubtitles(
                title = "Senja di Stasiun Tugu",
                lead = "Ayu",
                themeLineId = "Kadang kereta yang tertunda justru mengantar kita ke tempat yang tepat.",
                themeLineEn = "Sometimes a delayed train takes us to the exact place we belong."
            )
        ),

        // 3. Featured - Animasi / Aksi Film
        MediaItem(
            id = "langit-kertas-nusantara",
            title = "Langit Kertas",
            tagline = "PETUALANGAN PENJAGA ANGIN DI ATAS AWAN",
            type = MediaType.FILM,
            genres = listOf(Genre.ANIMASI, Genre.AKSI),
            year = 2026,
            rating = 9.1,
            ageRating = "SU",
            durationMinutes = 104,
            synopsis = "Di kepulauan terapung tempat angin menjadi sumber kehidupan, seorang pembuat layang-layang muda bernama Kael menemukan peta menuju Menara Awan yang hilang. Bersama burung mekanik kecilnya, ia menembus badai listrik demi menyelamatkan desanya.",
            director = "Bima Satriani",
            cast = listOf("Kael Permana", "Tara Kirana", "Darmawan Syah", "Mila Oktavia"),
            isFeatured = true,
            isTrending = true,
            posterColorStart = 0xFF0E6E78,
            posterColorEnd = 0xFF17255A,
            posterAccent = 0xFF5DF2E2,
            posterStyle = PosterStyle.ORBIT_GLOW,
            videoUrl = STREAM_BIG_BUCK_BUNNY,
            subtitleCues = buildSubtitles(
                title = "Langit Kertas",
                lead = "Kael",
                themeLineId = "Selama angin masih berembus, layar kita tidak akan pernah jatuh.",
                themeLineEn = "As long as the wind still blows, our sails will never fall."
            )
        ),

        // 4. Dokumenter - Trending & High Rated
        MediaItem(
            id = "jejak-karang-banda",
            title = "Jejak Karang Banda",
            tagline = "MENYELAMI JANTUNG LAUT TIMUR INDONESIA",
            type = MediaType.FILM,
            genres = listOf(Genre.DOKUMENTER),
            year = 2025,
            rating = 9.3,
            ageRating = "SU",
            durationMinutes = 86,
            synopsis = "Rekaman ekspedisi selama empat belas bulan bersama peneliti kelautan dan penyelam lokal Maluku. Menyaksikan kebangkitan terumbu karang purba di dinding vulkanik Laut Banda serta kearifan adat sasi laut yang menjaganya lintas generasi.",
            director = "Hendri Kailola",
            cast = listOf("Dr. Ratna Wijaya", "Yohanis Pattinama", "Farah Nabila"),
            isTrending = true,
            posterColorStart = 0xFF065A60,
            posterColorEnd = 0xFF071E2E,
            posterAccent = 0xFF38E4AE,
            posterStyle = PosterStyle.GEOMETRIC_WAVE,
            videoUrl = STREAM_ELEPHANTS_DREAM,
            subtitleCues = buildSubtitles(
                title = "Jejak Karang Banda",
                lead = "Narator",
                themeLineId = "Di bawah permukaan biru tua ini, kehidupan telah berdenyut ribuan tahun.",
                themeLineEn = "Beneath this deep blue surface, life has pulsed for thousands of years."
            )
        ),

        // 5. Komedi - Serial
        MediaItem(
            id = "warkop-lantai-sembilan",
            title = "Warkop Lantai 9",
            tagline = "KOPI SACHET, DEADLINE ROKET, DRAMA KANTOR",
            type = MediaType.SERIAL,
            genres = listOf(Genre.KOMEDI, Genre.DRAMA),
            year = 2025,
            rating = 8.6,
            ageRating = "13+",
            durationMinutes = 32,
            synopsis = "Sebuah startup kreatif nyaris bangkrut terpaksa menyewa sudut kantor bersama seorang pemilik warung kopi legendaris yang ternyata lebih jago strategi bisnis daripada para konsultan mahal.",
            director = "Gading Prasetyo",
            cast = listOf("Tegar Santoso", "Rini Hapsari", "Cak Eko Budiman", "Dito Prawira"),
            isTrending = true,
            posterColorStart = 0xFFD96B27,
            posterColorEnd = 0xFF2B192E,
            posterAccent = 0xFFFFD166,
            posterStyle = PosterStyle.MINIMAL_FRAME,
            videoUrl = STREAM_FUN,
            episodes = buildEpisodes(
                seriesTitle = "Warkop Lantai 9",
                lead = "Cak Eko",
                episodeSpecs = listOf(
                    Triple("Presentasi Rasa Jahe", 31, "Investor datang mendadak saat proyektor rusak dan hanya kopi jahe Cak Eko yang menyelamatkan rapat."),
                    Triple("Wifi Mati, Ide Nyala", 29, "Listrik gedung padam seharian dan seluruh tim terpaksa brainstorming di tangga darurat."),
                    Triple("Klien dari Masa Lalu", 33, "Klien terbesar mereka ternyata mantan rival kuliah sang pendiri startup."),
                    Triple("Lembur Tanpa Akhir", 34, "Menjelang peluncuran aplikasi, fitur utama justru berubah menjadi resep nasi goreng.")
                ),
                streams = listOf(STREAM_FUN, STREAM_BIG_BUCK_BUNNY, STREAM_JOYRIDES, STREAM_ESCAPES)
            )
        ),

        // 6. Aksi - Film
        MediaItem(
            id = "protokol-merah-jakarta",
            title = "Protokol Merah",
            tagline = "TIDAK ADA KOTA YANG BENAR-BENAR TIDUR",
            type = MediaType.FILM,
            genres = listOf(Genre.AKSI),
            year = 2026,
            rating = 8.8,
            ageRating = "17+",
            durationMinutes = 126,
            synopsis = "Mantan insinyur keamanan siber harus menyelamatkan jaringan listrik metropolitan dalam enam jam setelah sistem kendali utama dibajak kelompok bayangan dari dalam menara pusat data.",
            director = "Yudha Prakasa",
            cast = listOf("Rio Dewantoro", "Clara Halim", "Fajar Nugraha", "Vina Suryani"),
            isTrending = true,
            posterColorStart = 0xFF7B1E26,
            posterColorEnd = 0xFF0E1420,
            posterAccent = 0xFFFF5E5B,
            posterStyle = PosterStyle.NOIR_SPLIT,
            videoUrl = STREAM_TEARS_OF_STEEL,
            subtitleCues = buildSubtitles(
                title = "Protokol Merah",
                lead = "Rio",
                themeLineId = "Matikan gerbang cadangan sekarang sebelum seluruh kota gelap gulita.",
                themeLineEn = "Shut down the backup gateway now before the entire city goes dark."
            )
        ),

        // 7. Drama - Film
        MediaItem(
            id = "rumah-tanpa-lonceng",
            title = "Rumah Tanpa Lonceng",
            tagline = "KENANGAN YANG TERTINGGAL DI BALIK PINTU KAYU",
            type = MediaType.FILM,
            genres = listOf(Genre.DRAMA),
            year = 2024,
            rating = 9.0,
            ageRating = "13+",
            durationMinutes = 112,
            synopsis = "Tiga saudara yang terpisah kota berkumpul kembali di rumah peninggalan nenek mereka di Solo untuk merapikan arsip surat tua. Setiap amplop membuka kisah pengorbanan yang belum pernah mereka ketahui.",
            director = "Sinta Pramesti",
            cast = listOf("Wulan Kartika", "Arif Budiawan", "Lestari Ningrum", "Hendra Wijaya"),
            isTrending = false,
            posterColorStart = 0xFF3E4E50,
            posterColorEnd = 0xFF141D24,
            posterAccent = 0xFFE9C46A,
            posterStyle = PosterStyle.EDITORIAL_SERIF,
            videoUrl = STREAM_SINTEL,
            subtitleCues = buildSubtitles(
                title = "Rumah Tanpa Lonceng",
                lead = "Wulan",
                themeLineId = "Rumah ini tidak pernah benar-benar sepi selama kita masih saling memanggil.",
                themeLineEn = "This house is never truly empty as long as we still call out to each other."
            )
        ),

        // 8. Animasi - Serial
        MediaItem(
            id = "bengkel-robot-kancil",
            title = "Bengkel Robot Kancil",
            tagline = "PENEMU CILIK DENGAN IDE RAKSASA",
            type = MediaType.SERIAL,
            genres = listOf(Genre.ANIMASI, Genre.KOMEDI),
            year = 2025,
            rating = 8.7,
            ageRating = "SU",
            durationMinutes = 24,
            synopsis = "Raka dan robot rakitannya bernama Kancil-04 memecahkan masalah unik warga kampung futuristik—mulai dari drone pengantar bakso nyasar hingga kucing mekanik yang suka bernyanyi.",
            director = "Niko Armansyah",
            cast = listOf("Bintang Kecil", "Salsa Ramadhani", "Oki Setiawan"),
            posterColorStart = 0xFF1A759F,
            posterColorEnd = 0xFF184E77,
            posterAccent = 0xFF99D98C,
            posterStyle = PosterStyle.ORBIT_GLOW,
            videoUrl = STREAM_BIG_BUCK_BUNNY,
            episodes = buildEpisodes(
                seriesTitle = "Bengkel Robot Kancil",
                lead = "Raka",
                episodeSpecs = listOf(
                    Triple("Drone Bakso Terbang", 23, "Raka memperbaiki drone pengantar yang malah mengorbit menara jam."),
                    Triple("Lomba Sepeda Surya", 25, "Kancil-04 merancang baterai tenaga matahari dari cermin dapur."),
                    Triple("Misteri Lampu Taman", 24, "Lampu taman kota berkedip membentuk kode rahasia buatan anak-anak."),
                    Triple("Festival Lampion Robot", 26, "Seluruh bengkel bekerja sama menerbangkan lampion hologram raksasa.")
                ),
                streams = listOf(STREAM_BIG_BUCK_BUNNY, STREAM_ELEPHANTS_DREAM, STREAM_FUN, STREAM_SINTEL)
            )
        ),

        // 9. Romansa - Serial
        MediaItem(
            id = "hujan-bulan-ketiga",
            title = "Hujan Bulan Ketiga",
            tagline = "SURAT-SURAT YANG TAK PERNAH TERKIRIM",
            type = MediaType.SERIAL,
            genres = listOf(Genre.ROMANSA, Genre.DRAMA),
            year = 2025,
            rating = 8.8,
            ageRating = "13+",
            durationMinutes = 46,
            synopsis = "Seorang kurator buku bekas di Bandung menemukan catatan pinggir di novel klasik yang mengantarnya pada korespondensi hangat dengan penulis anonim di kota hujan.",
            director = "Dira Anindya",
            cast = listOf("Nayla Putri", "Kevin Pratama", "Mawar Melati", "Rendra Kusuma"),
            isTrending = true,
            posterColorStart = 0xFF283D5B,
            posterColorEnd = 0xFF121826,
            posterAccent = 0xFFF28482,
            posterStyle = PosterStyle.EDITORIAL_SERIF,
            videoUrl = STREAM_SINTEL,
            episodes = buildEpisodes(
                seriesTitle = "Hujan Bulan Ketiga",
                lead = "Nayla",
                episodeSpecs = listOf(
                    Triple("Halaman Seratus Dua", 45, "Catatan pensil halus di buku tua memantik rasa penasaran Nayla."),
                    Triple("Payung di Jalan Braga", 47, "Pertemuan singkat di toko piringan hitam meninggalkan satu petunjuk baru."),
                    Triple("Kopi Susu dan Hujan Sore", 44, "Keduanya hampir bertemu namun terhalang kesalahpahaman jadwal."),
                    Triple("Bab Penutup", 50, "Pameran buku tahunan mempertemukan dua suara yang lama saling menulis.")
                ),
                streams = listOf(STREAM_SINTEL, STREAM_ELEPHANTS_DREAM, STREAM_TEARS_OF_STEEL, STREAM_BIG_BUCK_BUNNY)
            )
        ),

        // 10. Dokumenter - Serial
        MediaItem(
            id = "arsitektur-kayu-kalimantan",
            title = "Napas Rimba & Kayu",
            tagline = "PENGRAJIN PENJAGA WARISAN HUTAN HUJAN",
            type = MediaType.SERIAL,
            genres = listOf(Genre.DOKUMENTER),
            year = 2026,
            rating = 9.0,
            ageRating = "SU",
            durationMinutes = 42,
            synopsis = "Serial dokumenter sinematik tentang para arsitek lokal dan pengrajin rumah panjang yang memadukan teknik sambungan kayu tanpa paku dengan pelestarian hutan berkelanjutan.",
            director = "Taufik Hidayatullah",
            cast = listOf("Pak Damar", "Ars. Maya Lestari", "Rizal Borneo"),
            posterColorStart = 0xFF1B4332,
            posterColorEnd = 0xFF081C15,
            posterAccent = 0xFF74C69D,
            posterStyle = PosterStyle.GEOMETRIC_WAVE,
            videoUrl = STREAM_ELEPHANTS_DREAM,
            episodes = buildEpisodes(
                seriesTitle = "Napas Rimba & Kayu",
                lead = "Maya",
                episodeSpecs = listOf(
                    Triple("Sambungan Tanpa Paku", 41, "Mengenal teknik pasak kayu kuno yang tahan gempa dan lembap tropis."),
                    Triple("Sungai Sebagai Jalan", 43, "Perjalanan perahu menyusuri hulu sungai menuju desa pengrajin perahu."),
                    Triple("Benih untuk Esok", 40, "Program tanam kembali pohon ulin oleh generasi muda pedalaman.")
                ),
                streams = listOf(STREAM_ELEPHANTS_DREAM, STREAM_BIG_BUCK_BUNNY, STREAM_SINTEL)
            )
        ),

        // 11. Komedi - Film
        MediaItem(
            id = "liburan-salah-alamat",
            title = "Liburan Salah Alamat",
            tagline = "NIAT KE PANTAI, MALAH TIBA DI PUNCAK KABUT",
            type = MediaType.FILM,
            genres = listOf(Genre.KOMEDI),
            year = 2024,
            rating = 8.2,
            ageRating = "13+",
            durationMinutes = 98,
            synopsis = "Akibat salah ketik satu huruf di aplikasi peta, keluarga besar Pak Joko yang sudah mengenakan baju pantai justru tiba di desa dataran tinggi bersuhu sepuluh derajat saat festival kentang berlangsung.",
            director = "Beni Darma",
            cast = listOf("Joko Susilo", "Tante Melly", "Gilang Ramadhan", "Citra Ayu"),
            posterColorStart = 0xFF007F5F,
            posterColorEnd = 0xFF132A13,
            posterAccent = 0xFFFFEA00,
            posterStyle = PosterStyle.MINIMAL_FRAME,
            videoUrl = STREAM_JOYRIDES,
            subtitleCues = buildSubtitles(
                title = "Liburan Salah Alamat",
                lead = "Pak Joko",
                themeLineId = "Kacamata hitam tetap dipakai, walau kabutnya setebal selimut!",
                themeLineEn = "Sunglasses stay on, even if the fog is as thick as a blanket!"
            )
        ),

        // 12. Aksi - Serial
        MediaItem(
            id = "kurir-tengah-malam",
            title = "Kurir Tengah Malam",
            tagline = "SATU PAKET, SERIBU PENGHADANG",
            type = MediaType.SERIAL,
            genres = listOf(Genre.AKSI, Genre.DRAMA),
            year = 2025,
            rating = 8.7,
            ageRating = "17+",
            durationMinutes = 48,
            synopsis = "Mantan pembalap motor jalanan yang kini menjadi kurir ekspres malam hari tanpa sengaja menerima paket berisi cakram bukti kasus korupsi kelas kakap.",
            director = "Satria Mandala",
            cast = listOf("Bayu Samudra", "Intan Permata", "Roni Gunawan", "Edo Hartono"),
            posterColorStart = 0xFF1D3557,
            posterColorEnd = 0xFF090F1A,
            posterAccent = 0xFF00F5D4,
            posterStyle = PosterStyle.NOIR_SPLIT,
            videoUrl = STREAM_BLAZES,
            episodes = buildEpisodes(
                seriesTitle = "Kurir Tengah Malam",
                lead = "Bayu",
                episodeSpecs = listOf(
                    Triple("Resi Tanpa Pengirim", 47, "Paket misterius bersegel baja memicu pengejaran melintasi jalan layang."),
                    Triple("Bengkel Bawah Tanah", 49, "Bayu meminta bantuan mekanik lama untuk memodifikasi motornya."),
                    Triple("Pintu Tol Selatan", 46, "Blokade di gerbang tol memaksa Bayu mengambil rute tak terduga."),
                    Triple("Serah Terima Subuh", 52, "Cakram bukti harus sampai di ruang redaksi sebelum siaran pagi dimulai.")
                ),
                streams = listOf(STREAM_BLAZES, STREAM_TEARS_OF_STEEL, STREAM_ESCAPES, STREAM_SINTEL)
            )
        ),

        // 13. Animasi - Film
        MediaItem(
            id = "lentera-laut-selatan",
            title = "Lentera Laut Selatan",
            tagline = "KISAH PAUS CAHAYA DAN ANAK NELAYAN",
            type = MediaType.FILM,
            genres = listOf(Genre.ANIMASI, Genre.DRAMA),
            year = 2026,
            rating = 9.1,
            ageRating = "SU",
            durationMinutes = 94,
            synopsis = "Setiap sepuluh tahun sekali, laut selatan berpendar biru lembut ketika kawanan paus bercahaya melintas. Nala yang berlayar mencari ayahnya menemukan persahabatan ajaib di bawah langit berbintang.",
            director = "Surya Gemilang",
            cast = listOf("Nala Kinanti", "Pak Baruna", "Ombak Suara"),
            posterColorStart = 0xFF004E64,
            posterColorEnd = 0xFF071330,
            posterAccent = 0xFF7AE582,
            posterStyle = PosterStyle.ORBIT_GLOW,
            videoUrl = STREAM_SINTEL,
            subtitleCues = buildSubtitles(
                title = "Lentera Laut Selatan",
                lead = "Nala",
                themeLineId = "Lihat, lentera di dasar air menyala mengikuti arah bintang!",
                themeLineEn = "Look, the lanterns beneath the water glow along the stars!"
            )
        ),

        // 14. Romansa - Film
        MediaItem(
            id = "melodi-kopi-gayo",
            title = "Melodi Kopi Gayo",
            tagline = "AROMA PAGI DI DATARAN TINGGI ACEH",
            type = MediaType.FILM,
            genres = listOf(Genre.ROMANSA),
            year = 2024,
            rating = 8.5,
            ageRating = "13+",
            durationMinutes = 109,
            synopsis = "Seorang komposer film yang kehilangan inspirasi pergi ke perkebunan kopi Gayo dan bertemu dengan peracik kopi lokal yang mengajarinya mendengar ritme hidup dari hal-hal paling sederhana.",
            director = "Farida Zulkarnain",
            cast = listOf("Alya Syarif", "Damar Pratama", "Teuku Ilham"),
            posterColorStart = 0xFF4A2C2A,
            posterColorEnd = 0xFF14171F,
            posterAccent = 0xFFE6B89C,
            posterStyle = PosterStyle.EDITORIAL_SERIF,
            videoUrl = STREAM_ESCAPES,
            subtitleCues = buildSubtitles(
                title = "Melodi Kopi Gayo",
                lead = "Alya",
                themeLineId = "Setiap biji kopi punya waktu panennya sendiri, sama seperti hati manusia.",
                themeLineEn = "Every coffee bean has its own harvest time, just like the human heart."
            )
        ),

        // 15. Dokumenter - Film
        MediaItem(
            id = "simfoni-gamelan-dunia",
            title = "Simfoni Gamelan Dunia",
            tagline = "GEMA PERUNGGU DARI BALI HINGGA NORDIK",
            type = MediaType.FILM,
            genres = listOf(Genre.DOKUMENTER),
            year = 2025,
            rating = 8.9,
            ageRating = "SU",
            durationMinutes = 79,
            synopsis = "Menelusuri bagaimana orkestra gamelan tradisional berkolaborasi dengan musisi elektronik dan orkestra simfoni di empat benua, melahirkan dialog bunyi yang memukau.",
            director = "Made Suardana",
            cast = listOf("I Wayan Artawan", "Elena Lindqvist", "Putu Mahendra"),
            posterColorStart = 0xFF6B4F1D,
            posterColorEnd = 0xFF111B24,
            posterAccent = 0xFFF6BD60,
            posterStyle = PosterStyle.GEOMETRIC_WAVE,
            videoUrl = STREAM_ELEPHANTS_DREAM,
            subtitleCues = buildSubtitles(
                title = "Simfoni Gamelan Dunia",
                lead = "I Wayan",
                themeLineId = "Dalam gamelan, tidak ada satu nada pun yang berdiri sendiri.",
                themeLineEn = "In gamelan, no single note ever stands alone."
            )
        ),

        // 16. Komedi / Romansa - Film
        MediaItem(
            id = "resep-rahasia-mertua",
            title = "Resep Rahasia Mertua",
            tagline = "CINTA BOLEH MODERN, RENDANG WAJIB OTENTIK",
            type = MediaType.FILM,
            genres = listOf(Genre.KOMEDI, Genre.ROMANSA),
            year = 2025,
            rating = 8.4,
            ageRating = "13+",
            durationMinutes = 102,
            synopsis = "Seorang koki pastry lulusan Paris harus memenangkan hati calon ibu mertuanya yang perfeksionis dengan memasak jamuan tradisi keluarga dalam waktu kurang dari dua puluh empat jam.",
            director = "Niken Saraswati",
            cast = listOf("Farhan Akbar", "Siti Rahmawati", "Dina Amelia", "Pak Darwis"),
            posterColorStart = 0xFF8C2F39,
            posterColorEnd = 0xFF1F1624,
            posterAccent = 0xFFFFB703,
            posterStyle = PosterStyle.MINIMAL_FRAME,
            videoUrl = STREAM_FUN,
            subtitleCues = buildSubtitles(
                title = "Resep Rahasia Mertua",
                lead = "Farhan",
                themeLineId = "Api kecil, santan kental, dan jangan sampai lupa senyum di depan Ibu!",
                themeLineEn = "Low heat, rich coconut milk, and don't forget to smile in front of Mom!"
            )
        ),

        // 17. Drama - Serial
        MediaItem(
            id = "ruang-redaksi-malam",
            title = "Ruang Redaksi Malam",
            tagline = "KEBENARAN TIDAK PERNAH MENUNGGU EDISI PAGI",
            type = MediaType.SERIAL,
            genres = listOf(Genre.DRAMA),
            year = 2026,
            rating = 9.0,
            ageRating = "13+",
            durationMinutes = 50,
            synopsis = "Di balik layar tim jurnalis investigasi digital yang bekerja sepanjang malam memverifikasi fakta, melindungi narasumber, dan menghadapi tekanan demi menjaga integritas berita.",
            director = "Aditya Nugroho",
            cast = listOf("Karin Wibowo", "Faisal Rahman", "Tania Setiawati", "Budi Hartanto"),
            posterColorStart = 0xFF16324F,
            posterColorEnd = 0xFF0A111D,
            posterAccent = 0xFF38BDF8,
            posterStyle = PosterStyle.CINEMATIC_BOLD,
            videoUrl = STREAM_TEARS_OF_STEEL,
            episodes = buildEpisodes(
                seriesTitle = "Ruang Redaksi Malam",
                lead = "Karin",
                episodeSpecs = listOf(
                    Triple("Narasumber Anonim", 51, "Sebuah dokumen bocor masuk ke meja redaksi dua jam sebelum tenggat."),
                    Triple("Verifikasi Ganda", 48, "Faisal melacak keaslian data lapangan di tiga kota berbeda."),
                    Triple("Tekanan dari Atas", 52, "Pemimpin redaksi berdiri teguh menghadapi somasi mendadak."),
                    Triple("Edisi Khusus", 54, "Laporan utama terbit dan memicu gelombang perubahan publik.")
                ),
                streams = listOf(STREAM_TEARS_OF_STEEL, STREAM_ELEPHANTS_DREAM, STREAM_SINTEL, STREAM_BLAZES)
            )
        ),

        // 18. Aksi - Film
        MediaItem(
            id = "pendekar-kabut-merapi",
            title = "Pendekar Kabut Merapi",
            tagline = "SILAT KLASIK DI LERENG API",
            type = MediaType.FILM,
            genres = listOf(Genre.AKSI, Genre.DRAMA),
            year = 2025,
            rating = 8.9,
            ageRating = "17+",
            durationMinutes = 121,
            synopsis = "Seorang penjaga padepokan tua keluar dari pengasingan saat pusaka desa dicuri komplotan bersenjata. Koreografi pencak silat yang intens berpadu dengan lanskap lereng vulkanik yang dramatis.",
            director = "Rangga Yudhoyono",
            cast = listOf("Iko Pratama", "Saraswati Dewi", "Guntur Mahesa", "Agung Wibowo"),
            posterColorStart = 0xFF432818,
            posterColorEnd = 0xFF111319,
            posterAccent = 0xFFFF9F1C,
            posterStyle = PosterStyle.NOIR_SPLIT,
            videoUrl = STREAM_SINTEL,
            subtitleCues = buildSubtitles(
                title = "Pendekar Kabut Merapi",
                lead = "Iko",
                themeLineId = "Jurus tertinggi bukan untuk melukai, melainkan menjaga yang lemah.",
                themeLineEn = "The highest stance is not meant to harm, but to protect the vulnerable."
            )
        ),

        // 19. Animasi - Film
        MediaItem(
            id = "kota-jam-pasir",
            title = "Kota Jam Pasir",
            tagline = "KETIKA WAKTU BERHENTI SEBELUM TENGAH MALAM",
            type = MediaType.FILM,
            genres = listOf(Genre.ANIMASI, Genre.ROMANSA),
            year = 2024,
            rating = 8.8,
            ageRating = "SU",
            durationMinutes = 96,
            synopsis = "Di kota mekanik yang digerakkan jam pasir raksasa, seorang pembuat arloji muda bertemu penjelajah waktu yang hanya muncul selama tiga menit setiap malam.",
            director = "Aurelia Tan",
            cast = listOf("Reno Wijaya", "Luna Kirani", "Master Jam"),
            posterColorStart = 0xFF3A0CA3,
            posterColorEnd = 0xFF100E2B,
            posterAccent = 0xFF4CC9F0,
            posterStyle = PosterStyle.ORBIT_GLOW,
            videoUrl = STREAM_BIG_BUCK_BUNNY,
            subtitleCues = buildSubtitles(
                title = "Kota Jam Pasir",
                lead = "Luna",
                themeLineId = "Tiga menit bersama cukup untuk membuat seluruh kota kembali berdetak.",
                themeLineEn = "Three minutes together is enough to make the whole city tick again."
            )
        ),

        // 20. Dokumenter - Film
        MediaItem(
            id = "penjaga-langit-timau",
            title = "Penjaga Langit Timau",
            tagline = "MENATAP GALAKSI DARI PUNCAK TIMOR",
            type = MediaType.FILM,
            genres = listOf(Genre.DOKUMENTER),
            year = 2026,
            rating = 9.2,
            ageRating = "SU",
            durationMinutes = 82,
            synopsis = "Kisah inspiratif para astronom muda dan insinyur yang membangun observatorium nasional di Gunung Timau, Nusa Tenggara Timur—tempat salah satu langit malam paling jernih di khatulistiwa.",
            director = "Maria Soares",
            cast = listOf("Prof. Hendra Kusuma", "Nadia Liem", "Yusuf Ndolu"),
            posterColorStart = 0xFF0B2545,
            posterColorEnd = 0xFF040B14,
            posterAccent = 0xFF14C8B8,
            posterStyle = PosterStyle.ORBIT_GLOW,
            videoUrl = STREAM_TEARS_OF_STEEL,
            subtitleCues = buildSubtitles(
                title = "Penjaga Langit Timau",
                lead = "Nadia",
                themeLineId = "Dari puncak sunyi ini, kita membaca cahaya bintang yang berangkat jutaan tahun lalu.",
                themeLineEn = "From this quiet summit, we read starlight that departed millions of years ago."
            )
        ),

        // 21. Komedi - Serial
        MediaItem(
            id = "tetangga-sebelah-gang",
            title = "Tetangga Sebelah Gang",
            tagline = "SATU RT, SERATUS CERITA HARIAN",
            type = MediaType.SERIAL,
            genres = listOf(Genre.KOMEDI),
            year = 2024,
            rating = 8.3,
            ageRating = "SU",
            durationMinutes = 28,
            synopsis = "Komedi hangat tentang kehidupan warga satu gang di pinggiran kota yang selalu kompak sekaligus heboh setiap kali ada lomba tujuh belasan, kucing hilang, atau hajatan mendadak.",
            director = "Romi Iskandar",
            cast = listOf("Pak RT Hasan", "Bu Ratna", "Dedi Kocak", "Nisa Putri"),
            posterColorStart = 0xFF118AB2,
            posterColorEnd = 0xFF073B4C,
            posterAccent = 0xFFFFD166,
            posterStyle = PosterStyle.MINIMAL_FRAME,
            videoUrl = STREAM_FUN,
            episodes = buildEpisodes(
                seriesTitle = "Tetangga Sebelah Gang",
                lead = "Pak RT Hasan",
                episodeSpecs = listOf(
                    Triple("Rapat Panjat Pinang", 27, "Rapat warga dua jam hanya untuk menentukan hadiah utama lomba."),
                    Triple("Misteri Jemuran Hilang", 29, "Detektif amatir gang menyelidiki kaus bola yang raib misterius."),
                    Triple("Arisan Digital Pertama", 28, "Bu Ratna mencoba aplikasi kocok arisan baru dengan hasil tak terduga.")
                ),
                streams = listOf(STREAM_FUN, STREAM_JOYRIDES, STREAM_BIG_BUCK_BUNNY)
            )
        ),

        // 22. Romansa - Film
        MediaItem(
            id = "pelayaran-menuju-flores",
            title = "Pelayaran Menuju Flores",
            tagline = "OMBAK TENANG DAN KESEMPATAN KEDUA",
            type = MediaType.FILM,
            genres = listOf(Genre.ROMANSA, Genre.DRAMA),
            year = 2025,
            rating = 8.6,
            ageRating = "13+",
            durationMinutes = 114,
            synopsis = "Seorang fotografer perjalanan yang baru saja meninggalkan pekerjaan korporatnya menumpang kapal pinisi menuju Labuan Bajo dan bertemu kapten muda yang menyimpan peta pulau-pulau sunyi.",
            director = "Clara Santika",
            cast = listOf("Dian Laras", "Baskara Putra", "Rama Wijaya"),
            posterColorStart = 0xFF0F766E,
            posterColorEnd = 0xFF13293D,
            posterAccent = 0xFFFDE68A,
            posterStyle = PosterStyle.GEOMETRIC_WAVE,
            videoUrl = STREAM_ESCAPES,
            subtitleCues = buildSubtitles(
                title = "Pelayaran Menuju Flores",
                lead = "Dian",
                themeLineId = "Di tengah laut seluas ini, kita akhirnya bisa mendengar suara hati sendiri.",
                themeLineEn = "Out in an ocean this wide, we can finally hear our own hearts."
            )
        ),

        // 23. Animasi - Serial
        MediaItem(
            id = "penjelajah-bumi-mini",
            title = "Penjelajah Bumi Mini",
            tagline = "DUNIA BESAR DI BALIK RUMPUT HALAMAN",
            type = MediaType.SERIAL,
            genres = listOf(Genre.ANIMASI, Genre.DOKUMENTER),
            year = 2025,
            rating = 8.5,
            ageRating = "SU",
            durationMinutes = 22,
            synopsis = "Serial animasi edukatif yang mengajak penonton mengecil seukuran embun pagi untuk menjelajahi ekosistem serangga, jamur bercahaya, dan jembatan akar di kebun tropis.",
            director = "Putri Maharani",
            cast = listOf("Bimo Kecil", "Lala Sains", "Prof. Kumbang"),
            posterColorStart = 0xFF2D6A4F,
            posterColorEnd = 0xFF081C15,
            posterAccent = 0xFFB7E4C7,
            posterStyle = PosterStyle.ORBIT_GLOW,
            videoUrl = STREAM_BIG_BUCK_BUNNY,
            episodes = buildEpisodes(
                seriesTitle = "Penjelajah Bumi Mini",
                lead = "Lala",
                episodeSpecs = listOf(
                    Triple("Kerajaan Embun Pagi", 21, "Petualangan menyeberangi daun talas menggunakan perahu kelopak bunga."),
                    Triple("Lampu Kunang-Kunang", 22, "Mengungkap rahasia cahaya alami serangga malam di tepi sungai."),
                    Triple("Terowongan Akar Tua", 23, "Menjelajahi jaringan komunikasi tersembunyi di bawah lantai hutan.")
                ),
                streams = listOf(STREAM_BIG_BUCK_BUNNY, STREAM_ELEPHANTS_DREAM, STREAM_SINTEL)
            )
        ),

        // 24. Aksi / Komedi - Film
        MediaItem(
            id = "ekspedisi-peta-salah",
            title = "Ekspedisi Peta Rahasia",
            tagline = "HARTA KARUNNYA NYATA, KOMPASNYA RUSAK",
            type = MediaType.FILM,
            genres = listOf(Genre.AKSI, Genre.KOMEDI),
            year = 2026,
            rating = 8.7,
            ageRating = "13+",
            durationMinutes = 115,
            synopsis = "Seorang arkeolog kikuk dan pemandu wisata gunung yang serba santai terpaksa bekerja sama mengejar peta kuno sebelum jatuh ke tangan kolektor licik melintasi gua kapur dan jembatan gantung.",
            director = "Dimas Cakrawala",
            cast = listOf("Raffi Mahendra", "Vega Putri", "Oka Pratama", "Bintang Darma"),
            isTrending = true,
            posterColorStart = 0xFF145374,
            posterColorEnd = 0xFF091B2A,
            posterAccent = 0xFF14C8B8,
            posterStyle = PosterStyle.CINEMATIC_BOLD,
            videoUrl = STREAM_BLAZES,
            subtitleCues = buildSubtitles(
                title = "Ekspedisi Peta Rahasia",
                lead = "Raffi",
                themeLineId = "Tenang, jembatan ini masih kuat… asal kita tidak melompat bersamaan!",
                themeLineEn = "Relax, this bridge is still sturdy… as long as we don't jump together!"
            )
        )
    )
}
