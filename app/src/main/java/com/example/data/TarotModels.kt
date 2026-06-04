package com.example.data

enum class ZodiacSign(
    val id: String,
    val nameCn: String,
    val nameEn: String,
    val dateRange: String,
    val element: String, // Fire, Earth, Air, Water
    val colorHex: String,
    val symbolChar: String
) {
    ARIES("aries", "白羊座", "Aries", "3.21 - 4.19", "火象", "#FF4E50", "♈"),
    TAURUS("taurus", "金牛座", "Taurus", "4.20 - 5.20", "土象", "#FC913A", "♉"),
    GEMINI("gemini", "双子座", "Gemini", "5.21 - 6.21", "风象", "#F9D423", "♊"),
    CANCER("cancer", "巨蟹座", "Cancer", "6.22 - 7.22", "水象", "#4E54C8", "♋"),
    LEO("leo", "狮子座", "Leo", "7.23 - 8.22", "火象", "#FF416C", "♌"),
    VIRGO("virgo", "处女座", "Virgo", "8.23 - 9.22", "土象", "#1D976C", "♍"),
    LIBRA("libra", "天秤座", "Libra", "9.23 - 10.23", "风象", "#00B4DB", "♎"),
    SCORPIO("scorpio", "天蝎座", "Scorpio", "10.24 - 11.22", "水象", "#8E2DE2", "♏"),
    SAGITTARIUS("sagittarius", "射手座", "Sagittarius", "11.23 - 12.21", "火象", "#F27121", "♐"),
    CAPRICORN("capricorn", "摩羯座", "Capricorn", "12.22 - 1.19", "土象", "#3A6073", "♑"),
    AQUARIUS("aquarius", "水瓶座", "Aquarius", "1.20 - 2.18", "风象", "#00C9FF", "♒"),
    PISCES("pisces", "双鱼座", "Pisces", "2.19 - 3.20", "水象", "#92FE9D", "♓")
}

enum class ReadingType(
    val title: String,
    val cnTitle: String,
    val iconName: String,
    val description: String,
    val drawCount: Int // 1 card draw or 3 card spread (Past, Present, Future)
) {
    DAILY_LUCK("Daily Vibe", "极客每日运势与启示", "bolt", "探索今日气运、编译指数、极客契机及今日代码玄学建议。", 1),
    LOVE_RELATIONSHIP("Code Love & Sync", "情缘羁绊与合并分支", "favorite", "分析双人分枝兼容性、主线合并可能性、浪漫指针或单身调试攻略。", 3),
    CAREER_WEALTH("Dev-Path & Wealth", "代码飞升与薪资定级", "monetization_on", "窥探跳槽绿道、年终编译奖金指数、代码架构飞升秘诀与生存指南。", 3),
    BUG_REFACTOR("Bug Hunt & Fortune", "编译玄学与Bug速灭", "bug_report", "预测今日修复Bug的顺利程度、合并冲突概率及重构系统的时空建议。", 1)
}

data class TarotCard(
    val id: Int,
    val number: String,
    val nameEn: String,
    val nameCn: String,
    val isUpright: Boolean = true, // Card orientation
    val element: String,
    val uprightKeywords: String,
    val reversedKeywords: String,
    val descriptionCn: String
)

object TarotDeck {
    val cards = listOf(
        TarotCard(
            0, "0", "The Neon Fool", "霓虹愚者", true, "风",
            "自由探索引入、全新项目立项、无畏启始、无限可能", "盲目冲动、写死魔数、代码零规划、测试不通过",
            "身披炫光霓虹，手提便携终端。愚者正踏向新项目的深渊，心中唯有无尽创意，不知前方有何编译之痛。"
        ),
        TarotCard(
            1, "I", "The Quantum Magician", "量子魔术师", true, "风",
            "精通所有API、完美掌控重构、无中生有的创造力、化繁为简", "代码故弄玄虚、空指针失控、缺乏核心逻辑、滥用特性",
            "身配量子核心，双手微抬便能操控浮游显示屏，汇聚各路类库。魔术师知晓万物接口与类型精髓。"
        ),
        TarotCard(
            2, "II", "The Silicon High Priestess", "硅基女祭司", true, "水",
            "静止观察日志、洞察底层内存、隐秘智慧、数据库快照", "冷漠隔离、逃避真机调试、压抑报错、数据截断",
            "静坐于两排发光的服务器阵列之间，手中翻阅着系统底层汇编源码。女祭司看破一切表层，掌握冷澈真理。"
        ),
        TarotCard(
            3, "III", "The GPU Empress", "显卡女皇", true, "土",
            "吞吐量极佳、生产力富余、优雅炫目的UI、流畅动画", "资源过载、过度画蛇添足、高能耗、算力白热化",
            "高居于巨型算力显卡编织的宝座，周围充盈着精美的体素渲染光流。女皇象征着视觉的表现力、完美的产品体验与丰饶的性能输出。"
        ),
        TarotCard(
            4, "IV", "The Server Emperor", "主机皇帝", true, "火",
            "高可用架构、稳定负载均衡、容器井然有序、极高权威", "单点故障暴虐、硬件老化、严苛独裁、缺乏横向扩展",
            "身穿精钢机柜铠甲，手按高亮安全锁。皇帝维持着千万级QPS的庞大集群秩序，以绝对的统治力确保高可用性。"
        ),
        TarotCard(
            5, "V", "The Code Hierophant", "架构祭司", true, "土",
            "继承模式、教科书式规范、设计模式契合、传统守望者", "胶水代码成山、教条主义、过渡工程设计、丧失扩展性",
            "手持经典架构手稿，身后挂着设计模式的法则石。祭司崇尚继承、标准协议与经典重构手法，是工程范式的守护者。"
        ),
        TarotCard(
            6, "VI", "The Git Lovers", "合并恋人", true, "风",
            "成功合并分支、心灵契合协同、完美配对、无冲突Pull Request", "合并激烈冲突、代码分道扬镳、缺乏团队协作、心声不同步",
            "在二进制代码树下执手，屏幕两侧展示着绿色的无缝合并成功提示。恋人象征着天衣无缝的沟通与两个独特思路的完美融合。"
        ),
        TarotCard(
            7, "VII", "The Cyber Chariot", "赛博战车", true, "水",
            "光速冲刺上线、Bug在身后追不上、超强意志力、坚忍必胜", "方向跑偏、死锁无法脱离、心急翻车、缺乏方向控制",
            "驾驭高能离子推进的流光机车开足马力重返战场。战车意味着无可阻挡的控制力，即使面对层出不穷的线上报错，依然一往无前。"
        ),
        TarotCard(
            8, "VIII", "The Strict Compiler", "严格编译器", true, "火",
            "严谨语法规范、至高正义、无警告通过、绝对理性、自控力", "吹毛求疵、过度拦截、拒绝编译、过于教条、死板逻辑",
            "手持巨型断点法杖，高悬审判天平。编译器对低微的代码错误绝不姑息，以神圣的类型系统维持整个项目的生命尊严。"
        ),
        TarotCard(
            9, "IX", "The Code Hermit", "键盘隐士", true, "土",
            "深潜断点分析、独自面壁修行、沉浸底层设计、超脱喧嚣", "孤芳自赏、自闭闭门造车、拒绝外界Code Review、隐瞒致命报错",
            "一人独处暗室，唯有幽幽键盘背光映衬着满脸睿智。隐士手提象征Bug线索的微光探照灯，穿行在无人涉足的复杂历史代码遗迹中。"
        ),
        TarotCard(
            10, "X", "The Wheel of AI", "智能命运之轮", true, "火",
            "大模型涌现、意外好运、全新算力突破、时来运转、神级优化", "梯度崩塌、参数爆表、周期性死循环、极高随机噪音",
            "巨大的神经网络概率轮盘徐徐转动，成千上万条连接权值在光波中重组。命运之轮暗示着时代的演进，AI的指引，变幻莫测却总在带你走向崭新高度。"
        ),
        TarotCard(
            11, "XI", "The Overflow Strength", "栈满力量", true, "火",
            "惊人毅力、强行克服OutOfMemory、驯化狂躁遗留代码、勇气", "瞬间虚弱瘫痪、硬件彻底崩解、意气用事乱改、用力过猛",
            "少女以双手温柔但坚定地安抚着一头狂暴的硅基报错猛兽。力量象征着超凡的包容与韧性，即使身处极限场景，依旧气定神闲。"
        ),
        TarotCard(
            12, "XII", "The Hanging Thread", "挂起线程", true, "水",
            "静止等待回调、换个维度重构、做出自我牺牲、跳出局部最优", "白白空耗算力、线程永久死锁、无意义牺牲、原地打转",
            "倒挂在多线程调度树上，额头却闪烁着参透状态机的光芒。挂起线程看似无奈受阻，实则是为了退一步海阔天空，重塑更完美的逻辑。"
        ),
        TarotCard(
            13, "XIII", "The Deprecated Death", "弃用死神", true, "水",
            "陈旧框架大洗牌、清除技术债、重生蜕变、优雅退役", "怀旧不愿割舍、僵尸进程游荡、负隅顽抗、痛苦缓慢消亡",
            "身披漆黑的服务器机柜斗篷，手握寒光凛冽的刀刃，一击斩断写有『Deprecated』字样的陈旧接口。死神宣告历史的终结与崭新干净架构的诞生。"
        ),
        TarotCard(
            14, "XIV", "The Load Temperance", "负载节制", true, "火",
            "完美限流算法、平滑GC回收、理性与效率并重、融合新老逻辑", "分配失衡倾斜、系统资源耗散、兼容性断层、大起大落",
            "手持两个金色量子烧杯，将两个微服务的数据流平稳优雅地倾倒灌注，滴水不落。节制掌控着绝妙的火候与比例，调和整个系统的节奏。"
        ),
        TarotCard(
            15, "XV", "The Bug Daemon", "漏洞恶魔", true, "土",
            "短期快攻野路子、欲望驱使、暗黑技巧、过度沉溺代码技巧", "彻底沦于泥潭、被债务奴役、无底深渊、脏代码失控",
            "巨角恶魔端坐在写满垃圾代码的黑色大理石柱上，尾部接着一条长长的RJ45网线。恶魔利用微小的便利诱惑你写下后患无穷的魔性漏洞。"
        ),
        TarotCard(
            16, "XVI", "The Crashed Tower", "崩溃高塔", true, "火",
            "服务器突发火灾、历史包袱被强制打破、颠覆式重组、破后而立", "灭顶之灾、慌不择路、全线崩溃无响应、心理防线垮塌",
            "雷霆轰然劈中数据中心尖顶，无数发热的硬盘与显卡从半空狼狈坠落。高塔代表彻底颠覆痛苦的一瞬，唯有推倒重建，才能涅槃闪耀。"
        ),
        TarotCard(
            17, "XVII", "The Binary Star", "二进制之星", true, "风",
            "灵感如泉涌、开源共建之星、遥远的理想、清澈的代码愿景", "丧失主旨、不切实际的空谈、希望破裂、漫无边际",
            "在浩瀚星河中，八颗金色的恒星连缀成二进制的高悬星座。少女倾洒清澈的信息流，为深夜默默修Bug的行路游子送去不灭的未来导航。"
        ),
        TarotCard(
            18, "XVIII", "The Deep Moon", "深层之月", true, "水",
            "神秘晦暗伪需求、防不胜防的暗雷、夜深疑惧、直觉敏锐", "迷茫恐惧、深陷阴谋论、梦碎白忙一场、抓不到的幻象",
            "一轮散发冷蓝液晶光晕的巨月高悬，两只电子狼正对着未知的代码波形啸叫。月亮暗示着隐秘莫测的需求变动与防不胜防的幽灵Bug。"
        ),
        TarotCard(
            19, "XIX", "The Neon Sun", "霓虹之日", true, "火",
            "完美灰度上线、万众瞩目荣耀、极客激情、编译完全跑通、成功", "得意忘形翻车、项目见光即死、过度曝光、短暂繁荣",
            "金黄温暖的太阳由微芯片结构编织而成，发出柔和无尽的热量。向日葵在绿色的电路板大地上茁壮成长。太阳播撒着极客的无上辉煌与希望。"
        ),
        TarotCard(
            20, "XX", "The Code Judgment", "代码审判", true, "火",
            "终极Code Review、系统功成名就、旧案昭雪、内心召唤唤醒、升华", "拒绝认错、旧罪复发死锁、彻底淘汰、无法救赎",
            "金色天使吹响搭载超声波放大器的号角，沉睡在Git堆栈深处的老旧分支纷纷破土而出，迎接重构的评级与升华。审判来临，是非自有定论。"
        ),
        TarotCard(
            21, "XXI", "The Quantum World", "量子大千世界", true, "土",
            "完美收尾上线、全栈系统大一统、自由掌控无限时空、功德圆满", "项目延期死结、寸步难行、功亏一篑、缺乏全局视野",
            "一位舞者在由无穷0与1环绕的光之圆环中优雅起舞，四周环绕着四个神圣的数据形态。世界宣告全栈大一统项目圆满达成，拥有无限繁荣未来。"
        )
    )

    fun drawRandom(count: Int): List<TarotCard> {
        val shuffled = cards.shuffled()
        return (0 until count).map { index ->
            val original = shuffled[index]
            val isUpright = (0..1).random() == 1 // Randomize orientation: 50% upright, 50% reversed
            original.copy(isUpright = isUpright)
        }
    }
}
