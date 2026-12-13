package com.example.data.seed

import com.example.data.local.AyahEntity
import com.example.data.local.SurahEntity
import com.example.data.model.QariOption

object QuranCatalogData {
    val qariOptions: List<QariOption> = listOf(
        QariOption("05", "Misyari Rasyid Al-Afasi", "Kuwait", "Misyari-Rasyid-Al-Afasi"),
        QariOption("03", "Abdurrahman As-Sudais", "Makkah", "Abdurrahman-as-Sudais"),
        QariOption("01", "Abdullah Al-Juhany", "Makkah", "Abdullah-Al-Juhany"),
        QariOption("02", "Abdul Muhsin Al-Qasim", "Madinah", "Abdul-Muhsin-Al-Qasim"),
        QariOption("04", "Ibrahim Al-Dossari", "Riyadh", "Ibrahim-Al-Dossari")
    )

    fun buildAudioFullUrl(surahNumber: Int, qariId: String = "05"): String {
        val padded = surahNumber.toString().padStart(3, '0')
        val slug = qariOptions.find { it.id == qariId }?.folderSlug ?: "Misyari-Rasyid-Al-Afasi"
        return "https://equran.nos.wjv-1.neo.id/audio-full/$slug/$padded.mp3"
    }

    fun buildAyahAudioUrl(surahNumber: Int, ayahNumber: Int, qariId: String = "05"): String {
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        val slug = qariOptions.find { it.id == qariId }?.folderSlug ?: "Misyari-Rasyid-Al-Afasi"
        return "https://equran.nos.wjv-1.neo.id/audio-partial/$slug/$s$a.mp3"
    }

    val all114Surahs: List<SurahEntity> = listOf(
        s(1, "الفاتحة", "Al-Fatihah", 7, "Mekah", "Pembukaan", 1, true),
        s(2, "البقرة", "Al-Baqarah", 286, "Madinah", "Sapi Betina", 1, true),
        s(3, "آل عمران", "Ali 'Imran", 200, "Madinah", "Keluarga Imran", 3),
        s(4, "النساء", "An-Nisa'", 176, "Madinah", "Wanita", 4),
        s(5, "المائدة", "Al-Ma'idah", 120, "Madinah", "Hidangan", 6),
        s(6, "الأنعام", "Al-An'am", 165, "Mekah", "Binatang Ternak", 7),
        s(7, "الأعراف", "Al-A'raf", 206, "Mekah", "Tempat Tertinggi", 8),
        s(8, "الأنفال", "Al-Anfal", 75, "Madinah", "Rampasan Perang", 9),
        s(9, "التوبة", "At-Taubah", 129, "Madinah", "Pengampunan", 10),
        s(10, "يونس", "Yunus", 109, "Mekah", "Nabi Yunus", 11),
        s(11, "هود", "Hud", 123, "Mekah", "Nabi Hud", 11),
        s(12, "يوسف", "Yusuf", 111, "Mekah", "Nabi Yusuf", 12),
        s(13, "الرعد", "Ar-Ra'd", 43, "Madinah", "Guruh", 13),
        s(14, "إبراهيم", "Ibrahim", 52, "Mekah", "Nabi Ibrahim", 13),
        s(15, "الحجر", "Al-Hijr", 99, "Mekah", "Bukit Batu", 14),
        s(16, "النحل", "An-Nahl", 128, "Mekah", "Lebah", 14),
        s(17, "الإسراء", "Al-Isra'", 111, "Mekah", "Perjalanan Malam", 15),
        s(18, "الكهف", "Al-Kahf", 110, "Mekah", "Gua", 15),
        s(19, "مريم", "Maryam", 98, "Mekah", "Maryam", 16),
        s(20, "طه", "Taha", 135, "Mekah", "Taha", 16),
        s(21, "الأنبياء", "Al-Anbiya'", 112, "Mekah", "Para Nabi", 17),
        s(22, "الحج", "Al-Hajj", 78, "Madinah", "Haji", 17),
        s(23, "المؤمنون", "Al-Mu'minun", 118, "Mekah", "Orang-Orang Mukmin", 18),
        s(24, "النور", "An-Nur", 64, "Madinah", "Cahaya", 18),
        s(25, "الفرقان", "Al-Furqan", 77, "Mekah", "Pembeda", 18),
        s(26, "الشعراء", "Asy-Syu'ara'", 227, "Mekah", "Para Penyair", 19),
        s(27, "النمل", "An-Naml", 93, "Mekah", "Semut", 19),
        s(28, "القصص", "Al-Qasas", 88, "Mekah", "Kisah-Kisah", 20),
        s(29, "العنكبوت", "Al-'Ankabut", 69, "Mekah", "Laba-Laba", 20),
        s(30, "الروم", "Ar-Rum", 60, "Mekah", "Bangsa Romawi", 21),
        s(31, "لقمان", "Luqman", 34, "Mekah", "Luqman", 21),
        s(32, "السجدة", "As-Sajdah", 30, "Mekah", "Sajdah", 21),
        s(33, "الأحزاب", "Al-Ahzab", 73, "Madinah", "Golongan Bersekutu", 21),
        s(34, "سبأ", "Saba'", 54, "Mekah", "Kaum Saba'", 22),
        s(35, "فاطر", "Fatir", 45, "Mekah", "Pencipta", 22),
        s(36, "يس", "Yasin", 83, "Mekah", "Yasin", 22),
        s(37, "الصافات", "As-Saffat", 182, "Mekah", "Yang Berbaris", 23),
        s(38, "ص", "Sad", 88, "Mekah", "Sad", 23),
        s(39, "الزمر", "Az-Zumar", 75, "Mekah", "Rombongan", 23),
        s(40, "غافر", "Ghafir", 85, "Mekah", "Yang Mengampuni", 24),
        s(41, "فصلت", "Fussilat", 54, "Mekah", "Yang Dijelaskan", 24),
        s(42, "الشورى", "Asy-Syura", 53, "Mekah", "Musyawarah", 25),
        s(43, "الزخرف", "Az-Zukhruf", 89, "Mekah", "Perhiasan", 25),
        s(44, "الدخان", "Ad-Dukhan", 59, "Mekah", "Kabut", 25),
        s(45, "الجاثية", "Al-Jasiyah", 37, "Mekah", "Yang Berlutut", 25),
        s(46, "الأحقاف", "Al-Ahqaf", 35, "Mekah", "Bukit Pasir", 26),
        s(47, "محمد", "Muhammad", 38, "Madinah", "Nabi Muhammad", 26),
        s(48, "الفتح", "Al-Fath", 29, "Madinah", "Kemenangan", 26),
        s(49, "الحجرات", "Al-Hujurat", 18, "Madinah", "Kamar-Kamar", 26),
        s(50, "ق", "Qaf", 45, "Mekah", "Qaf", 26),
        s(51, "الذاريات", "Az-Zariyat", 60, "Mekah", "Angin yang Menerbangkan", 26),
        s(52, "الطور", "At-Tur", 49, "Mekah", "Bukit Tur", 27),
        s(53, "النجم", "An-Najm", 62, "Mekah", "Bintang", 27),
        s(54, "القمر", "Al-Qamar", 55, "Mekah", "Bulan", 27),
        s(55, "الرحمن", "Ar-Rahman", 78, "Madinah", "Yang Maha Pengasih", 27),
        s(56, "الواقعة", "Al-Waqi'ah", 96, "Mekah", "Hari Kiamat", 27),
        s(57, "الحديد", "Al-Hadid", 29, "Madinah", "Besi", 27),
        s(58, "المجادلة", "Al-Mujadalah", 22, "Madinah", "Gugatan", 28),
        s(59, "الحشر", "Al-Hasyr", 24, "Madinah", "Pengusiran", 28),
        s(60, "الممتحنة", "Al-Mumtahanah", 13, "Madinah", "Wanita yang Diuji", 28),
        s(61, "الصف", "As-Saff", 14, "Madinah", "Barisan", 28),
        s(62, "الجمعة", "Al-Jumu'ah", 11, "Madinah", "Hari Jum'at", 28),
        s(63, "المنافقون", "Al-Munafiqun", 11, "Madinah", "Orang-Orang Munafik", 28),
        s(64, "التغابن", "At-Tagabun", 18, "Madinah", "Hari Dinampakkan Kesalahan", 28),
        s(65, "الطلاق", "At-Talaq", 12, "Madinah", "Talak", 28),
        s(66, "التحريم", "At-Tahrim", 12, "Madinah", "Mengharamkan", 28),
        s(67, "الملك", "Al-Mulk", 30, "Mekah", "Kerajaan", 29),
        s(68, "القلم", "Al-Qalam", 52, "Mekah", "Pena", 29),
        s(69, "الحاقة", "Al-Haqqah", 52, "Mekah", "Hari Kiamat", 29),
        s(70, "المعارج", "Al-Ma'arij", 44, "Mekah", "Tempat Naik", 29),
        s(71, "نوح", "Nuh", 28, "Mekah", "Nabi Nuh", 29),
        s(72, "الجن", "Al-Jinn", 28, "Mekah", "Jin", 29),
        s(73, "المزمل", "Al-Muzzammil", 20, "Mekah", "Orang yang Berselimut", 29),
        s(74, "المدثر", "Al-Muddassir", 56, "Mekah", "Orang yang Berkemul", 29),
        s(75, "القيامة", "Al-Qiyamah", 40, "Mekah", "Hari Kiamat", 29),
        s(76, "الإنسان", "Al-Insan", 31, "Madinah", "Manusia", 29),
        s(77, "المرسلات", "Al-Mursalat", 50, "Mekah", "Malaikat yang Diutus", 29),
        s(78, "النبأ", "An-Naba'", 40, "Mekah", "Berita Besar", 30),
        s(79, "النازعات", "An-Nazi'at", 46, "Mekah", "Malaikat yang Mencabut", 30),
        s(80, "عبس", "'Abasa", 42, "Mekah", "Bermuka Masam", 30),
        s(81, "التكوير", "At-Takwir", 29, "Mekah", "Menggulung", 30),
        s(82, "الانفطار", "Al-Infitar", 19, "Mekah", "Terbelah", 30),
        s(83, "المطففين", "Al-Mutaffifin", 36, "Mekah", "Orang-Orang Curang", 30),
        s(84, "الانشقاق", "Al-Insyiqaq", 25, "Mekah", "Terbelah", 30),
        s(85, "البروج", "Al-Buruj", 22, "Mekah", "Gugusan Bintang", 30),
        s(86, "الطارق", "At-Tariq", 17, "Mekah", "Yang Datang di Malam Hari", 30),
        s(87, "الأعلى", "Al-A'la", 19, "Mekah", "Yang Paling Tinggi", 30),
        s(88, "الغاشية", "Al-Gasyiyah", 26, "Mekah", "Hari Pembalasan", 30),
        s(89, "الفجر", "Al-Fajr", 30, "Mekah", "Fajar", 30),
        s(90, "البلد", "Al-Balad", 20, "Mekah", "Negeri", 30),
        s(91, "الشمس", "Asy-Syams", 15, "Mekah", "Matahari", 30),
        s(92, "الليل", "Al-Lail", 21, "Mekah", "Malam", 30),
        s(93, "الضحى", "Ad-Duha", 11, "Mekah", "Waktu Dhuha", 30),
        s(94, "الشرح", "Al-Insyirah", 8, "Mekah", "Kelapangan", 30),
        s(95, "التين", "At-Tin", 8, "Mekah", "Buah Tin", 30),
        s(96, "العلق", "Al-'Alaq", 19, "Mekah", "Segumpal Darah", 30),
        s(97, "القدر", "Al-Qadr", 5, "Mekah", "Kemuliaan", 30),
        s(98, "البينة", "Al-Bayyinah", 8, "Madinah", "Bukti Nyata", 30),
        s(99, "الزلزلة", "Az-Zalzalah", 8, "Madinah", "Guncangan", 30),
        s(100, "العاديات", "Al-'Adiyat", 11, "Mekah", "Kuda Perang yang Berlari", 30),
        s(101, "القارعة", "Al-Qari'ah", 11, "Mekah", "Hari Kiamat", 30),
        s(102, "التكاثر", "At-Takasur", 8, "Mekah", "Bermegah-Megahan", 30),
        s(103, "العصر", "Al-'Asr", 3, "Mekah", "Masa", 30),
        s(104, "الهمزة", "Al-Humazah", 9, "Mekah", "Pengumpat", 30),
        s(105, "الفيل", "Al-Fil", 5, "Mekah", "Gajah", 30),
        s(106, "قريش", "Quraisy", 4, "Mekah", "Suku Quraisy", 30),
        s(107, "الماعون", "Al-Ma'un", 7, "Mekah", "Barang-Barang Berguna", 30),
        s(108, "الكوثر", "Al-Kausar", 3, "Mekah", "Nikmat yang Banyak", 30),
        s(109, "الكافرون", "Al-Kafirun", 6, "Mekah", "Orang-Orang Kafir", 30),
        s(110, "النصر", "An-Nasr", 3, "Madinah", "Pertolongan", 30),
        s(111, "اللهب", "Al-Lahab", 5, "Mekah", "Gejolak Api", 30),
        s(112, "الإخلاص", "Al-Ikhlas", 4, "Mekah", "Ikhlas", 30),
        s(113, "الفلق", "Al-Falaq", 5, "Mekah", "Waktu Subuh", 30),
        s(114, "الناس", "An-Nas", 6, "Mekah", "Manusia", 30)
    )

    private fun s(
        num: Int,
        ar: String,
        lat: String,
        count: Int,
        place: String,
        meaning: String,
        juz: Int,
        fav: Boolean = false
    ) = SurahEntity(
        number = num,
        arabicName = ar,
        latinName = lat,
        totalAyahs = count,
        revelationPlace = place,
        meaning = meaning,
        juz = juz,
        audioFullUrl = buildAudioFullUrl(num),
        isFavorite = fav
    )

    fun getOfflineFallbackAyahs(surahNumber: Int): List<AyahEntity> = when (surahNumber) {
        1 -> listOf(
            a(1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Bismillāhir-rahmānir-rahīm.", "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang.", "Memulai segala perbuatan baik dengan menyebut nama Allah Yang Maha Pengasih lagi Maha Penyayang memohon keberkahan dan pertolongan-Nya."),
            a(1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "Al-hamdu lillāhi rabbil-'ālamīn.", "Segala puji bagi Allah, Tuhan seluruh alam,", "Segala bentuk pujian yang sempurna hanya milik Allah, Pemelihara, Pencipta, dan Pengatur seluruh alam semesta."),
            a(1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "Ar-rahmānir-rahīm.", "Yang Maha Pengasih, Maha Penyayang,", "Menegaskan sifat kasih sayang Allah yang meliputi seluruh makhluk di dunia (Ar-Rahman) dan kasih sayang khusus bagi orang beriman di akhirat (Ar-Rahim)."),
            a(1, 4, "مَالِكِ يَوْمِ الدِّينِ", "Māliki yaumid-dīn.", "Pemilik hari pembalasan.", "Allah adalah Penguasa mutlak pada hari kiamat ketika seluruh amal perbuatan manusia diperhitungkan dan dibalas dengan adil."),
            a(1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "Iyyāka na'budu wa iyyāka nasta'īn.", "Hanya kepada Engkaulah kami menyembah dan hanya kepada Engkaulah kami mohon pertolongan.", "Ikrar tauhid seorang hamba: hanya beribadah dengan tulus kepada Allah dan hanya bergantung serta memohon pertolongan kepada-Nya."),
            a(1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "Ihdinaṣ-ṣirāṭal-mustaqīm.", "Tunjukilah kami jalan yang lurus,", "Permohonan utama seorang mukmin agar senantiasa dibimbing dan diteguhkan di atas jalan Islam yang lurus, penuh kebenaran dan petunjuk."),
            a(1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "Ṣirāṭallażīna an'amta 'alaihim gairil-magḍūbi 'alaihim wa laḍ-ḍāllīn.", "(yaitu) jalan orang-orang yang telah Engkau beri nikmat kepadanya; bukan (jalan) mereka yang dimurkai, dan bukan (pula jalan) mereka yang sesat.", "Jalan para nabi, shiddiqin, syuhada, dan orang-orang shalih yang diridhai Allah, bukan jalan orang yang menyimpang dari kebenaran.")
        )
        2 -> listOf(
            a(2, 1, "الم", "Alif lām mīm.", "Alif Lam Mim.", "Huruf-huruf muqaththa'ah yang menandakan kemukjizatan Al-Qur'an; hanya Allah yang mengetahui makna hakikinya secara sempurna."),
            a(2, 2, "ذَٰلِكَ الْكِتَابُ لَا رَيْبَ ۛ فِيهِ ۛ هُدًى لِّلْمُتَّقِينَ", "Żālikal-kitābu lā raiba fīh, hudal lil-muttaqīn.", "Kitab (Al-Qur'an) ini tidak ada keraguan padanya; petunjuk bagi mereka yang bertakwa,", "Al-Qur'an adalah wahyu yang kebenarannya mutlak tanpa keraguan dan menjadi pedoman hidup bagi orang-orang yang bertakwa."),
            a(2, 183, "يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ كَمَا كُتِبَ عَلَى الَّذِينَ مِن قَبْلِكُمْ لَعَلَّكُمْ تَتَّقُونَ", "Yā ayyuhallażīna āmanū kutiba 'alaikumuṣ-ṣiyāmu kamā kutiba 'alallażīna min qablikum la'allakum tattaqūn.", "Wahai orang-orang yang beriman! Diwajibkan atas kamu berpuasa sebagaimana diwajibkan atas orang sebelum kamu agar kamu bertakwa,", "Ayat ini menetapkan kewajiban puasa Ramadhan bagi orang beriman dengan tujuan mulia membentuk pribadi yang bertakwa dan mampu mengendalikan hawa nafsu."),
            a(2, 184, "أَيَّامًا مَّعْدُودَاتٍ ۚ فَمَن كَانَ مِنكُم مَّرِيضًا أَوْ عَلَىٰ سَفَرٍ فَعِدَّةٌ مِّنْ أَيَّامٍ أُخَرَ", "Ayyāmam ma'dūdāt, fa man kāna minkum marīḍan au 'alā safarin fa 'iddatum min ayyāmin ukhar.", "(Yaitu) beberapa hari tertentu. Maka barangsiapa di antara kamu sakit atau dalam perjalanan (lalu tidak berpuasa), maka (wajib mengganti) sebanyak hari (yang dia tidak berpuasa itu) pada hari-hari yang lain.", "Islam memberikan keringanan (rukhsah) bagi orang sakit dan musafir untuk mengganti puasa pada hari lain setelah Ramadhan."),
            a(2, 185, "شَهْرُ رَمَضَانَ الَّذِي أُنزِلَ فِيهِ الْقُرْآنُ هُدًى لِّلنَّاسِ وَبَيِّنَاتٍ مِّنَ الْهُدَىٰ وَالْفُرْقَانِ", "Syahru ramaḍānallażī unzila fīhil-qur'ānu hudal lin-nāsi wa bayyinātim minal-hudā wal-furqān.", "Bulan Ramadan adalah (bulan) yang di dalamnya diturunkan Al-Qur'an, sebagai petunjuk bagi manusia dan penjelasan-penjelasan mengenai petunjuk itu dan pembeda (antara yang benar dan yang batil).", "Keagungan bulan Ramadhan terletak pada turunnya Al-Qur'an sebagai cahaya petunjuk dan pembeda antara kebenaran dan kebatilan."),
            a(2, 186, "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ ۖ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ", "Wa iżā sa'alaka 'ibādī 'annī fa innī qarīb, ujību da'watad-dā'i iżā da'ān.", "Dan apabila hamba-hamba-Ku bertanya kepadamu (Muhammad) tentang Aku, maka sesungguhnya Aku dekat. Aku kabulkan permohonan orang yang berdoa apabila dia berdoa kepada-Ku.", "Allah menegaskan kedekatan-Nya kepada setiap hamba yang memanjatkan doa dengan penuh keikhlasan dan ketundukan."),
            a(2, 255, "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ", "Allāhu lā ilāha illā huwal-ḥayyul-qayyūm, lā ta'khużuhū sinatuw wa lā naum.", "Allah, tidak ada tuhan selain Dia. Yang Mahahidup, Yang terus menerus mengurus (makhluk-Nya), tidak mengantuk dan tidak tidur.", "Ayat Kursi adalah ayat paling agung dalam Al-Qur'an yang menjelaskan keesaan, kesempurnaan hidup, ilmu, dan kekuasaan Allah atas langit dan bumi.")
        )
        94 -> listOf(
            a(94, 1, "أَلَمْ نَشْرَحْ لَكَ صَدْرَكَ", "A lam nasyraḥ laka ṣadrak.", "Bukankah Kami telah melapangkan dadamu (Muhammad)?", "Allah mengingatkan nikmat-Nya berupa kelapangan hati dan ketenangan jiwa bagi Nabi Muhammad SAW dalam mengemban risalah."),
            a(94, 2, "وَوَضَعْنَا عَنكَ وِزْرَكَ", "Wa waḍa'nā 'anka wizrak.", "dan Kami pun telah menurunkan bebanmu darimu,", "Allah meringankan beban berat dakwah yang sempat dirasakan Rasulullah SAW."),
            a(94, 3, "الَّذِي أَنقَضَ ظَهْرَكَ", "Allażī anqaḍa ẓahrak.", "yang memberatkan punggungmu,", "Menggambarkan betapa berat tantangan awal risalah sebelum datangnya pertolongan dan kemudahan dari Allah."),
            a(94, 4, "وَرَفَعْنَا لَكَ ذِكْرَكَ", "Wa rafa'nā laka żikrak.", "dan Kami tinggikan sebutan (nama)mu bagimu.", "Nama Nabi Muhammad SAW senantiasa disebut bersama nama Allah dalam syahadat, adzan, dan shalawat umat Islam."),
            a(94, 5, "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا", "Fa inna ma'al-'usri yusrā.", "Maka sesungguhnya beserta kesulitan ada kemudahan,", "Janji pasti dari Allah bahwa setiap ujian dan kesempitan selalu disertai jalan keluar dan kemudahan."),
            a(94, 6, "إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Inna ma'al-'usri yusrā.", "sesungguhnya beserta kesulitan ada kemudahan.", "Pengulangan ayat ini menguatkan keyakinan mukmin bahwa satu kesulitan tidak akan pernah mengalahkan dua kemudahan dari Allah."),
            a(94, 7, "فَإِذَا فَرَغْتَ فَانصَبْ", "Fa iżā faragta fanṣab.", "Maka apabila engkau telah selesai (dari sesuatu urusan), tetaplah bekerja keras (untuk urusan yang lain),", "Anjuran untuk senantiasa produktif dalam kebaikan dan ibadah tanpa berlama-lama dalam kelalaian."),
            a(94, 8, "وَإِلَىٰ رَبِّكَ فَارْغَب", "Wa ilā rabbika fargab.", "dan hanya kepada Tuhanmulah engkau berharap.", "Gantungkan segala harapan, doa, dan tawakal hanya kepada Allah SWT semata.")
        )
        112 -> listOf(
            a(112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "Qul huwallāhu aḥad.", "Katakanlah (Muhammad), \"Dialah Allah, Yang Maha Esa.\"", "Penegasan mutlak tentang keesaan Allah SWT tanpa sekutu."),
            a(112, 2, "اللَّهُ الصَّمَدُ", "Allāhuṣ-ṣamad.", "Allah tempat meminta segala sesuatu.", "Seluruh makhluk bergantung kepada Allah, sedangkan Allah Maha Sempurna dan tidak membutuhkan apapun."),
            a(112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "Lam yalid wa lam yūlad.", "(Allah) tidak beranak dan tidak pula diperanakkan.", "Menolak segala bentuk penyamaan Allah dengan makhluk dalam hal keturunan atau kelahiran."),
            a(112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "Wa lam yakul lahū kufuwan aḥad.", "Dan tidak ada sesuatu yang setara dengan Dia.", "Tidak ada yang sebanding atau menyerupai Allah dalam Dzat, sifat, maupun perbuatan-Nya.")
        )
        else -> emptyList()
    }

    private fun a(
        surah: Int,
        ayah: Int,
        arab: String,
        latin: String,
        trans: String,
        tafsir: String
    ) = AyahEntity(
        surahNumber = surah,
        ayahNumber = ayah,
        arabicText = arab,
        latinText = latin,
        translationId = trans,
        tafsirText = tafsir,
        audioUrl = buildAyahAudioUrl(surah, ayah)
    )
}
