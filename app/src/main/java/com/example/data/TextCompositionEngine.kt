package com.example.data

import com.example.model.KeyboardLanguage

object TextCompositionEngine {

    // ==================== KOREAN HANGUL 2-BULSIK COMPOSER ====================
    private const val HANGUL_BASE = 0xAC00
    private val CHOSEONG = listOf(
        'ㄱ', 'ㄲ', 'ㄴ', 'ㄷ', 'ㄸ', 'ㄹ', 'ㅁ', 'ㅂ', 'ㅃ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅉ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )
    private val JUNGSEONG = listOf(
        'ㅏ', 'ㅐ', 'ㅑ', 'ㅒ', 'ㅓ', 'ㅔ', 'ㅕ', 'ㅖ', 'ㅗ', 'ㅘ',
        'ㅙ', 'ㅚ', 'ㅛ', 'ㅜ', 'ㅝ', 'ㅞ', 'ㅟ', 'ㅠ', 'ㅡ', 'ㅢ', 'ㅣ'
    )
    private val JONGSEONG = listOf(
        '\u0000', 'ㄱ', 'ㄲ', 'ㄳ', 'ㄴ', 'ㄵ', 'ㄶ', 'ㄷ', 'ㄹ', 'ㄺ',
        'ㄻ', 'ㄼ', 'ㄽ', 'ㄾ', 'ㄿ', 'ㅀ', 'ㅁ', 'ㅂ', 'ㅄ', 'ㅅ',
        'ㅆ', 'ㅇ', 'ㅈ', 'ㅊ', 'ㅋ', 'ㅌ', 'ㅍ', 'ㅎ'
    )
    private val COMPOUND_VOWELS = mapOf(
        ('ㅗ' to 'ㅏ') to 'ㅘ', ('ㅗ' to 'ㅐ') to 'ㅙ', ('ㅗ' to 'ㅣ') to 'ㅚ',
        ('ㅜ' to 'ㅓ') to 'ㅝ', ('ㅜ' to 'ㅔ') to 'ㅞ', ('ㅜ' to 'ㅣ') to 'ㅟ',
        ('ㅡ' to 'ㅣ') to 'ㅢ'
    )
    private val SPLIT_VOWELS = COMPOUND_VOWELS.entries.associate { (k, v) -> v to k }
    private val COMPOUND_FINALS = mapOf(
        ('ㄱ' to 'ㅅ') to 'ㄳ', ('ㄴ' to 'ㅈ') to 'ㄵ', ('ㄴ' to 'ㅎ') to 'ㄶ',
        ('ㄹ' to 'ㄱ') to 'ㄺ', ('ㄹ' to 'ㅁ') to 'ㄻ', ('ㄹ' to 'ㅂ') to 'ㄼ',
        ('ㄹ' to 'ㅅ') to 'ㄽ', ('ㄹ' to 'ㅌ') to 'ㄾ', ('ㄹ' to 'ㅍ') to 'ㄿ',
        ('ㄹ' to 'ㅎ') to 'ㅀ', ('ㅂ' to 'ㅅ') to 'ㅄ'
    )
    private val SPLIT_FINALS = COMPOUND_FINALS.entries.associate { (k, v) -> v to k }

    data class HangulStepResult(
        val deleteBeforeCursor: Int,
        val commitText: String
    )

    fun processHangulInput(charBeforeCursor: Char?, jamo: Char): HangulStepResult {
        val isVowel = jamo in JUNGSEONG
        val isConsonant = jamo in CHOSEONG

        if (charBeforeCursor != null && charBeforeCursor.code in 0xAC00..0xD7A3) {
            val code = charBeforeCursor.code - HANGUL_BASE
            val choIdx = code / (21 * 28)
            val jungIdx = (code % (21 * 28)) / 28
            val jongIdx = code % 28
            val jung = JUNGSEONG[jungIdx]
            val jong = JONGSEONG[jongIdx]

            if (jongIdx == 0 && isVowel) {
                val combined = COMPOUND_VOWELS[jung to jamo]
                if (combined != null) {
                    val newSyllable = composeHangul(choIdx, JUNGSEONG.indexOf(combined), 0)
                    return HangulStepResult(1, newSyllable.toString())
                }
            } else if (jongIdx == 0 && isConsonant) {
                val newJongIdx = JONGSEONG.indexOf(jamo)
                if (newJongIdx > 0) {
                    val newSyllable = composeHangul(choIdx, jungIdx, newJongIdx)
                    return HangulStepResult(1, newSyllable.toString())
                }
            } else if (jongIdx > 0 && isConsonant) {
                val combinedFinal = COMPOUND_FINALS[jong to jamo]
                if (combinedFinal != null) {
                    val newJongIdx = JONGSEONG.indexOf(combinedFinal)
                    if (newJongIdx > 0) {
                        val newSyllable = composeHangul(choIdx, jungIdx, newJongIdx)
                        return HangulStepResult(1, newSyllable.toString())
                    }
                }
            } else if (jongIdx > 0 && isVowel) {
                val split = SPLIT_FINALS[jong]
                if (split != null) {
                    val prevSyllable = composeHangul(choIdx, jungIdx, JONGSEONG.indexOf(split.first))
                    val nextChoIdx = CHOSEONG.indexOf(split.second)
                    val nextSyllable = composeHangul(nextChoIdx, JUNGSEONG.indexOf(jamo), 0)
                    return HangulStepResult(1, "$prevSyllable$nextSyllable")
                } else {
                    val nextChoIdx = CHOSEONG.indexOf(jong)
                    if (nextChoIdx >= 0) {
                        val prevSyllable = composeHangul(choIdx, jungIdx, 0)
                        val nextSyllable = composeHangul(nextChoIdx, JUNGSEONG.indexOf(jamo), 0)
                        return HangulStepResult(1, "$prevSyllable$nextSyllable")
                    }
                }
            }
        } else if (charBeforeCursor != null && charBeforeCursor in CHOSEONG && isVowel) {
            val choIdx = CHOSEONG.indexOf(charBeforeCursor)
            val jungIdx = JUNGSEONG.indexOf(jamo)
            return HangulStepResult(1, composeHangul(choIdx, jungIdx, 0).toString())
        }

        return HangulStepResult(0, jamo.toString())
    }

    fun processHangulBackspace(charBeforeCursor: Char?): HangulStepResult? {
        if (charBeforeCursor == null || charBeforeCursor.code !in 0xAC00..0xD7A3) return null
        val code = charBeforeCursor.code - HANGUL_BASE
        val choIdx = code / (21 * 28)
        val jungIdx = (code % (21 * 28)) / 28
        val jongIdx = code % 28
        val jung = JUNGSEONG[jungIdx]
        val jong = JONGSEONG[jongIdx]

        if (jongIdx > 0) {
            val splitFinal = SPLIT_FINALS[jong]
            val newJongIdx = if (splitFinal != null) JONGSEONG.indexOf(splitFinal.first) else 0
            return HangulStepResult(1, composeHangul(choIdx, jungIdx, newJongIdx).toString())
        }
        val splitVowel = SPLIT_VOWELS[jung]
        if (splitVowel != null) {
            val newJungIdx = JUNGSEONG.indexOf(splitVowel.first)
            return HangulStepResult(1, composeHangul(choIdx, newJungIdx, 0).toString())
        }
        return HangulStepResult(1, CHOSEONG[choIdx].toString())
    }

    private fun composeHangul(choIdx: Int, jungIdx: Int, jongIdx: Int): Char {
        return (HANGUL_BASE + (choIdx * 21 * 28) + (jungIdx * 28) + jongIdx).toChar()
    }

    // ==================== CHINESE PINYIN HANZI CANDIDATES ====================
    private val pinyinDictionary: Map<String, List<String>> = mapOf(
        "a" to listOf("啊", "阿", "爱", "安"),
        "ai" to listOf("爱", "矮", "哀", "艾"),
        "an" to listOf("安", "按", "暗", "案"),
        "ba" to listOf("吧", "把", "八", "爸"),
        "bai" to listOf("白", "百", "败", "拜"),
        "ban" to listOf("办", "半", "班", "版"),
        "bang" to listOf("帮", "棒", "榜"),
        "bao" to listOf("包", "报", "保", "宝"),
        "bei" to listOf("北", "被", "备", "杯"),
        "ben" to listOf("本", "奔", "笨"),
        "bi" to listOf("比", "笔", "必", "币"),
        "bian" to listOf("变", "边", "便", "编"),
        "biao" to listOf("表", "标", "亮"),
        "bie" to listOf("别", "憋"),
        "bu" to listOf("不", "部", "步", "布"),
        "cai" to listOf("才", "菜", "猜", "财"),
        "can" to listOf("参", "餐", "残"),
        "cha" to listOf("查", "茶", "差", "插"),
        "chang" to listOf("长", "常", "场", "唱"),
        "chao" to listOf("超", "朝", "炒"),
        "che" to listOf("车", "撤", "彻"),
        "cheng" to listOf("成", "城", "程", "称"),
        "chi" to listOf("吃", "持", "迟", "尺"),
        "chong" to listOf("重", "冲", "充", "虫"),
        "chu" to listOf("出", "处", "初", "除"),
        "chuan" to listOf("传", "穿", "船"),
        "chuang" to listOf("窗", "创", "床"),
        "ci" to listOf("次", "词", "此", "辞"),
        "cong" to listOf("从", "聪", "丛"),
        "cuo" to listOf("错", "措", "搓"),
        "da" to listOf("大", "打", "达", "答"),
        "dai" to listOf("带", "代", "待", "戴"),
        "dan" to listOf("但", "单", "蛋", "淡"),
        "dang" to listOf("当", "党", "挡"),
        "dao" to listOf("到", "道", "倒", "刀"),
        "de" to listOf("的", "得", "地", "德"),
        "deng" to listOf("等", "灯", "登"),
        "di" to listOf("地", "第", "低", "底"),
        "dian" to listOf("电", "点", "店", "典"),
        "diao" to listOf("调", "掉", "吊"),
        "ding" to listOf("定", "订", "顶", "盯"),
        "dong" to listOf("东", "动", "懂", "冬"),
        "dou" to listOf("都", "豆", "斗"),
        "du" to listOf("读", "度", "都", "独"),
        "duan" to listOf("短", "段", "断"),
        "dui" to listOf("对", "队", "堆"),
        "duo" to listOf("多", "朵", "躲"),
        "e" to listOf("饿", "恶", "额", "鹅"),
        "er" to listOf("二", "而", "儿", "耳"),
        "fa" to listOf("发", "法", "罚", "乏"),
        "fan" to listOf("饭", "反", "翻", "烦"),
        "fang" to listOf("放", "方", "房", "防"),
        "fei" to listOf("飞", "非", "费", "肥"),
        "fen" to listOf("分", "份", "粉", "奋"),
        "feng" to listOf("风", "封", "丰", "峰"),
        "fu" to listOf("服", "福", "父", "付"),
        "gai" to listOf("改", "该", "盖"),
        "gan" to listOf("感", "干", "敢", "赶"),
        "gang" to listOf("刚", "港", "钢"),
        "gao" to listOf("高", "告", "搞"),
        "ge" to listOf("个", "各", "歌", "哥"),
        "gei" to listOf("给"),
        "gen" to listOf("跟", "根", "更"),
        "geng" to listOf("更", "耕"),
        "gong" to listOf("工", "公", "共", "功"),
        "gou" to listOf("够", "狗", "购", "构"),
        "gu" to listOf("古", "故", "固", "鼓"),
        "guan" to listOf("关", "管", "观", "官"),
        "guang" to listOf("光", "广", "逛"),
        "gui" to listOf("贵", "归", "规", "鬼"),
        "guo" to listOf("国", "过", "果", "锅"),
        "hai" to listOf("还", "海", "孩", "害"),
        "han" to listOf("汉", "喊", "寒", "汗"),
        "hao" to listOf("好", "号", "豪", "毫"),
        "he" to listOf("和", "喝", "合", "河"),
        "hei" to listOf("黑"),
        "hen" to listOf("很", "狠", "恨"),
        "hong" to listOf("红", "宏", "洪"),
        "hou" to listOf("后", "候", "厚", "猴"),
        "hu" to listOf("湖", "护", "互", "虎"),
        "hua" to listOf("话", "花", "画", "华"),
        "huai" to listOf("坏", "怀"),
        "huan" to listOf("欢", "换", "还", "环"),
        "huang" to listOf("黄", "皇", "慌"),
        "hui" to listOf("会", "回", "灰", "汇"),
        "hun" to listOf("婚", "混", "魂"),
        "huo" to listOf("活", "火", "或", "货"),
        "ji" to listOf("几", "机", "记", "己", "急"),
        "jia" to listOf("家", "加", "假", "价"),
        "jian" to listOf("见", "间", "件", "建", "简"),
        "jiang" to listOf("讲", "将", "江", "奖"),
        "jiao" to listOf("叫", "教", "交", "角"),
        "jie" to listOf("接", "姐", "节", "解", "街"),
        "jin" to listOf("今", "进", "金", "近", "紧"),
        "jing" to listOf("京", "经", "精", "静", "镜"),
        "jiu" to listOf("就", "九", "久", "酒"),
        "ju" to listOf("句", "局", "举", "巨"),
        "jue" to listOf("觉", "决", "绝"),
        "kai" to listOf("开", "凯"),
        "kan" to listOf("看", "砍", "刊"),
        "ke" to listOf("可", "客", "课", "科", "刻"),
        "kong" to listOf("空", "控", "恐"),
        "kou" to listOf("口", "扣"),
        "ku" to listOf("哭", "苦", "库", "酷"),
        "kuai" to listOf("快", "块", "筷"),
        "lai" to listOf("来", "赖"),
        "lan" to listOf("蓝", "懒", "兰"),
        "lao" to listOf("老", "劳", "牢"),
        "le" to listOf("了", "乐"),
        "lei" to listOf("累", "类", "雷", "泪"),
        "li" to listOf("里", "力", "理", "立", "礼"),
        "lian" to listOf("连", "脸", "练", "联"),
        "liang" to listOf("两", "亮", "凉", "量"),
        "liao" to listOf("聊", "了", "料"),
        "lin" to listOf("林", "临", "邻"),
        "ling" to listOf("零", "灵", "领", "另"),
        "liu" to listOf("六", "流", "留", "刘"),
        "long" to listOf("龙", "笼"),
        "lou" to listOf("楼", "漏"),
        "lu" to listOf("路", "录", "绿", "陆"),
        "luan" to listOf("乱", "卵"),
        "lun" to listOf("论", "轮"),
        "luo" to listOf("落", "罗", "络"),
        "ma" to listOf("吗", "妈", "马", "嘛"),
        "mai" to listOf("买", "卖", "迈"),
        "man" to listOf("慢", "满", "漫"),
        "mang" to listOf("忙", "盲"),
        "mao" to listOf("猫", "毛", "帽", "冒"),
        "me" to listOf("么"),
        "mei" to listOf("没", "美", "每", "妹"),
        "men" to listOf("们", "门", "闷"),
        "mi" to listOf("米", "密", "迷", "秘"),
        "mian" to listOf("面", "免", "棉", "眠"),
        "ming" to listOf("明", "名", "命"),
        "mo" to listOf("摸", "末", "模"),
        "mu" to listOf("木", "目", "母", "幕"),
        "na" to listOf("那", "拿", "哪", "纳"),
        "nan" to listOf("男", "南", "难"),
        "ne" to listOf("呢"),
        "nei" to listOf("内", "那"),
        "neng" to listOf("能"),
        "ni" to listOf("你", "泥", "尼", "拟"),
        "nian" to listOf("年", "念", "粘"),
        "niang" to listOf("娘", "酿"),
        "niao" to listOf("鸟", "尿"),
        "nin" to listOf("您"),
        "niu" to listOf("牛", "扭"),
        "nong" to listOf("农", "弄", "浓"),
        "nv" to listOf("女"),
        "ou" to listOf("欧", "偶"),
        "pa" to listOf("怕", "爬"),
        "pai" to listOf("拍", "排", "派"),
        "pan" to listOf("盘", "判", "盼"),
        "pang" to listOf("旁", "胖"),
        "pao" to listOf("跑", "泡", "炮"),
        "pei" to listOf("陪", "配", "赔"),
        "peng" to listOf("朋", "碰", "捧"),
        "pi" to listOf("皮", "批", "啤", "疲"),
        "pian" to listOf("片", "篇", "便", "骗"),
        "piao" to listOf("票", "漂", "飘"),
        "pin" to listOf("品", "拼", "贫"),
        "ping" to listOf("平", "瓶", "评", "屏"),
        "po" to listOf("破", "婆", "坡"),
        "pu" to listOf("普", "铺", "扑"),
        "qi" to listOf("起", "七", "期", "气", "奇"),
        "qian" to listOf("前", "钱", "千", "浅", "签"),
        "qiang" to listOf("强", "墙", "抢"),
        "qiao" to listOf("桥", "敲", "巧"),
        "qie" to listOf("切", "且", "茄"),
        "qin" to listOf("亲", "琴", "勤"),
        "qing" to listOf("请", "青", "轻", "清", "情"),
        "qiu" to listOf("球", "秋", "求"),
        "qu" to listOf("去", "区", "取", "趣"),
        "quan" to listOf("全", "权", "圈", "劝"),
        "que" to listOf("却", "确", "缺"),
        "qun" to listOf("群", "裙"),
        "ran" to listOf("然", "燃", "染"),
        "rang" to listOf("让"),
        "re" to listOf("热"),
        "ren" to listOf("人", "认", "任", "忍"),
        "reng" to listOf("仍", "扔"),
        "ri" to listOf("日"),
        "rong" to listOf("容", "融", "荣"),
        "rou" to listOf("肉", "柔"),
        "ru" to listOf("如", "入", "乳"),
        "ruan" to listOf("软"),
        "rui" to listOf("瑞", "锐"),
        "run" to listOf("润", "闰"),
        "ruo" to listOf("若", "弱"),
        "san" to listOf("三", "散", "伞"),
        "se" to listOf("色"),
        "sen" to listOf("森"),
        "sha" to listOf("沙", "杀", "傻"),
        "shan" to listOf("山", "善", "闪", "衫"),
        "shang" to listOf("上", "商", "伤", "尚"),
        "shao" to listOf("少", "烧", "绍"),
        "she" to listOf("社", "设", "射", "舌"),
        "shei" to listOf("谁"),
        "shen" to listOf("什", "深", "身", "神", "申"),
        "sheng" to listOf("生", "声", "省", "胜"),
        "shi" to listOf("是", "时", "十", "事", "使", "世", "实"),
        "shou" to listOf("手", "收", "受", "首", "瘦"),
        "shu" to listOf("书", "数", "树", "熟", "属"),
        "shuang" to listOf("双", "爽"),
        "shui" to listOf("水", "谁", "睡", "税"),
        "shun" to listOf("顺", "瞬"),
        "shuo" to listOf("说", "硕"),
        "si" to listOf("四", "思", "死", "丝", "司"),
        "song" to listOf("送", "松", "宋"),
        "su" to listOf("速", "素", "诉", "苏"),
        "suan" to listOf("算", "酸"),
        "sui" to listOf("岁", "虽", "随", "碎"),
        "sun" to listOf("孙", "损"),
        "suo" to listOf("所", "锁", "缩"),
        "ta" to listOf("他", "她", "它", "塔"),
        "tai" to listOf("太", "台", "态", "抬"),
        "tan" to listOf("谈", "弹", "叹", "探"),
        "tang" to listOf("糖", "汤", "躺", "堂"),
        "tao" to listOf("套", "逃", "讨", "桃"),
        "te" to listOf("特"),
        "teng" to listOf("疼", "腾"),
        "ti" to listOf("提", "题", "体", "替"),
        "tian" to listOf("天", "田", "甜", "填"),
        "tiao" to listOf("条", "跳", "挑"),
        "tie" to listOf("铁", "贴"),
        "ting" to listOf("听", "停", "厅", "挺"),
        "tong" to listOf("同", "通", "痛", "统"),
        "tou" to listOf("头", "投", "透", "偷"),
        "tu" to listOf("图", "土", "突", "兔"),
        "tuan" to listOf("团"),
        "tui" to listOf("推", "退", "腿"),
        "tuo" to listOf("脱", "拖", "托"),
        "wai" to listOf("外", "歪"),
        "wan" to listOf("完", "玩", "晚", "万", "碗"),
        "wang" to listOf("望", "忘", "王", "网", "往"),
        "wei" to listOf("为", "位", "未", "微", "味"),
        "wen" to listOf("问", "文", "温", "闻"),
        "wo" to listOf("我", "握", "卧"),
        "wu" to listOf("五", "无", "物", "舞", "屋"),
        "xi" to listOf("西", "喜", "洗", "系", "吸"),
        "xia" to listOf("下", "夏", "吓", "峡"),
        "xian" to listOf("先", "现", "线", "显", "鲜"),
        "xiang" to listOf("想", "向", "像", "香", "响"),
        "xiao" to listOf("小", "笑", "校", "消", "效"),
        "xie" to listOf("写", "谢", "些", "鞋", "血"),
        "xin" to listOf("新", "心", "信", "辛"),
        "xing" to listOf("行", "星", "性", "兴", "姓"),
        "xiong" to listOf("兄", "胸", "熊"),
        "xiu" to listOf("修", "休", "秀"),
        "xu" to listOf("需", "许", "续", "序"),
        "xuan" to listOf("选", "宣", "旋"),
        "xue" to listOf("学", "雪", "血"),
        "xun" to listOf("寻", "训", "迅"),
        "ya" to listOf("呀", "压", "牙", "亚"),
        "yan" to listOf("眼", "言", "严", "演", "盐"),
        "yang" to listOf("样", "阳", "洋", "养", "羊"),
        "yao" to listOf("要", "药", "腰", "摇"),
        "ye" to listOf("也", "夜", "业", "爷", "叶"),
        "yi" to listOf("一", "以", "已", "意", "医", "衣"),
        "yin" to listOf("因", "音", "银", "印", "引"),
        "ying" to listOf("应", "英", "影", "硬", "赢"),
        "yong" to listOf("用", "永", "勇", "拥"),
        "you" to listOf("有", "又", "右", "友", "游"),
        "yu" to listOf("雨", "语", "与", "鱼", "遇"),
        "yuan" to listOf("远", "元", "原", "圆", "愿"),
        "yue" to listOf("月", "越", "约", "乐"),
        "yun" to listOf("云", "运", "允"),
        "zai" to listOf("在", "再", "载"),
        "zan" to listOf("赞", "咱"),
        "zao" to listOf("早", "造", "糟"),
        "ze" to listOf("则", "责", "择"),
        "zen" to listOf("怎"),
        "zeng" to listOf("增", "曾"),
        "zhan" to listOf("站", "占", "战", "展"),
        "zhang" to listOf("张", "长", "章", "掌"),
        "zhao" to listOf("找", "照", "着", "招"),
        "zhe" to listOf("这", "着", "者"),
        "zhen" to listOf("真", "阵", "针", "震"),
        "zheng" to listOf("正", "整", "证", "争"),
        "zhi" to listOf("知", "只", "直", "之", "纸"),
        "zhong" to listOf("中", "重", "种", "终"),
        "zhou" to listOf("周", "洲", "州"),
        "zhu" to listOf("主", "住", "助", "祝", "猪"),
        "zhuan" to listOf("转", "专", "赚"),
        "zhuang" to listOf("装", "状", "撞"),
        "zhui" to listOf("追"),
        "zhun" to listOf("准"),
        "zhuo" to listOf("桌", "抓", "捉"),
        "zi" to listOf("字", "自", "子", "紫"),
        "zong" to listOf("总", "纵", "宗"),
        "zou" to listOf("走", "奏"),
        "zu" to listOf("足", "组", "租", "族"),
        "zui" to listOf("最", "嘴", "罪"),
        "zun" to listOf("尊", "遵"),
        "zuo" to listOf("做", "坐", "作", "左", "昨")
    )

    fun getPinyinCandidates(pinyinInput: String): List<String> {
        val clean = pinyinInput.lowercase().trim()
        if (clean.isEmpty()) return emptyList()
        val exact = pinyinDictionary[clean]
        if (!exact.isNullOrEmpty()) return exact
        // Prefix fallback
        val prefixMatches = pinyinDictionary.entries
            .filter { it.key.startsWith(clean) }
            .flatMap { it.value }
            .distinct()
            .take(8)
        return prefixMatches
    }

    fun getWordSuggestions(language: KeyboardLanguage, currentWord: String): List<String> {
        if (language.usesPinyinComposer) {
            return getPinyinCandidates(currentWord)
        }
        val clean = currentWord.trim()
        if (clean.isEmpty()) {
            return language.sampleWords.take(4)
        }
        val lower = clean.lowercase()
        val matches = language.sampleWords.filter {
            it.lowercase().startsWith(lower) && it.lowercase() != lower
        }
        return if (matches.isNotEmpty()) matches.take(5) else emptyList()
    }
}
