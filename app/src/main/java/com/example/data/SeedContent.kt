package com.example.data

import com.example.R
import com.example.model.AvatarColorOption
import com.example.model.AvatarOption
import com.example.model.BadgeDefinition
import com.example.model.EducationArticle
import com.example.model.ExerciseMission
import com.example.model.MissionTier
import com.example.model.RecoveryMilestone
import com.example.model.YearlySmokingStat
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

data class MascotColorOption(
    val id: String,
    val label: String,
    val topHex: Long,
    val bottomHex: Long,
    val armHex: Long
)

data class MascotAccessoryOption(
    val id: String,
    val label: String
)

object SeedContent {
    val avatarOptions = listOf(
        AvatarOption("leaf", "Daun"),
        AvatarOption("wave", "Ombak"),
        AvatarOption("cloud", "Awan"),
        AvatarOption("sun", "Mentari"),
        AvatarOption("mountain", "Gunung"),
        AvatarOption("wind", "Angin"),
        AvatarOption("spark", "Bintang"),
        AvatarOption("heart", "Hati")
    )

    val avatarColors = listOf(
        AvatarColorOption("mint", "Hijau Mint", 0xFF0D9488),
        AvatarColorOption("emerald", "Zamrud", 0xFF10B981),
        AvatarColorOption("sky", "Biru Langit", 0xFF0284C7),
        AvatarColorOption("indigo", "Biru Senja", 0xFF4F46E5),
        AvatarColorOption("amber", "Amber Hangat", 0xFFD97706),
        AvatarColorOption("rose", "Koral Lembut", 0xFFE11D48)
    )

    val mascotColors = listOf(
        MascotColorOption("mint", "Mint Segar", 0xFF5EEAD4, 0xFF0D9488, 0xFF0F766E),
        MascotColorOption("sky", "Biru Langit", 0xFF7DD3FC, 0xFF0284C7, 0xFF0369A1),
        MascotColorOption("lavender", "Ungu Keren", 0xFFC4B5FD, 0xFF7C3AED, 0xFF5B21B6),
        MascotColorOption("amber", "Emas Cerah", 0xFFFDE68A, 0xFFD97706, 0xFFB45309),
        MascotColorOption("coral", "Pink Koral", 0xFFF9A8D4, 0xFFDB2777, 0xFF9D174D),
        MascotColorOption("lime", "Hijau Lime", 0xFFBEF264, 0xFF65A30D, 0xFF3F6212)
    )

    val mascotAccessories = listOf(
        MascotAccessoryOption("none", "Polos"),
        MascotAccessoryOption("cap", "Topi Keren"),
        MascotAccessoryOption("glasses", "Kacamata"),
        MascotAccessoryOption("headband", "Ikat Sport"),
        MascotAccessoryOption("headphones", "Headphone"),
        MascotAccessoryOption("crown", "Mahkota")
    )

    private val aliasAdjectives = listOf(
        "Embun", "Langit", "Angin", "Pagi", "Senja", "Ombak", "Bintang", "Hutan", "Cahaya", "Lembah"
    )
    private val aliasNouns = listOf(
        "Tenang", "Segar", "Baru", "Damai", "Kuat", "Jernih", "Lega", "Mekar", "Cerah", "Tangguh"
    )

    fun generateRandomAlias(): String {
        val adj = aliasAdjectives.random()
        val noun = aliasNouns.random()
        val num = Random.nextInt(10, 999)
        return "$adj$noun$num"
    }

    val recoveryMilestones = listOf(
        RecoveryMilestone(
            id = "20m",
            timeLabel = "20 Menit",
            hoursRequired = 0.33,
            title = "Detak Jantung Mulai Kalem Lagi",
            description = "Aliran darah ke tangan dan kaki kamu mulai lancar karena efek nikotin perlahan reda."
        ),
        RecoveryMilestone(
            id = "12h",
            timeLabel = "12 Jam",
            hoursRequired = 12.0,
            title = "Gas Racun Karbon Monoksida Hilang",
            description = "Darahmu kembali normal mengikat oksigen, jadi kepala nggak gampang pusing lagi."
        ),
        RecoveryMilestone(
            id = "48h",
            timeLabel = "48 Jam",
            hoursRequired = 48.0,
            title = "Penciuman & Rasa Makanan Makin Tajam",
            description = "Saraf lidah dan hidungmu mulai pulih, makanan enak bakal terasa jauh lebih nikmat!"
        ),
        RecoveryMilestone(
            id = "2w",
            timeLabel = "2 Minggu",
            hoursRequired = 336.0,
            title = "Napas Lebih Plong Saat Gerak",
            description = "Naik tangga atau lari bareng teman nggak bakal gampang ngos-ngosan lagi."
        ),
        RecoveryMilestone(
            id = "1m",
            timeLabel = "1 Bulan",
            hoursRequired = 720.0,
            title = "Paru-Paru Mulai Bersih Sendiri",
            description = "Rambut halus di saluran napasmu aktif lagi menyapu kotoran dan lendir."
        ),
        RecoveryMilestone(
            id = "1y",
            timeLabel = "1 Tahun",
            hoursRequired = 8760.0,
            title = "Jantung Lebih Kuat & Dompet Tebal",
            description = "Risiko penyakit jantung turun drastis, plus uang yang biasa buat rokok/vape udah ngumpul banyak!"
        )
    )

    val exerciseMissions = listOf(
        ExerciseMission(
            id = "light_stretch",
            title = "Peregangan Dada & Bahu",
            subtitle = "Bantu bikin dada lega pas lagi pengin ngerokok",
            tier = MissionTier.LIGHT,
            durationSeconds = 120,
            steps = listOf(
                "Tarik napas dalam sambil rentangkan kedua tangan lebar",
                "Tahan peregangan dada 20 detik, lalu buang napas pelan",
                "Putar bahu ke belakang 10 kali biar badan lebih rileks"
            ),
            lungBenefit = "Bikin rongga dada kebuka lebar, oksigen masuk lebih banyak, dan pikiran jadi adem."
        ),
        ExerciseMission(
            id = "light_walk",
            title = "Jalan Santai 10 Menit",
            subtitle = "Ganti waktu ngevape/ngerokok dengan jalan keluar sebentar",
            tier = MissionTier.LIGHT,
            durationSeconds = 300,
            steps = listOf(
                "Menjauh dulu dari area yang bikin kamu pengin merokok",
                "Jalan santai aja sambil nikmatin udara sekitar",
                "Abis itu minum segelas air putih dingin ya"
            ),
            lungBenefit = "Mengalihkan otak dari nikotin ke hormon bahagia alami tubuh."
        ),
        ExerciseMission(
            id = "light_diaphragm",
            title = "Latihan Napas Diafragma",
            subtitle = "Biar kepala tetap adem pas lagi banyak tugas atau kerjaan",
            tier = MissionTier.LIGHT,
            durationSeconds = 180,
            steps = listOf(
                "Duduk nyaman dan taruh satu tangan di perut",
                "Tarik napas lewat hidung 4 detik sampai perut mengembang",
                "Embuskan pelan lewat mulut 6 detik sebanyak 10 kali"
            ),
            lungBenefit = "Nurunin stres dan rasa gelisah gara-gara lagi nahan keinginan merokok."
        ),
        ExerciseMission(
            id = "mod_jog",
            title = "Joging Santai Stabil",
            subtitle = "Latih napasmu biar makin panjang dan kuat",
            tier = MissionTier.MODERATE,
            durationSeconds = 420,
            steps = listOf(
                "Pemanasan kaki dulu sekitar 1 menit",
                "Lari santai dengan ritme nyaman yang nggak bikin ngos-ngosan",
                "Pendinginan dengan jalan pelan di akhir sesi"
            ),
            lungBenefit = "Bikin paru-paru lebih jago tukar oksigen dan buang sisa racun."
        ),
        ExerciseMission(
            id = "mod_push_squat",
            title = "Set Push-Up & Squat",
            subtitle = "Ubah rasa gelisah jadi otot yang makin kuat",
            tier = MissionTier.MODERATE,
            durationSeconds = 300,
            steps = listOf(
                "Lakuin 10 kali squat dengan punggung tetap tegak",
                "Lanjut 8–10 kali push-up (boleh pakai lutut dulu kalau capek)",
                "Istirahat 45 detik terus ulangi 3 putaran"
            ),
            lungBenefit = "Bikin badan lebih bugar dan ngebuktiin kamu kuat tanpa nikotin."
        ),
        ExerciseMission(
            id = "mod_jump_jacks",
            title = "Kardio Jumping Jacks",
            subtitle = "Lompat seru 5 menit buat usir craving mendadak",
            tier = MissionTier.MODERATE,
            durationSeconds = 240,
            steps = listOf(
                "Lakuin 30 detik jumping jacks yang semangat",
                "Istirahat jalan di tempat 20 detik",
                "Ulangi 5 ronde berturut-turut"
            ),
            lungBenefit = "Melancarkan darah penuh oksigen ke otak cuma dalam beberapa menit."
        ),
        ExerciseMission(
            id = "int_hiit",
            title = "Sirkuit HIIT Tanpa Alat",
            subtitle = "Tantangan intens buat hempas stres berat",
            tier = MissionTier.INTENSE,
            durationSeconds = 480,
            steps = listOf(
                "40 detik High Knees + 20 detik istirahat",
                "40 detik Mountain Climbers + 20 detik istirahat",
                "40 detik Squat Jump + 20 detik istirahat (ulang 3 ronde)"
            ),
            lungBenefit = "Ngeboost kapasitas paru-paru dan memicu endorfin tinggi biar lupa sama rokok."
        ),
        ExerciseMission(
            id = "int_sprint",
            title = "Lari Interval Cepat",
            subtitle = "Tes seberapa tangguh napas bebas asapmu sekarang",
            tier = MissionTier.INTENSE,
            durationSeconds = 450,
            steps = listOf(
                "Pemanasan joging santai 2 menit",
                "Lari cepat 25 detik disambung jalan santai 50 detik (6 kali)",
                "Pendinginan dan peregangan kaki 2 menit"
            ),
            lungBenefit = "Memperkuat daya tampung paru dan otot jantungmu."
        ),
        ExerciseMission(
            id = "int_core_endurance",
            title = "Plank & Core Endurance",
            subtitle = "Latih fokus mental dan daya tahan tubuh penuh",
            tier = MissionTier.INTENSE,
            durationSeconds = 360,
            steps = listOf(
                "Tahan Forearm Plank 45 detik sambil atur napas",
                "Lanjut Bicycle Crunch 30 detik lalu istirahat 25 detik",
                "Ulangi 4 set tanpa nahan napas"
            ),
            lungBenefit = "Melatih kontrol napas pas lagi tertekan dan bikin mental makin tahan banting."
        )
    )

    val badgeDefinitions = listOf(
        BadgeDefinition(
            id = "badge_first_step",
            title = "Langkah Pertama",
            description = "Keren! Kamu udah nyelesain misi olahraga pertamamu.",
            requiredMissions = 1
        ),
        BadgeDefinition(
            id = "badge_fresh_breath",
            title = "Napas Segar",
            description = "Mantap! 3 misi olahraga tuntas buat bantu paru-parumu pulih.",
            requiredMissions = 3
        ),
        BadgeDefinition(
            id = "badge_craving_slayer",
            title = "Penakluk Dorongan",
            description = "5 misi olahraga kelar! Keinginan ngerokok makin kalah jauh.",
            requiredMissions = 5
        ),
        BadgeDefinition(
            id = "badge_intense_warrior",
            title = "Pejuang Intens",
            description = "Gokil! Kamu berhasil menaklukkan misi olahraga tingkat Intens.",
            requiredMissions = 1,
            requiresIntense = true
        ),
        BadgeDefinition(
            id = "badge_iron_lungs",
            title = "Paru-Paru Tangguh",
            description = "10 misi selesai! Stamina dan hidup sehatmu udah naik level.",
            requiredMissions = 10
        )
    )

    val educationArticles = listOf(
        EducationArticle(
            id = "edu_smoking_tar",
            category = "Fakta Medis Rokok",
            title = "Perbedaan Nyata Paru Sehat vs. Paru yang Terkena Tar Rokok",
            summary = "Coba lihat foto perbandingan paru di atas. Satu batang rokok membakar tembakau dan ninggalin tar hitam lengket serta lebih dari 7.000 bahan kimia di kantung udara.",
            deepPoints = listOf(
                "Lebih dari 70 zat dalam asap rokok memicu kanker paru, tenggorokan, dan jantung.",
                "Karbon monoksida mengikat oksigen di darah 200x lebih kuat, bikin badan gampang lelah dan ngantuk.",
                "Tar nempel di alveoli dan melumpuhkan silia pembersih paru, bikin batuk menahun dan napas pendek.",
                "Asap sampingan juga tetap bahaya buat teman dan keluarga yang ada di dekatmu."
            ),
            sourceNote = "Ringkasan edukasi WHO & Kementerian Kesehatan RI",
            imageRes = R.drawable.img_edu_smoking_real
        ),
        EducationArticle(
            id = "edu_vape_aerosol",
            category = "Fakta Medis Vape",
            title = "Bukan Uap Air Biasa: Isi Aerosol Vape yang Masuk ke Paru",
            summary = "Banyak yang ngira vape cuma uap wangi yang aman. Padahal pas cairan dipanasin koil, yang keluar itu aerosol kimia halus + nikotin tinggi + partikel logam.",
            deepPoints = listOf(
                "Aerosol vape mengandung formaldehida, akrolein, serta serpihan mikroskopis logam dari koil pemanas.",
                "Perisa manis tertentu mengandung diacetyl yang bisa merusak saluran napas kecil secara permanen.",
                "Garam nikotin di pod bikin ketagihan berat jauh lebih cepat, bahkan cuma dalam beberapa minggu.",
                "Kondisi cedera paru akut (EVALI) bisa bikin sesak napas mendadak dan nyeri dada."
            ),
            sourceNote = "Ringkasan CDC, WHO & Perhimpunan Dokter Paru Indonesia",
            imageRes = R.drawable.img_edu_vape_real
        ),
        EducationArticle(
            id = "edu_teen_brain",
            category = "Dampak Otak & Dompet",
            title = "Kenapa Nikotin Ganggu Fokus & Bikin Dompet Boncos?",
            summary = "Otak remaja masih terus berkembang sampai usia sekitar 25 tahun. Nikotin membajak jalur dopamin, bikin fokus belajar turun dan emosi gampang naik-turun.",
            deepPoints = listOf(
                "Nikotin mengganggu perkembangan memori jangka pendek dan bikin otak lebih rentan cemas.",
                "Rasa 'tenang' pas ngevape cuma ilusi sementara buat nutupin gejala nagih nikotin sebelumnya.",
                "Jajan rokok/vape Rp25.000–Rp50.000 per hari artinya buang Rp9 juta–Rp18 juta tiap tahun!"
            ),
            sourceNote = "Ringkasan Riset Neurosains Remaja & GYTS",
            imageRes = R.drawable.img_hero_breath
        ),
        EducationArticle(
            id = "edu_recovery_science",
            category = "Kabar Baik Pemulihan",
            title = "Paru-Paru Kamu Bisa Pulih Begitu Kamu Berhenti!",
            summary = "Nggak ada kata terlambat buat mulai. Tubuh punya kemampuan luar biasa untuk memperbaiki diri begitu kamu lepas dari asap dan aerosol.",
            deepPoints = listOf(
                "Dalam 12 jam aja, kadar oksigen darah udah balik normal lagi.",
                "Dalam 2–12 minggu, peredaran darah lancar dan fungsi paru naik sampai 30%.",
                "Ditambah olahraga rutin, dopamin sehat naik alami dan keinginan merokok jauh berkurang."
            ),
            sourceNote = "Ringkasan Panduan Berhenti Merokok Kemenkes & WHO",
            imageRes = R.drawable.img_mission_badge
        )
    )

    val yearlySmokingStats = listOf(
        YearlySmokingStat(
            year = 2019,
            conventionalSmokingPercent = 28.8f,
            teenVapePercent = 3.2f,
            youthExposureNote = "2019: Perokok konvensional masih 28,8%, sedangkan pengguna vape remaja baru mulai naik di kota besar (3,2%)."
        ),
        YearlySmokingStat(
            year = 2020,
            conventionalSmokingPercent = 28.3f,
            teenVapePercent = 3.9f,
            youthExposureNote = "2020: Promosi pod rasa manis di medsos bikin pengguna vape usia muda naik jadi 3,9%."
        ),
        YearlySmokingStat(
            year = 2021,
            conventionalSmokingPercent = 27.7f,
            teenVapePercent = 4.8f,
            youthExposureNote = "2021: Tren vape remaja naik ke 4,8% karena banyak yang ngira pod nggak berbahaya."
        ),
        YearlySmokingStat(
            year = 2022,
            conventionalSmokingPercent = 27.2f,
            teenVapePercent = 5.9f,
            youthExposureNote = "2022: Penggunaan rokok elektrik sekali pakai meningkat di kalangan pelajar dan mahasiswa (5,9%)."
        ),
        YearlySmokingStat(
            year = 2023,
            conventionalSmokingPercent = 26.6f,
            teenVapePercent = 7.2f,
            youthExposureNote = "2023: Pengguna vape usia 15–24 tahun terus melonjak ke angka 7,2%."
        ),
        YearlySmokingStat(
            year = 2024,
            conventionalSmokingPercent = 26.0f,
            teenVapePercent = 10.9f,
            youthExposureNote = "2024: Rokok biasa turun perlahan ke 26,0%, tapi pengguna vape di usia muda melonjak tembus 10,9%."
        ),
        YearlySmokingStat(
            year = 2025,
            conventionalSmokingPercent = 25.5f,
            teenVapePercent = 10.2f,
            youthExposureNote = "2025: Kesadaran hidup sehat mulai ngerem angka vape remaja ke 10,2%. Yuk bareng-bareng kita terusin tren turunnya!"
        )
    )

    fun formatRupiah(amount: Long): String {
        val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
        return "Rp${formatter.format(amount)}"
    }
}
