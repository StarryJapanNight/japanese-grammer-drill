package com.bunpou.drill.domain

enum class JlptLevel(val label: String, val description: String) {
  N5("N5", "Foundations"),
  N4("N4", "Intermediate"),
  N3("N3", "Upper-Int"),
  N2("N2", "Advanced"),
  N1("N1", "Mastery"),
}

enum class WordType(val label: String, val japaneseLabel: String) {
  ICHIDAN("Ichidan (Ru-verb)", "一段動詞"),
  GODAN("Godan (U-verb)", "五段動詞"),
  IRREGULAR("Irregular", "不規則動詞"),
  I_ADJECTIVE("i-Adjective", "い形容詞"),
  NA_ADJECTIVE("na-Adjective", "な形容詞"),
  NOUN("Noun", "名詞"),
}

enum class GodanEnding(val kana: Char, val romaji: String) {
  U('う', "u"),
  KU('く', "ku"),
  GU('ぐ', "gu"),
  SU('す', "su"),
  TSU('つ', "tsu"),
  NU('ぬ', "nu"),
  BU('ぶ', "bu"),
  MU('む', "mu"),
  RU('る', "ru"),
}

enum class GrammarCategory(val label: String) {
  POLITE("Polite Forms"),
  BASIC_PLAIN("Plain & Tense"),
  TE_CONJUNCTIVE("Te-form & Aspect"),
  VOICE_MOOD("Potential, Passive & Causative"),
  CONDITIONAL("Conditionals"),
  MODALITY("Obligation, Advice & Conjecture"),
  N3_EXPRESSION("N3 Grammar & Nuance"),
  N2_EXPRESSION("N2 Grammar & Formal"),
  N1_EXPRESSION("N1 Grammar & Literary"),
}

data class GrammarExample(
  val japanese: String,
  val reading: String,
  val romaji: String,
  val english: String,
)

data class GrammarForm(
  val id: String,
  val title: String,
  val pattern: String,
  val jlptLevel: JlptLevel,
  val category: GrammarCategory,
  val englishMeaning: String,
  val promptCue: String,
  val explanation: String,
  val supportedWordTypes: Set<WordType>,
  val rulesByType: Map<WordType, String>,
  val examples: List<GrammarExample>,
)

data class VocabWord(
  val id: String,
  val kanji: String,
  val reading: String,
  val romaji: String,
  val english: String,
  val jlptLevel: JlptLevel,
  val wordType: WordType,
  val godanEnding: GodanEnding? = null,
  val isIkuException: Boolean = false,
  val isYoiException: Boolean = false,
  val isAruException: Boolean = false,
  val sentenceTemplateKanji: String = "",
  val sentenceTemplateKana: String = "",
  val sentenceEnglish: String = "",
) {
  val hasKanji: Boolean
    get() = kanji != reading

  fun sentencePrefix(showKanji: Boolean): String {
    val template = if (showKanji) sentenceTemplateKanji else sentenceTemplateKana
    return if (template.contains("___")) template.substringBefore("___") else ""
  }
}

data class ConjugationResult(
  val kanjiForm: String,
  val kanaForm: String,
  val romajiForm: String,
  val acceptedKanjiVariants: List<String>,
  val acceptedKanaVariants: List<String>,
  val stepByStepRule: String,
  val hint: String,
  val exampleSentenceKanji: String,
  val exampleSentenceKana: String,
  val exampleSentenceRomaji: String,
  val exampleSentenceEnglish: String,
)

data class DrillItem(
  val word: VocabWord,
  val form: GrammarForm,
  val result: ConjugationResult,
)

data class AnswerEvaluation(
  val isCorrect: Boolean,
  val userRawInput: String,
  val userConvertedKana: String,
  val expectedPrimary: String,
  val expectedKana: String,
  val expectedRomaji: String,
  val ruleBreakdown: String,
  val formExplanation: String,
  val exampleSentenceKanji: String,
  val exampleSentenceKana: String,
  val exampleSentenceEnglish: String,
)

data class DrillSettings(
  val selectedLevels: Set<JlptLevel> = JlptLevel.entries.toSet(),
  val selectedWordTypes: Set<WordType> = WordType.entries.toSet(),
  val selectedFormIds: Set<String> = emptySet(),
  val questionCount: Int = 15,
  val showKanji: Boolean = true,
  val showFurigana: Boolean = true,
  val showRomaji: Boolean = false,
  val autoConvertRomaji: Boolean = true,
  val showSentenceContext: Boolean = true,
  val weakSpotsOnly: Boolean = false,
)
