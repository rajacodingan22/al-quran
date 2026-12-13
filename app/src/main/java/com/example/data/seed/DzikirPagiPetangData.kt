package com.example.data.seed

import com.example.data.model.DoaItem

enum class DzikirTimeScope(val label: String) {
    PAGI("Pagi"),
    PETANG("Petang"),
    BOTH("Pagi & Petang")
}

data class DzikirPagiPetangItem(
    val id: Int,
    val title: String,
    val scope: DzikirTimeScope,
    val repeatTarget: Int,
    val arabicText: String,
    val latinText: String,
    val translationId: String,
    val benefitNote: String,
    val source: String
)

object DzikirPagiPetangData {
    val allDzikir: List<DzikirPagiPetangItem> = listOf(
        DzikirPagiPetangItem(
            id = 1,
            title = "Ayat Kursi",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 1,
            arabicText = "اَللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ",
            latinText = "Allāhu lā ilāha illā huwal-hayyul-qayyūm, lā ta'khudzuhū sinatuw wa lā naum, lahū mā fis-samāwāti wa mā fil-ardh, man dzalladzī yasyfa'u 'indahū illā bi'idznih, ya'lamu mā baina aidīhim wa mā khalfahum wa lā yuhīthūna bisyai'im min 'ilmihī illā bimā syā', wasi'a kursiyyuhus-samāwāti wal-ardh, wa lā ya'ūduhū hifzhuhumā wa huwal-'aliyyul-'azhīm.",
            translationId = "Allah, tidak ada tuhan selain Dia. Yang Mahahidup, yang terus-menerus mengurus (makhluk-Nya), tidak mengantuk dan tidak tidur. Milik-Nya apa yang di langit dan di bumi. Tidak ada yang dapat memberi syafaat di sisi-Nya tanpa izin-Nya. Dia mengetahui apa yang di hadapan mereka dan apa yang di belakang mereka. Kursi-Nya meliputi langit dan bumi, dan Dia tidak merasa berat memelihara keduanya. Dia Mahatinggi, Mahabesar.",
            benefitNote = "Barangsiapa membacanya di pagi hari akan dilindungi dari gangguan jin hingga petang, dan bila dibaca petang akan dilindungi hingga pagi.",
            source = "QS. Al-Baqarah : 255 • HR. Hakim"
        ),
        DzikirPagiPetangItem(
            id = 2,
            title = "Surah Al-Ikhlas",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 3,
            arabicText = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            latinText = "Qul huwallāhu ahad. Allāhush-shamad. Lam yalid wa lam yūlad. Wa lam yakul lahū kufuwan ahad.",
            translationId = "Katakanlah (Muhammad): Dialah Allah, Yang Maha Esa. Allah tempat meminta segala sesuatu. Dia tidak beranak dan tidak pula diperanakkan, dan tidak ada sesuatu yang setara dengan Dia.",
            benefitNote = "Dibaca 3 kali bersama Al-Falaq & An-Nas, mencukupi perlindungan dari segala keburukan.",
            source = "QS. Al-Ikhlas • HR. Abu Dawud & Tirmidzi"
        ),
        DzikirPagiPetangItem(
            id = 3,
            title = "Surah Al-Falaq",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 3,
            arabicText = "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ ۝ مِن شَرِّ مَا خَلَقَ ۝ وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ ۝ وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ ۝ وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ",
            latinText = "Qul a'ūdzu birabbil-falaq. Min syarri mā khalaq. Wa min syarri ghāsiqin idzā waqab. Wa min syarrin-naffātsāti fil-'uqad. Wa min syarri hāsidin idzā hasad.",
            translationId = "Katakanlah: Aku berlindung kepada Tuhan yang menguasai subuh (fajar), dari kejahatan makhluk yang Dia ciptakan, dari kejahatan malam apabila telah gelap gulita, dari kejahatan penyihir yang meniup pada buhul-buhul, dan dari kejahatan orang yang dengki apabila ia dengki.",
            benefitNote = "Perlindungan dari kejahatan makhluk, kegelapan malam, sihir, dan hasad.",
            source = "QS. Al-Falaq • HR. Abu Dawud & Tirmidzi"
        ),
        DzikirPagiPetangItem(
            id = 4,
            title = "Surah An-Nas",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 3,
            arabicText = "قُلْ أَعُوذُ بِرَبِّ النَّاسِ ۝ مَلِكِ النَّاسِ ۝ إِلَٰهِ النَّاسِ ۝ مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ ۝ الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ ۝ مِنَ الْجِنَّةِ وَالنَّاسِ",
            latinText = "Qul a'ūdzu birabbin-nās. Malikin-nās. Ilāhin-nās. Min syarril-waswāsil-khannās. Alladzī yuwaswisu fī shudūrin-nās. Minal-jinnati wan-nās.",
            translationId = "Katakanlah: Aku berlindung kepada Tuhannya manusia, Raja manusia, Sembahan manusia, dari kejahatan bisikan setan yang bersembunyi, yang membisikkan kejahatan ke dalam dada manusia, dari golongan jin dan manusia.",
            benefitNote = "Perlindungan diri dari bisikan dan godaan setan maupun manusia.",
            source = "QS. An-Nas • HR. Abu Dawud & Tirmidzi"
        ),
        DzikirPagiPetangItem(
            id = 5,
            title = "Dzikir Memasuki Pagi Hari",
            scope = DzikirTimeScope.PAGI,
            repeatTarget = 1,
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ",
            latinText = "Ashbahnā wa ashbahal-mulku lillāhi wal-hamdulillāh, lā ilāha illallāhu wahdahū lā syarīka lah, lahul-mulku wa lahul-hamdu wa huwa 'alā kulli syai'in qadīr. Rabbi as'aluka khaira mā fī hādzal-yaumi wa khaira mā ba'dah, wa a'ūdzu bika min syarri mā fī hādzal-yaumi wa syarri mā ba'dah.",
            translationId = "Kami telah memasuki waktu pagi dan kerajaan hanya milik Allah, segala puji bagi Allah. Tiada tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya. Bagi-Nya kerajaan dan pujian, dan Dia Mahakuasa atas segala sesuatu. Ya Rabb, aku memohon kebaikan di hari ini dan kebaikan sesudahnya, serta berlindung dari keburukan hari ini dan sesudahnya.",
            benefitNote = "Mengawali pagi dengan pengakuan tauhid dan memohon keberkahan sepanjang hari.",
            source = "HR. Muslim"
        ),
        DzikirPagiPetangItem(
            id = 6,
            title = "Dzikir Memasuki Petang Hari",
            scope = DzikirTimeScope.PETANG,
            repeatTarget = 1,
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا",
            latinText = "Amsainā wa amsal-mulku lillāhi wal-hamdulillāh, lā ilāha illallāhu wahdahū lā syarīka lah, lahul-mulku wa lahul-hamdu wa huwa 'alā kulli syai'in qadīr. Rabbi as'aluka khaira mā fī hādzihil-lailati wa khaira mā ba'dahā, wa a'ūdzu bika min syarri mā fī hādzihil-lailati wa syarri mā ba'dahā.",
            translationId = "Kami telah memasuki waktu petang dan kerajaan hanya milik Allah, segala puji bagi Allah. Tiada tuhan selain Allah Yang Maha Esa, tiada sekutu bagi-Nya. Ya Rabb, aku memohon kepada-Mu kebaikan malam ini dan sesudahnya, serta berlindung dari keburukan malam ini dan sesudahnya.",
            benefitNote = "Menutup aktivitas sore dan menyambut malam dengan perlindungan Allah.",
            source = "HR. Muslim"
        ),
        DzikirPagiPetangItem(
            id = 7,
            title = "Sayyidul Istighfar",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 1,
            arabicText = "اَللَّهُمَّ أَنْتَ رَبِّيْ لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِيْ وَأَنَا عَبْدُكَ، وَأَنَا عَلَى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوْذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوْءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوْءُ بِذَنْبِيْ فَاغْفِرْ لِيْ فَإِنَّهُ لَا يَغْفِرُ الذُّنُوْبَ إِلَّا أَنْتَ",
            latinText = "Allāhumma Anta Rabbī lā ilāha illā Anta, khalaqtanī wa anā 'abduka, wa anā 'alā 'ahdika wa wa'dika mastatha'tu, a'ūdzu bika min syarri mā shana'tu, abū'u laka bini'matika 'alayya wa abū'u bidzanbī faghfir lī fa innahū lā yaghfirudz-dzunūba illā Anta.",
            translationId = "Ya Allah, Engkau adalah Rabb-ku, tiada tuhan selain Engkau. Engkau menciptakanku dan aku adalah hamba-Mu. Aku berada di atas janji-Mu semampuku. Aku berlindung kepada-Mu dari keburukan perbuatanku, aku mengakui nikmat-Mu kepadaku dan mengakui dosaku, maka ampunilah aku karena tidak ada yang mengampuni dosa selain Engkau.",
            benefitNote = "Penghulu istighfar; barangsiapa membacanya dengan yakin lalu wafat di hari atau malam itu, ia termasuk penghuni surga.",
            source = "HR. Bukhari"
        ),
        DzikirPagiPetangItem(
            id = 8,
            title = "Penyerahan Diri di Pagi Hari",
            scope = DzikirTimeScope.PAGI,
            repeatTarget = 1,
            arabicText = "اَللَّهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوْتُ، وَإِلَيْكَ النُّشُوْرُ",
            latinText = "Allāhumma bika ashbahnā, wa bika amsainā, wa bika nahyā, wa bika namūtu, wa ilaikan-nusyūr.",
            translationId = "Ya Allah, dengan rahmat dan pertolongan-Mu kami memasuki waktu pagi, dengan-Mu kami memasuki waktu petang, dengan-Mu kami hidup, dengan-Mu kami mati, dan hanya kepada-Mu kami dibangkitkan.",
            benefitNote = "Dzikir ringkas penyerahan hidup kepada Allah setiap pagi.",
            source = "HR. Tirmidzi & Abu Dawud"
        ),
        DzikirPagiPetangItem(
            id = 9,
            title = "Penyerahan Diri di Petang Hari",
            scope = DzikirTimeScope.PETANG,
            repeatTarget = 1,
            arabicText = "اَللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوْتُ، وَإِلَيْكَ الْمَصِيْرُ",
            latinText = "Allāhumma bika amsainā, wa bika ashbahnā, wa bika nahyā, wa bika namūtu, wa ilaikal-mashīr.",
            translationId = "Ya Allah, dengan rahmat dan pertolongan-Mu kami memasuki waktu petang, dengan-Mu kami memasuki waktu pagi, dengan-Mu kami hidup, dengan-Mu kami mati, dan hanya kepada-Mu tempat kembali.",
            benefitNote = "Dzikir penyerahan diri di waktu petang.",
            source = "HR. Tirmidzi & Abu Dawud"
        ),
        DzikirPagiPetangItem(
            id = 10,
            title = "Perlindungan dari Segala Bahaya",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 3,
            arabicText = "بِسْمِ اللَّهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ",
            latinText = "Bismillāhilladzī lā yadhurru ma'asmihī syai'un fil-ardhi wa lā fis-samā'i wa huwas-samī'ul-'alīm.",
            translationId = "Dengan nama Allah yang tidak akan membahayakan sesuatu pun di bumi maupun di langit bersama nama-Nya, dan Dialah Yang Maha Mendengar lagi Maha Mengetahui.",
            benefitNote = "Dibaca 3 kali pagi dan petang agar terhindar dari musibah mendadak.",
            source = "HR. Abu Dawud & Tirmidzi"
        ),
        DzikirPagiPetangItem(
            id = 11,
            title = "Ridha Bertuhan Allah & Beragama Islam",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 3,
            arabicText = "رَضِيْتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِيْنًا، وَبِمُحَمَّدٍ ﷺ نَبِيًّا",
            latinText = "Radhītu billāhi rabbā, wa bil-islāmi dīnā, wa bi Muhammadin shallallāhu 'alaihi wa sallama nabiyyā.",
            translationId = "Aku ridha Allah sebagai Rabb-ku, Islam sebagai agamaku, dan Muhammad shallallahu 'alaihi wasallam sebagai nabiku.",
            benefitNote = "Siapa yang membacanya 3 kali pagi dan petang, Allah pasti meridhainya pada hari kiamat.",
            source = "HR. Abu Dawud & Ahmad"
        ),
        DzikirPagiPetangItem(
            id = 12,
            title = "Doa Ilmu, Rezeki Halal & Amal Diterima",
            scope = DzikirTimeScope.PAGI,
            repeatTarget = 1,
            arabicText = "اَللَّهُمَّ إِنِّيْ أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            latinText = "Allāhumma innī as'aluka 'ilman nāfi'an, wa rizqan thayyiban, wa 'amalan mutaqabbalā.",
            translationId = "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang halal lagi baik, dan amalan yang diterima.",
            benefitNote = "Dibaca di pagi hari setelah sholat Subuh sebelum memulai aktivitas.",
            source = "HR. Ibnu Majah"
        ),
        DzikirPagiPetangItem(
            id = 13,
            title = "Perlindungan dari Kejahatan Makhluk",
            scope = DzikirTimeScope.PETANG,
            repeatTarget = 3,
            arabicText = "أَعُوْذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            latinText = "A'ūdzu bikalimātillāhit-tāmmāti min syarri mā khalaq.",
            translationId = "Aku berlindung dengan kalimat-kalimat Allah yang sempurna dari kejahatan apa saja yang Dia ciptakan.",
            benefitNote = "Dibaca 3 kali di waktu petang untuk penjagaan dari gangguan malam.",
            source = "HR. Muslim"
        ),
        DzikirPagiPetangItem(
            id = 14,
            title = "Doa Kesehatan & Keselamatan",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 1,
            arabicText = "اَللَّهُمَّ إِنِّيْ أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ، اَللَّهُمَّ إِنِّيْ أَسْأَلُكَ الْعَفْوَ وَالْعَافِيَةَ فِيْ دِيْنِيْ وَدُنْيَايَ وَأَهْلِيْ وَمَالِيْ",
            latinText = "Allāhumma innī as'alukal-'afwa wal-'āfiyata fid-dunyā wal-ākhirah. Allāhumma innī as'alukal-'afwa wal-'āfiyata fī dīnī wa dunyāya wa ahlī wa mālī.",
            translationId = "Ya Allah, aku memohon kepada-Mu ampunan dan keselamatan di dunia dan akhirat. Ya Allah, aku memohon ampunan dan keselamatan dalam agamaku, duniaku, keluargaku, dan hartaku.",
            benefitNote = "Doa yang tidak pernah ditinggalkan Rasulullah shallallahu 'alaihi wasallam pada pagi dan petang.",
            source = "HR. Abu Dawud & Ibnu Majah"
        ),
        DzikirPagiPetangItem(
            id = 15,
            title = "Cukup Allah Sebagai Penolong",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 7,
            arabicText = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ، عَلَيْهِ تَوَكَّلْتُ، وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ",
            latinText = "Hasbiyallāhu lā ilāha illā Huwa, 'alaihi tawakkaltu, wa Huwa Rabbul-'Arsyil-'Azhīm.",
            translationId = "Cukuplah Allah bagiku, tiada tuhan selain Dia. Hanya kepada-Nya aku bertawakal, dan Dia adalah Rabb Pemilik 'Arsy yang Agung.",
            benefitNote = "Barangsiapa membacanya 7 kali pagi dan petang, Allah akan mencukupi segala urusan dunia dan akhiratnya.",
            source = "HR. Abu Dawud"
        ),
        DzikirPagiPetangItem(
            id = 16,
            title = "Memohon Perbaikan Seluruh Urusan",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 1,
            arabicText = "يَا حَيُّ يَا قَيُّوْمُ بِرَحْمَتِكَ أَسْتَغِيْثُ، أَصْلِحْ لِيْ شَأْنِيْ كُلَّهُ وَلَا تَكِلْنِيْ إِلَى نَفْسِيْ طَرْفَةَ عَيْنٍ",
            latinText = "Yā Hayyu yā Qayyūm birahmatika astaghīts, ashlih lī sya'nī kullahū wa lā takilnī ilā nafsī tharfata 'ain.",
            translationId = "Wahai Dzat Yang Mahahidup lagi terus mengurus makhluk-Nya, dengan rahmat-Mu aku memohon pertolongan. Perbaikilah seluruh urusanku dan janganlah Engkau serahkan diriku kepada hawa nafsuku meski sekejap mata.",
            benefitNote = "Memohon pertolongan agar setiap langkah dan keputusan hari ini dituntun oleh Allah.",
            source = "HR. Hakim & An-Nasa'i"
        ),
        DzikirPagiPetangItem(
            id = 17,
            title = "Tasbih & Tahmid",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 100,
            arabicText = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            latinText = "Subhānallāhi wa bihamdih.",
            translationId = "Mahasuci Allah dan segala puji bagi-Nya.",
            benefitNote = "Dibaca 100 kali di pagi dan petang hari untuk menggugurkan dosa dan meraih pahala besar.",
            source = "HR. Muslim"
        ),
        DzikirPagiPetangItem(
            id = 18,
            title = "Shalawat kepada Nabi ﷺ",
            scope = DzikirTimeScope.BOTH,
            repeatTarget = 10,
            arabicText = "اَللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ",
            latinText = "Allāhumma shalli wa sallim 'alā nabiyyinā Muhammad.",
            translationId = "Ya Allah, limpahkanlah shalawat dan salam kepada Nabi kami Muhammad.",
            benefitNote = "Dibaca 10 kali pagi dan petang agar memperoleh syafaat Nabi Muhammad ﷺ di hari kiamat.",
            source = "HR. Thabrani"
        )
    )

    fun forPagi(): List<DzikirPagiPetangItem> =
        allDzikir.filter { it.scope == DzikirTimeScope.PAGI || it.scope == DzikirTimeScope.BOTH }

    fun forPetang(): List<DzikirPagiPetangItem> =
        allDzikir.filter { it.scope == DzikirTimeScope.PETANG || it.scope == DzikirTimeScope.BOTH }

    fun asDoaItems(): List<DoaItem> = allDzikir.map { d ->
        DoaItem(
            id = d.id,
            title = d.title,
            category = d.scope.label,
            arabicText = d.arabicText,
            latinText = d.latinText,
            translationId = d.translationId,
            source = d.source
        )
    }
}
