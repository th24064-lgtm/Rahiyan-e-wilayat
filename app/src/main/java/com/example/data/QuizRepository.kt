package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class QuizRepository(private val quizDao: QuizDao) {

    val categories: Flow<List<Category>> = quizDao.getAllCategories()
    val allQuestions: Flow<List<Question>> = quizDao.getAllQuestions()
    val attempts: Flow<List<QuizAttempt>> = quizDao.getAllAttempts()
    val profile: Flow<UserProfile?> = quizDao.getProfile()

    fun getQuestionsByCategoryId(categoryId: Int): Flow<List<Question>> {
        return quizDao.getQuestionsByCategoryId(categoryId)
    }

    suspend fun insertCategory(category: Category): Long {
        return quizDao.insertCategory(category)
    }

    suspend fun deleteCategory(id: Int) {
        quizDao.deleteQuestionsByCategoryId(id)
        quizDao.deleteCategory(id)
    }

    suspend fun insertQuestion(question: Question): Long {
        return quizDao.insertQuestion(question)
    }

    suspend fun deleteQuestion(id: Int) {
        quizDao.deleteQuestion(id)
    }

    suspend fun saveProfile(userProfile: UserProfile) {
        quizDao.saveProfile(userProfile)
    }

    suspend fun insertAttempt(attempt: QuizAttempt): Long {
        // Add XP to profile based on correct answers
        val currentProfile = quizDao.getProfileDirect() ?: UserProfile(name = "Shia seeker")
        val addedXp = attempt.correctCount * 10
        val newXp = currentProfile.xp + addedXp
        
        // Dynamic titles based on experience points
        val newTitle = when {
            newXp >= 250 -> "Grand Scholar (Mujtahid)"
            newXp >= 150 -> "Theologian (Alim)"
            newXp >= 80  -> "Student (Talib)"
            else         -> "Learner (Mubtadi)"
        }
        
        val updatedProfile = currentProfile.copy(
            xp = newXp,
            title = newTitle,
            favoriteCategory = attempt.categoryName
        )
        quizDao.saveProfile(updatedProfile)
        
        return quizDao.insertAttempt(attempt)
    }

    suspend fun clearAttempts() {
        quizDao.clearAttempts()
        // Reset XP back to 0 on profile for testing purposes if desired, but we can keep it as is.
    }

    suspend fun seedIfNeeded() {
        val count = quizDao.getCategoriesCount()
        Log.d("QuizRepository", "Checking database. Existing category count: $count")
        if (count == 0) {
            Log.d("QuizRepository", "Database is empty. Seeding default Shia Quiz categories and questions...")
            
            // Seed Categories
            val cat1Id = quizDao.insertCategory(Category(
                name = "Quran & Tafsir",
                description = "Quranic verses, Ahlul Bayt's status in the Holy Book, and classical commentary roots.",
                iconName = "menu_book"
            )).toInt()

            val cat2Id = quizDao.insertCategory(Category(
                name = "Lives of Ahlul Bayt",
                description = "Learn about the immaculate life, teachings, and sacrifices of the Holy Prophet (S) and his Pure Progeny (A).",
                iconName = "mosque"
            )).toInt()

            val cat3Id = quizDao.insertCategory(Category(
                name = "Nahj al-Balagha",
                description = "Explore the eloquent sermons, letters, and wisdom sayings of the Commander of the Faithful, Imam Ali (A).",
                iconName = "history_edu"
            )).toInt()

            val cat4Id = quizDao.insertCategory(Category(
                name = "Jurisprudence & Theology",
                description = "Test your knowledge of daily Shia Fiqh rules (laws) and the five pillars of Usul al-Din.",
                iconName = "gavel"
            )).toInt()

            // Seed Questions for Category 1: Quran & Tafsir
            quizDao.insertQuestion(Question(
                categoryId = cat1Id,
                questionText = "Which verse of the Holy Quran is known as Ayah al-Tathir (Verse of Purification) declaring the divine purity of the Prophet's Ahlul Bayt?",
                optionA = "Surah Al-Ahzab (33:33)",
                optionB = "Surah Al-Imran (3:103)",
                optionC = "Surah Al-Ma'idah (5:55)",
                optionD = "Surah Al-Baqarah (2:255)",
                correctOption = 0,
                explanation = "Surah Al-Ahzab 33:33 states: 'Indeed, Allah desires to repel all impurity from you, O Ahlul Bayt, and purify you with a thorough purification.' This was revealed in the incident of the Cloak (Kisa)."
            ))
            
            quizDao.insertQuestion(Question(
                categoryId = cat1Id,
                questionText = "Which verse in Surah Al-Ma'idah commands Prophet Muhammad (S) to deliver the critical message of Wilayah at Ghadir Khumm on pain of his entire prophethood being incomplete?",
                optionA = "Ayah al-Wilayah (5:55)",
                optionB = "Ayah al-Tabligh (5:67)",
                optionC = "Ayah al-Ikmal (5:3)",
                optionD = "Ayah al-Mubahalah (3:61)",
                correctOption = 1,
                explanation = "Ayah al-Tabligh (5:67) states: 'O Messenger! Convey what has been revealed to you from your Lord; and if you do not, you have not conveyed His message. And Allah will protect you from the people.'"
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat1Id,
                questionText = "Ayah al-Wilayah (5:55) mentions giving charity (Zakat) while in what specific physically active state of ritual prayer?",
                optionA = "While standing in Qiyam",
                optionB = "While in Rukoo (bowing down)",
                optionC = "While in Sujood (prostration)",
                optionD = "While reciting Tashahhud",
                correctOption = 1,
                explanation = "Ayah al-Wilayah was revealed when Imam Ali (A) gave his valuable ring to a beggar in charity while bowing down (Rukoo) in prayer in the Mosque of the Prophet."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat1Id,
                questionText = "Which Surah of the Holy Quran was revealed entirely in praise of Ahlul Bayt's extreme sacrifice of fasting and giving their food to the poor, orphan, and captive?",
                optionA = "Surah Al-Insan (Hal Ata)",
                optionB = "Surah Al-Kauthar",
                optionC = "Surah Al-Qadr",
                optionD = "Surah Al-Fath",
                correctOption = 0,
                explanation = "Surah Al-Insan (76:8) describes: 'And they feed, for the love of Him, the needy, the orphan, and the captive...' as the Ahlul Bayt fasted for three days to fulfill a vow."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat1Id,
                questionText = "What is the primary historical significance of Ayah al-Mubahalah (Surah Al-Imran 3:61)?",
                optionA = "It outlines rules of warfare",
                optionB = "It highlights the debate with Najran Christians and names the Prophet's Ahlul Bayt as his highest spiritual witnesses",
                optionC = "It directs Muslims to face the Kaaba in prayer",
                optionD = "It sets down the calendar months",
                correctOption = 1,
                explanation = "In Mubahalah, the Prophet (S) brought only Imam Ali, Imam Hasan, Imam Husayn, and Sayyida Fatima to challenge the Christians, showing they were the true spiritual references of Islam."
            ))

            // Seed Questions for Category 2: Lives of Ahlul Bayt
            quizDao.insertQuestion(Question(
                categoryId = cat2Id,
                questionText = "Who is the first Imam of the Shia Muslim community and cousin of Prophet Muhammad (S)?",
                optionA = "Imam Hasan (A)",
                optionB = "Imam Husayn (A)",
                optionC = "Imam Ali ibn Abi Talib (A)",
                optionD = "Imam Zayn al-Abidin (A)",
                correctOption = 2,
                explanation = "Imam Ali (A) is the first Imam, born inside the Holy Kaaba and declared successor at Ghadir Khumm."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat2Id,
                questionText = "Which saintly lady is the daughter of Prophet Muhammad (S) and wife of Imam Ali (A)?",
                optionA = "Lady Khadija (A)",
                optionB = "Lady Fatima al-Zahra (A)",
                optionC = "Lady Zainab (A)",
                optionD = "Lady Umm Kulthum (A)",
                correctOption = 1,
                explanation = "Lady Fatima (A) is the leader of women of Paradise. Her descendants form the Imams of Ahlul Bayt."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat2Id,
                questionText = "Where took place the tragic martyrdom of Imam Husayn (A), his family, and loyal companions on the 10th of Muharram?",
                optionA = "Karbala (Iraq)",
                optionB = "Kufa (Iraq)",
                optionC = "Medina (Saudi Arabia)",
                optionD = "Mashhad (Iran)",
                correctOption = 0,
                explanation = "Imam Husayn (A) and 72 companion units stood against Yazid's army to protect authentic Islam in Karbala, 61 AH."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat2Id,
                questionText = "Which Imam is known as 'Al-Sadiq' (The Truthful) and is the profound scholastic founder of the Shia Ja'fari school of jurisprudence?",
                optionA = "Imam Muhammad al-Baqir (A)",
                optionB = "Imam Ja'far ibn Muhammad (A)",
                optionC = "Imam Musa al-Kadhim (A)",
                optionD = "Imam Ali al-Rida (A)",
                correctOption = 1,
                explanation = "Imam Ja'far al-Sadiq (A) trained over 4,000 students in fields of Islamic law, theology, botany, and early chemistry."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat2Id,
                questionText = "Who is the master of our era, the 12th Imam of the Ahlul Bayt who is currently in divine occultation (Ghaybah)?",
                optionA = "Imam Muhammad al-Taqi (A)",
                optionB = "Imam Ali al-Hadi (A)",
                optionC = "Imam Hasan al-Askari (A)",
                optionD = "Imam Muhammad al-Mahdi (AJFS)",
                correctOption = 3,
                explanation = "The 12th Imam, born in Samarra in 255 AH, went into Ghaybah and will reappear by divine command to establish justice."
            ))

            // Seed Questions for Category 3: Nahj al-Balagha
            quizDao.insertQuestion(Question(
                categoryId = cat3Id,
                questionText = "Who collected the sermons, letters, and short wisdom sayings of Imam Ali (A) in the late 4th century AH?",
                optionA = "Al-Sharif al-Radi (Syed Radi)",
                optionB = "Sheikh al-Mufid",
                optionC = "Sheikh al-Saduq",
                optionD = "Al-Sharif al-Murtada",
                correctOption = 0,
                explanation = "Al-Sharif al-Radi compiled the classic Nahj al-Balagha (Peak of Eloquence) to capture the matchless grammar and insight of Imam Ali."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat3Id,
                questionText = "To which governor of Egypt did Imam Ali (A) write the legendary treaty on statehood containing: 'Know that people are of two kinds: either your brother in faith or your equal in creation'?",
                optionA = "Kumayl ibn Ziyad",
                optionB = "Malik al-Ashtar",
                optionC = "Salman al-Farsi",
                optionD = "Abu Dharr al-Ghifari",
                correctOption = 1,
                explanation = "Letter 53 to Malik al-Ashtar is highly praised, even highlighted by the UN as a cornerstone of human rights and administrative justice."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat3Id,
                questionText = "Which famous sermon in Nahj al-Balagha detailedly describes the deep spiritual attributes of the truely pious (Muttaqin) at Hammam's query?",
                optionA = "Sermon of Shiqshiqiyyah",
                optionB = "Sermon of Hammam (The Pious)",
                optionC = "Sermon of the Gulf",
                optionD = "Sermon of the Talents",
                correctOption = 1,
                explanation = "The Sermon of Hammam outlines the moral rigor and contemplation of the believer. On hearing it, Hammam died of immense awe."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat3Id,
                questionText = "What is the historical subject matter of the 'Shiqshiqiyyah' sermon?",
                optionA = "Imam Ali's detailed rules of agricultural taxes",
                optionB = "Imam Ali's explanation of the early Caliphate period and why he chose patience to avoid fitnah (discord)",
                optionC = "A cosmic explanation of the creation of angels",
                optionD = "Praising the companions of Karbala",
                correctOption = 1,
                explanation = "In Sermon 3 (Shiqshiqiyyah), Imam Ali reviews the trials of the leadership succession and his choices to save Islam from self-destruction."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat3Id,
                questionText = "Complete Imam Ali's (A) famous wisdom statement: 'The real value of every human being is what...'",
                optionA = "wealth they accumulated",
                optionB = "they excel in doing and knowing",
                optionC = "tribe they descend from",
                optionD = "influence they hold over others",
                correctOption = 1,
                explanation = "Imam Ali said: 'The worth of a man is according to his virtue/excellence (what he excels in).'"
            ))

            // Seed Questions for Category 4: Jurisprudence & Theology
            quizDao.insertQuestion(Question(
                categoryId = cat4Id,
                questionText = "What are the five core pillars comprising Usul al-Din (Roots of Shia Religion)?",
                optionA = "Tawhid, Adalah, Nubuwwah, Imamah, Ma'ad",
                optionB = "Salat, Sawm, Hajj, Zakat, Khums",
                optionC = "Jihad, Amr bil Ma'ruf, Nahi anil Munkar, Tawalla, Tabarra",
                optionD = "Taqwa, Sidq, Sabr, Shukur, Tawakkul",
                correctOption = 0,
                explanation = "Usul al-Din contains core beliefs: Tawhid (Monotheism), Adalah (Justice), Nubuwwah (Prophethood), Imamah (Imamate), and Ma'ad (Day of Judgment)."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat4Id,
                questionText = "In Shia jurisprudence, what does 'Khums' represent?",
                optionA = "An optional 10% mosque donation",
                optionB = "A 20% annual flat tax on surplus income paid to Mujtahideene to fund schools, seminaries, and orphan relief",
                optionC = "Special grain tax on Eid ul-Fitr",
                optionD = "The five-times congregational prayer",
                correctOption = 1,
                explanation = "Khums (one-fifth) is an obligatory religious tax based on Surah al-Anfal (8:41) on surplus annual savings, divided between Sehm-e-Imam and Sehm-e-Sadat."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat4Id,
                questionText = "What is the central Shia stance of Imam Ja'far al-Sadiq (A) regarding the extreme ideas of absolute Predestination (Jabr) and absolute Free Will (Tafweed)?",
                optionA = "Compulsion (Jabr) is the only true reality",
                optionB = "Absolute Free Will (Tafweed) is the only fact",
                optionC = "There is neither absolute compulsion nor absolute free will, but a matter between the two extremes (Amrun Bayn al-Amrayn)",
                optionD = "Humanity has no intelligence to determine which is which",
                correctOption = 2,
                explanation = "The Ja'fari model rejects fatalistic predestination and chaotic free will, preaching that God has granted active parameters of choice while retaining sovereign guidance."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat4Id,
                questionText = "What are Furu' al-Din (Branches of Religion) pertaining to practical Islamic obedience?",
                optionA = "Belief in the 12 Imams and Resurrection only",
                optionB = "Ten practical actions including Salat, Sawm, Khums, Zakat, Hajj, Jihad, Amr bil Ma'ruf, Nahi anil Munkar, Tawalla, and Tabarra",
                optionC = "Daily recitations of Quranic Surahs",
                optionD = "The rules of scientific calculations",
                correctOption = 1,
                explanation = "Furu' al-Din consist of ten branches of ritual practice and social ethics required of the Muslim."
            ))

            quizDao.insertQuestion(Question(
                categoryId = cat4Id,
                questionText = "Who is a 'Marja' al-Taqlid' in the Shia community?",
                optionA = "A local administrator of endowments",
                optionB = "A highly qualified Islamic jurist (Mujtahid) who issues formal legal decisions (Fatwas) whom laypeople emulate for daily duties",
                optionC = "The historical biographer of the Imams",
                optionD = "A reciter of elegies (latmiyah) in Muharram",
                correctOption = 1,
                explanation = "A Marja' is a premier living Mujtahid whose decades of pious research authorize them to provide clear practical guidance to emulators."
            ))

            // Seed Initial User Profile
            quizDao.saveProfile(UserProfile(
                id = 1,
                name = "Ahlul Bayt Lover",
                title = "Learner (Mubtadi)",
                avatarSeed = "avatar_1",
                favoriteCategory = "To be tested",
                xp = 0
            ))
        }
    }
}
