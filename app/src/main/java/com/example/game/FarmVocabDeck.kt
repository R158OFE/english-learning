package com.example.game

data class RpgVocabEntry(
    val id: String,
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val definitionEn: String,
    val meaningVi: String,
    val exampleEn: String,
    val exampleVi: String,
    val level: String,
    val topic: String
)

data class VocabReviewProgress(
    val seenCount: Int = 0,
    val intervalMs: Long = 0L,
    val nextReviewAt: Long = 0L
)

object FarmVocabDeck {
    val entries: List<RpgVocabEntry> = listOf(
        // Technology
        RpgVocabEntry("v_tech_1", "bandwidth", "/ˈbænd.wɪdθ/", "n.",
            "The capacity of a network connection to transfer data.",
            "băng thông mạng", "High bandwidth makes video calls smooth.", "Băng thông cao giúp gọi video mượt mà hơn.", "B2", "Technology"),
        RpgVocabEntry("v_tech_2", "latency", "/ˈleɪ.tən.si/", "n.",
            "The delay before data transfer begins after an instruction.",
            "độ trễ tín hiệu", "Low latency is essential for mobile games.", "Độ trễ thấp rất thiết yếu cho các trò chơi di động.", "C1", "Technology"),
        RpgVocabEntry("v_tech_3", "encryption", "/ɪnˈkrɪp.ʃən/", "n.",
            "Converting information into code to prevent unauthorized access.",
            "mã hóa dữ liệu", "Messaging apps use encryption to protect chats.", "Ứng dụng nhắn tin sử dụng mã hóa để bảo vệ các cuộc trò chuyện.", "B2", "Technology"),
        // Programming
        RpgVocabEntry("v_prog_1", "algorithm", "/ˈæl.ɡə.rɪ.ðəm/", "n.",
            "A step-by-step set of rules to solve a problem.",
            "thuật toán", "Alex improved the pathfinding algorithm for NPCs.", "Alex đã cải thiện thuật toán tìm đường cho các nhân vật NPC.", "B2", "Programming"),
        RpgVocabEntry("v_prog_2", "refactor", "/ˌriːˈfæk.tər/", "v.",
            "To restructure existing code without changing its behavior.",
            "tái cấu trúc mã nguồn", "We should refactor this function so it is easier to read.", "Chúng ta nên tái cấu trúc hàm này để dễ đọc hơn.", "B2", "Programming"),
        RpgVocabEntry("v_prog_3", "debug", "/ˌdiːˈbʌɡ/", "v.",
            "To identify and remove errors from computer software.",
            "gỡ lỗi chương trình", "I spent ten minutes trying to debug the loop.", "Tôi đã mất mười phút cố gắng gỡ lỗi vòng lặp.", "B1", "Programming"),
        // Artificial Intelligence
        RpgVocabEntry("v_ai_1", "inference", "/ˈɪn.fər.əns/", "n.",
            "Generating predictions from a trained AI model.",
            "suy luận từ mô hình AI", "On-device inference works even without internet.", "Quá trình suy luận trên thiết bị hoạt động ngay cả khi không có internet.", "C1", "Artificial Intelligence"),
        RpgVocabEntry("v_ai_2", "hallucination", "/həˌluː.sɪˈneɪ.ʃən/", "n.",
            "When an AI outputs confident but factually false information.",
            "ảo giác AI (bịa thông tin)", "Always verify sources to catch model hallucinations.", "Luôn kiểm tra nguồn tin để phát hiện ảo giác của mô hình.", "C1", "Artificial Intelligence"),
        RpgVocabEntry("v_ai_3", "prompt", "/prɒmpt/", "n.",
            "An instruction or question given to an AI system.",
            "câu lệnh gợi ý (prompt)", "A clear prompt usually produces a better answer.", "Một câu lệnh rõ ràng thường mang lại câu trả lời tốt hơn.", "B1", "Artificial Intelligence"),
        // Science
        RpgVocabEntry("v_sci_1", "hypothesis", "/haɪˈpɒθ.ə.sɪs/", "n.",
            "A testable explanation proposed before an experiment.",
            "giả thuyết khoa học", "Luna tested her hypothesis inside the laboratory.", "Luna đã kiểm tra giả thuyết của cô ấy bên trong phòng thí nghiệm.", "B2", "Science"),
        RpgVocabEntry("v_sci_2", "catalyst", "/ˈkæt.əl.ɪst/", "n.",
            "A substance or event that speeds up a change.",
            "chất xúc tác / động lực", "Sunlight acts as a catalyst for plant growth.", "Ánh sáng mặt trời đóng vai trò là chất xúc tác cho cây phát triển.", "C1", "Science"),
        // Physics
        RpgVocabEntry("v_phy_1", "momentum", "/məˈmen.təm/", "n.",
            "The quantity of motion of a moving body.",
            "động lượng / đà tiến", "Keep your daily learning momentum going.", "Hãy giữ vững đà học tập mỗi ngày của bạn.", "B2", "Physics"),
        RpgVocabEntry("v_phy_2", "friction", "/ˈfrɪk.ʃən/", "n.",
            "Resistance encountered when one surface slides over another.",
            "ma sát", "Good design reduces friction in user flows.", "Thiết kế tốt giúp giảm ma sát trong luồng trải nghiệm của người dùng.", "B2", "Physics"),
        // Chemistry
        RpgVocabEntry("v_chem_1", "molecule", "/ˈmɒl.ɪ.kjuːl/", "n.",
            "A group of atoms bonded together.",
            "phân tử", "Each water molecule contains hydrogen and oxygen.", "Mỗi phân tử nước chứa hydro và oxy.", "B1", "Chemistry"),
        RpgVocabEntry("v_chem_2", "equilibrium", "/ˌiː.kwɪˈlɪb.ri.əm/", "n.",
            "A state where opposing forces or reactions are balanced.",
            "trạng thái cân bằng", "A healthy ecosystem stays in equilibrium.", "Một hệ sinh thái lành mạnh duy trì trạng thái cân bằng.", "C1", "Chemistry"),
        // Biology
        RpgVocabEntry("v_bio_1", "photosynthesis", "/ˌfəʊ.təʊˈsɪn.θə.sɪs/", "n.",
            "The process plants use to turn sunlight into energy.",
            "quang hợp", "Green leaves perform photosynthesis every sunny day.", "Lá xanh thực hiện quang hợp vào mọi ngày nắng.", "B2", "Biology"),
        RpgVocabEntry("v_bio_2", "ecosystem", "/ˈiː.kəʊˌsɪs.təm/", "n.",
            "A community of living things interacting with their environment.",
            "hệ sinh thái", "Ponds, trees, and insects form a cozy ecosystem.", "Ao hồ, cây cối và côn trùng tạo thành một hệ sinh thái ấm cúng.", "B1", "Biology"),
        // Psychology
        RpgVocabEntry("v_psy_1", "resilience", "/rɪˈzɪl.jəns/", "n.",
            "The ability to recover quickly from difficulties.",
            "khả năng phục hồi / kiên cường", "Noah helps villagers build emotional resilience.", "Noah giúp dân làng xây dựng khả năng kiên cường trong cảm xúc.", "B2", "Psychology"),
        RpgVocabEntry("v_psy_2", "cognitive", "/ˈkɒɡ.nə.tɪv/", "adj.",
            "Related to mental processes like thinking and memory.",
            "thuộc về nhận thức", "Spaced repetition boosts cognitive retention.", "Việc lặp lại ngắt quãng giúp tăng cường khả năng ghi nhớ nhận thức.", "C1", "Psychology"),
        RpgVocabEntry("v_psy_3", "empathy", "/ˈem.pə.θi/", "n.",
            "The ability to understand and share another person's feelings.",
            "sự đồng cảm", "Good friends listen with genuine empathy.", "Những người bạn tốt luôn lắng nghe bằng sự đồng cảm chân thành.", "B2", "Psychology"),
        // Communication
        RpgVocabEntry("v_com_1", "articulate", "/ɑːˈtɪk.jʊ.lət/", "v.",
            "To express an idea clearly and effectively.",
            "diễn đạt rõ ràng", "Practice daily to articulate your thoughts smoothly.", "Hãy luyện tập mỗi ngày để diễn đạt suy nghĩ của bạn thật trôi chảy.", "C1", "Communication"),
        RpgVocabEntry("v_com_2", "paraphrase", "/ˈpær.ə.freɪz/", "v.",
            "To restate something in your own words.",
            "diễn giải lại bằng từ khác", "Try to paraphrase the sentence instead of memorizing it.", "Hãy thử diễn giải câu đó bằng lời của bạn thay vì học thuộc lòng.", "B2", "Communication"),
        // Philosophy
        RpgVocabEntry("v_phi_1", "perspective", "/pəˈspek.tɪv/", "n.",
            "A particular attitude toward or way of seeing something.",
            "góc nhìn / quan điểm", "Reading stories widens your perspective on life.", "Đọc truyện giúp mở rộng góc nhìn của bạn về cuộc sống.", "B2", "Philosophy"),
        RpgVocabEntry("v_phi_2", "paradox", "/ˈpær.ə.dɒks/", "n.",
            "A statement that seems contradictory yet may be true.",
            "nghịch lý", "Resting helps you work faster—a useful paradox.", "Nghỉ ngơi giúp bạn làm việc nhanh hơn — một nghịch lý hữu ích.", "C1", "Philosophy"),
        // Business
        RpgVocabEntry("v_bus_1", "revenue", "/ˈrev.ən.juː/", "n.",
            "Total income generated from selling goods or services.",
            "doanh thu", "Selling baked bread doubled Oliver's daily revenue.", "Việc bán bánh mì nướng đã nhân đôi doanh thu hằng ngày của Oliver.", "B2", "Business"),
        RpgVocabEntry("v_bus_2", "negotiate", "/nɪˈɡəʊ.ʃi.eɪt/", "v.",
            "To discuss terms in order to reach an agreement.",
            "đàm phán / thương lượng", "Merchants negotiate fair prices for fresh wheat.", "Các thương nhân đàm phán mức giá công bằng cho lúa mì tươi.", "B2", "Business"),
        // Economics
        RpgVocabEntry("v_eco_1", "scarcity", "/ˈskeə.sə.ti/", "n.",
            "The state of being in short supply.",
            "sự khan hiếm", "Water scarcity makes irrigation very valuable.", "Sự khan hiếm nước làm cho việc tưới tiêu trở nên vô cùng quý giá.", "C1", "Economics"),
        RpgVocabEntry("v_eco_2", "inflation", "/ɪnˈfleɪ.ʃən/", "n.",
            "A general rise in prices over time.",
            "lạm phát", "Rising inflation affects everyday grocery costs.", "Lạm phát tăng cao ảnh hưởng đến chi phí mua sắm tạp hóa hằng ngày.", "B2", "Economics"),
        // Marketing
        RpgVocabEntry("v_mkt_1", "retention", "/rɪˈten.ʃən/", "n.",
            "Keeping existing customers or learners engaged over time.",
            "tỷ lệ giữ chân", "Fun habits improve long-term learner retention.", "Những thói quen thú vị giúp cải thiện tỷ lệ giữ chân người học lâu dài.", "B2", "Marketing"),
        RpgVocabEntry("v_mkt_2", "authentic", "/ɔːˈθen.tɪk/", "adj.",
            "Genuine, real, and true to origin.",
            "chân thực / đúng bản chất", "People trust authentic stories more than ads.", "Mọi người tin tưởng những câu chuyện chân thực hơn là quảng cáo.", "B2", "Marketing"),
        // History
        RpgVocabEntry("v_his_1", "heritage", "/ˈher.ɪ.tɪdʒ/", "n.",
            "Traditions, buildings, and values passed from past generations.",
            "di sản văn hóa", "Emma protects ancient books to preserve heritage.", "Emma bảo vệ những cuốn sách cổ để gìn giữ di sản.", "B2", "History"),
        RpgVocabEntry("v_his_2", "milestone", "/ˈmaɪl.stəʊn/", "n.",
            "An important turning point or achievement in history or life.",
            "cột mốc quan trọng", "Expanding your farm is a big milestone.", "Mở rộng nông trại của bạn là một cột mốc lớn.", "B1", "History"),
        // Culture
        RpgVocabEntry("v_cul_1", "hospitality", "/ˌhɒs.pɪˈtæl.ə.ti/", "n.",
            "Friendly and generous reception of guests.",
            "lòng hiếu khách", "Small villages are famous for warm hospitality.", "Các ngôi làng nhỏ nổi tiếng với lòng hiếu khách nồng hậu.", "B2", "Culture"),
        RpgVocabEntry("v_cul_2", "custom", "/ˈkʌs.təm/", "n.",
            "A traditional way of behaving in a society.",
            "phong tục tập quán", "Sharing harvest tea is a beloved local custom.", "Chia sẻ trà thu hoạch là một phong tục địa phương được yêu mến.", "B1", "Culture"),
        // Travel
        RpgVocabEntry("v_trv_1", "itinerary", "/aɪˈtɪn.ər.ər.i/", "n.",
            "A planned route or schedule for a journey.",
            "lịch trình du lịch", "We sketched a relaxed three-day travel itinerary.", "Chúng tôi đã phác thảo một lịch trình du lịch ba ngày thư thái.", "B2", "Travel"),
        RpgVocabEntry("v_trv_2", "scenic", "/ˈsiː.nɪk/", "adj.",
            "Providing impressive natural views.",
            "đẹp hữu tình / thơ mộng", "Let's take the scenic bridge over the river.", "Hãy đi qua cây cầu thơ mộng bắc ngang sông nhé.", "B1", "Travel"),
        // Daily Life
        RpgVocabEntry("v_day_1", "routine", "/ruːˈtiːn/", "n.",
            "A regular sequence of actions followed daily.",
            "thói quen sinh hoạt", "Watering crops is my peaceful morning routine.", "Tưới nước cho cây là thói quen buổi sáng yên bình của tôi.", "A2", "Daily life"),
        RpgVocabEntry("v_day_2", "harvest", "/ˈhɑː.vɪst/", "v.",
            "To gather mature crops from the fields.",
            "thu hoạch mùa màng", "It is time to harvest the golden wheat.", "Đã đến lúc thu hoạch lúa mì vàng.", "A2", "Daily life"),
        RpgVocabEntry("v_day_3", "cozy", "/ˈkəʊ.zi/", "adj.",
            "Warm, comfortable, and relaxing.",
            "ấm cúng / dễ chịu", "Mia's restaurant feels cozy on rainy evenings.", "Nhà hàng của Mia mang lại cảm giác ấm cúng vào những buổi tối mưa.", "A2", "Daily life"),
        // Entertainment
        RpgVocabEntry("v_ent_1", "soundtrack", "/ˈsaʊnd.træk/", "n.",
            "The musical recording accompanying a film or game.",
            "nhạc nền / nhạc phim", "A gentle soundtrack makes farming feel calm.", "Một bản nhạc nền nhẹ nhàng làm cho việc làm nông trở nên thư thái.", "B1", "Entertainment"),
        RpgVocabEntry("v_ent_2", "narrative", "/ˈnær.ə.tɪv/", "n.",
            "A spoken or written account of connected events; a story.",
            "cốt truyện / lời kể", "Each NPC adds charm to the village narrative.", "Mỗi nhân vật NPC làm tăng thêm nét quyến rũ cho cốt truyện của làng.", "B2", "Entertainment"),
        // Academic English
        RpgVocabEntry("v_aca_1", "coherent", "/kəʊˈhɪə.rənt/", "adj.",
            "Logical, clear, and well organized.",
            "mạch lạc / chặt chẽ", "Write a coherent paragraph with clear examples.", "Hãy viết một đoạn văn mạch lạc với các ví dụ rõ ràng.", "B2", "Academic English"),
        RpgVocabEntry("v_aca_2", "evaluate", "/ɪˈvæl.ju.eɪt/", "v.",
            "To judge the quality, value, or accuracy of something.",
            "đánh giá / nhận định", "Always evaluate your evidence before concluding.", "Luôn đánh giá bằng chứng của bạn trước khi đưa ra kết luận.", "B2", "Academic English"),
        RpgVocabEntry("v_aca_3", "significant", "/sɪɡˈnɪf.ɪ.kənt/", "adj.",
            "Large or important enough to have an effect.",
            "đáng kể / có ý nghĩa", "Daily speaking builds significant confidence.", "Việc luyện nói hằng ngày tạo dựng sự tự tin đáng kể.", "B1", "Academic English")
    )

    fun pickNextWord(
        progressMap: Map<String, VocabReviewProgress>,
        recentIds: List<String>,
        nowMs: Long
    ): RpgVocabEntry {
        // 1. Due for spaced repetition review (seen before & nextReviewAt <= nowMs)
        val dueReviews = entries.filter { e ->
            val p = progressMap[e.id]
            p != null && p.seenCount > 0 && p.nextReviewAt <= nowMs && e.id !in recentIds.takeLast(6)
        }
        if (dueReviews.isNotEmpty() && recentIds.size % 3 == 2) {
            return dueReviews.minByOrNull { progressMap[it.id]?.nextReviewAt ?: 0L }!!
        }

        // 2. Unseen word first (never spam-repeating)
        val unseen = entries.filter { progressMap[it.id] == null || progressMap[it.id]!!.seenCount == 0 }
        if (unseen.isNotEmpty()) {
            return unseen.random()
        }

        // 3. Fallback to oldest seen not in recent window
        val nonRecent = entries.filter { it.id !in recentIds.takeLast(8) }
        return (nonRecent.ifEmpty { entries }).minByOrNull { progressMap[it.id]?.nextReviewAt ?: 0L }!!
    }

    fun advanceSrs(prev: VocabReviewProgress?, nowMs: Long): VocabReviewProgress {
        val count = (prev?.seenCount ?: 0) + 1
        val nextIntervalMs = when (count) {
            1 -> 3 * 60_000L          // 3 min
            2 -> 15 * 60_000L         // 15 min
            3 -> 2 * 3600_000L        // 2 hrs
            else -> 24 * 3600_000L    // 1 day
        }
        return VocabReviewProgress(
            seenCount = count,
            intervalMs = nextIntervalMs,
            nextReviewAt = nowMs + nextIntervalMs
        )
    }
}
