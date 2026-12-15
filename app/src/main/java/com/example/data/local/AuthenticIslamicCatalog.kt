package com.example.data.local

import com.example.data.model.CityPreset
import com.example.data.model.DuaCategory
import com.example.data.model.DuaItem
import com.example.data.model.EducationStep
import com.example.data.model.EducationTopic
import com.example.data.model.HadithItem
import com.example.data.model.IslamicEvent
import com.example.data.model.ShoppingLinkItem
import com.example.data.model.VideoChannelItem

object AuthenticIslamicCatalog {

    val dailyVerses = listOf(
        Triple(
            "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا",
            "For indeed, with hardship [will be] ease. Indeed, with hardship [will be] ease.",
            "Surah Ash-Sharh (94:5–6) · Sahih International"
        ),
        Triple(
            "وَاذْكُر رَّبَّكَ فِي نَفْسِكَ تَضَرُّعًا وَخِيفَةً",
            "And remember your Lord within yourself in humility and in fear without being apparent in speech.",
            "Surah Al-A'raf (7:205) · Sahih International"
        ),
        Triple(
            "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
            "Unquestionably, by the remembrance of Allah hearts are assured.",
            "Surah Ar-Ra'd (13:28) · Sahih International"
        )
    )

    val verifiedHadiths: List<HadithItem> = listOf(
        HadithItem(
            id = "bukhari_1",
            collection = "Sahih al-Bukhari",
            hadithNumber = "1",
            narrator = "Umar ibn al-Khattab (RA)",
            topic = "Sincerity & Intention",
            arabicText = "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ، وَإِنَّمَا لِكُلِّ امْرِئٍ مَا نَوَى",
            englishText = "The reward of deeds depends upon the intentions, and every person will get the reward according to what he has intended.",
            grade = "Sahih (Agreed Upon)"
        ),
        HadithItem(
            id = "muslim_55",
            collection = "Sahih Muslim",
            hadithNumber = "55a",
            narrator = "Tamim ad-Dari (RA)",
            topic = "Sincerity & Counsel",
            arabicText = "الدِّينُ النَّصِيحَةُ، قُلْنَا: لِمَنْ؟ قَالَ: لِلَّهِ وَلِكِتَابِهِ وَلِرَسُولِهِ وَلِأَئِمَّةِ الْمُسْلِمِينَ وَعَامَّتِهِمْ",
            englishText = "The religion is sincerity (nasihah). We asked: To whom? He said: To Allah, His Book, His Messenger, and to the leaders of the Muslims and their common folk.",
            grade = "Sahih"
        ),
        HadithItem(
            id = "bukhari_5027",
            collection = "Sahih al-Bukhari",
            hadithNumber = "5027",
            narrator = "Uthman ibn Affan (RA)",
            topic = "Learning the Quran",
            arabicText = "خَيْرُكُمْ مَنْ تَعَلَّمَ الْقُرْآنَ وَعَلَّمَهُ",
            englishText = "The best among you are those who learn the Quran and teach it.",
            grade = "Sahih"
        ),
        HadithItem(
            id = "muslim_2564",
            collection = "Sahih Muslim",
            hadithNumber = "2564c",
            narrator = "Abu Hurayrah (RA)",
            topic = "Purity of Heart",
            arabicText = "إِنَّ اللَّهَ لَا يَنْظُرُ إِلَى صُوَرِكُمْ وَأَمْوَالِكُمْ، وَلَكِنْ يَنْظُرُ إِلَى قُلُوبِكُمْ وَأَعْمَالِكُمْ",
            englishText = "Verily Allah does not look at your appearance or your wealth, rather He looks at your hearts and your deeds.",
            grade = "Sahih"
        ),
        HadithItem(
            id = "bukhari_6018",
            collection = "Sahih al-Bukhari",
            hadithNumber = "6018",
            narrator = "Abu Hurayrah (RA)",
            topic = "Good Speech & Hospitality",
            arabicText = "مَنْ كَانَ يُؤْمِنُ بِاللَّهِ وَالْيَوْمِ الْآخِرِ فَلْيَقُلْ خَيْرًا أَوْ لِيَصْمُتْ",
            englishText = "Whoever believes in Allah and the Last Day should speak what is good or keep silent.",
            grade = "Sahih"
        ),
        HadithItem(
            id = "tirmidhi_1987",
            collection = "Jami' at-Tirmidhi",
            hadithNumber = "1987",
            narrator = "Abu Dharr & Mu'adh ibn Jabal (RA)",
            topic = "Taqwa & Character",
            arabicText = "اتَّقِ اللَّهَ حَيْثُمَا كُنْتَ، وَأَتْبِعِ السَّيِّئَةَ الْحَسَنَةَ تَمْحُهَا، وَخَالِقِ النَّاسَ بِخُلُقٍ حَسَنٍ",
            englishText = "Have taqwa of Allah wherever you may be, follow up an evil deed with a good deed which will wipe it out, and behave well towards the people.",
            grade = "Hasan Sahih"
        ),
        HadithItem(
            id = "bukhari_13",
            collection = "Sahih al-Bukhari",
            hadithNumber = "13",
            narrator = "Anas ibn Malik (RA)",
            topic = "Brotherhood & Empathy",
            arabicText = "لَا يُؤْمِنُ أَحَدُكُمْ حَتَّى يُحِبَّ لِأَخِيهِ مَا يُحِبُّ لِنَفْسِهِ",
            englishText = "None of you truly believes until he loves for his brother what he loves for himself.",
            grade = "Sahih"
        ),
        HadithItem(
            id = "muslim_2699",
            collection = "Sahih Muslim",
            hadithNumber = "2699a",
            narrator = "Abu Hurayrah (RA)",
            topic = "Seeking Knowledge & Ease",
            arabicText = "مَنْ سَلَكَ طَرِيقًا يَلْتَمِسُ فِيهِ عِلْمًا سَهَّلَ اللَّهُ لَهُ بِهِ طَرِيقًا إِلَى الْجَنَّةِ",
            englishText = "Whoever treads a path in search of knowledge, Allah will make easy for him a path to Paradise.",
            grade = "Sahih"
        )
    )

    val dailyDuas: List<DuaItem> = listOf(
        DuaItem(
            id = "morning_1",
            category = DuaCategory.MORNING,
            title = "Morning Remembrance of Sovereignty",
            arabicText = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "Asbahna wa asbahal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah.",
            translation = "We have reached the morning and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah, alone, without partner.",
            reference = "Sahih Muslim 2723a (Hisn al-Muslim 75)"
        ),
        DuaItem(
            id = "morning_2",
            category = DuaCategory.MORNING,
            title = "Seeking Beneficial Knowledge & Provision",
            arabicText = "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            transliteration = "Allahumma inni as'aluka 'ilman nafi'an, wa rizqan tayyiban, wa 'amalan mutaqabbalan.",
            translation = "O Allah, indeed I ask You for beneficial knowledge, goodly pure provision, and deeds that are accepted.",
            reference = "Sunan Ibn Majah 925 (Hisn al-Muslim 73)"
        ),
        DuaItem(
            id = "evening_1",
            category = DuaCategory.EVENING,
            title = "Evening Remembrance of Sovereignty",
            arabicText = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ",
            transliteration = "Amsayna wa amsal-mulku lillah, walhamdu lillah, la ilaha illallahu wahdahu la sharika lah.",
            translation = "We have reached the evening and at this very time all sovereignty belongs to Allah, and all praise is for Allah. None has the right to be worshipped except Allah, alone, without partner.",
            reference = "Sahih Muslim 2723a (Hisn al-Muslim 75)"
        ),
        DuaItem(
            id = "evening_2",
            category = DuaCategory.EVENING,
            title = "Sayyid al-Istighfar (Master Supplication for Forgiveness)",
            arabicText = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ",
            transliteration = "Allahumma anta Rabbi la ilaha illa ant, khalaqtani wa ana 'abduk, wa ana 'ala 'ahdika wa wa'dika mastata't.",
            translation = "O Allah, You are my Lord, none has the right to be worshipped except You. You created me and I am Your servant, and I abide to Your covenant and promise as best I can.",
            reference = "Sahih al-Bukhari 6306"
        ),
        DuaItem(
            id = "prayer_1",
            category = DuaCategory.PRAYER,
            title = "Upon Entering the Mosque",
            arabicText = "اللَّهُمَّ افْتَحْ لِي أَبْوَابَ رَحْمَتِكَ",
            transliteration = "Allahumma-ftah li abwaba rahmatik.",
            translation = "O Allah, open the doors of Your mercy for me.",
            reference = "Sahih Muslim 713a"
        ),
        DuaItem(
            id = "prayer_2",
            category = DuaCategory.PRAYER,
            title = "After Completing Wudu",
            arabicText = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            transliteration = "Ash-hadu an la ilaha illallahu wahdahu la sharika lah, wa ash-hadu anna Muhammadan 'abduhu wa rasuluh.",
            translation = "I bear witness that none has the right to be worshipped except Allah alone, without partner, and I bear witness that Muhammad is His servant and Messenger.",
            reference = "Sahih Muslim 234a"
        ),
        DuaItem(
            id = "daily_1",
            category = DuaCategory.DAILY,
            title = "Leaving the Home",
            arabicText = "بِسْمِ اللَّهِ، تَوَكَّلْتُ عَلَى اللَّهِ، وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
            transliteration = "Bismillah, tawakkaltu 'alallah, wa la hawla wa la quwwata illa billah.",
            translation = "In the name of Allah, I place my trust in Allah, and there is no might nor power except with Allah.",
            reference = "Sunan Abi Dawud 5095, Jami' at-Tirmidhi 3426"
        ),
        DuaItem(
            id = "daily_2",
            category = DuaCategory.DAILY,
            title = "Before Sleeping",
            arabicText = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا",
            transliteration = "Bismika Allahumma amutu wa ahya.",
            translation = "In Your name, O Allah, I die and I live.",
            reference = "Sahih al-Bukhari 6324"
        ),
        DuaItem(
            id = "quranic_1",
            category = DuaCategory.QURANIC,
            title = "Good in This World and the Hereafter",
            arabicText = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliteration = "Rabbana atina fid-dunya hasanatan wa fil-akhirati hasanatan wa qina 'adhaban-nar.",
            translation = "Our Lord, give us in this world [that which is] good and in the Hereafter [that which is] good and protect us from the punishment of the Fire.",
            reference = "Quran 2:201"
        ),
        DuaItem(
            id = "quranic_2",
            category = DuaCategory.QURANIC,
            title = "Increase in Knowledge",
            arabicText = "رَّبِّ زِدْنِي عِلْمًا",
            transliteration = "Rabbi zidni 'ilma.",
            translation = "My Lord, increase me in knowledge.",
            reference = "Quran 20:114"
        )
    )

    val cityPresets: List<CityPreset> = listOf(
        CityPreset("Makkah", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CityPreset("Madinah", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        CityPreset("Cairo", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        CityPreset("Istanbul", "Türkiye", 41.0082, 28.9784, "Europe/Istanbul"),
        CityPreset("Karachi", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityPreset("Lahore", "Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        CityPreset("New Delhi", "India", 28.6139, 77.2090, "Asia/Kolkata"),
        CityPreset("Mumbai", "India", 19.0760, 72.8777, "Asia/Kolkata"),
        CityPreset("Dhaka", "Bangladesh", 23.8103, 90.4125, "Asia/Dhaka"),
        CityPreset("Jakarta", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CityPreset("Kuala Lumpur", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityPreset("London", "UK", 51.5072, -0.1276, "Europe/London"),
        CityPreset("Paris", "France", 48.8566, 2.3522, "Europe/Paris"),
        CityPreset("New York", "USA", 40.7128, -74.0060, "America/New_York"),
        CityPreset("Toronto", "Canada", 43.6532, -79.3832, "America/Toronto")
    )

    val islamicEvents: List<IslamicEvent> = listOf(
        IslamicEvent(1, 1, "Islamic New Year (1 Muharram)", "Beginning of the Hijri lunar year commemorating the Hijrah."),
        IslamicEvent(1, 10, "Day of Ashura (10 Muharram)", "Recommended voluntary fast; Prophet Musa (AS) was saved on this day (Sahih al-Bukhari 2004)."),
        IslamicEvent(9, 1, "Start of Ramadan (1 Ramadan)", "Month of obligatory fasting, Quran reflection, and Tarawih."),
        IslamicEvent(9, 21, "Last Ten Nights Begin", "Seeking Laylat al-Qadr in the odd nights (Sahih al-Bukhari 2017)."),
        IslamicEvent(10, 1, "Eid al-Fitr (1 Shawwal)", "Festival of breaking the fast; Zakat al-Fitr given prior to Eid prayer."),
        IslamicEvent(12, 9, "Day of Arafah (9 Dhul Hijjah)", "Pillar of Hajj; fasting recommended for non-pilgrims (Sahih Muslim 1162b)."),
        IslamicEvent(12, 10, "Eid al-Adha (10 Dhul Hijjah)", "Festival of Sacrifice commemorating Prophet Ibrahim (AS).")
    )

    val educationTopics: List<EducationTopic> = listOf(
        EducationTopic(
            id = "wudu",
            title = "How to Perform Wudu (Ablution)",
            subtitle = "Essential purification before Salah based on Quran 5:6 and Sunnah",
            badge = "Purification",
            steps = listOf(
                EducationStep("1. Intention & Bismillah", "Make sincere intention in your heart to purify yourself for prayer, and say Bismillah (In the name of Allah)."),
                EducationStep("2. Wash Hands (3 times)", "Wash both hands thoroughly up to the wrists, cleaning between the fingers."),
                EducationStep("3. Rinse Mouth & Nose (3 times)", "Rinse the mouth thoroughly and gently sniff water into the nostrils and blow it out with the left hand."),
                EducationStep("4. Wash Face (3 times)", "Wash the entire face from the hairline to the chin and ear to ear."),
                EducationStep("5. Wash Arms to Elbows (3 times)", "Wash the right forearm including the elbow, then the left forearm including the elbow."),
                EducationStep("6. Wipe Head & Ears (Once)", "Pass wet hands over the head from front to back and back to front, then wipe inside and behind the ears."),
                EducationStep("7. Wash Feet to Ankles (3 times)", "Wash the right foot including the ankle and between toes, then the left foot.", "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ", "Quran 5:6 · Sahih Muslim 234a")
            )
        ),
        EducationTopic(
            id = "ghusl",
            title = "How to Perform Ghusl (Full Purifying Bath)",
            subtitle = "Complete ritual purification according to authentic Sunnah",
            badge = "Purification",
            steps = listOf(
                EducationStep("1. Intention & Bismillah", "Form the intention in your heart for ritual purification and say Bismillah."),
                EducationStep("2. Wash Hands & Private Parts", "Wash both hands three times, then wash the private parts thoroughly with the left hand."),
                EducationStep("3. Perform Full Wudu", "Perform a complete Wudu as done for prayer (you may delay washing feet until the end if standing in water)."),
                EducationStep("4. Pour Water Over Head (3 times)", "Pour water over the head three times, ensuring water reaches the roots of the hair."),
                EducationStep("5. Wash Entire Body", "Pour water over the entire body starting with the right side, then the left side, ensuring no spot remains dry.", null, "Sahih al-Bukhari 248 · Sahih Muslim 316a")
            )
        ),
        EducationTopic(
            id = "salah",
            title = "Step-by-Step Salah Guide",
            subtitle = "Core postures and recitations for daily prayer",
            badge = "Worship",
            steps = listOf(
                EducationStep("1. Qiyam & Takbir al-Ihram", "Face the Qibla in a state of Wudu, raise your hands, and say 'Allahu Akbar' to begin Salah."),
                EducationStep("2. Recite Al-Fatihah", "Place right hand over left on the chest/navel and recite Surah Al-Fatihah followed by another short Surah in the first two rak'ahs.", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "Quran 1:1–7 · Sahih al-Bukhari 757"),
                EducationStep("3. Ruku (Bowing)", "Say 'Allahu Akbar' and bow with a straight back, hands on knees, saying 'Subhana Rabbiyal-Azim' (3 times)."),
                EducationStep("4. Standing (Qawmah)", "Rise upright saying 'Sami'Allahu liman hamidah', followed by 'Rabbana wa lakal-hamd'."),
                EducationStep("5. Sujud (Prostration)", "Prostrate on seven bones (forehead/nose, palms, knees, toes), saying 'Subhana Rabbiyal-A'la' (3 times). Sit briefly between the two prostrations saying 'Rabbighfir li'."),
                EducationStep("6. Tashahhud & Salam", "In the final sitting, recite At-Tahiyyat, Durood Ibrahim, and conclude by turning right and left saying 'Assalamu alaykum wa rahmatullah'.", null, "Sahih al-Bukhari 793 · Sahih Muslim 402")
            )
        ),
        EducationTopic(
            id = "ramadan",
            title = "Ramadan Fasting & Worship Guide",
            subtitle = "Virtues, Suhoor, Iftar, and Laylat al-Qadr",
            badge = "Ramadan",
            steps = listOf(
                EducationStep("1. Obligatory Fast (Sawm)", "Abstain from food, drink, and marital relations from Fajr (dawn) until Maghrib (sunset) with sincere intention.", "يَا أَيُّهَا الَّذِينَ آمَنُوا كُتِبَ عَلَيْكُمُ الصِّيَامُ", "Quran 2:183"),
                EducationStep("2. Suhoor & Breaking Fast", "Eat a pre-dawn meal (Suhoor) for blessing, and hasten to break the fast at Maghrib with dates or water."),
                EducationStep("3. Guarding Character", "Avoid lying, backbiting, and anger; fasting is a shield for both body and soul (Sahih al-Bukhari 1904)."),
                EducationStep("4. Zakat al-Fitr & Laylat al-Qadr", "Seek Laylat al-Qadr in the last ten odd nights and give Zakat al-Fitr before the Eid al-Fitr prayer.")
            )
        ),
        EducationTopic(
            id = "halal_business",
            title = "Halal Business & Trade Ethics",
            subtitle = "Islamic principles of honest commerce and ethical earning",
            badge = "Finance",
            steps = listOf(
                EducationStep("1. Truthfulness & Disclosure", "Disclose all product defects honestly. Prophet Muhammad (peace be upon him) taught that honest, trustworthy merchants are blessed (Sahih al-Bukhari 2079)."),
                EducationStep("2. Avoid Riba (Interest/Usury)", "Interest-bearing loans and usurious contracts are prohibited (Quran 2:275). Structure financing via trade, partnership, or lease."),
                EducationStep("3. Avoid Gharar (Excessive Ambiguity)", "Contracts must clearly specify price, quantity, quality, and delivery terms so neither party suffers deception."),
                EducationStep("4. Fair Weights & Halal Goods", "Deal only in lawful goods/services, pay workers promptly, and maintain exact weights and measures (Quran 83:1–3).")
            )
        )
    )

    val hajjSteps: List<EducationTopic> = listOf(
        EducationTopic(
            id = "umrah",
            title = "Umrah Step-by-Step",
            subtitle = "Ihram, Tawaf around the Kaaba, Sa'i, and Halq/Taqsir",
            badge = "Umrah",
            steps = listOf(
                EducationStep("1. Ihram at the Miqat", "Perform Ghusl, wear Ihram garments (men: two unsewn white cloths; women: modest everyday attire), make intention for Umrah, and recite Talbiyah.", "لَبَّيْكَ اللَّهُمَّ لَبَّيْكَ", "Sahih Muslim 1184"),
                EducationStep("2. Tawaf (7 Circuits)", "Circumambulate the Kaaba seven times counter-clockwise starting from the Black Stone line, praying and making dua."),
                EducationStep("3. Two Rak'ahs & Zamzam", "Pray two rak'ahs behind Maqam Ibrahim (or anywhere in the Haram if crowded) and drink Zamzam water."),
                EducationStep("4. Sa'i (Safa to Marwah)", "Walk seven times between Safa and Marwah (Safa -> Marwah = 1, Marwah -> Safa = 2, ending at Marwah)."),
                EducationStep("5. Halq or Taqsir", "Men shave or trim hair evenly; women trim a fingertip's length of hair, completing Umrah.")
            )
        ),
        EducationTopic(
            id = "hajj",
            title = "Hajj Rituals (8th–13th Dhul Hijjah)",
            subtitle = "Mina, Arafah, Muzdalifah, Jamarat, and Tawaf al-Ifadah",
            badge = "Hajj",
            steps = listOf(
                EducationStep("8th Dhul Hijjah — Mina", "Enter Ihram (for Tamattu' pilgrims) and stay in Mina praying Dhuhr, Asr, Maghrib, Isha, and Fajr shortened."),
                EducationStep("9th Dhul Hijjah — Arafah & Muzdalifah", "Stand at Arafah from Dhuhr until sunset making sincere dua, then travel to Muzdalifah after sunset to pray Maghrib & Isha combined and rest."),
                EducationStep("10th Dhul Hijjah — Yawm an-Nahr", "Stone Jamrat al-Aqabah (7 pebbles), offer sacrifice (Hady), shave/trim hair, and perform Tawaf al-Ifadah & Sa'i."),
                EducationStep("11th–13th Dhul Hijjah — Tashreeq & Farewell", "Stay in Mina, stone the three Jamarat after Dhuhr each day, and perform Tawaf al-Wada before departing Makkah.")
            )
        )
    )

    val authorizedShoppingItems: List<ShoppingLinkItem> = listOf(
        ShoppingLinkItem(
            id = "shop_quran",
            title = "Uthmani Mushaf & Translated Quran",
            category = "Books",
            description = "Authorized search on Amazon for hardbound Uthmani Mushaf editions.",
            retailer = "Amazon",
            searchUrl = "https://www.amazon.com/s?k=holy+quran+uthmani+english+translation"
        ),
        ShoppingLinkItem(
            id = "shop_prayer_mat",
            title = "Padded Velvet Prayer Mat (Janamaz)",
            category = "Prayer Essentials",
            description = "External store search for comfortable woven prayer rugs.",
            retailer = "Amazon",
            searchUrl = "https://www.amazon.com/s?k=islamic+prayer+mat+padded"
        ),
        ShoppingLinkItem(
            id = "shop_modest_india",
            title = "Modest Abaya, Kurta & Hijab Collection",
            category = "Islamic Clothing",
            description = "Browse modest Islamic attire directly on Flipkart.",
            retailer = "Flipkart",
            searchUrl = "https://www.flipkart.com/search?q=modest+abaya+hijab+islamic+clothing"
        ),
        ShoppingLinkItem(
            id = "shop_tasbeeh_meesho",
            title = "Prayer Mats, Caps & Tasbeeh Beads",
            category = "Everyday Sunnah",
            description = "Browse prayer caps, miswak, and tasbeeh beads on Meesho.",
            retailer = "Meesho",
            searchUrl = "https://www.meesho.com/search?q=prayer+mat+tasbeeh+islamic"
        )
    )

    val curatedVideoChannels: List<VideoChannelItem> = listOf(
        VideoChannelItem(
            id = "vid_yaqeen",
            title = "Yaqeen Institute for Islamic Research",
            speakerOrOrg = "Yaqeen Institute",
            topic = "Quran Reflections & Youth Guidance",
            description = "Research-grounded Islamic lectures, tafsir series, and contemporary faith discussions.",
            url = "https://www.youtube.com/@yaqeeninstituteofficial"
        ),
        VideoChannelItem(
            id = "vid_bayyinah",
            title = "Bayyinah Institute",
            speakerOrOrg = "Nouman Ali Khan",
            topic = "Quranic Arabic & Tafsir",
            description = "Deep linguistic appreciation of the Quran for beginners and students.",
            url = "https://www.youtube.com/@bayyinah"
        ),
        VideoChannelItem(
            id = "vid_seekers",
            title = "SeekersGuidance",
            speakerOrOrg = "SeekersGuidance Global",
            topic = "Fiqh, Worship & Prophetic Character",
            description = "Traditional Islamic scholarship and structured courses on daily worship.",
            url = "https://www.youtube.com/@SeekersGuidance"
        ),
        VideoChannelItem(
            id = "vid_mishary",
            title = "Mishary Rashid Alafasy Official",
            speakerOrOrg = "Sheikh Mishary Alafasy",
            topic = "Quran Recitation",
            description = "Complete Quran recitations and authentic adhkar.",
            url = "https://www.youtube.com/@alafasy"
        )
    )
}
