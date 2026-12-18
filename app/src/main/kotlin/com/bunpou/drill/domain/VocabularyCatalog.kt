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
    // ===== EXTRA 100 JLPT VOCABULARY (FROM SPREADSHEET: N5 / N4 / N3) =====
    VocabWord(
      id = "v_miseru", kanji = "見せる", reading = "みせる", romaji = "miseru",
      english = "to show", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "友達に写真を___。", sentenceTemplateKana = "ともだちにしゃしんを___。", sentenceEnglish = "a photo to a friend",
    ),
    VocabWord(
      id = "v_shimeru", kanji = "閉める", reading = "しめる", romaji = "shimeru",
      english = "to close", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "部屋の窓を___。", sentenceTemplateKana = "へやのまどを___。", sentenceEnglish = "the room window",
    ),
    VocabWord(
      id = "v_kotaeru", kanji = "答える", reading = "こたえる", romaji = "kotaeru",
      english = "to answer", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "先生の質問に___。", sentenceTemplateKana = "せんせいのしつもんに___。", sentenceEnglish = "the teacher's question",
    ),
    VocabWord(
      id = "v_ireru", kanji = "入れる", reading = "いれる", romaji = "ireru",
      english = "to put in / insert", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "かばんに本を___。", sentenceTemplateKana = "かばんにほんを___。", sentenceEnglish = "a book into the bag",
    ),
    VocabWord(
      id = "v_kariru", kanji = "借りる", reading = "かりる", romaji = "kariru",
      english = "to borrow", jlptLevel = JlptLevel.N5, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "図書館で本を___。", sentenceTemplateKana = "としょかんでほんを___。", sentenceEnglish = "a book at the library",
    ),
    VocabWord(
      id = "v_atsumeru", kanji = "集める", reading = "あつめる", romaji = "atsumeru",
      english = "to collect / gather", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "古い切手を___。", sentenceTemplateKana = "ふるいきってを___。", sentenceEnglish = "old stamps",
    ),
    VocabWord(
      id = "v_ukeru", kanji = "受ける", reading = "うける", romaji = "ukeru",
      english = "to take (an exam) / receive", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "来月試験を___。", sentenceTemplateKana = "らいげつしけんを___。", sentenceEnglish = "an exam next month",
    ),
    VocabWord(
      id = "v_kangaeru", kanji = "考える", reading = "かんがえる", romaji = "kangaeru",
      english = "to think / consider", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "将来のことを___。", sentenceTemplateKana = "しょうらいのことを___。", sentenceEnglish = "about the future",
    ),
    VocabWord(
      id = "v_kimeru", kanji = "決める", reading = "きめる", romaji = "kimeru",
      english = "to decide", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "旅行の日を___。", sentenceTemplateKana = "りょこうのひを___。", sentenceEnglish = "the trip date",
    ),
    VocabWord(
      id = "v_kuraberu", kanji = "比べる", reading = "くらべる", romaji = "kuraberu",
      english = "to compare", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "二つの値段を___。", sentenceTemplateKana = "ふたつのねだんを___。", sentenceEnglish = "the two prices",
    ),
    VocabWord(
      id = "v_suteru", kanji = "捨てる", reading = "すてる", romaji = "suteru",
      english = "to throw away", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "古い雑誌を___。", sentenceTemplateKana = "ふるいざっしを___。", sentenceEnglish = "old magazines",
    ),
    VocabWord(
      id = "v_sodateru", kanji = "育てる", reading = "そだてる", romaji = "sodateru",
      english = "to raise / grow", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "庭で花を___。", sentenceTemplateKana = "にわではなを___。", sentenceEnglish = "flowers in the garden",
    ),
    VocabWord(
      id = "v_tsutaeru", kanji = "伝える", reading = "つたえる", romaji = "tsutaeru",
      english = "to convey / report", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "みんなに予定を___。", sentenceTemplateKana = "みんなによていを___。", sentenceEnglish = "the schedule to everyone",
    ),
    VocabWord(
      id = "v_todokeru", kanji = "届ける", reading = "とどける", romaji = "todokeru",
      english = "to deliver", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "友達に荷物を___。", sentenceTemplateKana = "ともだちににもつを___。", sentenceEnglish = "a package to a friend",
    ),
    VocabWord(
      id = "v_mitsukeru", kanji = "見つける", reading = "みつける", romaji = "mitsukeru",
      english = "to find", jlptLevel = JlptLevel.N4, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "いい店を___。", sentenceTemplateKana = "いいみせを___。", sentenceEnglish = "a good shop",
    ),
    VocabWord(
      id = "v_azukeru", kanji = "預ける", reading = "あずける", romaji = "azukeru",
      english = "to entrust / deposit", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "駅に荷物を___。", sentenceTemplateKana = "えきににもつを___。", sentenceEnglish = "luggage at the station",
    ),
    VocabWord(
      id = "v_ataeru", kanji = "与える", reading = "あたえる", romaji = "ataeru",
      english = "to give / award", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "犬に食べ物を___。", sentenceTemplateKana = "いぬにたべものを___。", sentenceEnglish = "food to the dog",
    ),
    VocabWord(
      id = "v_kanjiru", kanji = "感じる", reading = "かんじる", romaji = "kanjiru",
      english = "to feel / sense", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "春の風を___。", sentenceTemplateKana = "はるのかぜを___。", sentenceEnglish = "the spring breeze",
    ),
    VocabWord(
      id = "v_semeru", kanji = "責める", reading = "せめる", romaji = "semeru",
      english = "to blame / criticize", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "他人の失敗を___。", sentenceTemplateKana = "たにんのしっぱいを___。", sentenceEnglish = "someone else's mistake",
    ),
    VocabWord(
      id = "v_sonaeru", kanji = "備える", reading = "そなえる", romaji = "sonaeru",
      english = "to prepare / equip", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "将来の災害に___。", sentenceTemplateKana = "しょうらいのさいがいに___。", sentenceEnglish = "for a future disaster",
    ),
    VocabWord(
      id = "v_soroeru", kanji = "揃える", reading = "そろえる", romaji = "soroeru",
      english = "to arrange / prepare", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "必要な書類を___。", sentenceTemplateKana = "ひつようなしょるいを___。", sentenceEnglish = "the necessary documents",
    ),
    VocabWord(
      id = "v_kazoeru", kanji = "数える", reading = "かぞえる", romaji = "kazoeru",
      english = "to count", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "参加者の数を___。", sentenceTemplateKana = "さんかしゃのかずを___。", sentenceEnglish = "the number of participants",
    ),
    VocabWord(
      id = "v_wakeru", kanji = "分ける", reading = "わける", romaji = "wakeru",
      english = "to divide / share", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "お菓子をみんなで___。", sentenceTemplateKana = "おかしをみんなで___。", sentenceEnglish = "sweets with everyone",
    ),
    VocabWord(
      id = "v_noberu", kanji = "述べる", reading = "のべる", romaji = "noberu",
      english = "to state / express", jlptLevel = JlptLevel.N3, wordType = WordType.ICHIDAN,
      sentenceTemplateKanji = "自分の意見を___。", sentenceTemplateKana = "じぶんのいけんを___。", sentenceEnglish = "one's own opinion",
    ),
    VocabWord(
      id = "v_arau", kanji = "洗う", reading = "あらう", romaji = "arau",
      english = "to wash", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "食事の前に手を___。", sentenceTemplateKana = "しょくじのまえにてを___。", sentenceEnglish = "hands before eating",
    ),
    VocabWord(
      id = "v_utau", kanji = "歌う", reading = "うたう", romaji = "utau",
      english = "to sing", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "みんなで歌を___。", sentenceTemplateKana = "みんなでうたを___。", sentenceEnglish = "a song together",
    ),
    VocabWord(
      id = "v_narau", kanji = "習う", reading = "ならう", romaji = "narau",
      english = "to learn", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "先生に書道を___。", sentenceTemplateKana = "せんせいにしょどうを___。", sentenceEnglish = "calligraphy from a teacher",
    ),
    VocabWord(
      id = "v_tetsudau", kanji = "手伝う", reading = "てつだう", romaji = "tetsudau",
      english = "to help / assist", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "母の料理を___。", sentenceTemplateKana = "ははのりょうりを___。", sentenceEnglish = "mom's cooking",
    ),
    VocabWord(
      id = "v_atsukau", kanji = "扱う", reading = "あつかう", romaji = "atsukau",
      english = "to handle / deal with", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.U,
      sentenceTemplateKanji = "道具を丁寧に___。", sentenceTemplateKana = "どうぐをていねいに___。", sentenceEnglish = "tools carefully",
    ),
    VocabWord(
      id = "v_hataraku", kanji = "働く", reading = "はたらく", romaji = "hataraku",
      english = "to work", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "駅前の会社で___。", sentenceTemplateKana = "えきまえのかいしゃで___。", sentenceEnglish = "at a company by the station",
    ),
    VocabWord(
      id = "v_migaku", kanji = "磨く", reading = "みがく", romaji = "migaku",
      english = "to brush / polish", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "朝ごはんの後に歯を___。", sentenceTemplateKana = "あさごはんのあとにはを___。", sentenceEnglish = "teeth after breakfast",
    ),
    VocabWord(
      id = "v_yaku", kanji = "焼く", reading = "やく", romaji = "yaku",
      english = "to bake / grill", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "台所で魚を___。", sentenceTemplateKana = "だいどころでさかなを___。", sentenceEnglish = "fish in the kitchen",
    ),
    VocabWord(
      id = "v_egaku", kanji = "描く", reading = "えがく", romaji = "egaku",
      english = "to draw / paint", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "きれいな風景を___。", sentenceTemplateKana = "きれいなふうけいを___。", sentenceEnglish = "a pretty landscape",
    ),
    VocabWord(
      id = "v_fuku", kanji = "拭く", reading = "ふく", romaji = "fuku",
      english = "to wipe / dry", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.KU,
      sentenceTemplateKanji = "汚れた机を___。", sentenceTemplateKana = "よごれたつくえを___。", sentenceEnglish = "the dirty desk",
    ),
    VocabWord(
      id = "v_nugu", kanji = "脱ぐ", reading = "ぬぐ", romaji = "nugu",
      english = "to take off (shoes/clothes)", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.GU,
      sentenceTemplateKanji = "玄関で靴を___。", sentenceTemplateKana = "げんかんでくつを___。", sentenceEnglish = "shoes at the entrance",
    ),
    VocabWord(
      id = "v_sawagu", kanji = "騒ぐ", reading = "さわぐ", romaji = "sawagu",
      english = "to make noise / clamor", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.GU,
      sentenceTemplateKanji = "図書館の中で___。", sentenceTemplateKana = "としょかんのなかで___。", sentenceEnglish = "inside the library",
    ),
    VocabWord(
      id = "v_fusegu", kanji = "防ぐ", reading = "ふせぐ", romaji = "fusegu",
      english = "to prevent / defend against", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.GU,
      sentenceTemplateKanji = "病気を___。", sentenceTemplateKana = "びょうきを___。", sentenceEnglish = "illness",
    ),
    VocabWord(
      id = "v_kasu", kanji = "貸す", reading = "かす", romaji = "kasu",
      english = "to lend", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.SU,
      sentenceTemplateKanji = "友達に辞書を___。", sentenceTemplateKana = "ともだちにじしょを___。", sentenceEnglish = "a dictionary to a friend",
    ),
    VocabWord(
      id = "v_kaesu", kanji = "返す", reading = "かえす", romaji = "kaesu",
      english = "to return (something)", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.SU,
      sentenceTemplateKanji = "借りた本を___。", sentenceTemplateKana = "かりたほんを___。", sentenceEnglish = "a borrowed book",
    ),
    VocabWord(
      id = "v_naosu", kanji = "直す", reading = "なおす", romaji = "naosu",
      english = "to fix / correct", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.SU,
      sentenceTemplateKanji = "間違えた文を___。", sentenceTemplateKana = "まちがえたぶんを___。", sentenceEnglish = "a mistaken sentence",
    ),
    VocabWord(
      id = "v_kowasu", kanji = "壊す", reading = "こわす", romaji = "kowasu",
      english = "to break (transitive)", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.SU,
      sentenceTemplateKanji = "大切なお皿を___。", sentenceTemplateKana = "たいせつなおさらを___。", sentenceEnglish = "an important plate",
    ),
    VocabWord(
      id = "v_kakusu", kanji = "隠す", reading = "かくす", romaji = "kakusu",
      english = "to hide / conceal", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.SU,
      sentenceTemplateKanji = "本当の理由を___。", sentenceTemplateKana = "ほんとうのりゆうを___。", sentenceEnglish = "the real reason",
    ),
    VocabWord(
      id = "v_tatsu", kanji = "立つ", reading = "たつ", romaji = "tatsu",
      english = "to stand", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.TSU,
      sentenceTemplateKanji = "駅の前に___。", sentenceTemplateKana = "えきのまえに___。", sentenceEnglish = "in front of the station",
    ),
    VocabWord(
      id = "v_utsu", kanji = "打つ", reading = "うつ", romaji = "utsu",
      english = "to hit / strike", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.TSU,
      sentenceTemplateKanji = "球を強く___。", sentenceTemplateKana = "たまをつよく___。", sentenceEnglish = "the ball hard",
    ),
    VocabWord(
      id = "v_sodatsu", kanji = "育つ", reading = "そだつ", romaji = "sodatsu",
      english = "to grow up", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.TSU,
      sentenceTemplateKanji = "子供が元気よく___。", sentenceTemplateKana = "こどもがげんきよく___。", sentenceEnglish = "healthily (child)",
    ),
    VocabWord(
      id = "v_yobu", kanji = "呼ぶ", reading = "よぶ", romaji = "yobu",
      english = "to call / invite", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.BU,
      sentenceTemplateKanji = "友達を家に___。", sentenceTemplateKana = "ともだちをいえに___。", sentenceEnglish = "friends home",
    ),
    VocabWord(
      id = "v_hakobu", kanji = "運ぶ", reading = "はこぶ", romaji = "hakobu",
      english = "to carry / transport", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.BU,
      sentenceTemplateKanji = "重い荷物を___。", sentenceTemplateKana = "おもいにもつを___。", sentenceEnglish = "heavy luggage",
    ),
    VocabWord(
      id = "v_manabu", kanji = "学ぶ", reading = "まなぶ", romaji = "manabu",
      english = "to study / learn", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.BU,
      sentenceTemplateKanji = "日本の歴史を___。", sentenceTemplateKana = "にほんのれきしを___。", sentenceEnglish = "Japanese history",
    ),
    VocabWord(
      id = "v_sumu", kanji = "住む", reading = "すむ", romaji = "sumu",
      english = "to live / reside", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.MU,
      sentenceTemplateKanji = "静かな町に___。", sentenceTemplateKana = "しずかなまちに___。", sentenceEnglish = "in a quiet town",
    ),
    VocabWord(
      id = "v_tanoshimu", kanji = "楽しむ", reading = "たのしむ", romaji = "tanoshimu",
      english = "to enjoy", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.MU,
      sentenceTemplateKanji = "週末の旅行を___。", sentenceTemplateKana = "しゅうまつのりょこうを___。", sentenceEnglish = "the weekend trip",
    ),
    VocabWord(
      id = "v_konomu", kanji = "好む", reading = "このむ", romaji = "konomu",
      english = "to like / prefer", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.MU,
      sentenceTemplateKanji = "静かな場所を___。", sentenceTemplateKana = "しずかなばしょを___。", sentenceEnglish = "quiet places",
    ),
    VocabWord(
      id = "v_suwaru", kanji = "座る", reading = "すわる", romaji = "suwaru",
      english = "to sit", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "前の席に___。", sentenceTemplateKana = "まえのせきに___。", sentenceEnglish = "in a front seat",
    ),
    VocabWord(
      id = "v_okuru", kanji = "送る", reading = "おくる", romaji = "okuru",
      english = "to send", jlptLevel = JlptLevel.N5, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "家族に手紙を___。", sentenceTemplateKana = "かぞくにてがみを___。", sentenceEnglish = "a letter to family",
    ),
    VocabWord(
      id = "v_odoru", kanji = "踊る", reading = "おどる", romaji = "odoru",
      english = "to dance", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "お祭りで楽しく___。", sentenceTemplateKana = "おまつりでたのしく___。", sentenceEnglish = "happily at the festival",
    ),
    VocabWord(
      id = "v_inoru", kanji = "祈る", reading = "いのる", romaji = "inoru",
      english = "to pray / wish", jlptLevel = JlptLevel.N4, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "家族の健康を___。", sentenceTemplateKana = "かぞくのけんこうを___。", sentenceEnglish = "for family's health",
    ),
    VocabWord(
      id = "v_kataru", kanji = "語る", reading = "かたる", romaji = "kataru",
      english = "to talk / tell", jlptLevel = JlptLevel.N3, wordType = WordType.GODAN, godanEnding = GodanEnding.RU,
      sentenceTemplateKanji = "将来の夢を___。", sentenceTemplateKana = "しょうらいのゆめを___。", sentenceEnglish = "about future dreams",
    ),
    VocabWord(
      id = "v_soujisuru", kanji = "掃除する", reading = "そうじする", romaji = "soujisuru",
      english = "to clean", jlptLevel = JlptLevel.N5, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "毎週部屋を___。", sentenceTemplateKana = "まいしゅうへやを___。", sentenceEnglish = "the room every week",
    ),
    VocabWord(
      id = "v_ryourisuru", kanji = "料理する", reading = "りょうりする", romaji = "ryourisuru",
      english = "to cook", jlptLevel = JlptLevel.N5, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "台所で野菜を___。", sentenceTemplateKana = "だいどころでやさいを___。", sentenceEnglish = "vegetables in the kitchen",
    ),
    VocabWord(
      id = "v_ryokousuru", kanji = "旅行する", reading = "りょこうする", romaji = "ryokousuru",
      english = "to travel", jlptLevel = JlptLevel.N5, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "夏休みに外国へ___。", sentenceTemplateKana = "なつやすみにがいこくへ___。", sentenceEnglish = "abroad in summer",
    ),
    VocabWord(
      id = "v_renshuusuru", kanji = "練習する", reading = "れんしゅうする", romaji = "renshuusuru",
      english = "to practice", jlptLevel = JlptLevel.N5, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "毎日漢字を___。", sentenceTemplateKana = "まいにちかんじを___。", sentenceEnglish = "kanji every day",
    ),
    VocabWord(
      id = "v_untensuru", kanji = "運転する", reading = "うんてんする", romaji = "untensuru",
      english = "to drive", jlptLevel = JlptLevel.N4, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "新しい車を___。", sentenceTemplateKana = "あたらしいくるまを___。", sentenceEnglish = "a new car",
    ),
    VocabWord(
      id = "v_yoyakusuru", kanji = "予約する", reading = "よやくする", romaji = "yoyakusuru",
      english = "to reserve / book", jlptLevel = JlptLevel.N4, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "駅前の旅館を___。", sentenceTemplateKana = "えきまえのりょかんを___。", sentenceEnglish = "an inn near the station",
    ),
    VocabWord(
      id = "v_setsumeisuru", kanji = "説明する", reading = "せつめいする", romaji = "setsumeisuru",
      english = "to explain", jlptLevel = JlptLevel.N4, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "新しい規則を___。", sentenceTemplateKana = "あたらしいきそくを___。", sentenceEnglish = "the new rule",
    ),
    VocabWord(
      id = "v_soudansuru", kanji = "相談する", reading = "そうだんする", romaji = "soudansuru",
      english = "to consult / discuss", jlptLevel = JlptLevel.N4, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "先生に進路を___。", sentenceTemplateKana = "せんせいにしんろを___。", sentenceEnglish = "future plans with a teacher",
    ),
    VocabWord(
      id = "v_sotsugyousuru", kanji = "卒業する", reading = "そつぎょうする", romaji = "sotsugyousuru",
      english = "to graduate", jlptLevel = JlptLevel.N4, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "来年の春に大学を___。", sentenceTemplateKana = "らいねんのはるにだいがくを___。", sentenceEnglish = "from university next spring",
    ),
    VocabWord(
      id = "v_kakuninsuru", kanji = "確認する", reading = "かくにんする", romaji = "kakuninsuru",
      english = "to confirm / check", jlptLevel = JlptLevel.N3, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "出発の時間を___。", sentenceTemplateKana = "しゅっぱつのじかんを___。", sentenceEnglish = "departure time",
    ),
    VocabWord(
      id = "v_hakkensuru", kanji = "発見する", reading = "はっけんする", romaji = "hakkensuru",
      english = "to discover", jlptLevel = JlptLevel.N3, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "新しい星を___。", sentenceTemplateKana = "あたらしいほしを___。", sentenceEnglish = "a new star",
    ),
    VocabWord(
      id = "v_sankasuru", kanji = "参加する", reading = "さんかする", romaji = "sankasuru",
      english = "to participate", jlptLevel = JlptLevel.N3, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "地域の大会に___。", sentenceTemplateKana = "ちいきのたいかいに___。", sentenceEnglish = "in the local tournament",
    ),
    VocabWord(
      id = "v_ouensuru", kanji = "応援する", reading = "おうえんする", romaji = "ouensuru",
      english = "to cheer / support", jlptLevel = JlptLevel.N3, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "友達の試合を___。", sentenceTemplateKana = "ともだちのしあいを___。", sentenceEnglish = "a friend's match",
    ),
    VocabWord(
      id = "v_kaiketsusuru", kanji = "解決する", reading = "かいけつする", romaji = "kaiketsusuru",
      english = "to solve / resolve", jlptLevel = JlptLevel.N3, wordType = WordType.IRREGULAR,
      sentenceTemplateKanji = "難しい問題を___。", sentenceTemplateKana = "むずかしいもんだいを___。", sentenceEnglish = "a difficult problem",
    ),
    VocabWord(
      id = "a_tanoshii", kanji = "楽しい", reading = "たのしい", romaji = "tanoshii",
      english = "enjoyable / fun", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "日本の授業は___。", sentenceTemplateKana = "にほんのじゅぎょうは___。", sentenceEnglish = "Japanese class",
    ),
    VocabWord(
      id = "a_omoshiroi", kanji = "面白い", reading = "おもしろい", romaji = "omoshiroi",
      english = "interesting / funny", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "昨日の映画は___。", sentenceTemplateKana = "きのうのえいがは___。", sentenceEnglish = "yesterday's movie",
    ),
    VocabWord(
      id = "a_yasashii", kanji = "優しい", reading = "やさしい", romaji = "yasashii",
      english = "kind / gentle", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "新しい先生は___。", sentenceTemplateKana = "あたらしいせんせいは___。", sentenceEnglish = "the new teacher",
    ),
    VocabWord(
      id = "a_hiroi", kanji = "広い", reading = "ひろい", romaji = "hiroi",
      english = "wide / spacious", jlptLevel = JlptLevel.N5, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "この公園は___。", sentenceTemplateKana = "このこうえんは___。", sentenceEnglish = "this park",
    ),
    VocabWord(
      id = "a_utsukushii", kanji = "美しい", reading = "うつくしい", romaji = "utsukushii",
      english = "beautiful", jlptLevel = JlptLevel.N4, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "山の景色は___。", sentenceTemplateKana = "やまのけしきは___。", sentenceEnglish = "the mountain scenery",
    ),
    VocabWord(
      id = "a_ureshii", kanji = "嬉しい", reading = "うれしい", romaji = "ureshii",
      english = "happy / glad", jlptLevel = JlptLevel.N4, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "合格の知らせは___。", sentenceTemplateKana = "ごうかくのしらせは___。", sentenceEnglish = "news of passing",
    ),
    VocabWord(
      id = "a_kanashii", kanji = "悲しい", reading = "かなしい", romaji = "kanashii",
      english = "sad", jlptLevel = JlptLevel.N4, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "別れの話は___。", sentenceTemplateKana = "わかれのはなしは___。", sentenceEnglish = "the farewell story",
    ),
    VocabWord(
      id = "a_tadashii", kanji = "正しい", reading = "ただしい", romaji = "tadashii",
      english = "correct / right", jlptLevel = JlptLevel.N4, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "彼の意見は___。", sentenceTemplateKana = "かれのいけんは___。", sentenceEnglish = "his opinion",
    ),
    VocabWord(
      id = "a_nemui", kanji = "眠い", reading = "ねむい", romaji = "nemui",
      english = "sleepy", jlptLevel = JlptLevel.N4, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "今日はとても___。", sentenceTemplateKana = "きょうはとても___。", sentenceEnglish = "today",
    ),
    VocabWord(
      id = "a_subarashii", kanji = "素晴らしい", reading = "すばらしい", romaji = "subarashii",
      english = "wonderful", jlptLevel = JlptLevel.N4, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "今日の演奏は___。", sentenceTemplateKana = "きょうのえんそうは___。", sentenceEnglish = "today's performance",
    ),
    VocabWord(
      id = "a_osoroshii", kanji = "恐ろしい", reading = "おそろしい", romaji = "osoroshii",
      english = "terrible / dreadful", jlptLevel = JlptLevel.N3, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "夜の森は___。", sentenceTemplateKana = "よるのもりは___。", sentenceEnglish = "the forest at night",
    ),
    VocabWord(
      id = "a_shitashii", kanji = "親しい", reading = "したしい", romaji = "shitashii",
      english = "close / intimate", jlptLevel = JlptLevel.N3, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "二人の関係は___。", sentenceTemplateKana = "ふたりのかんけいは___。", sentenceEnglish = "their relationship",
    ),
    VocabWord(
      id = "a_kuwashii", kanji = "詳しい", reading = "くわしい", romaji = "kuwashii",
      english = "detailed / knowledgeable", jlptLevel = JlptLevel.N3, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "その説明は___。", sentenceTemplateKana = "そのせつめいは___。", sentenceEnglish = "that explanation",
    ),
    VocabWord(
      id = "a_hageshii", kanji = "激しい", reading = "はげしい", romaji = "hageshii",
      english = "intense / severe", jlptLevel = JlptLevel.N3, wordType = WordType.I_ADJECTIVE,
      sentenceTemplateKanji = "今日の風は___。", sentenceTemplateKana = "きょうのかぜは___。", sentenceEnglish = "today's wind",
    ),
    VocabWord(
      id = "na_yuumei", kanji = "有名", reading = "ゆうめい", romaji = "yuumei",
      english = "famous", jlptLevel = JlptLevel.N5, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "このお寺は___。", sentenceTemplateKana = "このおてらは___。", sentenceEnglish = "this temple",
    ),
    VocabWord(
      id = "na_taisetsu", kanji = "大切", reading = "たいせつ", romaji = "taisetsu",
      english = "important / precious", jlptLevel = JlptLevel.N5, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "家族の思い出は___。", sentenceTemplateKana = "かぞくのおもいでは___。", sentenceEnglish = "family memories",
    ),
    VocabWord(
      id = "na_shinsetsu", kanji = "親切", reading = "しんせつ", romaji = "shinsetsu",
      english = "kind / helpful", jlptLevel = JlptLevel.N4, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "あの店員は___。", sentenceTemplateKana = "あのてんいんは___。", sentenceEnglish = "that store clerk",
    ),
    VocabWord(
      id = "na_anzen", kanji = "安全", reading = "あんぜん", romaji = "anzen",
      english = "safe", jlptLevel = JlptLevel.N4, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "この道は___。", sentenceTemplateKana = "このみちは___。", sentenceEnglish = "this road",
    ),
    VocabWord(
      id = "na_teinei", kanji = "丁寧", reading = "ていねい", romaji = "teinei",
      english = "polite / careful", jlptLevel = JlptLevel.N4, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "彼の言葉は___。", sentenceTemplateKana = "かれのことばは___。", sentenceEnglish = "his words",
    ),
    VocabWord(
      id = "na_kaiteki", kanji = "快適", reading = "かいてき", romaji = "kaiteki",
      english = "comfortable", jlptLevel = JlptLevel.N3, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "新しい部屋は___。", sentenceTemplateKana = "あたらしいへやは___。", sentenceEnglish = "the new room",
    ),
    VocabWord(
      id = "na_seikaku", kanji = "正確", reading = "せいかく", romaji = "seikaku",
      english = "accurate / exact", jlptLevel = JlptLevel.N3, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "時計の時間は___。", sentenceTemplateKana = "とけいのじかんは___。", sentenceEnglish = "the clock's time",
    ),
    VocabWord(
      id = "na_nigate", kanji = "苦手", reading = "にがて", romaji = "nigate",
      english = "weak at / poor at", jlptLevel = JlptLevel.N3, wordType = WordType.NA_ADJECTIVE,
      sentenceTemplateKanji = "私は数学が___。", sentenceTemplateKana = "わたしはすうがくが___。", sentenceEnglish = "mathematics",
    ),
    VocabWord(
      id = "n_shigoto", kanji = "仕事", reading = "しごと", romaji = "shigoto",
      english = "work / job", jlptLevel = JlptLevel.N5, wordType = WordType.NOUN,
      sentenceTemplateKanji = "今日の予定は___。", sentenceTemplateKana = "きょうのよていは___。", sentenceEnglish = "today's schedule",
    ),
    VocabWord(
      id = "n_shiken", kanji = "試験", reading = "しけん", romaji = "shiken",
      english = "exam / test", jlptLevel = JlptLevel.N4, wordType = WordType.NOUN,
      sentenceTemplateKanji = "来週の月曜日は___。", sentenceTemplateKana = "らいしゅうのげつようびは___。", sentenceEnglish = "next Monday",
    ),
    VocabWord(
      id = "n_keiken", kanji = "経験", reading = "けいけん", romaji = "keiken",
      english = "experience", jlptLevel = JlptLevel.N4, wordType = WordType.NOUN,
      sentenceTemplateKanji = "海外の生活はいい___。", sentenceTemplateKana = "かいがいのせいかつはいい___。", sentenceEnglish = "life abroad",
    ),
    VocabWord(
      id = "n_shumi", kanji = "趣味", reading = "しゅみ", romaji = "shumi",
      english = "hobby", jlptLevel = JlptLevel.N4, wordType = WordType.NOUN,
      sentenceTemplateKanji = "料理は私の___。", sentenceTemplateKana = "りょうりはわたしの___。", sentenceEnglish = "cooking",
    ),
    VocabWord(
      id = "n_kaji", kanji = "火事", reading = "かじ", romaji = "kaji",
      english = "fire (accident)", jlptLevel = JlptLevel.N4, wordType = WordType.NOUN,
      sentenceTemplateKanji = "あの煙は___。", sentenceTemplateKana = "あのけむりは___。", sentenceEnglish = "that smoke",
    ),
    VocabWord(
      id = "n_himitsu", kanji = "秘密", reading = "ひみつ", romaji = "himitsu",
      english = "secret", jlptLevel = JlptLevel.N3, wordType = WordType.NOUN,
      sentenceTemplateKanji = "この計画は___。", sentenceTemplateKana = "このけいかくは___。", sentenceEnglish = "this plan",
    ),
    VocabWord(
      id = "n_genkai", kanji = "限界", reading = "げんかい", romaji = "genkai",
      english = "limit", jlptLevel = JlptLevel.N3, wordType = WordType.NOUN,
      sentenceTemplateKanji = "今の体力ではもう___。", sentenceTemplateKana = "いまのたいりょくではもう___。", sentenceEnglish = "at current stamina",
    ),
    VocabWord(
      id = "n_mokuteki", kanji = "目的", reading = "もくてき", romaji = "mokuteki",
      english = "purpose / goal", jlptLevel = JlptLevel.N3, wordType = WordType.NOUN,
      sentenceTemplateKanji = "これが今回の___。", sentenceTemplateKana = "これがこんかいの___。", sentenceEnglish = "this time's purpose",
    ),
  )

  fun findById(id: String): VocabWord? = allWords.firstOrNull { it.id == id }
}
