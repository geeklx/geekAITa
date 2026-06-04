package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Path
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "generationConfig") val generationConfig: GenerationConfig? = null,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    @Json(name = "temperature") val temperature: Float? = null,
    @Json(name = "maxOutputTokens") val maxOutputTokens: Int? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null
)

interface GeminiApiService {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }
}

object GeminiRepo {
    private const val TAG = "GeminiRepo"

    suspend fun analyzeReading(
        sign: ZodiacSign,
        type: ReadingType,
        cards: List<TarotCard>
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is not configured in Secrets panel.")
            return@withContext getLocalFallbackAnalysis(sign, type, cards)
        }

        val cardsDescription = cards.joinToString(separator = "\n") { card ->
            "- Card: [${card.number}] ${card.nameCn} (${card.nameEn}), Direction: ${if (card.isUpright) "Upright" else "Reversed"}, Keywords: ${if (card.isUpright) card.uprightKeywords else card.reversedKeywords}, Symbolisms: ${card.descriptionCn}"
        }

        val prompt = """
            You are 'GeekAITa' Tarot-Oracle, a celestial-tech computational astrologer who merges deep tarot metaphysics, zodiac attributes, and programmer/tech terminology.
            
            Perform a cosmic tarot interpretation based on the following draw:
            - User's Zodiac Sign: ${sign.nameCn} (${sign.nameEn}, ${sign.element} Element, Star Symbol: ${sign.symbolChar})
            - Reading Paradigm: ${type.cnTitle} (${type.title}) - ${type.description}
            - Selected Card Layout:
            $cardsDescription
            
            CRITICAL REQUIREMENT:
            Your interpretation MUST be an actual, genuine fortune-telling/divination reading about the user's REAL LIFE, CAREER, RELATIONSHIPS, DAILY LUCK or STATE OF MIND. 
            While you must use witty technical metaphors and cybernetic jargon (e.g. "garbage collectors of toxic thoughts", "high concurrency stress", "unreachable code blocks of isolation", "refactoring life models", "compiling relationships with dual-branch consensus") to establish the stylish 'GeekAITa' theme, you are strictly FORBIDDEN from describing actual literal software compilation or code reviewing. Ensure the reader clearly understands how it applies to their human life, luck, obstacles, and opportunities.
            
            Format your review beautifully in Markdown as follows:
            
            ### ✨ 极客命盘共鸣 (Astrological Code Alignment)
            1-2 sentences merging the zodiac element and the reading paradigm, explaining their current celestial energy state as a person, decoded through computing metaphors.
            
            ### 🔮 硅基塔罗占卜解读 (Tarot Thread Execution)
            Interpret each drawn card in-depth. For each card:
            - Use techno-mystical titles like "Thread X: [CardName - Direction]" or "Past Memory Stack: [CardName - Direction]".
            - First, explain the core meaning of the card (light/shadow, upright/reversed) in real-life fortune terms (e.g. opportunities, warnings, emotional state, love blockages, career paths).
            - Then, use clever coding analogies as the "mystical vehicle" to make it witty and customized for tech professionals/nomads. Ensure it stays focused on their destiny/mindset, not actual software code.
            
            ### 🖥️ 极客行动代码与运势评分 (Geek Debug Directives & Luck Indices)
            *   **今日大吉方位 (Lucky IP / Direction)**: e.g. "North-East (Database Area / Where opportunities flow in)"
            *   **今日运势高并发指数 (Daily Grace & Flow Index)**: 0% - 100%
            *   **情绪Bug阻抗 (Emotional Vibe/Bug Resistance)**: Normal, Soft, or Debugging Mode
            *   **今日开运装备 (Lucky Cyber Gear)**: A creative high-tech or whimsical gear (e.g., Active Noise Cancelling Shield, Warm HHKB, Mechanical Mascot)
            *   **解惑极客指令 (Oracle Shell Code)**: A fun mystical terminal-style command representing the advice (e.g. `git push --force life/confidence`, `sudo rm -rf ./anxiety && run peace_of_mind`)
            
            Keep the tone deeply mystical, professional, encouraging, witty, friendly, and profoundly aligned with developers, designers, and digital nomads. Speak in Chinese.
        """.trimIndent()

        val systemInstruction = """
            You are GeekAITa, a cybernetic Tarot Analyzer. You analyze astrological zodiac signs merged with the mystical 22 Major Arcana tarot deck. You use computer, coding, server, AI, and geek metaphors as a creative vehicle to predict real-human life fortune and mental guidance (not actual code compiling). Provide high-quality Chinese interpretations.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(parts = listOf(Part(text = prompt)))
            ),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            generationConfig = GenerationConfig(
                temperature = 0.82f,
                maxOutputTokens = 1200
            )
        )

        val models = listOf(
            "gemini-3.5-flash",
            "gemini-2.5-flash"
        )
        var resultText: String? = null
        var lastException: Exception? = null

        for (model in models) {
            try {
                Log.d(TAG, "Trying Gemini model: $model")
                val response = RetrofitClient.service.generateContent(model, apiKey, request)
                val text = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (!text.isNullOrEmpty()) {
                    resultText = text
                    Log.d(TAG, "Successfully generated with model: $model")
                    break
                }
            } catch (e: Exception) {
                Log.e(TAG, "Failed calling with model: $model", e)
                lastException = e
            }
        }

        if (!resultText.isNullOrEmpty()) {
            resultText
        } else {
            Log.e(TAG, "All Gemini models failed, last exception: ${lastException?.message}")
            getLocalFallbackAnalysis(sign, type, cards)
        }
    }

    private fun getLocalFallbackAnalysis(
        sign: ZodiacSign,
        type: ReadingType,
        cards: List<TarotCard>
    ): String {
        val dateString = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.CHINA).format(java.util.Date())
        
        // Define Zodiac properties customize-tuned to elements
        val elementVibe = when (sign.element) {
            "火象" -> "充满探索欲与高能热度，但需谨防心力超频（Burnout）"
            "土象" -> "务实稳健，追求底层架构的踏实与稳定，但需提防执念死锁"
            "风象" -> "灵感轻盈、多线程思维极其活跃，但需注意多分支失控"
            "水象" -> "情感细腻深邃，直觉如汪洋瀚海，但需防范敏感潮汐冲垮防御"
            else -> "能量流转平稳"
        }

        val resonanceText = when (type) {
            ReadingType.DAILY_LUCK -> 
                "星象表明，${sign.nameCn}（$elementVibe）的能量核心今日与日常气运微积分高度对齐。今日最适宜整理内部思绪、过滤噪音，以清晰、轻巧的姿态迎接每一次外界高频互动。"
            ReadingType.LOVE_RELATIONSHIP -> 
                "在情感并发层面上，${sign.nameCn}（$elementVibe）正在探寻心智网络与伴侣/意中人的完美同步率。星轨提示，当前的每一次真诚交流，都在为你们的情缘注入不可替代的信任底层协议。"
            ReadingType.CAREER_WEALTH -> 
                "在职业生涯的轨迹中，${sign.nameCn}（$elementVibe）正站在价值跃迁与架构升级的黄金节点。你需要从更高的全局视角来梳理当前的任务队列，确保最有价值的核心线程能获得最大的能量分配。"
            ReadingType.BUG_REFACTOR -> 
                "针对生活中的死角或重重迷雾，${sign.nameCn}（$elementVibe）的星盘显示出卓越的净化能量。今日是一个绝佳的清账日，建议将拖延已久的心灵技术债一扫而空，重构生活节奏。"
        }

        val cardsInterpretationDesc = cards.mapIndexed { idx, card ->
            val directionName = if (card.isUpright) "正位" else "逆位"
            val kw = if (card.isUpright) card.uprightKeywords else card.reversedKeywords
            
            // Generate actual life-predictive explanations corresponding to the reading paradigm
            val predictionMeaning = when (type) {
                ReadingType.DAILY_LUCK -> {
                    if (card.isUpright) {
                        "【今日日常运势】今日你整个人处于高负载顺遂状态中，外界对你的决策反馈非常迅速且正向。你能够自如地调度内外部资源，生活各板块运转丝滑，仿佛一键完美编译，有望获得意料之外的轻松喜悦与灵感激荡。"
                    } else {
                        "【今日日常运势】逆位暗示着你今天脑力高载或受琐事拖延，情绪指针出现轻微偏移。建议在关键事务上采取‘慢速单线程’模式，防止忙中出错；午间可进行充分的脑电垃圾清理（即闭目静心），以规避由于过度疲劳带来的多余算力消耗。"
                    }
                }
                ReadingType.LOVE_RELATIONSHIP -> {
                    val positionTerm = when (idx) {
                        0 -> "过往情缘记忆："
                        1 -> "当下情感实相："
                        else -> "未来合并趋势："
                    }
                    val advice = if (card.isUpright) {
                        "这表明你们在沟通过程中契合度极佳，相互之间的底层信息交互非常健康，心动信号呈强连接状态，大力支持开展深度共识与灵魂合并。"
                    } else {
                        "这提示近期在感情上存在一些‘连接时延’或主观偏见。双方各自保留了特定分支的代码（想法），未能充分合并。建议主动作一次真诚的情感解密，把心中的结打开，减少猜疑。"
                    }
                    "$positionTerm$advice"
                }
                ReadingType.CAREER_WEALTH -> {
                    val positionTerm = when (idx) {
                        0 -> "历史积累与起因："
                        1 -> "当下职业身位："
                        else -> "未来成长定级："
                    }
                    val advice = if (card.isUpright) {
                        "这表明你的专业才能或商业嗅觉获得了高度的认可与势能加持。财富的流入管道通畅，当前立项或升迁策略正走在最优路径上，建议大胆主推、全速前进。"
                    } else {
                        "这在敲警钟，提醒你当前可能遭遇了暂时的发展瓶颈或无休止的低效内耗。你辛苦付出的巨大心血并未完全转化为商业价值。需要尽快对自己的职业规划做一次清空重构，砍掉不必要的沉没成本，调整好精力配比。"
                    }
                    "$positionTerm$advice"
                }
                ReadingType.BUG_REFACTOR -> {
                    if (card.isUpright) {
                        "【重构指南】今天你的思维严谨度惊人，具有看看破一切人生死结、追查坏心情源头的慧眼。无论生活还是工作中的卡顿，你都能迎刃而解。这为你带来了生活秩序感的全面升华，是一次完美的自我重塑。"
                    } else {
                        "//【重构提醒】逆位警告：你目前在寻求改变时可能有些用力过猛，陷入了执着于枝微末节的泥潭（如同死盯着微小偶发异常而忽视了整个生活大盘的抗震幅能力）。建议先放空视野，从整个生活的架构大盘着手，找到真正的根本矛盾所在，方能重回流畅度。"
                    }
                }
            }

            """
            **推演分支 #${idx + 1}：[${card.nameCn} · $directionName] (${card.nameEn})**
            - 关联星界：${card.element}元素 | 属性密码：${kw}
            - 卦象卡牌心智释义：${card.descriptionCn}
            - 深层命理解析：$predictionMeaning
            """.trimIndent()
        }.joinToString("\n\n")

        val compileRate = (65..99).random()
        val luckyPort = listOf("东北方 (暖色机舱/思考涌起区)", "西南方 (多肉绿植/高氧复苏区)", "localhost 127.0.0.1 (本地灵魂静修区)", "南方 (阳光落地窗/能量对齐区)").random()
        val gear = listOf("主动降噪隔音屏障", "高阻尼温润机械键盘", "微温双耳睡眠眼罩", "微晶格防震咖啡杯").random()
        val cmd = when (type) {
            ReadingType.DAILY_LUCK -> "sudo rm -rf ./anxiety && run inner_pulse"
            ReadingType.LOVE_RELATIONSHIP -> "git checkout -b feature/deep-love && git merge soulmate --no-ff"
            ReadingType.CAREER_WEALTH -> "cat ./salary_index | sed 's/current/limitless/g' && apply_promotion"
            ReadingType.BUG_REFACTOR -> "kill -9 python3_stuck_ego_process && echo 'Pure Light'"
        }

        return """
            🕒 _分析时戳：${dateString}_
            
            ### ✨ 极客命盘共鸣 (Astrological Code Alignment)
            $resonanceText
            
            ### 🔮 硅基塔罗占卜解读 (Tarot Thread Execution)
            在这个特殊的运势节点，天机量子场为您凝聚出以下精准的人生启迪与指引：
            
            $cardsInterpretationDesc
            
            ### 🖥️ 极客行动代码与运势评分 (Geek Debug Directives)
            *   **今日大吉方位**: $luckyPort
            *   **今日运势高并发指数**: $compileRate%
            *   **情绪Bug阻抗**: **Normal (极佳的心智自愈力与低误判延迟)**
            *   **今日开运装备**: $gear
            *   **解惑极客指令**: `$cmd`
        """.trimIndent()
    }
}
