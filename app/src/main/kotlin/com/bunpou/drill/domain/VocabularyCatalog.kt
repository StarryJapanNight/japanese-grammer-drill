package com.bunpou.drill.domain

object VocabularyCatalog {

  val allWords: List<VocabWord> = listOf(
    // ===== ICHIDAN VERBS (N5, N4, N3) =====
    VocabWord(
      id = "v_taberu", kanji = "食べる", reading = "たべる", romaji = "taberu",
      english = "to eat", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "朝ごはんを___。", sentenceTemplateKana = "あさごはんを___。", sentenceEnglish = "breakfast",
    ),
    VocabWord(
      id = "v_miru", kanji = "見る", reading = "みる", romaji = "miru",
      english = "to see / watch", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "映画を___。", sentenceTemplateKana = "えいがを___。", sentenceEnglish = "a movie",
    ),
    VocabWord(
      id = "v_okiru", kanji = "起きる", reading = "おきる", romaji = "okiru",
      english = "to wake up", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "六時に___。", sentenceTemplateKana = "ろくじに___。", sentenceEnglish = "at 6 o'clock",
    ),
    VocabWord(
      id = "v_neru", kanji = "寝る", reading = "ねる", romaji = "neru",
      english = "to sleep", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "早く___。", sentenceTemplateKana = "はやく___。", sentenceEnglish = "early",
    ),
    VocabWord(
      id = "v_oshieru", kanji = "教える", reading = "おしえる", romaji = "oshieru",
      english = "to teach / tell", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "友達に___。", sentenceTemplateKana = "ともだちに___。", sentenceEnglish = "a friend",
    ),
    VocabWord(
      id = "v_oboeru", kanji = "覚える", reading = "おぼえる", romaji = "oboeru",
      english = "to memorize / remember", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "漢字を___。", sentenceTemplateKana = "かんじを___。", sentenceEnglish = "kanji",
    ),
    VocabWord(
      id = "v_wasureru", kanji = "忘れる", reading = "わすれる", romaji = "wasureru",
      english = "to forget", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "宿題を___。", sentenceTemplateKana = "しゅくだいを___。", sentenceEnglish = "homework",
    ),
    VocabWord(
      id = "v_akeru", kanji = "開ける", reading = "あける", romaji = "akeru",
      english = "to open", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "窓を___。", sentenceTemplateKana = "まどを___。", sentenceEnglish = "the window",
    ),
    VocabWord(
      id = "v_dekakeru", kanji = "出かける", reading = "でかける", romaji = "dekakeru",
      english = "to go out", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "外へ___。", sentenceTemplateKana = "そとへ___。", sentenceEnglish = "outside",
    ),
    VocabWord(
      id = "v_shiraberu", kanji = "調べる", reading = "しらべる", romaji = "shiraberu",
      english = "to look up / investigate", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "辞書で___。", sentenceTemplateKana = "じしょで___。", sentenceEnglish = "with a dictionary",
    ),
    VocabWord(
      id = "v_homeru", kanji = "褒める", reading = "ほめる", romaji = "homeru",
      english = "to praise", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "先生に___。", sentenceTemplateKana = "せんせいに___。", sentenceEnglish = "by the teacher",
    ),
    VocabWord(
      id = "v_ochiru", kanji = "落ちる", reading = "おちる", romaji = "ochiru",
      english = "to fall / fail", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "木から___。", sentenceTemplateKana = "きから___。", sentenceEnglish = "from the tree",
    ),
    VocabWord(
      id = "v_tsuzukeru", kanji = "続ける", reading = "つづける", romaji = "tsuzukeru",
      english = "to continue", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "練習を___。", sentenceTemplateKana = "れんしゅうを___。", sentenceEnglish = "practice",
    ),
    VocabWord(
      id = "v_shinjiru", kanji = "信じる", reading = "しんじる", romaji = "shinjiru",
      english = "to believe", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "友達の言葉を___。", sentenceTemplateKana = "ともだちのことばを___。", sentenceEnglish = "my friend's words",
    ),
    VocabWord(
      id = "v_akirameru", kanji = "諦める", reading = "あきらめる", romaji = "akirameru",
      english = "to give up", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "夢を___。", sentenceTemplateKana = "ゆめを___。", sentenceEnglish = "my dream",
    ),
    VocabWord(
      id = "v_machigaeru", kanji = "間違える", reading = "まちがえる", romaji = "machigaeru",
      english = "to make a mistake", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "答えを___。", sentenceTemplateKana = "こたえを___。", sentenceEnglish = "the answer",
    ),

    // ===== GODAN VERBS (ALL 9 ENDINGS, N5-N3) =====
    VocabWord(
      id = "v_kau", kanji = "買う", reading = "かう", romaji = "kau",
      english = "to buy", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "切符を___。", sentenceTemplateKana = "きっぷを___。", sentenceEnglish = "tickets",
    ),
    VocabWord(
      id = "v_au", kanji = "会う", reading = "あう", romaji = "au",
      english = "to meet", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "友達に___。", sentenceTemplateKana = "ともだちに___。", sentenceEnglish = "a friend",
    ),
    VocabWord(
      id = "v_tsukau", kanji = "使う", reading = "つかう", romaji = "tsukau",
      english = "to use", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "新しいペンを___。", sentenceTemplateKana = "あたらしいぺんを___。", sentenceEnglish = "a new pen",
    ),
    VocabWord(
      id = "v_iku", kanji = "行く", reading = "いく", romaji = "iku",
      english = "to go", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      isIkuException = true,
      sentenceTemplateKanji = "日本へ___。", sentenceTemplateKana = "にほんへ___。", sentenceEnglish = "to Japan",
    ),
    VocabWord(
      id = "v_kaku", kanji = "書く", reading = "かく", romaji = "kaku",
      english = "to write", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "手紙を___。", sentenceTemplateKana = "てがみを___。", sentenceEnglish = "a letter",
    ),
    VocabWord(
      id = "v_kiku", kanji = "聞く", reading = "きく", romaji = "kiku",
      english = "to listen / ask", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "音楽を___。", sentenceTemplateKana = "おんがくを___。", sentenceEnglish = "music",
    ),
    VocabWord(
      id = "v_aruku", kanji = "歩く", reading = "あるく", romaji = "aruku",
      english = "to walk", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "駅まで___。", sentenceTemplateKana = "えきまで___。", sentenceEnglish = "to the station",
    ),
    VocabWord(
      id = "v_oyogu", kanji = "泳ぐ", reading = "およぐ", romaji = "oyogu",
      english = "to swim", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.GU,
      sentenceTemplateKanji = "プールで___。", sentenceTemplateKana = "ぷーるで___。", sentenceEnglish = "in the pool",
    ),
    VocabWord(
      id = "v_isogu", kanji = "急ぐ", reading = "いそぐ", romaji = "isogu",
      english = "to hurry", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.GU,
      sentenceTemplateKanji = "駅へ___。", sentenceTemplateKana = "えきへ___。", sentenceEnglish = "to the station",
    ),
    VocabWord(
      id = "v_hanasu", kanji = "話す", reading = "はなす", romaji = "hanasu",
      english = "to speak", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.SU,
      sentenceTemplateKanji = "日本語を___。", sentenceTemplateKana = "にほんごを___。", sentenceEnglish = "Japanese",
    ),
    VocabWord(
      id = "v_otosu", kanji = "落とす", reading = "おとす", romaji = "otosu",
      english = "to drop", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.SU,
      sentenceTemplateKanji = "財布を___。", sentenceTemplateKana = "さいふを___。", sentenceEnglish = "wallet",
    ),
    VocabWord(
      id = "v_matsu", kanji = "待つ", reading = "まつ", romaji = "matsu",
      english = "to wait", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.TSU,
      sentenceTemplateKanji = "バスを___。", sentenceTemplateKana = "ばすを___。", sentenceEnglish = "for the bus",
    ),
    VocabWord(
      id = "v_katsu", kanji = "勝つ", reading = "かつ", romaji = "katsu",
      english = "to win", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.TSU,
      sentenceTemplateKanji = "試合に___。", sentenceTemplateKana = "しあいに___。", sentenceEnglish = "the match",
    ),
    VocabWord(
      id = "v_shinu", kanji = "死ぬ", reading = "しぬ", romaji = "shinu",
      english = "to die", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.NU,
      sentenceTemplateKanji = "金魚が___。", sentenceTemplateKana = "きんぎょが___。", sentenceEnglish = "the goldfish",
    ),
    VocabWord(
      id = "v_asobu", kanji = "遊ぶ", reading = "あそぶ", romaji = "asobu",
      english = "to play / hang out", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.BU,
      sentenceTemplateKanji = "公園で___。", sentenceTemplateKana = "こうえんで___。", sentenceEnglish = "in the park",
    ),
    VocabWord(
      id = "v_erabu", kanji = "選ぶ", reading = "えらぶ", romaji = "erabu",
      english = "to choose", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.BU,
      sentenceTemplateKanji = "プレゼントを___。", sentenceTemplateKana = "ぷれぜんとを___。", sentenceEnglish = "a present",
    ),
    VocabWord(
      id = "v_yomu", kanji = "読む", reading = "よむ", romaji = "yomu",
      english = "to read", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.MU,
      sentenceTemplateKanji = "本を___。", sentenceTemplateKana = "ほんを___。", sentenceEnglish = "a book",
    ),
    VocabWord(
      id = "v_nomu", kanji = "飲む", reading = "のむ", romaji = "nomu",
      english = "to drink", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.MU,
      sentenceTemplateKanji = "水を___。", sentenceTemplateKana = "みずを___。", sentenceEnglish = "water",
    ),
    VocabWord(
      id = "v_yasumu", kanji = "休む", reading = "やすむ", romaji = "yasumu",
      english = "to rest / take off", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.MU,
      sentenceTemplateKanji = "仕事を___。", sentenceTemplateKana = "しごとを___。", sentenceEnglish = "from work",
    ),
    VocabWord(
      id = "v_kaeru", kanji = "帰る", reading = "かえる", romaji = "kaeru",
      english = "to return home (Godan!)", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "家へ___。", sentenceTemplateKana = "いえへ___。", sentenceEnglish = "home",
    ),
    VocabWord(
      id = "v_hashiru", kanji = "走る", reading = "はしる", romaji = "hashiru",
      english = "to run (Godan!)", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "毎日___。", sentenceTemplateKana = "まいにち___。", sentenceEnglish = "every day",
    ),
    VocabWord(
      id = "v_hairu", kanji = "入る", reading = "はいる", romaji = "hairu",
      english = "to enter (Godan!)", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "部屋に___。", sentenceTemplateKana = "へやに___。", sentenceEnglish = "the room",
    ),
    VocabWord(
      id = "v_furu", kanji = "降る", reading = "ふる", romaji = "furu",
      english = "to fall (rain/snow)", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "雨が___。", sentenceTemplateKana = "あめが___。", sentenceEnglish = "rain",
    ),
    VocabWord(
      id = "v_mamoru", kanji = "守る", reading = "まもる", romaji = "mamoru",
      english = "to protect / keep (promise)", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "約束を___。", sentenceTemplateKana = "やくそくを___。", sentenceEnglish = "a promise",
    ),
    VocabWord(
      id = "v_ganbaru", kanji = "頑張る", reading = "がんばる", romaji = "ganbaru",
      english = "to do one's best", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "最後まで___。", sentenceTemplateKana = "さいごまで___。", sentenceEnglish = "until the end",
    ),

    // ===== IRREGULAR VERBS =====
    VocabWord(
      id = "v_suru", kanji = "する", reading = "する", romaji = "suru",
      english = "to do", jlptLevel = JlptLevel.N5, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "宿題を___。", sentenceTemplateKana = "しゅくだいを___。", sentenceEnglish = "homework",
    ),
    VocabWord(
      id = "v_benkyousuru", kanji = "勉強する", reading = "べんきょうする", romaji = "benkyou suru",
      english = "to study", jlptLevel = JlptLevel.N5, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "日本語を___。", sentenceTemplateKana = "にほんごを___。", sentenceEnglish = "Japanese",
    ),
    VocabWord(
      id = "v_junbisuru", kanji = "準備する", reading = "じゅんびする", romaji = "junbi suru",
      english = "to prepare", jlptLevel = JlptLevel.N4, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "旅行を___。", sentenceTemplateKana = "りょこうを___。", sentenceEnglish = "the trip",
    ),
    VocabWord(
      id = "v_yakusokusuru", kanji = "約束する", reading = "やくそくする", romaji = "yakusoku suru",
      english = "to promise", jlptLevel = JlptLevel.N4, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "友達と___。", sentenceTemplateKana = "ともだちと___。", sentenceEnglish = "with a friend",
    ),
    VocabWord(
      id = "v_kuru", kanji = "来る", reading = "くる", romaji = "kuru",
      english = "to come", jlptLevel = JlptLevel.N5, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "日本へ___。", sentenceTemplateKana = "にほんへ___。", sentenceEnglish = "to Japan",
    ),

    // ===== I-ADJECTIVES (N5-N3) =====
    VocabWord(
      id = "a_takai", kanji = "高い", reading = "たかい", romaji = "takai",
      english = "tall / expensive", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "この本は___。", sentenceTemplateKana = "このほんは___。", sentenceEnglish = "this book",
    ),
    VocabWord(
      id = "a_yasui", kanji = "安い", reading = "やすい", romaji = "yasui",
      english = "cheap / inexpensive", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "この店は___。", sentenceTemplateKana = "このみせは___。", sentenceEnglish = "this shop",
    ),
    VocabWord(
      id = "a_isogashii", kanji = "忙しい", reading = "いそがしい", romaji = "isogashii",
      english = "busy", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "今週は___。", sentenceTemplateKana = "こんしゅうは___。", sentenceEnglish = "this week",
    ),
    VocabWord(
      id = "a_muzukashii", kanji = "難しい", reading = "むずかしい", romaji = "muzukashii",
      english = "difficult", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "この試験は___。", sentenceTemplateKana = "このしけんは___。", sentenceEnglish = "this exam",
    ),
    VocabWord(
      id = "a_oishii", kanji = "美味しい", reading = "おいしい", romaji = "oishii",
      english = "delicious", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "この料理は___。", sentenceTemplateKana = "このりょうりは___。", sentenceEnglish = "this dish",
    ),
    VocabWord(
      id = "a_ii", kanji = "いい", reading = "いい", romaji = "ii",
      english = "good (irregular stem よ!)", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      isYoiException = true,
      sentenceTemplateKanji = "天気が___。", sentenceTemplateKana = "てんきが___。", sentenceEnglish = "the weather",
    ),
    VocabWord(
      id = "a_kibishii", kanji = "厳しい", reading = "きびしい", romaji = "kibishii",
      english = "strict / severe", jlptLevel = JlptLevel.N4, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "ルールが___。", sentenceTemplateKana = "るーるが___。", sentenceEnglish = "the rules",
    ),
    VocabWord(
      id = "a_mezurashii", kanji = "珍しい", reading = "めずらしい", romaji = "mezurashii",
      english = "rare / unusual", jlptLevel = JlptLevel.N3, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "この花は___。", sentenceTemplateKana = "このはなは___。", sentenceEnglish = "this flower",
    ),

    // ===== NA-ADJECTIVES (N5-N3) =====
    VocabWord(
      id = "na_shizuka", kanji = "静か", reading = "しずか", romaji = "shizuka",
      english = "quiet", jlptLevel = JlptLevel.N5, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "この町は___。", sentenceTemplateKana = "このまちは___。", sentenceEnglish = "this town",
    ),
    VocabWord(
      id = "na_benri", kanji = "便利", reading = "べんり", romaji = "benri",
      english = "convenient", jlptLevel = JlptLevel.N5, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "このアプリは___。", sentenceTemplateKana = "このあぷりは___。", sentenceEnglish = "this app",
    ),
    VocabWord(
      id = "na_genki", kanji = "元気", reading = "げんき", romaji = "genki",
      english = "energetic / healthy", jlptLevel = JlptLevel.N5, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "祖母は___。", sentenceTemplateKana = "そぼは___。", sentenceEnglish = "grandmother",
    ),
    VocabWord(
      id = "na_kantan", kanji = "簡単", reading = "かんたん", romaji = "kantan",
      english = "easy / simple", jlptLevel = JlptLevel.N4, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "問題は___。", sentenceTemplateKana = "もんだいは___。", sentenceEnglish = "the problem",
    ),
    VocabWord(
      id = "na_hitsuyou", kanji = "必要", reading = "ひつよう", romaji = "hitsuyou",
      english = "necessary", jlptLevel = JlptLevel.N4, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "パスポートが___。", sentenceTemplateKana = "ぱすぽーとが___。", sentenceEnglish = "a passport",
    ),
    VocabWord(
      id = "na_fukuzatsu", kanji = "複雑", reading = "ふくざつ", romaji = "fukuzatsu",
      english = "complicated", jlptLevel = JlptLevel.N3, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "ルールが___。", sentenceTemplateKana = "るーるが___。", sentenceEnglish = "the rules",
    ),

    // ===== NOUNS (N5-N3) =====
    VocabWord(
      id = "n_gakusei", kanji = "学生", reading = "がくせい", romaji = "gakusei",
      english = "student", jlptLevel = JlptLevel.N5, wordType = WordType.NOUN,
      sentenceTemplateKanji = "彼は___。", sentenceTemplateKana = "かれは___。", sentenceEnglish = "he",
    ),
    VocabWord(
      id = "n_ame", kanji = "雨", reading = "あめ", romaji = "ame",
      english = "rain", jlptLevel = JlptLevel.N5, wordType = WordType.NOUN,
      sentenceTemplateKanji = "明日は___。", sentenceTemplateKana = "あしたは___。", sentenceEnglish = "tomorrow",
    ),
    VocabWord(
      id = "n_yasumi", kanji = "休み", reading = "やすみ", romaji = "yasumi",
      english = "holiday / day off", jlptLevel = JlptLevel.N5, wordType = WordType.NOUN,
      sentenceTemplateKanji = "日曜日は___。", sentenceTemplateKana = "にちようびは___。", sentenceEnglish = "Sunday",
    ),
    VocabWord(
      id = "n_byouki", kanji = "病気", reading = "びょうき", romaji = "byouki",
      english = "illness / sick", jlptLevel = JlptLevel.N4, wordType = WordType.NOUN,
      sentenceTemplateKanji = "冬は___。", sentenceTemplateKana = "ふゆは___。", sentenceEnglish = "in winter",
    ),
    VocabWord(
      id = "n_hontou", kanji = "本当", reading = "ほんとう", romaji = "hontou",
      english = "truth / real", jlptLevel = JlptLevel.N3, wordType = WordType.NOUN,
      sentenceTemplateKanji = "この話は___。", sentenceTemplateKana = "このはなしは___。", sentenceEnglish = "this story",
    ),

    // ===== JLPT N2 VOCABULARY =====
    VocabWord(
      id = "v_mitomeru", kanji = "認める", reading = "みとめる", romaji = "mitomeru",
      english = "to admit / recognize", jlptLevel = JlptLevel.N2, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "自分のミスを___。", sentenceTemplateKana = "じぶんのみすを___。", sentenceEnglish = "one's mistake",
    ),
    VocabWord(
      id = "v_sakeru", kanji = "避ける", reading = "さける", romaji = "sakeru",
      english = "to avoid", jlptLevel = JlptLevel.N2, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "危険を___。", sentenceTemplateKana = "きけんを___。", sentenceEnglish = "danger",
    ),
    VocabWord(
      id = "v_hikiukeru", kanji = "引き受ける", reading = "ひきうける", romaji = "hikiukeru",
      english = "to take on / accept", jlptLevel = JlptLevel.N2, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "その仕事を___。", sentenceTemplateKana = "そのしごとを___。", sentenceEnglish = "that job",
    ),
    VocabWord(
      id = "v_fueru", kanji = "増える", reading = "ふえる", romaji = "fueru",
      english = "to increase", jlptLevel = JlptLevel.N2, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "人口が___。", sentenceTemplateKana = "じんこうが___。", sentenceEnglish = "the population",
    ),
    VocabWord(
      id = "v_kotowaru", kanji = "断る", reading = "ことわる", romaji = "kotowaru",
      english = "to refuse / decline", jlptLevel = JlptLevel.N2, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "依頼を___。", sentenceTemplateKana = "いらいを___。", sentenceEnglish = "the request",
    ),
    VocabWord(
      id = "v_heru", kanji = "減る", reading = "へる", romaji = "heru",
      english = "to decrease (Godan!)", jlptLevel = JlptLevel.N2, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "予算が___。", sentenceTemplateKana = "よさんが___。", sentenceEnglish = "the budget",
    ),
    VocabWord(
      id = "v_mayou", kanji = "迷う", reading = "まよう", romaji = "mayou",
      english = "to hesitate / get lost", jlptLevel = JlptLevel.N2, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "道に___。", sentenceTemplateKana = "みちに___。", sentenceEnglish = "on the road",
    ),
    VocabWord(
      id = "v_ushinau", kanji = "失う", reading = "うしなう", romaji = "ushinau",
      english = "to lose", jlptLevel = JlptLevel.N2, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "自信を___。", sentenceTemplateKana = "じしんを___。", sentenceEnglish = "confidence",
    ),
    VocabWord(
      id = "v_handansuru", kanji = "判断する", reading = "はんだんする", romaji = "handan suru",
      english = "to judge / decide", jlptLevel = JlptLevel.N2, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "状況を___。", sentenceTemplateKana = "じょうきょうを___。", sentenceEnglish = "the situation",
    ),
    VocabWord(
      id = "v_souzousuru", kanji = "想像する", reading = "そうぞうする", romaji = "souzou suru",
      english = "to imagine", jlptLevel = JlptLevel.N2, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "未来を___。", sentenceTemplateKana = "みらいを___。", sentenceEnglish = "the future",
    ),
    VocabWord(
      id = "a_urayamashii", kanji = "羨ましい", reading = "うらやましい", romaji = "urayamashii",
      english = "envious / enviable", jlptLevel = JlptLevel.N2, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "彼の才能が___。", sentenceTemplateKana = "かれのさいのうが___。", sentenceEnglish = "his talent",
    ),
    VocabWord(
      id = "na_juudai", kanji = "重大", reading = "じゅうだい", romaji = "juudai",
      english = "serious / critical", jlptLevel = JlptLevel.N2, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "問題が___。", sentenceTemplateKana = "もんだいが___。", sentenceEnglish = "the problem",
    ),
    VocabWord(
      id = "na_touzen", kanji = "当然", reading = "とうぜん", romaji = "touzen",
      english = "natural / as a matter of course", jlptLevel = JlptLevel.N2, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "その結果は___。", sentenceTemplateKana = "そのけっかは___。", sentenceEnglish = "that result",
    ),
    VocabWord(
      id = "n_shippai", kanji = "失敗", reading = "しっぱい", romaji = "shippai",
      english = "failure", jlptLevel = JlptLevel.N2, wordType = WordType.NOUN,
      sentenceTemplateKanji = "計画は___。", sentenceTemplateKana = "けいかくは___。", sentenceEnglish = "the plan",
    ),
    VocabWord(
      id = "n_sekinin", kanji = "責任", reading = "せきにん", romaji = "sekinin",
      english = "responsibility", jlptLevel = JlptLevel.N2, wordType = WordType.NOUN,
      sentenceTemplateKanji = "それは彼の___。", sentenceTemplateKana = "それはかれの___。", sentenceEnglish = "his responsibility",
    ),

    // ===== JLPT N1 VOCABULARY =====
    VocabWord(
      id = "v_uttaeru", kanji = "訴える", reading = "うったえる", romaji = "uttaeru",
      english = "to appeal / sue", jlptLevel = JlptLevel.N1, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "平和を___。", sentenceTemplateKana = "へいわを___。", sentenceEnglish = "for peace",
    ),
    VocabWord(
      id = "v_kokoromiru", kanji = "試みる", reading = "こころみる", romaji = "kokoromiru",
      english = "to attempt / try", jlptLevel = JlptLevel.N1, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "新しい方法を___。", sentenceTemplateKana = "あたらしいほうほうを___。", sentenceEnglish = "a new method",
    ),
    VocabWord(
      id = "v_samatageru", kanji = "妨げる", reading = "さまたげる", romaji = "samatageru",
      english = "to hinder / obstruct", jlptLevel = JlptLevel.N1, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "成長を___。", sentenceTemplateKana = "せいちょうを___。", sentenceEnglish = "growth",
    ),
    VocabWord(
      id = "v_kutsugaesu", kanji = "覆す", reading = "くつがえす", romaji = "kutsugaesu",
      english = "to overturn / reverse", jlptLevel = JlptLevel.N1, wordType = WordType.GODAN, godanEnding = GodanEnding.SU,
      sentenceTemplateKanji = "常識を___。", sentenceTemplateKana = "じょうしきを___。", sentenceEnglish = "common sense",
    ),
    VocabWord(
      id = "v_tsuranuku", kanji = "貫く", reading = "つらぬく", romaji = "tsuranuku",
      english = "to stick to / pierce", jlptLevel = JlptLevel.N1, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "信念を___。", sentenceTemplateKana = "しんねんを___。", sentenceEnglish = "one's conviction",
    ),
    VocabWord(
      id = "v_idomu", kanji = "挑む", reading = "いどむ", romaji = "idomu",
      english = "to challenge", jlptLevel = JlptLevel.N1, wordType = WordType.GODAN, godanEnding = GodanEnding.MU,
      sentenceTemplateKanji = "難問に___。", sentenceTemplateKana = "なんもんに___。", sentenceEnglish = "a tough problem",
    ),
    VocabWord(
      id = "v_ochiiru", kanji = "陥る", reading = "おちいる", romaji = "ochiiru",
      english = "to fall into (Godan!)", jlptLevel = JlptLevel.N1, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "危機に___。", sentenceTemplateKana = "ききに___。", sentenceEnglish = "into a crisis",
    ),
    VocabWord(
      id = "v_tetteisuru", kanji = "徹底する", reading = "てっていする", romaji = "tettei suru",
      english = "to be thorough / enforce", jlptLevel = JlptLevel.N1, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "安全対策を___。", sentenceTemplateKana = "あんぜんたいさくを___。", sentenceEnglish = "safety measures",
    ),
    VocabWord(
      id = "v_kokufukusuru", kanji = "克服する", reading = "こくふくする", romaji = "kokufuku suru",
      english = "to overcome", jlptLevel = JlptLevel.N1, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "弱点を___。", sentenceTemplateKana = "じゃくてんを___。", sentenceEnglish = "weaknesses",
    ),
    VocabWord(
      id = "a_hanahadashii", kanji = "甚だしい", reading = "はなはだしい", romaji = "hanahadashii",
      english = "extreme / excessive", jlptLevel = JlptLevel.N1, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "被害が___。", sentenceTemplateKana = "ひがいが___。", sentenceEnglish = "the damage",
    ),
    VocabWord(
      id = "a_toboshii", kanji = "乏しい", reading = "とぼしい", romaji = "toboshii",
      english = "scarce / lacking", jlptLevel = JlptLevel.N1, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "資源が___。", sentenceTemplateKana = "しげんが___。", sentenceEnglish = "resources",
    ),
    VocabWord(
      id = "na_kencho", kanji = "顕著", reading = "けんちょ", romaji = "kencho",
      english = "remarkable / conspicuous", jlptLevel = JlptLevel.N1, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "変化が___。", sentenceTemplateKana = "へんかが___。", sentenceEnglish = "the change",
    ),
    VocabWord(
      id = "na_bakudai", kanji = "莫大", reading = "ばくだい", romaji = "bakudai",
      english = "enormous / vast", jlptLevel = JlptLevel.N1, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "費用が___。", sentenceTemplateKana = "ひようが___。", sentenceEnglish = "the cost",
    ),
    VocabWord(
      id = "n_dakyou", kanji = "妥協", reading = "だきょう", romaji = "dakyou",
      english = "compromise", jlptLevel = JlptLevel.N1, wordType = WordType.NOUN,
      sentenceTemplateKanji = "安易な___。", sentenceTemplateKana = "あんいな___。", sentenceEnglish = "an easy compromise",
    ),
    VocabWord(
      id = "n_henken", kanji = "偏見", reading = "へんけん", romaji = "henken",
      english = "prejudice / bias", jlptLevel = JlptLevel.N1, wordType = WordType.NOUN,
      sentenceTemplateKanji = "それは古い___。", sentenceTemplateKana = "それはふるい___。", sentenceEnglish = "that old prejudice",
    ),
  )

  fun findById(id: String): VocabWord? = allWords.firstOrNull { it.id == id }
}
