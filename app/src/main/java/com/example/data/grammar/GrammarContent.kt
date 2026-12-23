package com.example.data.grammar

data class GrammarExample(
    val en: String,
    val vi: String
)

data class GrammarComparisonRow(
    val aspect: String,
    val current: String,
    val other: String
)

data class GrammarExercise(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationVi: String
)

data class GrammarLesson(
    val id: String,
    val number: Int,
    val level: String,
    val title: String,
    val subtitle: String,
    val essenceVi: String,
    val meaningVi: String,
    val formulaAffirmative: String,
    val formulaNegative: String,
    val formulaQuestion: String,
    val whyUseVi: String,
    val usageRulesVi: List<String>,
    val examples: List<GrammarExample>,
    val compareWithTitle: String,
    val comparisonRows: List<GrammarComparisonRow>,
    val exercises: List<GrammarExercise>
)

object GrammarRepository {
    val lessons: List<GrammarLesson> = listOf(
        GrammarLesson(
            id = "present_simple",
            number = 1,
            level = "A1",
            title = "Present Simple",
            subtitle = "Thì hiện tại đơn",
            essenceVi = "Diễn tả những sự thật ổn định, lặp lại theo chu kỳ hoặc luôn đúng ở hiện tại — không nhất thiết đang xảy ra ngay lúc nói.",
            meaningVi = "Nói về thói quen, lịch trình cố định, sở thích lâu dài và quy luật tự nhiên.",
            formulaAffirmative = "S + V(s/es) + O  |  S + am/is/are + N/Adj",
            formulaNegative = "S + do/does + not + V(nguyên thể)",
            formulaQuestion = "Do/Does + S + V(nguyên thể)?",
            whyUseVi = "Người nghe cần biết đây là đặc điểm/thói quen bền vững chứ không phải hành động tạm thời ngay tại giây phút hiện tại.",
            usageRulesVi = listOf(
                "Thêm -s/-es với chủ ngữ He, She, It (goes, watches, studies).",
                "Dùng với trạng từ tần suất: always, usually, often, sometimes, never.",
                "Dùng cho lịch tàu xe, giờ mở cửa cố định dù mang nghĩa tương lai (The train leaves at 7 AM)."
            ),
            examples = listOf(
                GrammarExample("Maya walks to the local market every Sunday.", "Mỗi Chủ nhật, Maya đi bộ ra khu chợ địa phương."),
                GrammarExample("Water boils at 100 degrees Celsius.", "Nước sôi ở 100 độ C."),
                GrammarExample("He doesn't drink coffee at night.", "Anh ấy không uống cà phê vào buổi tối.")
            ),
            compareWithTitle = "Present Simple vs Present Continuous",
            comparisonRows = listOf(
                GrammarComparisonRow("Bản chất", "Ổn định, lặp lại, lâu dài", "Tạm thời, đang diễn ra"),
                GrammarComparisonRow("Dấu hiệu", "every day, usually, always", "now, right now, at the moment"),
                GrammarComparisonRow("Ví dụ", "I work from home.", "I am working on a report now.")
            ),
            exercises = listOf(
                GrammarExercise(
                    question = "My brother _____ to English podcasts every morning.",
                    options = listOf("listen", "listens", "is listening", "listened"),
                    correctIndex = 1,
                    explanationVi = "Vì 'every morning' chỉ thói quen lặp lại và chủ ngữ 'My brother' là ngôi thứ 3 số ít nên thêm -s -> listens."
                ),
                GrammarExercise(
                    question = "_____ your parents live in Da Nang?",
                    options = listOf("Does", "Are", "Do", "Is"),
                    correctIndex = 2,
                    explanationVi = "'your parents' là số nhiều, động từ thường 'live' nên mượn trợ động từ 'Do'."
                )
            )
        ),
        GrammarLesson(
            id = "past_continuous",
            number = 2,
            level = "A2",
            title = "Past Continuous",
            subtitle = "Thì quá khứ tiếp diễn",
            essenceVi = "Chụp lại 'khoảnh khắc đang chuyển động' tại một thời điểm cụ thể trong quá khứ.",
            meaningVi = "Cho biết một hành động đang diễn ra dang dở khi một mốc thời gian hoặc sự việc khác xen vào.",
            formulaAffirmative = "S + was/were + V-ing",
            formulaNegative = "S + was/were + not + V-ing",
            formulaQuestion = "Was/Were + S + V-ing?",
            whyUseVi = "Giúp tạo bối cảnh sinh động cho câu chuyện: hành động nền dùng quá khứ tiếp diễn, hành động cắt ngang dùng quá khứ đơn.",
            usageRulesVi = listOf(
                "I/He/She/It + was; You/We/They + were.",
                "Kết hợp với 'while' cho hai hành động diễn ra song song.",
                "Kết hợp với 'when' khi một hành động ngắn cắt ngang."
            ),
            examples = listOf(
                GrammarExample("I was reading when the phone rang.", "Tôi đang đọc sách thì điện thoại reo."),
                GrammarExample("At 8 PM yesterday, we were having dinner.", "Lúc 8 giờ tối qua, chúng tôi đang ăn tối."),
                GrammarExample("They were talking while the rain was falling.", "Họ đang trò chuyện trong lúc trời đang mưa.")
            ),
            compareWithTitle = "Past Continuous vs Past Simple",
            comparisonRows = listOf(
                GrammarComparisonRow("Góc nhìn", "Đang diễn ra (nền)", "Đã hoàn tất (sự kiện chính)"),
                GrammarComparisonRow("Trong câu ghép", "While I was cooking...", "...when the guests arrived."),
                GrammarComparisonRow("Độ dài", "Thường kéo dài hơn", "Thường ngắn, dứt điểm")
            ),
            exercises = listOf(
                GrammarExercise(
                    question = "She _____ dinner when the lights went out.",
                    options = listOf("cooked", "was cooking", "is cooking", "cooks"),
                    correctIndex = 1,
                    explanationVi = "Hành động 'đang nấu ăn' là nền kéo dài trong quá khứ bị hành động 'mất điện' cắt ngang -> was cooking."
                ),
                GrammarExercise(
                    question = "What _____ you doing at 9 o'clock last night?",
                    options = listOf("was", "did", "were", "are"),
                    correctIndex = 2,
                    explanationVi = "Chủ ngữ 'you' đi với 'were' trong thì quá khứ tiếp diễn."
                )
            )
        ),
        GrammarLesson(
            id = "present_perfect",
            number = 3,
            level = "B1",
            title = "Present Perfect",
            subtitle = "Thì hiện tại hoàn thành",
            essenceVi = "Cầu nối giữa quá khứ và hiện tại: sự việc bắt nguồn từ quá khứ nhưng kết quả hoặc kinh nghiệm vẫn còn giá trị ngay bây giờ.",
            meaningVi = "Diễn tả trải nghiệm, thành tựu, hành động vừa mới xảy ra hoặc kéo dài từ trước đến nay.",
            formulaAffirmative = "S + have/has + V3/ed",
            formulaNegative = "S + haven't/hasn't + V3/ed",
            formulaQuestion = "Have/Has + S + V3/ed?",
            whyUseVi = "Khi bạn không quan tâm 'chính xác khi nào' mà chỉ quan tâm 'việc đó đã ảnh hưởng tới hiện tại thế nào'.",
            usageRulesVi = listOf(
                "Dùng với since + mốc thời gian (since 2022) và for + khoảng thời gian (for 3 years).",
                "Dùng với just, already, yet (câu phủ định/nghi vấn), ever, never.",
                "KHÔNG dùng với mốc thời gian quá khứ đã đóng (yesterday, last year, in 2020)."
            ),
            examples = listOf(
                GrammarExample("I have saved 50 new words this week.", "Tuần này tôi đã lưu được 50 từ mới."),
                GrammarExample("Have you ever visited Hoi An?", "Bạn đã từng ghé thăm Hội An chưa?"),
                GrammarExample("She has lived here since 2021.", "Cô ấy đã sống ở đây từ năm 2021.")
            ),
            compareWithTitle = "Present Perfect vs Past Simple",
            comparisonRows = listOf(
                GrammarComparisonRow("Thời gian", "Không xác định / còn liên hệ hiện tại", "Đã đóng kín trong quá khứ"),
                GrammarComparisonRow("Từ khóa", "already, yet, since, for, ever", "yesterday, ago, last week"),
                GrammarComparisonRow("Ví dụ", "I have lost my key. (giờ chưa thấy)", "I lost my key yesterday.")
            ),
            exercises = listOf(
                GrammarExercise(
                    question = "We _____ in this neighborhood for five years.",
                    options = listOf("lived", "live", "have lived", "are living"),
                    correctIndex = 2,
                    explanationVi = "'for five years' kéo dài từ quá khứ đến hiện tại -> dùng Hiện tại hoàn thành 'have lived'."
                ),
                GrammarExercise(
                    question = "He hasn't finished his essay _____.",
                    options = listOf("already", "yet", "just", "since"),
                    correctIndex = 1,
                    explanationVi = "Trong câu phủ định cuối câu, dùng 'yet' với nghĩa 'chưa'."
                )
            )
        ),
        GrammarLesson(
            id = "modals_deduction",
            number = 4,
            level = "B1",
            title = "Modal Verbs",
            subtitle = "Động từ khuyết thiếu (should / must / might)",
            essenceVi = "Thể hiện thái độ và mức độ chắc chắn của người nói: khuyên nhủ, bắt buộc, hay phỏng đoán.",
            meaningVi = "Nói về nghĩa vụ, lời khuyên, sự cho phép hoặc khả năng xảy ra.",
            formulaAffirmative = "S + modal + V(nguyên thể)",
            formulaNegative = "S + modal + not + V(nguyên thể)",
            formulaQuestion = "Modal + S + V(nguyên thể)?",
            whyUseVi = "Thay đổi sắc thái lịch sự và mức độ chắc chắn chỉ bằng một từ nhỏ mà không cần chia động từ theo ngôi.",
            usageRulesVi = listOf(
                "Sau modal luôn là động từ nguyên thể không 'to'.",
                "must (bắt buộc chủ quan / suy luận chắc chắn) vs have to (quy định bên ngoài).",
                "mustn't = cấm đoán; don't have to = không cần thiết phải làm."
            ),
            examples = listOf(
                GrammarExample("You should review your notes before bed.", "Bạn nên ôn lại ghi chú trước khi đi ngủ."),
                GrammarExample("She must be tired after the long trip.", "Cô ấy hẳn là mệt sau chuyến đi dài."),
                GrammarExample("You don't have to bring food.", "Bạn không cần phải mang đồ ăn đâu.")
            ),
            compareWithTitle = "mustn't vs don't have to",
            comparisonRows = listOf(
                GrammarComparisonRow("Ý nghĩa", "Cấm làm (nguy hiểm/sai quy định)", "Không bắt buộc (làm cũng được)"),
                GrammarComparisonRow("Ví dụ", "You mustn't park here.", "You don't have to wait for me.")
            ),
            exercises = listOf(
                GrammarExercise(
                    question = "It's a free event, so you _____ buy a ticket.",
                    options = listOf("mustn't", "don't have to", "can't", "shouldn't"),
                    correctIndex = 1,
                    explanationVi = "Sự kiện miễn phí nghĩa là 'không bắt buộc phải mua vé' -> don't have to."
                )
            )
        ),
        GrammarLesson(
            id = "conditionals",
            number = 5,
            level = "B2",
            title = "Conditionals (0–3)",
            subtitle = "Câu điều kiện loại 0, 1, 2 và 3",
            essenceVi = "Xây dựng quan hệ 'nếu có điều kiện X thì kết quả Y sẽ/đã xảy ra' với mức độ có thật giảm dần.",
            meaningVi = "Nói về quy luật (0), khả năng thật ở tương lai (1), giả định không thật ở hiện tại (2), và hối tiếc quá khứ (3).",
            formulaAffirmative = "Loại 1: If + S + V(htđ), S + will + V  |  Loại 2: If + S + V2/were, S + would + V",
            formulaNegative = "Loại 3: If + S + had + V3, S + would have + V3",
            formulaQuestion = "What would you do if + S + V2/were...?",
            whyUseVi = "Phân biệt rõ người nói đang dự đoán điều có thật hay đang tưởng tượng/tiếc nuối.",
            usageRulesVi = listOf(
                "Loại 2: dùng 'were' cho mọi ngôi trong văn phong chuẩn (If I were you...).",
                "Nếu mệnh đề 'If' đứng sau thì không cần dấu phẩy.",
                "Mixed conditional: If I had studied medicine (quá khứ), I would be a doctor now (hiện tại)."
            ),
            examples = listOf(
                GrammarExample("If I practice every day, my speaking will improve.", "Nếu tôi luyện tập mỗi ngày, kỹ năng nói sẽ tiến bộ."),
                GrammarExample("If I had more time, I would learn Japanese.", "Nếu tôi có thêm thời gian, tôi sẽ học tiếng Nhật."),
                GrammarExample("If she had left earlier, she wouldn't have missed the bus.", "Nếu cô ấy đi sớm hơn, cô ấy đã không lỡ xe buýt.")
            ),
            compareWithTitle = "Loại 1 vs Loại 2",
            comparisonRows = listOf(
                GrammarComparisonRow("Tính thực tế", "Hoàn toàn có thể xảy ra", "Ít khả năng / trái thực tế hiện tại"),
                GrammarComparisonRow("Động từ", "will + V", "would + V")
            ),
            exercises = listOf(
                GrammarExercise(
                    question = "If I _____ you, I would accept that job offer.",
                    options = listOf("am", "was", "were", "had been"),
                    correctIndex = 2,
                    explanationVi = "Câu điều kiện loại 2 đưa ra lời khuyên giả định trái với thực tế hiện tại -> dùng 'were'."
                )
            )
        ),
        GrammarLesson(
            id = "relative_clauses",
            number = 6,
            level = "B2",
            title = "Relative Clauses",
            subtitle = "Mệnh đề quan hệ (Defining & Non-defining)",
            essenceVi = "Gắn thêm một mảnh thông tin mô tả trực tiếp vào danh từ để câu gọn, mạch lạc và tránh lặp lại.",
            meaningVi = "Xác định rõ người/vật đang nói tới hoặc bổ sung thêm thông tin bên lề.",
            formulaAffirmative = "N + who/which/that/whose/where + mệnh đề",
            formulaNegative = "Non-defining: N, who/which + mệnh đề, ...",
            formulaQuestion = "Có thể bỏ who/which/that khi làm tân ngữ trong mệnh đề xác định.",
            whyUseVi = "Nâng cấp câu văn từ câu đơn rời rạc lên câu phức tự nhiên chuẩn B2–C1.",
            usageRulesVi = listOf(
                "who (người), which (vật), whose (sở hữu), where (nơi chốn).",
                "KHÔNG dùng 'that' sau dấu phẩy trong mệnh đề không xác định.",
                "Mệnh đề rút gọn: V-ing (chủ động), V3/ed (bị động)."
            ),
            examples = listOf(
                GrammarExample("The book that you lent me was fascinating.", "Cuốn sách bạn cho tôi mượn rất cuốn hút."),
                GrammarExample("Baker Tom, who owns the village bakery, wakes up at 4 AM.", "Bác thợ bánh Tom, người sở hữu tiệm bánh làng, dậy lúc 4 giờ sáng.")
            ),
            compareWithTitle = "Defining vs Non-defining",
            comparisonRows = listOf(
                GrammarComparisonRow("Dấu phẩy", "Không có dấu phẩy", "Có dấu phẩy ngăn cách"),
                GrammarComparisonRow("Dùng 'that'", "Được phép", "Tuyệt đối KHÔNG dùng")
            ),
            exercises = listOf(
                GrammarExercise(
                    question = "My laptop, _____ I bought last month, is already slow.",
                    options = listOf("that", "which", "who", "whose"),
                    correctIndex = 1,
                    explanationVi = "Sau dấu phẩy (mệnh đề không xác định) chỉ vật không được dùng 'that' -> dùng 'which'."
                )
            )
        ),
        GrammarLesson(
            id = "passive_voice",
            number = 7,
            level = "B2",
            title = "Passive Voice",
            subtitle = "Câu bị động nâng cao",
            essenceVi = "Đổi trọng tâm câu từ 'ai làm' sang 'cái gì bị/được tác động' hoặc kết quả công việc.",
            meaningVi = "Rất phổ biến trong báo chí, bài viết học thuật (Writing) và hướng dẫn kỹ thuật.",
            formulaAffirmative = "S + be (chia theo thì) + V3/ed (+ by O)",
            formulaNegative = "S + be + not + V3/ed",
            formulaQuestion = "Be + S + V3/ed?",
            whyUseVi = "Khi tác nhân không rõ, không quan trọng, hoặc bạn muốn giữ văn phong khách quan trang trọng.",
            usageRulesVi = listOf(
                "Bị động kép: It is believed that... / S is thought to + V.",
                "Thể sai khiến: have/get + something + done (V3/ed)."
            ),
            examples = listOf(
                GrammarExample("Fresh bread is baked every morning.", "Bánh mì tươi được nướng vào mỗi buổi sáng."),
                GrammarExample("The new bridge will be completed next year.", "Cây cầu mới sẽ được hoàn thành vào năm sau.")
            ),
            compareWithTitle = "Active vs Passive",
            comparisonRows = listOf(
                GrammarComparisonRow("Trọng tâm", "Người thực hiện hành động", "Đối tượng / kết quả"),
                GrammarComparisonRow("Văn phong", "Trực tiếp, năng động", "Khách quan, trang trọng")
            ),
            exercises = listOf(
                GrammarExercise(
                    question = "All orders _____ within 24 hours.",
                    options = listOf("ship", "are shipped", "are shipping", "have ship"),
                    correctIndex = 1,
                    explanationVi = "Chủ ngữ 'All orders' là vật chịu tác động 'được gửi đi' -> bị động hiện tại đơn 'are shipped'."
                )
            )
        ),
        GrammarLesson(
            id = "inversion",
            number = 8,
            level = "C1",
            title = "Inversion for Emphasis",
            subtitle = "Đảo ngữ nhấn mạnh (C1–C2)",
            essenceVi = "Đưa trạng từ phủ định hoặc cụm giới từ lên đầu câu và đảo trợ động từ lên trước chủ ngữ để tạo điểm nhấn mạnh mẽ.",
            meaningVi = "Tạo nhịp điệu trang trọng, ấn tượng cho bài luận học thuật và bài nói thuyết phục.",
            formulaAffirmative = "Negative Adverb + Aux + S + V",
            formulaNegative = "Not only + Aux + S + V, but S + also + V",
            formulaQuestion = "Never / Rarely / Seldom / Hardly + Aux + S + V",
            whyUseVi = "Giúp bài Writing đạt tiêu chí ngữ pháp đa dạng (band C1/C2) khi dùng tiết chế và đúng ngữ cảnh.",
            usageRulesVi = listOf(
                "Never have I seen such a clear sunset.",
                "Not only did she pass, but she also got the highest score.",
                "Little did they know how important that moment was."
            ),
            examples = listOf(
                GrammarExample("Rarely do we get such a valuable opportunity.", "Hiếm khi chúng ta có được cơ hội quý giá như vậy."),
                GrammarExample("No sooner had I arrived than it started raining.", "Tôi vừa mới đến thì trời bắt đầu đổ mưa.")
            ),
            compareWithTitle = "Normal Order vs Inversion",
            comparisonRows = listOf(
                GrammarComparisonRow("Sắc thái", "Trung tính, bình thường", "Nhấn mạnh, văn chương / trang trọng"),
                GrammarComparisonRow("Ví dụ", "I have never felt so proud.", "Never have I felt so proud.")
            ),
            exercises = listOf(
                GrammarExercise(
                    question = "Not only _____ the exam, but he also won a scholarship.",
                    options = listOf("he passed", "did he pass", "he did pass", "passed he"),
                    correctIndex = 1,
                    explanationVi = "Đứng đầu là 'Not only' nên phải đảo trợ động từ 'did' lên trước chủ ngữ 'he' và đưa động từ về nguyên thể 'pass'."
                )
            )
        )
    )
}
