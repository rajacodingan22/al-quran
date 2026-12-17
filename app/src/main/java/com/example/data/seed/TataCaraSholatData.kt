package com.example.data.seed

import androidx.annotation.DrawableRes
import com.example.R

data class PrayerGuideStep(
    val stepNumber: Int,
    val title: String,
    val postureDescription: String,
    @DrawableRes val imageRes: Int,
    val arabicText: String,
    val latinText: String,
    val translationId: String,
    val note: String = ""
)

data class NiatSholatOption(
    val name: String,
    val rakaat: String,
    val arabicText: String,
    val latinText: String,
    val translationId: String
)

object TataCaraSholatData {
    val niatList: List<NiatSholatOption> = listOf(
        NiatSholatOption(
            name = "Subuh",
            rakaat = "2 Rakaat",
            arabicText = "أُصَلِّي فَرْضَ الصُّبْحِ رَكْعَتَيْنِ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            latinText = "Ushallī fardhash-shubhi rak'ataini mustaqbilal-qiblati adā'an lillāhi ta'ālā.",
            translationId = "Aku berniat sholat fardhu Subuh dua rakaat menghadap kiblat karena Allah Ta'ala."
        ),
        NiatSholatOption(
            name = "Dzuhur",
            rakaat = "4 Rakaat",
            arabicText = "أُصَلِّي فَرْضَ الظُّهْرِ أَرْبَعَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            latinText = "Ushallī fardhazh-zhuhri arba'a raka'ātin mustaqbilal-qiblati adā'an lillāhi ta'ālā.",
            translationId = "Aku berniat sholat fardhu Dzuhur empat rakaat menghadap kiblat karena Allah Ta'ala."
        ),
        NiatSholatOption(
            name = "Ashar",
            rakaat = "4 Rakaat",
            arabicText = "أُصَلِّي فَرْضَ الْعَصْرِ أَرْبَعَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            latinText = "Ushallī fardhal-'ashri arba'a raka'ātin mustaqbilal-qiblati adā'an lillāhi ta'ālā.",
            translationId = "Aku berniat sholat fardhu Ashar empat rakaat menghadap kiblat karena Allah Ta'ala."
        ),
        NiatSholatOption(
            name = "Maghrib",
            rakaat = "3 Rakaat",
            arabicText = "أُصَلِّي فَرْضَ الْمَغْرِبِ ثَلَاثَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            latinText = "Ushallī fardhal-maghribi tsalātsa raka'ātin mustaqbilal-qiblati adā'an lillāhi ta'ālā.",
            translationId = "Aku berniat sholat fardhu Maghrib tiga rakaat menghadap kiblat karena Allah Ta'ala."
        ),
        NiatSholatOption(
            name = "Isya",
            rakaat = "4 Rakaat",
            arabicText = "أُصَلِّي فَرْضَ الْعِشَاءِ أَرْبَعَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            latinText = "Ushallī fardhal-'isyā'i arba'a raka'ātin mustaqbilal-qiblati adā'an lillāhi ta'ālā.",
            translationId = "Aku berniat sholat fardhu Isya empat rakaat menghadap kiblat karena Allah Ta'ala."
        )
    )

    val steps: List<PrayerGuideStep> = listOf(
        PrayerGuideStep(
            stepNumber = 1,
            title = "Berdiri Tegak & Niat",
            postureDescription = "Berdiri tegak menghadap kiblat dalam keadaan suci dari hadas, kedua tangan lurus di samping badan, pandangan diarahkan ke tempat sujud, dan hadirkan niat sholat di dalam hati.",
            imageRes = R.drawable.img_sholat_tegak,
            arabicText = "أُصَلِّي فَرْضَ الظُّهْرِ أَرْبَعَ رَكَعَاتٍ مُسْتَقْبِلَ الْقِبْلَةِ أَدَاءً لِلَّهِ تَعَالَى",
            latinText = "Ushallī fardhazh-zhuhri arba'a raka'ātin mustaqbilal-qiblati adā'an lillāhi ta'ālā.",
            translationId = "Aku berniat sholat fardhu Dzuhur empat rakaat menghadap kiblat karena Allah Ta'ala.",
            note = "Pilih niat sholat 5 waktu di atas sesuai sholat yang akan dikerjakan."
        ),
        PrayerGuideStep(
            stepNumber = 2,
            title = "Takbiratul Ihram",
            postureDescription = "Mengangkat kedua belah tangan sejajar bahu atau daun telinga sambil mengucapkan takbiratul ihram.",
            imageRes = R.drawable.img_sholat_berdiri,
            arabicText = "اَللَّهُ أَكْبَرُ",
            latinText = "Allāhu Akbar.",
            translationId = "Allah Maha Besar.",
            note = "Setelah takbiratul ihram, bersedekaplah dengan meletakkan tangan kanan di atas punggung tangan kiri di dada."
        ),
        PrayerGuideStep(
            stepNumber = 3,
            title = "Membaca Doa Iftitah",
            postureDescription = "Dalam posisi berdiri dan bersedekap (tangan kanan di atas tangan kiri di dada) pada rakaat pertama, bacalah doa iftitah secara lirih sebelum Al-Fatihah.",
            imageRes = R.drawable.img_sholat_sedekap,
            arabicText = "اَللَّهُ أَكْبَرُ كَبِيرًا وَالْحَمْدُ لِلَّهِ كَثِيرًا وَسُبْحَانَ اللَّهِ بُكْرَةً وَأَصِيلًا، إِنِّي وَجَّهْتُ وَجْهِيَ لِلَّذِي فَطَرَ السَّمَاوَاتِ وَالْأَرْضَ حَنِيفًا مُسْلِمًا وَمَا أَنَا مِنَ الْمُشْرِكِينَ",
            latinText = "Allāhu akbaru kabīran wal-hamdu lillāhi katsīran wa subhānallāhi bukratan wa ashīlā. Innī wajjahtu wajhiya lilladzī fatharas-samāwāti wal-ardha hanīfan musliman wa mā ana minal-musyrikīn.",
            translationId = "Allah Maha Besar dengan sebesar-besarnya, segala puji bagi Allah dengan pujian yang banyak, dan Maha Suci Allah pada waktu pagi dan petang. Sungguh aku menghadapkan wajahku kepada Dzat yang menciptakan langit dan bumi dengan lurus lagi berserah diri."
        ),
        PrayerGuideStep(
            stepNumber = 4,
            title = "Membaca Surah Al-Fatihah",
            postureDescription = "Tetap dalam posisi berdiri bersedekap membaca Surah Al-Fatihah sebagai rukun wajib di setiap rakaat, lalu dilanjutkan membaca surah atau ayat Al-Qur'an pada rakaat pertama dan kedua.",
            imageRes = R.drawable.img_sholat_sedekap,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۝ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            latinText = "Bismillāhir-rahmānir-rahīm. Al-hamdu lillāhi rabbil-'ālamīn. Ar-rahmānir-rahīm. Māliki yaumid-dīn. Iyyāka na'budu wa iyyāka nasta'īn. Ihdinash-shirāthal-mustaqīm. Shirāthalladzīna an'amta 'alaihim ghairil-maghdhūbi 'alaihim wa ladh-dhāllīn.",
            translationId = "Dengan nama Allah Yang Maha Pengasih, Maha Penyayang. Segala puji bagi Allah, Tuhan seluruh alam..."
        ),
        PrayerGuideStep(
            stepNumber = 5,
            title = "Rukuk dengan Thuma'ninah",
            postureDescription = "Membungkukkan badan hingga punggung dan kepala lurus rata (sudut 90 derajat) dengan kedua telapak tangan memegang lutut, lalu diam sejenak dengan tenang.",
            imageRes = R.drawable.img_sholat_rukuk,
            arabicText = "سُبْحَانَ رَبِّيَ الْعَظِيمِ وَبِحَمْدِهِ",
            latinText = "Subhāna rabbiyal-'azhīmi wa bihamdih (3x).",
            translationId = "Maha Suci Tuhanku Yang Maha Agung dan segala puji bagi-Nya."
        ),
        PrayerGuideStep(
            stepNumber = 6,
            title = "I'tidal (Bangkit dari Rukuk)",
            postureDescription = "Bangkit dari rukuk dengan mengangkat kedua tangan lalu kembali berdiri tegak dengan kedua lengan lurus di samping badan sambil diam sejenak dengan thuma'ninah.",
            imageRes = R.drawable.img_sholat_tegak,
            arabicText = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ، رَبَّنَا لَكَ الْحَمْدُ مِلْءَ السَّمَاوَاتِ وَمِلْءَ الْأَرْضِ وَمِلْءَ مَا شِئْتَ مِنْ شَيْءٍ بَعْدُ",
            latinText = "Sami'allāhu liman hamidah. Rabbanā lakal-hamdu mil'as-samāwāti wa mil'al-ardhi wa mil'a mā syi'ta min syai'in ba'du.",
            translationId = "Allah mendengar orang yang memuji-Nya. Ya Tuhan kami, bagi-Mu segala puji sepenuh langit, sepenuh bumi, dan sepenuh apa yang Engkau kehendaki setelahnya."
        ),
        PrayerGuideStep(
            stepNumber = 7,
            title = "Sujud Pertama & Kedua",
            postureDescription = "Turun bersujud dengan meletakkan tujuh anggota sujud: dahi bersama hidung, kedua telapak tangan, kedua lutut, dan ujung jari-jari kedua kaki menghadap kiblat.",
            imageRes = R.drawable.img_sholat_sujud,
            arabicText = "سُبْحَانَ رَبِّيَ الْأَعْلَى وَبِحَمْدِهِ",
            latinText = "Subhāna rabbiyal-a'lā wa bihamdih (3x).",
            translationId = "Maha Suci Tuhanku Yang Maha Tinggi dan segala puji bagi-Nya."
        ),
        PrayerGuideStep(
            stepNumber = 8,
            title = "Duduk di Antara Dua Sujud",
            postureDescription = "Bangkit dari sujud pertama lalu duduk tenang (duduk iftirasy) di atas telapak kaki kiri sementara telapak kaki kanan ditegakkan, dan kedua telapak tangan diletakkan rata di atas paha/lutut.",
            imageRes = R.drawable.img_sholat_iftirasy,
            arabicText = "رَبِّ اغْفِرْ لِي وَارْحَمْنِي وَاجْبُرْنِي وَارْفَعْنِي وَارْزُقْنِي وَاهْدِنِي وَعَافِنِي وَاعْفُ عَنِّي",
            latinText = "Rabbighfirlī warhamnī wajburnī warfa'nī warzuqnī wahdinī wa 'āfinī wa'fu 'annī.",
            translationId = "Ya Tuhanku, ampunilah aku, rahmatilah aku, cukupkanlah kekuranganku, angkatlah derajatku, berilah aku rezeki, berilah aku petunjuk, sehatkanlah aku, dan maafkanlah aku."
        ),
        PrayerGuideStep(
            stepNumber = 9,
            title = "Tasyahud Awal & Akhir",
            postureDescription = "Duduk tasyahud dengan mengisyaratkan jari telunjuk kanan ke depan saat membaca kalimat syahadat. Pada tasyahud akhir, bacaan dilanjutkan hingga shalawat Nabi.",
            imageRes = R.drawable.img_sholat_duduk,
            arabicText = "التَّحِيَّاتُ الْمُبَارَكَاتُ الصَّلَوَاتُ الطَّيِّبَاتُ لِلَّهِ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، اَللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ",
            latinText = "At-tahiyyātul-mubārakātush-shalawātuth-thayyibātu lillāh. As-salāmu 'alaika ayyuhan-nabiyyu wa rahmatullāhi wa barakātuh. As-salāmu 'alainā wa 'alā 'ibādillāhish-shālihīn. Asyhadu an lā ilāha illallāh wa asyhadu anna Muhammadan rasūlullāh. Allāhumma shalli 'alā Muhammad wa 'alā āli Muhammad.",
            translationId = "Segala penghormatan yang diberkahi serta shalawat dan kebaikan hanya milik Allah. Semoga keselamatan, rahmat, dan berkah Allah tercurah kepadamu wahai Nabi. Aku bersaksi tiada Tuhan selain Allah dan Nabi Muhammad utusan Allah. Ya Allah, limpahkan shalawat kepada Nabi Muhammad dan keluarganya."
        ),
        PrayerGuideStep(
            stepNumber = 10,
            title = "Salam (Penutup Sholat)",
            postureDescription = "Menolehkan wajah ke kanan terlebih dahulu hingga pipi tampak dari belakang, kemudian menoleh ke kiri sambil mengucapkan salam.",
            imageRes = R.drawable.img_sholat_salam,
            arabicText = "اَلسَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
            latinText = "Assalāmu 'alaikum wa rahmatullāh.",
            translationId = "Semoga keselamatan dan rahmat Allah tercurah atas kalian."
        )
    )

    val wudhuSteps: List<PrayerGuideStep> = listOf(
        PrayerGuideStep(
            stepNumber = 1,
            title = "Niat Wudhu & Basmalah",
            postureDescription = "Menghadirkan niat berwudhu untuk menghilangkan hadas kecil karena Allah Ta'ala sambil membaca basmalah sebelum menyentuh air.",
            imageRes = R.drawable.img_wudhu_guide,
            arabicText = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ • نَوَيْتُ الْوُضُوْءَ لِرَفْعِ الْحَدَثِ الْأَصْغَرِ فَرْضًا لِلَّهِ تَعَالَى",
            latinText = "Bismillāhir-rahmānir-rahīm. Nawaitul-wudhū'a liraf'il-hadatsil-ashghari fardhan lillāhi ta'ālā.",
            translationId = "Dengan nama Allah Yang Maha Pengasih lagi Maha Penyayang. Aku berniat berwudhu untuk menghilangkan hadas kecil fardhu karena Allah Ta'ala."
        ),
        PrayerGuideStep(
            stepNumber = 2,
            title = "Membasuh Kedua Telapak Tangan (3x)",
            postureDescription = "Membasuh kedua telapak tangan hingga pergelangan tangan sebanyak tiga kali sambil menyela-nyela jari-jemari.",
            imageRes = R.drawable.img_wudhu_guide,
            arabicText = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
            latinText = "Disunnahkan membaca basmalah dan memastikan air mengenai sela-sela jari.",
            translationId = "Sunnah membersihkan telapak tangan sebelum mengambil air untuk wajah."
        ),
        PrayerGuideStep(
            stepNumber = 3,
            title = "Berkumur & Membersihkan Hidung (3x)",
            postureDescription = "Berkumur-kumur (madhmadhah) sebanyak tiga kali, lalu menghirup air ke hidung dan mengeluarkannya (istinsyaq & istintsar) sebanyak tiga kali.",
            imageRes = R.drawable.img_wudhu_guide,
            arabicText = "مَضْمَضَةٌ وَاسْتِنْشَاقٌ",
            latinText = "Sunnah berkumur dan membersihkan rongga hidung dengan lembut.",
            translationId = "Disunnahkan dilakukan dengan satu atau tiga cidukan air menggunakan tangan kanan lalu mengeluarkan dengan tangan kiri."
        ),
        PrayerGuideStep(
            stepNumber = 4,
            title = "Membasuh Seluruh Wajah (3x)",
            postureDescription = "Rukun wudhu: membasuh wajah secara merata sebanyak tiga kali, dari tempat tumbuh rambut dahi hingga bawah dagu, dan dari telinga kanan hingga telinga kiri.",
            imageRes = R.drawable.img_wudhu_guide,
            arabicText = "غَسْلُ الْوَجْهِ",
            latinText = "Pastikan niat wudhu terhadir di dalam hati saat air pertama kali menyentuh wajah.",
            translationId = "Membasuh seluruh wajah merupakan rukun wajib pertama setelah niat."
        ),
        PrayerGuideStep(
            stepNumber = 5,
            title = "Membasuh Kedua Tangan hingga Siku (3x)",
            postureDescription = "Rukun wudhu: membasuh tangan kanan mulai dari ujung jari hingga melewati siku sebanyak tiga kali, lalu dilanjutkan tangan kiri dengan cara yang sama.",
            imageRes = R.drawable.img_wudhu_guide,
            arabicText = "غَسْلُ الْيَدَيْنِ إِلَى الْمِرْفَقَيْنِ",
            latinText = "Dahulukan anggota badan sebelah kanan sebelum sebelah kiri.",
            translationId = "Air harus membasahi seluruh kulit tangan dari ujung jari sampai di atas siku."
        ),
        PrayerGuideStep(
            stepNumber = 6,
            title = "Mengusap Sebagian Kepala & Telinga",
            postureDescription = "Rukun wudhu: mengusap sebagian atau seluruh kepala dengan tangan yang basah, lalu sunnah mengusap daun telinga bagian dalam dan belakang.",
            imageRes = R.drawable.img_wudhu_guide,
            arabicText = "مَسْحُ الرَّأْسِ وَالْأُذُنَيْنِ",
            latinText = "Usapkan kedua telapak tangan dari ubun-ubun ke belakang lalu kembali ke depan.",
            translationId = "Mengusap kepala cukup dilakukan satu kali dengan air yang menempel di telapak tangan."
        ),
        PrayerGuideStep(
            stepNumber = 7,
            title = "Membasuh Kedua Kaki hingga Mata Kaki (3x)",
            postureDescription = "Rukun wudhu: membasuh kaki kanan mulai dari jari kaki hingga melewati mata kaki sebanyak tiga kali sambil menyela jari-jemari, lalu kaki kiri.",
            imageRes = R.drawable.img_wudhu_guide,
            arabicText = "غَسْلُ الرِّجْلَيْنِ إِلَى الْكَعْبَيْنِ",
            latinText = "Pastikan tumit dan sela-sela jari kaki terbasuh air secara sempurna.",
            translationId = "Membasuh kaki harus dilakukan secara tertib dan berurutan."
        ),
        PrayerGuideStep(
            stepNumber = 8,
            title = "Doa Setelah Wudhu",
            postureDescription = "Setelah selesai berwudhu secara tertib, menghadap kiblat dan membaca doa setelah wudhu agar dibukakan delapan pintu surga.",
            imageRes = R.drawable.img_wudhu_guide,
            arabicText = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ، اَللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
            latinText = "Asyhadu an lā ilāha illallāhu wahdahū lā syarīka lahū wa asyhadu anna Muhammadan 'abduhū wa rasūluh. Allāhummaj'alnī minat-tawwābīna waj'alnī minal-mutathahhirīn.",
            translationId = "Aku bersaksi tiada Tuhan selain Allah Yang Esa tiada sekutu bagi-Nya, dan aku bersaksi bahwa Nabi Muhammad adalah hamba dan utusan-Nya. Ya Allah, jadikanlah aku termasuk orang-orang yang bertaubat dan bersuci."
        )
    )
}
