package com.example.data.seed

data class HadisArbainItem(
    val number: Int,
    val title: String,
    val theme: String,
    val arabicText: String,
    val translationId: String,
    val narrator: String
)

object HadisArbainData {
    val allHadis: List<HadisArbainItem> = listOf(
        HadisArbainItem(
            number = 1,
            title = "Niat & Keikhlasan",
            theme = "Tazkiyah",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى، فَمَنْ كَانَتْ هِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ فَهِجْرَتُهُ إِلَى اللَّهِ وَرَسُولِهِ، وَمَنْ كَانَتْ هِجْرَتُهُ لِدُنْيَا يُصِيبُهَا أَوِ امْرَأَةٍ يَنْكِحُهَا فَهِجْرَتُهُ إِلَى مَا هَاجَرَ إِلَيْهِ",
            translationId = "Sesungguhnya setiap amalan tergantung pada niatnya, dan setiap orang hanya akan mendapatkan sesuai dengan apa yang ia niatkan. Barangsiapa yang hijrahnya karena Allah dan Rasul-Nya, maka hijrahnya kepada Allah dan Rasul-Nya. Dan barangsiapa yang hijrahnya karena dunia yang ingin diraihnya atau karena wanita yang ingin dinikahinya, maka hijrahnya sesuai dengan tujuan hijrahnya itu.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 2,
            title = "Islam, Iman & Ihsan",
            theme = "Aqidah",
            arabicText = "الإِسْلاَمُ أَنْ تَشْهَدَ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَتُقِيمَ الصَّلاَةَ، وَتُؤْتِيَ الزَّكَاةَ، وَتَصُومَ رَمَضَانَ، وَتَحُجَّ الْبَيْتَ إِنِ اسْتَطَعْتَ إِلَيْهِ سَبِيلاً... الإِيمَانُ أَنْ تُؤْمِنَ بِاللَّهِ وَمَلاَئِكَتِهِ وَكُتُبِهِ وَرُسُلِهِ وَالْيَوْمِ الآخِرِ وَتُؤْمِنَ بِالْقَدَرِ خَيْرِهِ وَشَرِّهِ... الإِحْسَانُ أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ، فَإِنْ لَمْ تَكُنْ تَرَاهُ فَإِنَّهُ يَرَاكَ",
            translationId = "Islam adalah engkau bersaksi bahwa tiada tuhan selain Allah dan Muhammad adalah utusan Allah, mendirikan sholat, menunaikan zakat, berpuasa Ramadhan, dan menunaikan haji jika mampu. Iman adalah engkau beriman kepada Allah, para malaikat-Nya, kitab-kitab-Nya, para rasul-Nya, hari akhir, dan takdir yang baik maupun buruk. Ihsan adalah engkau beribadah kepada Allah seakan-akan melihat-Nya; jika tidak mampu, yakinlah bahwa Dia melihatmu.",
            narrator = "HR. Muslim (Hadits Jibril)"
        ),
        HadisArbainItem(
            number = 3,
            title = "Lima Pilar Rukun Islam",
            theme = "Ibadah",
            arabicText = "بُنِيَ الإِسْلاَمُ عَلَى خَمْسٍ: شَهَادَةِ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَإِقَامِ الصَّلاَةِ، وَإِيتَاءِ الزَّكَاةِ، وَالْحَجِّ، وَصَوْمِ رَمَضَانَ",
            translationId = "Islam dibangun di atas lima perkara: bersaksi bahwa tiada tuhan selain Allah dan Muhammad adalah utusan Allah, mendirikan sholat, menunaikan zakat, melaksanakan ibadah haji ke Baitullah, dan berpuasa di bulan Ramadhan.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 4,
            title = "Tahapan Penciptaan & Takdir",
            theme = "Aqidah",
            arabicText = "إِنَّ أَحَدَكُمْ يُجْمَعُ خَلْقُهُ فِي بَطْنِ أُمِّهِ أَرْبَعِينَ يَوْمًا نُطْفَةً، ثُمَّ يَكُونُ عَلَقَةً مِثْلَ ذَلِكَ، ثُمَّ يَكُونُ مُضْغَةً مِثْلَ ذَلِكَ، ثُمَّ يُرْسَلُ إِلَيْهِ الْمَلَكُ فَيَنْفُخُ فِيهِ الرُّوحَ وَيُؤْمَرُ بِأَرْبَعِ كَلِمَاتٍ: بِكَتْبِ رِزْقِهِ وَأَجَلِهِ وَعَمَلِهِ وَشَقِيٌّ أَوْ سَعِيدٌ",
            translationId = "Sesungguhnya salah seorang di antara kalian dihimpun penciptaannya dalam perut ibunya selama empat puluh hari berupa nutfah, kemudian menjadi segumpal darah seperti itu pula, kemudian menjadi segumpal daging seperti itu pula. Lalu diutuslah malaikat untuk meniupkan ruh kepadanya dan diperintahkan mencatat empat ketetapan: rezekinya, ajalnya, amalnya, serta apakah ia celaka atau bahagia.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 5,
            title = "Menjaga Kemurnian Syariat",
            theme = "Ibadah",
            arabicText = "مَنْ أَحْدَثَ فِي أَمْرِنَا هَذَا مَا لَيْسَ مِنْهُ فَهُوَ رَدٌّ",
            translationId = "Barangsiapa mengada-adakan sesuatu yang baru dalam urusan (agama) kami ini yang bukan bagian darinya, maka hal itu tertolak. Dalam riwayat lain: Barangsiapa mengamalkan suatu amalan yang tidak didasari perintah kami, maka amalan itu tertolak.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 6,
            title = "Halal, Haram & Menjaga Hati",
            theme = "Tazkiyah",
            arabicText = "إِنَّ الْحَلاَلَ بَيِّنٌ وَإِنَّ الْحَرَامَ بَيِّنٌ، وَبَيْنَهُمَا مُشْتَبِهَاتٌ لاَ يَعْلَمُهُنَّ كَثِيرٌ مِنَ النَّاسِ، فَمَنِ اتَّقَى الشُّبُهَاتِ اسْتَبْرَأَ لِدِينِهِ وَعِرْضِهِ... أَلاَ وَإِنَّ فِي الْجَسَدِ مُضْغَةً إِذَا صَلَحَتْ صَلَحَ الْجَسَدُ كُلُّهُ، وَإِذَا فَسَدَتْ فَسَدَ الْجَسَدُ كُلُّهُ، أَلاَ وَهِيَ الْقَلْبُ",
            translationId = "Sesungguhnya yang halal itu jelas dan yang haram itu jelas. Di antara keduanya terdapat perkara-perkara syubhat (samar) yang tidak diketahui banyak orang. Barangsiapa menjauhi syubhat, ia telah menjaga agama dan kehormatannya. Ketahuilah bahwa dalam tubuh ada segumpal daging; jika ia baik maka baiklah seluruh tubuh, dan jika ia rusak maka rusaklah seluruh tubuh. Ketahuilah, itu adalah hati.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 7,
            title = "Agama Adalah Ketulusan Nasihat",
            theme = "Akhlak",
            arabicText = "الدِّينُ النَّصِيحَةُ. قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلأَئِمَّةِ الْمُسْلِمِينَ وَعَامَّتِهِمْ",
            translationId = "Agama adalah nasihat (ketulusan). Kami bertanya: 'Untuk siapa wahai Rasulullah?' Beliau menjawab: 'Untuk Allah, Kitab-Nya, Rasul-Nya, para pemimpin kaum muslimin, serta kaum muslimin secara umum.'",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 8,
            title = "Kehormatan Jiwa & Harta Muslim",
            theme = "Muamalah",
            arabicText = "أُمِرْتُ أَنْ أُقَاتِلَ النَّاسَ حَتَّى يَشْهَدُوا أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنَّ مُحَمَّدًا رَسُولُ اللَّهِ، وَيُقِيمُوا الصَّلاَةَ، وَيُؤْتُوا الزَّكَاةَ، فَإِذَا فَعَلُوا ذَلِكَ عَصَمُوا مِنِّي دِمَاءَهُمْ وَأَمْوَالَهُمْ إِلاَّ بِحَقِّ الإِسْلاَمِ وَحِسَابُهُمْ عَلَى اللَّهِ",
            translationId = "Aku diperintahkan untuk memerangi manusia hingga mereka bersaksi bahwa tiada tuhan selain Allah dan Muhammad adalah utusan Allah, mendirikan sholat, dan menunaikan zakat. Apabila mereka telah melakukannya, maka terpeliharalah darah dan harta mereka dariku kecuali dengan hak Islam, dan perhitungan batin mereka terserah kepada Allah.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 9,
            title = "Kerjakan Sesuai Kemampuan",
            theme = "Ibadah",
            arabicText = "مَا نَهَيْتُكُمْ عَنْهُ فَاجْتَنِبُوهُ، وَمَا أَمَرْتُكُمْ بِهِ فَأْتُوا مِنْهُ مَا اسْتَطَعْتُمْ، فَإِنَّمَا أَهْلَكَ الَّذِينَ مِنْ قَبْلِكُمْ كَثْرَةُ مَسَائِلِهِمْ وَاخْتِلاَفُهُمْ عَلَى أَنْبِيَائِهِمْ",
            translationId = "Apa yang aku larang kepada kalian maka jauhilah, dan apa yang aku perintahkan kepada kalian maka laksanakanlah semampu kalian. Sesungguhnya yang membinasakan umat sebelum kalian adalah banyaknya pertanyaan mereka yang tidak perlu serta perselisihan mereka terhadap para nabi mereka.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 10,
            title = "Allah Maha Baik & Rezeki Halal",
            theme = "Ibadah",
            arabicText = "إِنَّ اللَّهَ طَيِّبٌ لاَ يَقْبَلُ إِلاَّ طَيِّبًا، وَإِنَّ اللَّهَ أَمَرَ الْمُؤْمِنِينَ بِمَا أَمَرَ بِهِ الْمُرْسَلِينَ، فَقَالَ: {يَا أَيُّهَا الرُّسُلُ كُلُوا مِنَ الطَّيِّبَاتِ وَاعْمَلُوا صَالِحًا}",
            translationId = "Sesungguhnya Allah Maha Baik dan tidak menerima kecuali yang baik. Sesungguhnya Allah memerintahkan orang-orang beriman sebagaimana Dia memerintahkan para rasul, seraya berfirman: 'Wahai para rasul, makanlah dari makanan yang baik-baik dan kerjakanlah amal saleh.' Seorang yang berdoa dengan makanan, minuman, dan pakaian haram tidak akan dikabulkan doanya.",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 11,
            title = "Tinggalkan yang Meragukan",
            theme = "Tazkiyah",
            arabicText = "دَعْ مَا يَرِيبُكَ إِلَى مَا لاَ يَرِيبُكَ",
            translationId = "Tinggalkanlah apa yang meragukanmu menuju kepada apa yang tidak meragukanmu (meyakinkanmu).",
            narrator = "HR. Tirmidzi & Nasa'i"
        ),
        HadisArbainItem(
            number = 12,
            title = "Meninggalkan Hal Sia-Sia",
            theme = "Akhlak",
            arabicText = "مِنْ حُسْنِ إِسْلاَمِ الْمَرْءِ تَرْكُهُ مَا لاَ يَعْنِيهِ",
            translationId = "Di antara tanda baiknya keislaman seseorang adalah ia meninggalkan sesuatu yang tidak bermanfaat bagi dirinya.",
            narrator = "HR. Tirmidzi & Ibnu Majah"
        ),
        HadisArbainItem(
            number = 13,
            title = "Mencintai Saudara Seiman",
            theme = "Akhlak",
            arabicText = "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            translationId = "Tidaklah sempurna iman salah seorang di antara kalian hingga ia mencintai bagi saudaranya apa yang ia cintai bagi dirinya sendiri.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 14,
            title = "Larangan Menumpahkan Darah",
            theme = "Muamalah",
            arabicText = "لاَ يَحِلُّ دَمُ امْرِئٍ مُسْلِمٍ يَشْهَدُ أَنْ لاَ إِلَهَ إِلاَّ اللَّهُ وَأَنِّي رَسُولُ اللَّهِ إِلاَّ بِإِحْدَى ثَلاَثٍ: الثَّيِّبُ الزَّانِي، وَالنَّفْسُ بِالنَّفْسِ، وَالتَّارِكُ لِدِينِهِ الْمُفَارِقُ لِلْجَمَاعَةِ",
            translationId = "Tidak halal darah seorang muslim yang bersaksi bahwa tiada tuhan selain Allah dan aku utusan Allah, kecuali karena salah satu dari tiga perkara: orang yang telah menikah lalu berzina, jiwa dibalas dengan jiwa (qishash), dan orang yang meninggalkan agamanya lagi memisahkan diri dari jamaah.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 15,
            title = "Menjaga Lisan & Memuliakan Tamu",
            theme = "Akhlak",
            arabicText = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيُكْرِمْ جَارَهُ، وَمَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الآخِرِ فَلْيُكْرِمْ ضَيْفَهُ",
            translationId = "Barangsiapa beriman kepada Allah dan hari akhir, hendaklah ia berkata baik atau diam. Barangsiapa beriman kepada Allah dan hari akhir, hendaklah ia memuliakan tetangganya. Dan barangsiapa beriman kepada Allah dan hari akhir, hendaklah ia memuliakan tamunya.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 16,
            title = "Jangan Mudah Marah",
            theme = "Akhlak",
            arabicText = "أَنَّ رَجُلاً قَالَ لِلنَّبِيِّ ﷺ: أَوْصِنِي. قَالَ: لاَ تَغْضَبْ. فَرَدَّدَ مِرَارًا، قَالَ: لاَ تَغْضَبْ",
            translationId = "Seorang laki-laki berkata kepada Nabi shallallahu 'alaihi wasallam: 'Berilah aku wasiat.' Beliau bersabda: 'Jangan marah.' Orang itu mengulang-ulang permintaannya berkali-kali, dan beliau tetap menjawab: 'Jangan marah.'",
            narrator = "HR. Bukhari"
        ),
        HadisArbainItem(
            number = 17,
            title = "Berbuat Ihsan dalam Segala Hal",
            theme = "Akhlak",
            arabicText = "إِنَّ اللَّهَ كَتَبَ الإِحْسَانَ عَلَى كُلِّ شَيْءٍ، فَإِذَا قَتَلْتُمْ فَأَحْسِنُوا الْقِتْلَةَ، وَإِذَا ذَبَحْتُمْ فَأَحْسِنُوا الذِّبْحَةَ، وَلْيُحِدَّ أَحَدُكُمْ شَفْرَتَهُ وَلْيُرِحْ ذَبِيحَتَهُ",
            translationId = "Sesungguhnya Allah mewajibkan berbuat ihsan (baik dan penuh kasih) atas segala sesuatu. Apabila kalian membunuh (dalam hukuman yang sah) maka lakukanlah dengan cara yang baik, dan apabila kalian menyembelih maka sembelihlah dengan cara yang baik; hendaklah salah seorang menajamkan pisaunya dan menenangkan hewan sembelihannya.",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 18,
            title = "Takwa & Akhlak Mulia",
            theme = "Tazkiyah",
            arabicText = "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ",
            translationId = "Bertakwalah kepada Allah di mana saja engkau berada. Iringilah perbuatan buruk dengan perbuatan baik, niscaya kebaikan itu akan menghapusnya. Dan pergaulilah manusia dengan akhlak yang baik.",
            narrator = "HR. Tirmidzi"
        ),
        HadisArbainItem(
            number = 19,
            title = "Pertolongan Allah & Iman pada Takdir",
            theme = "Aqidah",
            arabicText = "يَا غُلاَمُ إِنِّي أُعَلِّمُكَ كَلِمَاتٍ: احْفَظِ اللَّهَ يَحْفَظْكَ، احْفَظِ اللَّهَ تَجِدْهُ تُجَاهَكَ، إِذَا سَأَلْتَ فَاسْأَلِ اللَّهَ، وَإِذَا اسْتَعَنْتَ فَاسْتَعِنْ بِاللَّهِ، وَاعْلَمْ أَنَّ الأُمَّةَ لَوِ اجْتَمَعَتْ عَلَى أَنْ يَنْفَعُوكَ بِشَيْءٍ لَمْ يَنْفَعُوكَ إِلاَّ بِشَيْءٍ قَدْ كَتَبَهُ اللَّهُ لَكَ",
            translationId = "Wahai anak muda, sungguh aku akan mengajarkan kepadamu beberapa kalimat: Jagalah (batasan) Allah, niscaya Allah menjagamu. Jagalah Allah, niscaya engkau mendapati-Nya di hadapanmu. Jika engkau meminta, mintalah kepada Allah; jika engkau memohon pertolongan, mohonlah kepada Allah. Ketahuilah, seandainya seluruh umat bersatu untuk memberi manfaat kepadamu, mereka tidak dapat memberi manfaat kecuali yang telah Allah tetapkan untukmu.",
            narrator = "HR. Tirmidzi"
        ),
        HadisArbainItem(
            number = 20,
            title = "Rasa Malu Adalah Kebajikan",
            theme = "Akhlak",
            arabicText = "إِنَّ مِمَّا أَدْرَكَ النَّاسُ مِنْ كَلاَمِ النُّبُوَّةِ الأُولَى: إِذَا لَمْ تَسْتَحْيِ فَاصْنَعْ مَا شِئْتَ",
            translationId = "Sesungguhnya di antara perkataan kenabian terdahulu yang masih diketahui manusia adalah: 'Jika engkau tidak memiliki rasa malu, maka berbuatlah sesukamu.'",
            narrator = "HR. Bukhari"
        ),
        HadisArbainItem(
            number = 21,
            title = "Beriman Lalu Istiqamah",
            theme = "Tazkiyah",
            arabicText = "قُلْ آمَنْتُ بِاللَّهِ ثُمَّ اسْتَقِمْ",
            translationId = "Sufyan bin Abdullah radhiyallahu 'anhu berkata: 'Wahai Rasulullah, katakan kepadaku satu ucapan dalam Islam yang tidak lagi aku tanyakan kepada selain engkau.' Beliau bersabda: 'Katakanlah: Aku beriman kepada Allah, kemudian istiqamahlah.'",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 22,
            title = "Jalan Mudah Menuju Surga",
            theme = "Ibadah",
            arabicText = "أَرَأَيْتَ إِذَا صَلَّيْتُ الْمَكْتُوبَاتِ، وَصُمْتُ رَمَضَانَ، وَأَحْلَلْتُ الْحَلاَلَ، وَحَرَّمْتُ الْحَرَامَ، وَلَمْ أَزِدْ عَلَى ذَلِكَ شَيْئًا، أَأَدْخُلُ الْجَنَّةَ؟ قَالَ: نَعَمْ",
            translationId = "Seseorang bertanya kepada Rasulullah: 'Bagaimana pendapatmu jika aku melaksanakan sholat-sholat wajib, berpuasa Ramadhan, menghalalkan yang halal, mengharamkan yang haram, dan tidak aku tambah sedikit pun dari itu; apakah aku akan masuk surga?' Beliau menjawab: 'Ya.'",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 23,
            title = "Kesucian & Nilai Sedekah",
            theme = "Ibadah",
            arabicText = "الطُّهُورُ شَطْرُ الإِيمَانِ، وَالْحَمْدُ لِلَّهِ تَمْلأُ الْمِيزَانَ، وَسُبْحَانَ اللَّهِ وَالْحَمْدُ لِلَّهِ تَمْلَآنِ مَا بَيْنَ السَّمَاءِ وَالأَرْضِ، وَالصَّلاَةُ نُورٌ، وَالصَّدَقَةُ بُرْهَانٌ، وَالصَّبْرُ ضِيَاءٌ، وَالْقُرْآنُ حُجَّةٌ لَكَ أَوْ عَلَيْكَ",
            translationId = "Kesucian adalah sebagian dari iman. Alhamdulillah memenuhi timbangan amal. Subhanallah dan Alhamdulillah memenuhi ruang antara langit dan bumi. Sholat adalah cahaya, sedekah adalah bukti nyata, kesabaran adalah sinar, dan Al-Qur'an adalah pembela bagimu atau penuntut atasmu.",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 24,
            title = "Keadilan Allah & Larangan Zalim",
            theme = "Aqidah",
            arabicText = "يَا عِبَادِي إِنِّي حَرَّمْتُ الظُّلْمَ عَلَى نَفْسِي وَجَعَلْتُهُ بَيْنَكُمْ مُحَرَّمًا فَلاَ تَظَالَمُوا، يَا عِبَادِي كُلُّكُمْ ضَالٌّ إِلاَّ مَنْ هَدَيْتُهُ فَاسْتَهْدُونِي أَهْدِكُمْ",
            translationId = "Allah berfirman dalam hadits qudsi: 'Wahai hamba-Ku, sesungguhnya Aku mengharamkan kezaliman atas diri-Ku dan Aku menjadikannya haram di antara kalian, maka janganlah kalian saling menzalimi. Wahai hamba-Ku, kalian semua tersesat kecuali yang Aku beri petunjuk, maka mintalah petunjuk kepada-Ku niscaya Aku beri petunjuk.'",
            narrator = "HR. Muslim (Hadits Qudsi)"
        ),
        HadisArbainItem(
            number = 25,
            title = "Sedekah Tidak Harus dengan Harta",
            theme = "Ibadah",
            arabicText = "أَوَلَيْسَ قَدْ جَعَلَ اللَّهُ لَكُمْ مَا تَصَّدَّقُونَ؟ إِنَّ بِكُلِّ تَسْبِيحَةٍ صَدَقَةً، وَكُلِّ تَكْبِيرَةٍ صَدَقَةً، وَكُلِّ تَحْمِيدَةٍ صَدَقَةً، وَكُلِّ تَهْلِيلَةٍ صَدَقَةً، وَأَمْرٌ بِالْمَعْرُوفِ صَدَقَةٌ، وَنَهْيٌ عَنْ مُنْكَرٍ صَدَقَةٌ",
            translationId = "Bukankah Allah telah menjadikan bagi kalian sesuatu untuk bersedekah? Sesungguhnya setiap bacaan tasbih adalah sedekah, setiap takbir adalah sedekah, setiap tahmid adalah sedekah, setiap tahlil adalah sedekah, memerintahkan kebaikan adalah sedekah, dan mencegah kemungkaran adalah sedekah.",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 26,
            title = "Sedekah Setiap Persendian Tubuh",
            theme = "Muamalah",
            arabicText = "كُلُّ سُلاَمَى مِنَ النَّاسِ عَلَيْهِ صَدَقَةٌ كُلَّ يَوْمٍ تَطْلُعُ فِيهِ الشَّمْسُ: تَعْدِلُ بَيْنَ اثْنَيْنِ صَدَقَةٌ، وَتُعِينُ الرَّجُلَ فِي دَابَّتِهِ فَتَحْمِلُهُ عَلَيْهَا أَوْ تَرْفَعُ لَهُ عَلَيْهَا مَتَاعَهُ صَدَقَةٌ، وَالْكَلِمَةُ الطَّيِّبَةُ صَدَقَةٌ",
            translationId = "Setiap persendian manusia wajib bersedekah setiap hari saat matahari terbit: mendamaikan dua orang yang berselisih adalah sedekah, menolong seseorang menaiki kendaraannya atau mengangkatkan barangnya adalah sedekah, perkataan yang baik adalah sedekah, setiap langkah menuju sholat adalah sedekah, dan menyingkirkan gangguan dari jalan adalah sedekah.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 27,
            title = "Hakikat Kebaikan dan Dosa",
            theme = "Tazkiyah",
            arabicText = "الْبِرُّ حُسْنُ الْخُلُقِ، وَالإِثْمُ مَا حَاكَ فِي نَفْسِكَ وَكَرِهْتَ أَنْ يَطَّلِعَ عَلَيْهِ النَّاسُ",
            translationId = "Kebaikan adalah akhlak yang mulia, sedangkan dosa adalah apa yang menggelisahkan hatimu dan engkau tidak suka jika hal itu diketahui oleh orang lain.",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 28,
            title = "Berpegang Teguh pada Sunnah",
            theme = "Aqidah",
            arabicText = "أُوصِيكُمْ بِتَقْوَى اللَّهِ، وَالسَّمْعِ وَالطَّاعَةِ وَإِنْ تَأَمَّرَ عَلَيْكُمْ عَبْدٌ، فَإِنَّهُ مَنْ يَعِشْ مِنْكُمْ فَسَيَرَى اخْتِلاَفًا كَثِيرًا، فَعَلَيْكُمْ بِسُنَّتِي وَسُنَّةِ الْخُلَفَاءِ الرَّاشِدِينَ الْمَهْدِيِّينَ عَضُّوا عَلَيْهَا بِالنَّوَاجِذِ",
            translationId = "Aku berwasiat kepada kalian agar bertakwa kepada Allah, serta mendengar dan taat meskipun yang memimpin kalian adalah seorang budak. Sesungguhnya siapa yang hidup sepeninggalku akan melihat banyak perselisihan. Maka berpegang teguhlah kepada sunnahku dan sunnah Khulafaur Rasyidin yang mendapat petunjuk; gigitlah erat-erat dengan gigi geraham.",
            narrator = "HR. Abu Dawud & Tirmidzi"
        ),
        HadisArbainItem(
            number = 29,
            title = "Pintu-Pintu Kebaikan & Menjaga Lisan",
            theme = "Tazkiyah",
            arabicText = "أَلاَ أُخْبِرُكَ بِرَأْسِ الأَمْرِ وَعَمُودِهِ وَذِرْوَةِ سَنَامِهِ؟ رَأْسُ الأَمْرِ الإِسْلاَمُ، وَعَمُودُهُ الصَّلاَةُ، وَذِرْوَةُ سَنَامِهِ الْجِهَادُ... أَلاَ أُخْبِرُكَ بِمَلاَكِ ذَلِكَ كُلِّهِ؟ كُفَّ عَلَيْكَ هَذَا (وَأَشَارَ إِلَى لِسَانِهِ)",
            translationId = "Maukah engkau kuberitahu pokok urusan, tiangnya, dan puncak tertingginya? Pokok urusan adalah Islam, tiangnya adalah sholat, dan puncaknya adalah jihad. Maukah kuberitahu kunci semua itu? Tahanlah ini (beliau menunjuk lidahnya). Bukankah manusia terjerumus ke neraka karena hasil ucapan lisan mereka?",
            narrator = "HR. Tirmidzi"
        ),
        HadisArbainItem(
            number = 30,
            title = "Batasan & Ketetapan Allah",
            theme = "Ibadah",
            arabicText = "إِنَّ اللَّهَ تَعَالَى فَرَضَ فَرَائِضَ فَلاَ تُضَيِّعُوهَا، وَحَدَّ حُدُودًا فَلاَ تَعْتَدُوهَا، وَحَرَّمَ أَشْيَاءَ فَلاَ تَنْتَهِكُوهَا، وَسَكَتَ عَنْ أَشْيَاءَ رَحْمَةً لَكُمْ غَيْرَ نِسْيَانٍ فَلاَ تَبْحَثُوا عَنْهَا",
            translationId = "Sesungguhnya Allah Ta'ala telah mewajibkan beberapa kewajiban maka janganlah kalian menyia-nyiakannya, menetapkan batasan-batasan maka janganlah melampauinya, mengharamkan beberapa perkara maka janganlah melanggarnya, dan mendiamkan beberapa perkara sebagai rahmat bagi kalian bukan karena lupa maka janganlah kalian mempermasalahkannya.",
            narrator = "HR. Daruquthni"
        ),
        HadisArbainItem(
            number = 31,
            title = "Hakikat Zuhud yang Dicintai",
            theme = "Tazkiyah",
            arabicText = "ازْهَدْ فِي الدُّنْيَا يُحِبَّكَ اللَّهُ، وَازْهَدْ فِيمَا عِنْدَ النَّاسِ يُحِبَّكَ النَّاسُ",
            translationId = "Berzuhudlah terhadap dunia niscaya Allah akan mencintaimu, dan berzuhudlah terhadap apa yang dimiliki manusia niscaya manusia akan mencintaimu.",
            narrator = "HR. Ibnu Majah"
        ),
        HadisArbainItem(
            number = 32,
            title = "Tidak Membahayakan Diri & Orang Lain",
            theme = "Muamalah",
            arabicText = "لاَ ضَرَرَ وَلاَ ضِرَارَ",
            translationId = "Tidak boleh menimbulkan bahaya (bagi diri sendiri) dan tidak boleh pula saling membalas dengan bahaya (bagi orang lain).",
            narrator = "HR. Ibnu Majah & Daruquthni"
        ),
        HadisArbainItem(
            number = 33,
            title = "Bukti bagi Penuntut, Sumpah bagi Tertuduh",
            theme = "Muamalah",
            arabicText = "لَوْ يُعْطَى النَّاسُ بِدَعْوَاهُمْ لاَدَّعَى رِجَالٌ أَمْوَالَ قَوْمٍ وَدِمَاءَهُمْ، لَكِنِ الْبَيِّنَةُ عَلَى الْمُدَّعِي وَالْيَمِينُ عَلَى مَنْ أَنْكَرَ",
            translationId = "Seandainya setiap orang diberi sesuai tuntutannya semata, niscaya akan ada orang yang menuntut harta dan darah suatu kaum. Akan tetapi bukti wajib dihadirkan oleh penuntut, sedangkan sumpah diucapkan oleh pihak yang mengingkari.",
            narrator = "HR. Baihaqi"
        ),
        HadisArbainItem(
            number = 34,
            title = "Kewajiban Mencegah Kemungkaran",
            theme = "Muamalah",
            arabicText = "مَنْ رَأَى مِنْكُمْ مُنْكَرًا فَلْيُغَيِّرْهُ بِيَدِهِ، فَإِنْ لَمْ يَسْتَطِعْ فَبِلِسَانِهِ، فَإِنْ لَمْ يَسْتَطِعْ فَبِقَلْبِهِ، وَذَلِكَ أَضْعَفُ الإِيمَانِ",
            translationId = "Barangsiapa di antara kalian melihat kemungkaran, hendaklah ia mengubahnya dengan tangannya (kekuasaannya); jika tidak mampu, maka dengan lisannya; jika tidak mampu juga, maka dengan hatinya, dan itulah selemah-lemah iman.",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 35,
            title = "Persaudaraan & Hak Sesama Muslim",
            theme = "Akhlak",
            arabicText = "لاَ تَحَاسَدُوا، وَلاَ تَنَاجَشُوا، وَلاَ تَبَاغَضُوا، وَلاَ تَدَابَرُوا، وَلاَ يَبِعْ بَعْضُكُمْ عَلَى بَيْعِ بَعْضٍ، وَكُونُوا عِبَادَ اللَّهِ إِخْوَانًا. الْمُسْلِمُ أَخُو الْمُسْلِمِ، لاَ يَظْلِمُهُ وَلاَ يَخْذُلُهُ وَلاَ يَحْقِرُهُ. التَّقْوَى هَاهُنَا",
            translationId = "Janganlah kalian saling dengki, saling menipu dalam jual beli, saling membenci, saling membelakangi, dan jangan membeli di atas transaksi saudaramu. Jadilah hamba-hamba Allah yang bersaudara. Seorang muslim adalah saudara muslim lainnya: tidak menzaliminya, tidak menelantarkannya, dan tidak merendahkannya. Takwa itu ada di sini (seraya menunjuk dada beliau tiga kali).",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 36,
            title = "Keutamaan Membantu Sesama & Menuntut Ilmu",
            theme = "Muamalah",
            arabicText = "مَنْ نَفَّسَ عَنْ مُؤْمِنٍ كُرْبَةً مِنْ كُرَبِ الدُّنْيَا نَفَّسَ اللَّهُ عَنْهُ كُرْبَةً مِنْ كُرَبِ يَوْمِ الْقِيَامَةِ، وَمَنْ يَسَّرَ عَلَى مُعْسِرٍ يَسَّرَ اللَّهُ عَلَيْهِ فِي الدُّنْيَا وَالآخِرَةِ... وَمَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            translationId = "Barangsiapa melapangkan satu kesusahan seorang mukmin di dunia, Allah akan melapangkan darinya satu kesusahan di hari kiamat. Barangsiapa memudahkan orang yang kesulitan, Allah akan memudahkannya di dunia dan akhirat. Barangsiapa menempuh jalan untuk mencari ilmu, Allah akan memudahkan baginya jalan menuju surga.",
            narrator = "HR. Muslim"
        ),
        HadisArbainItem(
            number = 37,
            title = "Lipat Ganda Pahala Kebaikan",
            theme = "Tazkiyah",
            arabicText = "إِنَّ اللَّهَ كَتَبَ الْحَسَنَاتِ وَالسَّيِّئَاتِ، فَمَنْ هَمَّ بِحَسَنَةٍ فَلَمْ يَعْمَلْهَا كَتَبَهَا اللَّهُ عِنْدَهُ حَسَنَةً كَامِلَةً، وَإِنْ هَمَّ بِهَا فَعَمِلَهَا كَتَبَهَا اللَّهُ عَشْرَ حَسَنَاتٍ إِلَى سَبْعِمِائَةِ ضِعْفٍ إِلَى أَضْعَافٍ كَثِيرَةٍ",
            translationId = "Sesungguhnya Allah mencatat kebaikan dan keburukan. Barangsiapa berniat berbuat kebaikan lalu belum sempat melakukannya, Allah mencatatnya satu kebaikan sempurna. Jika ia berniat lalu melakukannya, Allah mencatat sepuluh kebaikan hingga tujuh ratus kali lipat bahkan lebih banyak lagi. Sedangkan jika berniat buruk lalu mengurungkannya, dicatat satu kebaikan sempurna.",
            narrator = "HR. Bukhari & Muslim"
        ),
        HadisArbainItem(
            number = 38,
            title = "Menjadi Wali yang Dicintai Allah",
            theme = "Aqidah",
            arabicText = "مَنْ عَادَى لِي وَلِيًّا فَقَدْ آذَنْتُهُ بِالْحَرْبِ، وَمَا تَقَرَّبَ إِلَيَّ عَبْدِي بِشَيْءٍ أَحَبَّ إِلَيَّ مِمَّا افْتَرَضْتُ عَلَيْهِ، وَمَا يَزَالُ عَبْدِي يَتَقَرَّبُ إِلَيَّ بِالنَّوَافِلِ حَتَّى أُحِبَّهُ",
            translationId = "Allah berfirman: 'Siapa yang memusuhi wali-Ku, Aku umumkan perang kepadanya. Tidaklah hamba-Ku mendekatkan diri kepada-Ku dengan sesuatu yang lebih Aku cintai daripada apa yang telah Aku wajibkan kepadanya. Dan hamba-Ku senantiasa mendekatkan diri dengan amalan sunnah hingga Aku mencintainya.'",
            narrator = "HR. Bukhari (Hadits Qudsi)"
        ),
        HadisArbainItem(
            number = 39,
            title = "Diangkatnya Dosa karena Khilaf & Lupa",
            theme = "Aqidah",
            arabicText = "إِنَّ اللَّهَ تَجَاوَزَ لِي عَنْ أُمَّتِي الْخَطَأَ وَالنِّسْيَانَ وَمَا اسْتُكْرِهُوا عَلَيْهِ",
            translationId = "Sesungguhnya Allah memaafkan dari umatku kesalahan karena tidak sengaja, karena lupa, dan karena sesuatu yang dipaksakan kepada mereka.",
            narrator = "HR. Ibnu Majah & Baihaqi"
        ),
        HadisArbainItem(
            number = 40,
            title = "Hidup di Dunia Bagaikan Pengembara",
            theme = "Tazkiyah",
            arabicText = "كُنْ فِي الدُّنْيَا كَأَنَّكَ غَرِيبٌ أَوْ عَابِرُ سَبِيلٍ",
            translationId = "Jadilah engkau di dunia ini seakan-akan orang asing atau seorang pengembara yang hanya singgah sebentar. Apabila engkau berada di waktu sore jangan menunggu pagi, dan apabila berada di waktu pagi jangan menunggu sore.",
            narrator = "HR. Bukhari"
        ),
        HadisArbainItem(
            number = 41,
            title = "Menundukkan Hawa Nafsu kepada Wahyu",
            theme = "Aqidah",
            arabicText = "لاَ يُؤْمِنُ أَحَدُكُمْ حَتَّى يَكُونَ هَوَاهُ تَبَعًا لِمَا جِئْتُ بِهِ",
            translationId = "Tidaklah beriman secara sempurna salah seorang di antara kalian hingga hawa nafsunya tunduk mengikuti apa yang aku bawa (syariat Islam).",
            narrator = "HR. Al-Baghawi & Ibnu Abi 'Ashim"
        ),
        HadisArbainItem(
            number = 42,
            title = "Luasnya Ampunan Allah Ta'ala",
            theme = "Tazkiyah",
            arabicText = "يَا ابْنَ آدَمَ إِنَّكَ مَا دَعَوْتَنِي وَرَجَوْتَنِي غَفَرْتُ لَكَ عَلَى مَا كَانَ فِيكَ وَلاَ أُبَالِي، يَا ابْنَ آدَمَ لَوْ بَلَغَتْ ذُنُوبُكَ عَنَانَ السَّمَاءِ ثُمَّ اسْتَغْفَرْتَنِي غَفَرْتُ لَكَ، يَا ابْنَ آدَمَ إِنَّكَ لَوْ أَتَيْتَنِي بِقُرَابِ الأَرْضِ خَطَايَا ثُمَّ لَقِيتَنِي لاَ تُشْرِكُ بِي شَيْئًا لأَتَيْتُكَ بِقُرَابِهَا مَغْفِرَةً",
            translationId = "Allah Ta'ala berfirman: 'Wahai anak Adam, selama engkau berdoa dan berharap kepada-Ku, Aku pasti mengampuni dosa-dosamu yang telah lalu dan Aku tidak peduli seberapa banyak. Wahai anak Adam, seandainya dosamu menjulang hingga setinggi langit lalu engkau memohon ampun kepada-Ku, niscaya Aku ampuni. Wahai anak Adam, seandainya engkau datang kepada-Ku dengan dosa sepenuh bumi lalu menemui-Ku tanpa menyekutukan-Ku dengan sesuatu pun, niscaya Aku datang kepadamu dengan ampunan sepenuh bumi pula.'",
            narrator = "HR. Tirmidzi (Hadits Qudsi)"
        )
    )
}
