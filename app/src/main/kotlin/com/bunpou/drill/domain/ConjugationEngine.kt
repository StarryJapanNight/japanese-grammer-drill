package com.bunpou.drill.domain

object ConjugationEngine {

  private data class ConjugatedOutputs(
    val primaryKanji: String,
    val primaryKana: String,
    val extraKanji: List<String> = emptyList(),
    val extraKana: List<String> = emptyList(),
    val stepRule: String,
  )

  private data class VerbStems(
    val masuK: String, val masuR: String,
    val aK: String, val aR: String,
    val eK: String, val eR: String,
    val oK: String, val oR: String,
    val teK: String, val teR: String,
    val taK: String, val taR: String,
  )

  fun canConjugate(word: VocabWord, form: GrammarForm): Boolean {
    if (word.wordType !in form.supportedWordTypes) return false
    // Avoid unnatural combinations like ある + imperative/prohibitive/volitional/request/desire/causative
    if (word.isAruException && form.id in setOf(
        "n5_tai", "n5_tekudasai", "n5_naidekudasai", "n5_tewaikenai", "n5_mashou",
        "n4_volitional", "n4_imperative", "n4_prohibitive", "n4_passive",
        "n4_causative", "n4_causative_passive", "n4_temiru", "n4_teoku",
        "n3_nagara", "n3_bekida", "n3_youtosuru", "n3_tearu", "n3_tebakariiru", "n3_ppanashi",
        "n2_kanenai", "n2_kaneru", "n2_kirenai", "n2_gatai", "n2_shidai", "n2_tsutsuaru",
        "n2_zaruwoenai", "n2_zuniwairarenai", "n2_tetamaranai", "n2_tenaranai",
        "n1_beku", "n1_bekarazu", "n1_sobireru", "n1_tsukusu", "n1_teyamanai"
      )
    ) {
      return false
    }
    return true
  }

  fun conjugate(word: VocabWord, form: GrammarForm): ConjugationResult {
    val outputs = when (word.wordType) {
      WordType.ICHIDAN, WordType.GODAN, WordType.IRREGULAR -> conjugateVerb(word, form.id)
      WordType.I_ADJECTIVE -> conjugateIAdjective(word, form.id)
      WordType.NA_ADJECTIVE -> conjugateNominal(word, form.id, isNaAdjective = true)
      WordType.NOUN -> conjugateNominal(word, form.id, isNaAdjective = false)
    }

    val kanjiVariants = (listOf(outputs.primaryKanji) + outputs.extraKanji).distinct()
    val kanaVariants = (listOf(outputs.primaryKana) + outputs.extraKana).distinct()
    val romaji = RomajiConverter.hiraganaToRomaji(outputs.primaryKana)

    val hint = buildHint(outputs.primaryKana, word, form)
    val exKanji = if (word.sentenceTemplateKanji.contains("___")) {
      word.sentenceTemplateKanji.replace("___", outputs.primaryKanji)
    } else {
      outputs.primaryKanji
    }
    val exKana = if (word.sentenceTemplateKana.contains("___")) {
      word.sentenceTemplateKana.replace("___", outputs.primaryKana)
    } else {
      outputs.primaryKana
    }
    val exEnglish = if (word.sentenceEnglish.isNotBlank()) {
      "${word.english} (${word.sentenceEnglish}) — ${form.englishMeaning}"
    } else {
      "${word.english} — ${form.englishMeaning}"
    }
    val exRomaji = RomajiConverter.hiraganaToRomaji(exKana)

    return ConjugationResult(
      kanjiForm = outputs.primaryKanji,
      kanaForm = outputs.primaryKana,
      romajiForm = romaji,
      acceptedKanjiVariants = kanjiVariants,
      acceptedKanaVariants = kanaVariants,
      stepByStepRule = outputs.stepRule,
      hint = hint,
      exampleSentenceKanji = exKanji,
      exampleSentenceKana = exKana,
      exampleSentenceRomaji = exRomaji,
      exampleSentenceEnglish = exEnglish,
    )
  }

  fun evaluateAnswer(item: DrillItem, rawInput: String): AnswerEvaluation {
    val trimmed = rawInput.trim()
    val convertedKana = if (RomajiConverter.containsLatinLetters(trimmed)) {
      RomajiConverter.toHiragana(trimmed, commitTrailingN = true)
    } else {
      RomajiConverter.normalizeJapanese(trimmed)
    }

    val normalizedRaw = RomajiConverter.normalizeJapanese(trimmed)
    val baseWordVariants = (
      item.result.acceptedKanjiVariants.map { RomajiConverter.normalizeJapanese(it) } +
        item.result.acceptedKanaVariants.map { RomajiConverter.normalizeJapanese(it) }
      ).distinct()

    val wordVariants = (
      baseWordVariants +
        baseWordVariants.map {
          it.replace("ては", "てわ")
            .replace("では", "でわ")
            .replace("には", "にわ")
        }
      ).distinct()

    val kanjiTemplate = item.word.sentenceTemplateKanji
    val kanaTemplate = item.word.sentenceTemplateKana.ifBlank { kanjiTemplate }

    val acceptedSet = if (kanjiTemplate.contains("___")) {
      val kanjiPrefix = RomajiConverter.normalizeJapanese(kanjiTemplate.substringBefore("___"))
      val kanaPrefix = RomajiConverter.normalizeJapanese(kanaTemplate.substringBefore("___"))
      val kanjiSuffix = RomajiConverter.normalizeJapanese(kanjiTemplate.substringAfter("___"))
      val kanaSuffix = RomajiConverter.normalizeJapanese(kanaTemplate.substringAfter("___"))

      val particleAltPrefixes = buildList {
        add(kanjiPrefix)
        add(kanaPrefix)
        when {
          kanaPrefix.endsWith("は") -> add(kanaPrefix.dropLast(1) + "わ")
          kanaPrefix.endsWith("へ") -> add(kanaPrefix.dropLast(1) + "え")
          kanaPrefix.endsWith("を") -> add(kanaPrefix.dropLast(1) + "お")
        }
      }.distinct()

      val suffixes = listOf(kanjiSuffix, kanaSuffix).distinct()
      buildSet {
        for (prefix in particleAltPrefixes) {
          for (variant in wordVariants) {
            for (suffix in suffixes) {
              add("$prefix$variant$suffix")
            }
          }
        }
      }
    } else {
      wordVariants.toSet()
    }

    val isCorrect = normalizedRaw.isNotEmpty() &&
      (normalizedRaw in acceptedSet || convertedKana in acceptedSet)

    return AnswerEvaluation(
      isCorrect = isCorrect,
      userRawInput = rawInput,
      userConvertedKana = convertedKana,
      expectedPrimary = item.result.exampleSentenceKanji,
      expectedKana = item.result.exampleSentenceKana,
      expectedRomaji = item.result.exampleSentenceRomaji,
      ruleBreakdown = item.result.stepByStepRule,
      formExplanation = item.form.explanation,
      exampleSentenceKanji = item.result.exampleSentenceKanji,
      exampleSentenceKana = item.result.exampleSentenceKana,
      exampleSentenceEnglish = item.result.exampleSentenceEnglish,
    )
  }

  private fun buildHint(kana: String, word: VocabWord, form: GrammarForm): String {
    val prefix = if (kana.length >= 2) kana.take(2) else kana.take(1)
    val rulePreview = form.rulesByType[word.wordType] ?: ""
    return "Starts with 「$prefix…」 (${word.wordType.label}). $rulePreview"
  }

  private fun buildVerbStems(word: VocabWord): VerbStems {
    if (word.wordType == WordType.ICHIDAN) {
      val k = word.kanji.dropLast(1)
      val r = word.reading.dropLast(1)
      return VerbStems(
        masuK = k, masuR = r,
        aK = k, aR = r,
        eK = k, eR = r,
        oK = k, oR = r,
        teK = "${k}て", teR = "${r}て",
        taK = "${k}た", taR = "${r}た",
      )
    }

    if (word.wordType == WordType.IRREGULAR) {
      return if (word.reading.endsWith("くる")) {
        val prefixK = word.kanji.dropLast(1)
        val prefixR = word.reading.dropLast(2)
        VerbStems(
          masuK = "${prefixK}来", masuR = "${prefixR}き",
          aK = "${prefixK}来", aR = "${prefixR}こ",
          eK = "${prefixK}来", eR = "${prefixR}く",
          oK = "${prefixK}来", oR = "${prefixR}こ",
          teK = "${prefixK}来て", teR = "${prefixR}きて",
          taK = "${prefixK}来た", taR = "${prefixR}きた",
        )
      } else {
        // する and 〜する compound verbs
        val prefixK = word.kanji.dropLast(2)
        val prefixR = word.reading.dropLast(2)
        VerbStems(
          masuK = "${prefixK}し", masuR = "${prefixR}し",
          aK = "${prefixK}し", aR = "${prefixR}し",
          eK = "${prefixK}す", eR = "${prefixR}す",
          oK = "${prefixK}し", oR = "${prefixR}し",
          teK = "${prefixK}して", teR = "${prefixR}して",
          taK = "${prefixK}した", taR = "${prefixR}した",
        )
      }
    }

    // GODAN
    val kBase = word.kanji.dropLast(1)
    val rBase = word.reading.dropLast(1)
    val ending = word.godanEnding ?: GodanEnding.U

    val (aEnd, iEnd, eEnd, oEnd, teEnd, taEnd) = when (ending) {
      GodanEnding.U -> Tuple6("わ", "い", "え", "お", "って", "った")
      GodanEnding.KU -> if (word.isIkuException) {
        Tuple6("か", "き", "け", "こ", "って", "った")
      } else {
        Tuple6("か", "き", "け", "こ", "いて", "いた")
      }
      GodanEnding.GU -> Tuple6("が", "ぎ", "げ", "ご", "いで", "いだ")
      GodanEnding.SU -> Tuple6("さ", "し", "せ", "そ", "して", "した")
      GodanEnding.TSU -> Tuple6("た", "ち", "て", "と", "って", "った")
      GodanEnding.NU -> Tuple6("な", "に", "ね", "の", "んで", "んだ")
      GodanEnding.BU -> Tuple6("ば", "び", "べ", "ぼ", "んで", "んだ")
      GodanEnding.MU -> Tuple6("ま", "み", "め", "も", "んで", "んだ")
      GodanEnding.RU -> Tuple6("ら", "り", "れ", "ろ", "って", "った")
    }

    return VerbStems(
      masuK = "$kBase$iEnd", masuR = "$rBase$iEnd",
      aK = "$kBase$aEnd", aR = "$rBase$aEnd",
      eK = "$kBase$eEnd", eR = "$rBase$eEnd",
      oK = "$kBase$oEnd", oR = "$rBase$oEnd",
      teK = "$kBase$teEnd", teR = "$rBase$teEnd",
      taK = "$kBase$taEnd", taR = "$rBase$taEnd",
    )
  }

  private fun conjugateVerb(word: VocabWord, formId: String): ConjugatedOutputs {
    val s = buildVerbStems(word)
    val dictK = word.kanji
    val dictR = word.reading
    val isKuru = word.wordType == WordType.IRREGULAR && word.reading.endsWith("くる")
    val isSuru = word.wordType == WordType.IRREGULAR && !isKuru
    val prefixK = if (isSuru) word.kanji.dropLast(2) else if (isKuru) word.kanji.dropLast(1) else ""
    val prefixR = if (isSuru) word.reading.dropLast(2) else if (isKuru) word.reading.dropLast(2) else ""

    fun naiParts(): Pair<String, String> = when {
      word.isAruException -> "ない" to "ない"
      else -> "${s.aK}ない" to "${s.aR}ない"
    }

    fun naiStemParts(): Pair<String, String> = when {
      word.isAruException -> "" to ""
      else -> s.aK to s.aR
    }

    fun volitionalParts(): Pair<String, String> = when (word.wordType) {
      WordType.ICHIDAN -> "${s.masuK}よう" to "${s.masuR}よう"
      WordType.GODAN -> "${s.oK}う" to "${s.oR}う"
      WordType.IRREGULAR -> if (isKuru) "${prefixK}来よう" to "${prefixR}こよう" else "${prefixK}しよう" to "${prefixR}しよう"
      else -> dictK to dictR
    }

    return when (formId) {
      "n5_masu" -> ConjugatedOutputs(
        "${s.masuK}ます", "${s.masuR}ます",
        stepRule = "${word.kanji} (${word.wordType.label}) → ます-stem「${s.masuK}」+ ます = ${s.masuK}ます.",
      )
      "n5_masen" -> ConjugatedOutputs(
        "${s.masuK}ません", "${s.masuR}ません",
        stepRule = "${word.kanji} → ます-stem「${s.masuK}」+ ません = ${s.masuK}ません.",
      )
      "n5_mashita" -> ConjugatedOutputs(
        "${s.masuK}ました", "${s.masuR}ました",
        stepRule = "${word.kanji} → ます-stem「${s.masuK}」+ ました = ${s.masuK}ました.",
      )
      "n5_masendeshita" -> ConjugatedOutputs(
        "${s.masuK}ませんでした", "${s.masuR}ませんでした",
        stepRule = "${word.kanji} → ます-stem「${s.masuK}」+ ませんでした = ${s.masuK}ませんでした.",
      )
      "n5_nai" -> {
        val (nk, nr) = naiParts()
        val note = if (word.isAruException) "ある is irregular for negative: ある → ない." else "${word.kanji} → a-stem「${s.aK}」+ ない = $nk."
        ConjugatedOutputs(nk, nr, stepRule = note)
      }
      "n5_ta" -> ConjugatedOutputs(
        s.taK, s.taR,
        stepRule = teTaRuleExplanation(word, s.taK, isTe = false),
      )
      "n5_nakatta" -> {
        val (nk, nr) = naiStemParts()
        ConjugatedOutputs(
          "${nk}なかった", "${nr}なかった",
          stepRule = "Take plain negative「${nk}ない」and replace い with かった → ${nk}なかった.",
        )
      }
      "n5_te" -> ConjugatedOutputs(
        s.teK, s.teR,
        stepRule = teTaRuleExplanation(word, s.teK, isTe = true),
      )
      "n5_teiru" -> ConjugatedOutputs(
        "${s.teK}いる", "${s.teR}いる",
        extraKanji = listOf("${s.teK}います", "${s.teK}る"),
        extraKana = listOf("${s.teR}います", "${s.teR}る"),
        stepRule = "Take て-form「${s.teK}」and attach いる → ${s.teK}いる.",
      )
      "n5_tai" -> ConjugatedOutputs(
        "${s.masuK}たい", "${s.masuR}たい",
        extraKanji = listOf("${s.masuK}たいです"),
        extraKana = listOf("${s.masuR}たいです"),
        stepRule = "Take ます-stem「${s.masuK}」and attach たい → ${s.masuK}たい.",
      )
      "n5_tekudasai" -> ConjugatedOutputs(
        "${s.teK}ください", "${s.teR}ください",
        stepRule = "Take て-form「${s.teK}」and attach ください → ${s.teK}ください.",
      )
      "n5_naidekudasai" -> {
        val (nk, nr) = naiParts()
        ConjugatedOutputs(
          "${nk}でください", "${nr}でください",
          stepRule = "Take plain negative「$nk」and attach でください → ${nk}でください.",
        )
      }
      "n5_temoii" -> ConjugatedOutputs(
        "${s.teK}もいい", "${s.teR}もいい",
        extraKanji = listOf("${s.teK}もいいです", "${s.teK}もいいですか"),
        extraKana = listOf("${s.teR}もいいです", "${s.teR}もいいですか"),
        stepRule = "Take て-form「${s.teK}」and attach もいい → ${s.teK}もいい.",
      )
      "n5_tewaikenai" -> ConjugatedOutputs(
        "${s.teK}はいけない", "${s.teR}はいけない",
        extraKanji = listOf("${s.teK}はいけません", "${s.teK}はだめ", "${s.teK}はだめだ"),
        extraKana = listOf("${s.teR}はいけません", "${s.teR}はだめ", "${s.teR}はだめだ"),
        stepRule = "Take て-form「${s.teK}」and attach はいけない → ${s.teK}はいけない.",
      )
      "n5_mashou" -> ConjugatedOutputs(
        "${s.masuK}ましょう", "${s.masuR}ましょう",
        stepRule = "Take ます-stem「${s.masuK}」and attach ましょう → ${s.masuK}ましょう.",
      )
      "n5_takoto" -> ConjugatedOutputs(
        "${s.taK}ことがある", "${s.taR}ことがある",
        extraKanji = listOf("${s.taK}ことがあります"),
        extraKana = listOf("${s.taR}ことがあります"),
        stepRule = "Take plain past「${s.taK}」and attach ことがある → ${s.taK}ことがある.",
      )

      // ===== N4 VERBS =====
      "n4_potential" -> when (word.wordType) {
        WordType.ICHIDAN -> ConjugatedOutputs(
          "${s.masuK}られる", "${s.masuR}られる",
          extraKanji = listOf("${s.masuK}れる"),
          extraKana = listOf("${s.masuR}れる"),
          stepRule = "Ichidan: drop る and add られる → ${s.masuK}られる (colloquial ${s.masuK}れる also accepted).",
        )
        WordType.GODAN -> ConjugatedOutputs(
          "${s.eK}る", "${s.eR}る",
          stepRule = "Godan: shift -u to -e row「${s.eK}」and add る → ${s.eK}る.",
        )
        WordType.IRREGULAR -> if (isKuru) {
          ConjugatedOutputs(
            "${prefixK}来られる", "${prefixR}こられる",
            extraKanji = listOf("${prefixK}来れる"),
            extraKana = listOf("${prefixR}これる"),
            stepRule = "Irregular 来る → 来られる (こられる); colloquial 来れる also accepted.",
          )
        } else {
          ConjugatedOutputs(
            "${prefixK}できる", "${prefixR}できる",
            extraKanji = listOf("${prefixK}出来る", "${prefixK}することができる"),
            extraKana = listOf("${prefixR}できる", "${prefixR}することができる"),
            stepRule = "Irregular する becomes できる (${prefixK}できる).",
          )
        }
        else -> ConjugatedOutputs(dictK, dictR, stepRule = "")
      }
      "n4_volitional" -> {
        val (vk, vr) = volitionalParts()
        val rule = when (word.wordType) {
          WordType.ICHIDAN -> "Ichidan: drop る and add よう → $vk."
          WordType.GODAN -> "Godan: shift -u to -o row「${s.oK}」and add う → $vk."
          WordType.IRREGULAR -> if (isKuru) "Irregular: 来る → 来よう (こよう)." else "Irregular: する → ${prefixK}しよう."
          else -> ""
        }
        ConjugatedOutputs(vk, vr, stepRule = rule)
      }
      "n4_imperative" -> when (word.wordType) {
        WordType.ICHIDAN -> ConjugatedOutputs(
          "${s.masuK}ろ", "${s.masuR}ろ",
          extraKanji = listOf("${s.masuK}よ"),
          extraKana = listOf("${s.masuR}よ"),
          stepRule = "Ichidan imperative: drop る and add ろ → ${s.masuK}ろ.",
        )
        WordType.GODAN -> ConjugatedOutputs(
          s.eK, s.eR,
          stepRule = "Godan imperative: shift final -u to -e row → ${s.eK}.",
        )
        WordType.IRREGULAR -> if (isKuru) {
          ConjugatedOutputs("${prefixK}来い", "${prefixR}こい", stepRule = "Irregular imperative: 来る → 来い (こい).")
        } else {
          ConjugatedOutputs(
            "${prefixK}しろ", "${prefixR}しろ",
            extraKanji = listOf("${prefixK}せよ"),
            extraKana = listOf("${prefixR}せよ"),
            stepRule = "Irregular imperative: する → ${prefixK}しろ (or せよ).",
          )
        }
        else -> ConjugatedOutputs(dictK, dictR, stepRule = "")
      }
      "n4_prohibitive" -> ConjugatedOutputs(
        "${dictK}な", "${dictR}な",
        stepRule = "Attach な directly to dictionary form「$dictK」→ ${dictK}な.",
      )
      "n4_ba" -> when (word.wordType) {
        WordType.ICHIDAN -> ConjugatedOutputs(
          "${s.masuK}れば", "${s.masuR}れば",
          stepRule = "Ichidan ba-conditional: drop る and add れば → ${s.masuK}れば.",
        )
        WordType.GODAN -> ConjugatedOutputs(
          "${s.eK}ば", "${s.eR}ば",
          stepRule = "Godan ba-conditional: shift -u to -e row「${s.eK}」and add ば → ${s.eK}ば.",
        )
        WordType.IRREGULAR -> if (isKuru) {
          ConjugatedOutputs("${prefixK}来れば", "${prefixR}くれば", stepRule = "Irregular: 来る → 来れば (くれば).")
        } else {
          ConjugatedOutputs("${prefixK}すれば", "${prefixR}すれば", stepRule = "Irregular: する → ${prefixK}すれば.")
        }
        else -> ConjugatedOutputs(dictK, dictR, stepRule = "")
      }
      "n4_tara" -> ConjugatedOutputs(
        "${s.taK}ら", "${s.taR}ら",
        stepRule = "Take plain past「${s.taK}」and add ら → ${s.taK}ら.",
      )
      "n4_nara" -> ConjugatedOutputs(
        "${dictK}なら", "${dictR}なら",
        stepRule = "Attach なら to plain form「$dictK」→ ${dictK}なら.",
      )
      "n4_nakereba" -> {
        val (nk, nr) = naiStemParts()
        ConjugatedOutputs(
          "${nk}なければならない", "${nr}なければならない",
          extraKanji = listOf("${nk}なくてはいけない", "${nk}なければなりません", "${nk}なくてはいけません"),
          extraKana = listOf("${nr}なくてはいけない", "${nr}なければなりません", "${nr}なくてはいけません"),
          stepRule = "Take ない-stem「$nk」and add なければならない → ${nk}なければならない.",
        )
      }
      "n4_nakutemoii" -> {
        val (nk, nr) = naiStemParts()
        ConjugatedOutputs(
          "${nk}なくてもいい", "${nr}なくてもいい",
          extraKanji = listOf("${nk}なくてもいいです"),
          extraKana = listOf("${nr}なくてもいいです"),
          stepRule = "Take ない-stem「$nk」and add くてもいい → ${nk}なくてもいい.",
        )
      }
      "n4_passive" -> when (word.wordType) {
        WordType.ICHIDAN -> ConjugatedOutputs(
          "${s.masuK}られる", "${s.masuR}られる",
          stepRule = "Ichidan passive: drop る and add られる → ${s.masuK}られる.",
        )
        WordType.GODAN -> ConjugatedOutputs(
          "${s.aK}れる", "${s.aR}れる",
          stepRule = "Godan passive: take a-stem「${s.aK}」and add れる → ${s.aK}れる.",
        )
        WordType.IRREGULAR -> if (isKuru) {
          ConjugatedOutputs("${prefixK}来られる", "${prefixR}こられる", stepRule = "Irregular passive: 来る → 来られる (こられる).")
        } else {
          ConjugatedOutputs("${prefixK}される", "${prefixR}される", stepRule = "Irregular passive: する → ${prefixK}される.")
        }
        else -> ConjugatedOutputs(dictK, dictR, stepRule = "")
      }
      "n4_causative" -> when (word.wordType) {
        WordType.ICHIDAN -> ConjugatedOutputs(
          "${s.masuK}させる", "${s.masuR}させる",
          stepRule = "Ichidan causative: drop る and add させる → ${s.masuK}させる.",
        )
        WordType.GODAN -> ConjugatedOutputs(
          "${s.aK}せる", "${s.aR}せる",
          stepRule = "Godan causative: take a-stem「${s.aK}」and add せる → ${s.aK}せる.",
        )
        WordType.IRREGULAR -> if (isKuru) {
          ConjugatedOutputs("${prefixK}来させる", "${prefixR}こさせる", stepRule = "Irregular causative: 来る → 来させる (こさせる).")
        } else {
          ConjugatedOutputs("${prefixK}させる", "${prefixR}させる", stepRule = "Irregular causative: する → ${prefixK}させる.")
        }
        else -> ConjugatedOutputs(dictK, dictR, stepRule = "")
      }
      "n4_causative_passive" -> when (word.wordType) {
        WordType.ICHIDAN -> ConjugatedOutputs(
          "${s.masuK}させられる", "${s.masuR}させられる",
          stepRule = "Ichidan causative-passive: drop る and add させられる → ${s.masuK}させられる.",
        )
        WordType.GODAN -> if (word.godanEnding == GodanEnding.SU) {
          ConjugatedOutputs(
            "${s.aK}せられる", "${s.aR}せられる",
            stepRule = "Godan -す verbs do not contract: a-stem「${s.aK}」+ せられる → ${s.aK}せられる.",
          )
        } else {
          ConjugatedOutputs(
            "${s.aK}される", "${s.aR}される",
            extraKanji = listOf("${s.aK}せられる"),
            extraKana = listOf("${s.aR}せられる"),
            stepRule = "Godan causative-passive: a-stem「${s.aK}」+ される (or uncontracted せられる) → ${s.aK}される.",
          )
        }
        WordType.IRREGULAR -> if (isKuru) {
          ConjugatedOutputs("${prefixK}来させられる", "${prefixR}こさせられる", stepRule = "Irregular: 来る → 来させられる (こさせられる).")
        } else {
          ConjugatedOutputs("${prefixK}させられる", "${prefixR}させられる", stepRule = "Irregular: する → ${prefixK}させられる.")
        }
        else -> ConjugatedOutputs(dictK, dictR, stepRule = "")
      }
      "n4_temiru" -> ConjugatedOutputs(
        "${s.teK}みる", "${s.teR}みる",
        extraKanji = listOf("${s.teK}みます"),
        extraKana = listOf("${s.teR}みます"),
        stepRule = "Take て-form「${s.teK}」and attach みる → ${s.teK}みる.",
      )
      "n4_teshimau" -> ConjugatedOutputs(
        "${s.teK}しまう", "${s.teR}しまう",
        extraKanji = listOf("${s.teK}しまった", "${s.teK}います", "${s.teK}ちゃう"),
        extraKana = listOf("${s.teR}しまった", "${s.teR}います", "${s.teR}ちゃう"),
        stepRule = "Take て-form「${s.teK}」and attach しまう → ${s.teK}しまう.",
      )
      "n4_teoku" -> ConjugatedOutputs(
        "${s.teK}おく", "${s.teR}おく",
        extraKanji = listOf("${s.teK}おきます", "${s.teK}とく"),
        extraKana = listOf("${s.teR}おきます", "${s.teR}とく"),
        stepRule = "Take て-form「${s.teK}」and attach おく → ${s.teK}おく.",
      )
      "n4_souda_looks" -> ConjugatedOutputs(
        "${s.masuK}そうだ", "${s.masuR}そうだ",
        extraKanji = listOf("${s.masuK}そうです"),
        extraKana = listOf("${s.masuR}そうです"),
        stepRule = "Take ます-stem「${s.masuK}」and attach そうだ → ${s.masuK}そうだ.",
      )
      "n4_yasui" -> ConjugatedOutputs(
        "${s.masuK}やすい", "${s.masuR}やすい",
        extraKanji = listOf("${s.masuK}やすいです"),
        extraKana = listOf("${s.masuR}やすいです"),
        stepRule = "Take ます-stem「${s.masuK}」and attach やすい → ${s.masuK}やすい.",
      )
      "n4_nikui" -> ConjugatedOutputs(
        "${s.masuK}にくい", "${s.masuR}にくい",
        extraKanji = listOf("${s.masuK}にくいです"),
        extraKana = listOf("${s.masuR}にくいです"),
        stepRule = "Take ます-stem「${s.masuK}」and attach にくい → ${s.masuK}にくい.",
      )
      "n4_sugiru" -> ConjugatedOutputs(
        "${s.masuK}すぎる", "${s.masuR}すぎる",
        extraKanji = listOf("${s.masuK}すぎます"),
        extraKana = listOf("${s.masuR}すぎます"),
        stepRule = "Take ます-stem「${s.masuK}」and attach すぎる → ${s.masuK}すぎる.",
      )
      "n4_kamoshirenai" -> ConjugatedOutputs(
        "${dictK}かもしれない", "${dictR}かもしれない",
        extraKanji = listOf("${dictK}かもしれません"),
        extraKana = listOf("${dictR}かもしれません"),
        stepRule = "Attach かもしれない to plain dictionary form「$dictK」→ ${dictK}かもしれない.",
      )

      // ===== N3 VERBS =====
      "n3_nagara" -> ConjugatedOutputs(
        "${s.masuK}ながら", "${s.masuR}ながら",
        stepRule = "Take ます-stem「${s.masuK}」and attach ながら → ${s.masuK}ながら.",
      )
      "n3_tabakari" -> ConjugatedOutputs(
        "${s.taK}ばかり", "${s.taR}ばかり",
        extraKanji = listOf("${s.taK}ばかりだ", "${s.taK}ばかりです"),
        extraKana = listOf("${s.taR}ばかりだ", "${s.taR}ばかりです"),
        stepRule = "Take plain past「${s.taK}」and attach ばかり → ${s.taK}ばかり.",
      )
      "n3_hazuda" -> ConjugatedOutputs(
        "${dictK}はずだ", "${dictR}はずだ",
        extraKanji = listOf("${dictK}はずです"),
        extraKana = listOf("${dictR}はずです"),
        stepRule = "Attach はずだ directly to plain form「$dictK」→ ${dictK}はずだ.",
      )
      "n3_bekida" -> if (isSuru) {
        ConjugatedOutputs(
          "${prefixK}すべきだ", "${prefixR}すべきだ",
          extraKanji = listOf("${prefixK}するべきだ", "${prefixK}すべきです", "${prefixK}するべきです"),
          extraKana = listOf("${prefixR}するべきだ", "${prefixR}すべきです", "${prefixR}するべきです"),
          stepRule = "Irregular する drops る before べきだ → ${prefixK}すべきだ (するべきだ also accepted).",
        )
      } else {
        ConjugatedOutputs(
          "${dictK}べきだ", "${dictR}べきだ",
          extraKanji = listOf("${dictK}べきです"),
          extraKana = listOf("${dictR}べきです"),
          stepRule = "Attach べきだ directly to dictionary form「$dictK」→ ${dictK}べきだ.",
        )
      }
      "n3_gachida" -> ConjugatedOutputs(
        "${s.masuK}がちだ", "${s.masuR}がちだ",
        extraKanji = listOf("${s.masuK}がちです", "${s.masuK}がち"),
        extraKana = listOf("${s.masuR}がちです", "${s.masuR}がち"),
        stepRule = "Take ます-stem「${s.masuK}」and attach がちだ → ${s.masuK}がちだ.",
      )
      "n3_youda" -> ConjugatedOutputs(
        "${dictK}ようだ", "${dictR}ようだ",
        extraKanji = listOf("${dictK}ようです"),
        extraKana = listOf("${dictR}ようです"),
        stepRule = "Attach ようだ to plain form「$dictK」→ ${dictK}ようだ.",
      )
      "n3_rashii" -> ConjugatedOutputs(
        "${dictK}らしい", "${dictR}らしい",
        extraKanji = listOf("${dictK}らしいです"),
        extraKana = listOf("${dictR}らしいです"),
        stepRule = "Attach らしい to plain form「$dictK」→ ${dictK}らしい.",
      )
      "n3_zuni" -> if (isSuru) {
        ConjugatedOutputs(
          "${prefixK}せずに", "${prefixR}せずに",
          stepRule = "Irregular: する becomes せずに (${prefixK}せずに) instead of しずに!",
        )
      } else {
        val (nk, nr) = naiStemParts()
        ConjugatedOutputs(
          "${nk}ずに", "${nr}ずに",
          stepRule = "Take ない-stem「$nk」and attach ずに → ${nk}ずに.",
        )
      }
      "n3_temo" -> ConjugatedOutputs(
        "${s.teK}も", "${s.teR}も",
        stepRule = "Take て-form「${s.teK}」and attach も → ${s.teK}も.",
      )
      "n3_wakeniwaikanai" -> ConjugatedOutputs(
        "${dictK}わけにはいかない", "${dictR}わけにはいかない",
        extraKanji = listOf("${dictK}わけにはいきません"),
        extraKana = listOf("${dictR}わけにはいきません"),
        stepRule = "Attach わけにはいかない to dictionary form「$dictK」→ ${dictK}わけにはいかない.",
      )
      "n3_wakeganai" -> ConjugatedOutputs(
        "${dictK}わけがない", "${dictR}わけがない",
        extraKanji = listOf("${dictK}わけがありません", "${dictK}わけはない"),
        extraKana = listOf("${dictR}わけがありません", "${dictR}わけはない"),
        stepRule = "Attach わけがない to plain form「$dictK」→ ${dictK}わけがない.",
      )
      "n3_tatotan" -> ConjugatedOutputs(
        "${s.taK}とたん", "${s.taR}とたん",
        extraKanji = listOf("${s.taK}とたんに"),
        extraKana = listOf("${s.taR}とたんに"),
        stepRule = "Take plain past「${s.taK}」and attach とたん(に) → ${s.taK}とたん.",
      )
      "n3_youtosuru" -> {
        val (vk, vr) = volitionalParts()
        ConjugatedOutputs(
          "${vk}とする", "${vr}とする",
          extraKanji = listOf("${vk}とします", "${vk}とした"),
          extraKana = listOf("${vr}とします", "${vr}とした"),
          stepRule = "Take plain volitional「$vk」and attach とする → ${vk}とする.",
        )
      }
      "n3_tearu" -> ConjugatedOutputs(
        "${s.teK}ある", "${s.teR}ある",
        extraKanji = listOf("${s.teK}あります"),
        extraKana = listOf("${s.teR}あります"),
        stepRule = "Take て-form「${s.teK}」and attach ある → ${s.teK}ある.",
      )
      "n3_noni" -> ConjugatedOutputs(
        "${dictK}のに", "${dictR}のに",
        stepRule = "Attach のに directly to plain form「$dictK」→ ${dictK}のに.",
      )
      "n3_nichigainai" -> ConjugatedOutputs(
        "${dictK}に違いない", "${dictR}に違いない",
        extraKanji = listOf("${dictK}にちがいない", "${dictK}に違いありません"),
        extraKana = listOf("${dictR}にちがいない", "${dictR}にちがいありません"),
        stepRule = "Attach に違いない to plain form「$dictK」→ ${dictK}に違いない.",
      )
      "n3_tebakariiru" -> ConjugatedOutputs(
        "${s.teK}ばかりいる", "${s.teR}ばかりいる",
        extraKanji = listOf("${s.teK}ばかりいます"),
        extraKana = listOf("${s.teR}ばかりいます"),
        stepRule = "Take て-form「${s.teK}」and attach ばかりいる → ${s.teK}ばかりいる.",
      )
      "n3_ppanashi" -> ConjugatedOutputs(
        "${s.masuK}っぱなし", "${s.masuR}っぱなし",
        extraKanji = listOf("${s.masuK}っぱなしだ", "${s.masuK}っぱなしです"),
        extraKana = listOf("${s.masuR}っぱなしだ", "${s.masuR}っぱなしです"),
        stepRule = "Take ます-stem「${s.masuK}」and attach っぱなし → ${s.masuK}っぱなし.",
      )

      // ===== N2 VERBS =====
      "n2_kanenai" -> ConjugatedOutputs(
        "${s.masuK}かねない", "${s.masuR}かねない",
        extraKanji = listOf("${s.masuK}かねません"),
        extraKana = listOf("${s.masuR}かねません"),
        stepRule = "Take ます-stem「${s.masuK}」and attach かねない → ${s.masuK}かねない.",
      )
      "n2_kaneru" -> ConjugatedOutputs(
        "${s.masuK}かねる", "${s.masuR}かねる",
        extraKanji = listOf("${s.masuK}かねます"),
        extraKana = listOf("${s.masuR}かねます"),
        stepRule = "Take ます-stem「${s.masuK}」and attach かねる → ${s.masuK}かねる.",
      )
      "n2_kirenai" -> ConjugatedOutputs(
        "${s.masuK}きれない", "${s.masuR}きれない",
        extraKanji = listOf("${s.masuK}きれません"),
        extraKana = listOf("${s.masuR}きれません"),
        stepRule = "Take ます-stem「${s.masuK}」and attach きれない → ${s.masuK}きれない.",
      )
      "n2_gatai" -> ConjugatedOutputs(
        "${s.masuK}がたい", "${s.masuR}がたい",
        extraKanji = listOf("${s.masuK}がたいです"),
        extraKana = listOf("${s.masuR}がたいです"),
        stepRule = "Take ます-stem「${s.masuK}」and attach がたい → ${s.masuK}がたい.",
      )
      "n2_shidai" -> ConjugatedOutputs(
        "${s.masuK}次第", "${s.masuR}しだい",
        extraKanji = listOf("${s.masuK}しだい"),
        extraKana = listOf("${s.masuR}しだい"),
        stepRule = "Take ます-stem「${s.masuK}」and attach 次第 (しだい) → ${s.masuK}次第.",
      )
      "n2_tsutsuaru" -> ConjugatedOutputs(
        "${s.masuK}つつある", "${s.masuR}つつある",
        extraKanji = listOf("${s.masuK}つつあります"),
        extraKana = listOf("${s.masuR}つつあります"),
        stepRule = "Take ます-stem「${s.masuK}」and attach つつある → ${s.masuK}つつある.",
      )
      "n2_bakarida" -> ConjugatedOutputs(
        "${dictK}ばかりだ", "${dictR}ばかりだ",
        extraKanji = listOf("${dictK}ばかりです"),
        extraKana = listOf("${dictR}ばかりです"),
        stepRule = "Attach ばかりだ to dictionary form「$dictK」→ ${dictK}ばかりだ.",
      )
      "n2_zaruwoenai" -> if (isSuru) {
        ConjugatedOutputs(
          "${prefixK}せざるを得ない", "${prefixR}せざるをえない",
          extraKanji = listOf("${prefixK}せざるをえない", "${prefixK}せざるを得ません", "${prefixK}せざるをえません"),
          extraKana = listOf("${prefixR}せざるをえません"),
          stepRule = "Irregular! する becomes せざるを得ない (${prefixK}せざるを得ない) instead of しざるを得ない.",
        )
      } else {
        val (nk, nr) = naiStemParts()
        ConjugatedOutputs(
          "${nk}ざるを得ない", "${nr}ざるをえない",
          extraKanji = listOf("${nk}ざるをえない", "${nk}ざるを得ません", "${nk}ざるをえません"),
          extraKana = listOf("${nr}ざるをえません"),
          stepRule = "Take ない-stem「$nk」and attach ざるを得ない (ざるをえない) → ${nk}ざるを得ない.",
        )
      }
      "n2_zuniwairarenai" -> if (isSuru) {
        ConjugatedOutputs(
          "${prefixK}せずにはいられない", "${prefixR}せずにはいられない",
          extraKanji = listOf("${prefixK}しないではいられない"),
          extraKana = listOf("${prefixR}しないではいられない"),
          stepRule = "Irregular! する becomes せずにはいられない (${prefixK}せずにはいられない).",
        )
      } else {
        val (nk, nr) = naiStemParts()
        ConjugatedOutputs(
          "${nk}ずにはいられない", "${nr}ずにはいられない",
          extraKanji = listOf("${nk}ないではいられない"),
          extraKana = listOf("${nr}ないではいられない"),
          stepRule = "Take ない-stem「$nk」and attach ずにはいられない → ${nk}ずにはいられない.",
        )
      }
      "n2_tetamaranai" -> ConjugatedOutputs(
        "${s.teK}たまらない", "${s.teR}たまらない",
        extraKanji = listOf("${s.teK}たまりません"),
        extraKana = listOf("${s.teR}たまりません"),
        stepRule = "Take て-form「${s.teK}」and attach たまらない → ${s.teK}たまらない.",
      )
      "n2_tenaranai" -> ConjugatedOutputs(
        "${s.teK}ならない", "${s.teR}ならない",
        extraKanji = listOf("${s.teK}なりません"),
        extraKana = listOf("${s.teR}なりません"),
        stepRule = "Take て-form「${s.teK}」and attach ならない → ${s.teK}ならない.",
      )
      "n2_monoda" -> ConjugatedOutputs(
        "${dictK}ものだ", "${dictR}ものだ",
        extraKanji = listOf("${dictK}ものです"),
        extraKana = listOf("${dictR}ものです"),
        stepRule = "Attach ものだ to plain form「$dictK」→ ${dictK}ものだ.",
      )
      "n2_monoka" -> ConjugatedOutputs(
        "${dictK}ものか", "${dictR}ものか",
        extraKanji = listOf("${dictK}もんか"),
        extraKana = listOf("${dictR}もんか"),
        stepRule = "Attach ものか (or もんか) to plain form「$dictK」→ ${dictK}ものか.",
      )
      "n2_kuseni" -> ConjugatedOutputs(
        "${dictK}くせに", "${dictR}くせに",
        stepRule = "Attach くせに directly to plain form「$dictK」→ ${dictK}くせに.",
      )
      "n2_dokoroka" -> ConjugatedOutputs(
        "${dictK}どころか", "${dictR}どころか",
        stepRule = "Attach どころか to plain form「$dictK」→ ${dictK}どころか.",
      )
      "n2_osoregaaru" -> ConjugatedOutputs(
        "${dictK}恐れがある", "${dictR}おそれがある",
        extraKanji = listOf("${dictK}おそれがある", "${dictK}恐れがあります", "${dictK}おそれがあります"),
        extraKana = listOf("${dictR}おそれがあります"),
        stepRule = "Attach 恐れがある (おそれがある) to dictionary form「$dictK」.",
      )
      "n2_ueni" -> ConjugatedOutputs(
        "${dictK}上に", "${dictR}うえに",
        extraKanji = listOf("${dictK}うえに"),
        extraKana = listOf("${dictR}うえに"),
        stepRule = "Attach 上に (うえに) to plain form「$dictK」→ ${dictK}上に.",
      )
      "n2_kagiri" -> ConjugatedOutputs(
        "${dictK}限り", "${dictR}かぎり",
        extraKanji = listOf("${dictK}かぎり", "${dictK}限りだ"),
        extraKana = listOf("${dictR}かぎり", "${dictR}かぎりだ"),
        stepRule = "Attach 限り (かぎり) to plain form「$dictK」→ ${dictK}限り.",
      )

      // ===== N1 VERBS =====
      "n1_mai" -> when (word.wordType) {
        WordType.ICHIDAN -> ConjugatedOutputs(
          "${s.masuK}まい", "${s.masuR}まい",
          extraKanji = listOf("${dictK}まい"),
          extraKana = listOf("${dictR}まい"),
          stepRule = "Ichidan: stem + まい (or dictionary form + まい) → ${s.masuK}まい / ${dictK}まい.",
        )
        WordType.GODAN -> ConjugatedOutputs(
          "${dictK}まい", "${dictR}まい",
          stepRule = "Godan: attach まい to dictionary form「$dictK」→ ${dictK}まい.",
        )
        WordType.IRREGULAR -> if (isKuru) {
          ConjugatedOutputs(
            "${prefixK}来まい", "${prefixR}こまい",
            extraKanji = listOf("${prefixK}来るまい"),
            extraKana = listOf("${prefixR}くるまい"),
            stepRule = "Irregular 来る → 来まい (こまい) or 来るまい (くるまい).",
          )
        } else {
          ConjugatedOutputs(
            "${prefixK}するまい", "${prefixR}するまい",
            extraKanji = listOf("${prefixK}しまい"),
            extraKana = listOf("${prefixR}しまい"),
            stepRule = "Irregular する → ${prefixK}するまい (or ${prefixK}しまい).",
          )
        }
        else -> ConjugatedOutputs("${dictK}まい", "${dictR}まい", stepRule = "")
      }
      "n1_beku" -> if (isSuru) {
        ConjugatedOutputs(
          "${prefixK}すべく", "${prefixR}すべく",
          extraKanji = listOf("${prefixK}するべく"),
          extraKana = listOf("${prefixR}するべく"),
          stepRule = "Irregular! する drops る before べく → ${prefixK}すべく (するべく also accepted).",
        )
      } else {
        ConjugatedOutputs(
          "${dictK}べく", "${dictR}べく",
          stepRule = "Attach べく to dictionary form「$dictK」→ ${dictK}べく.",
        )
      }
      "n1_bekarazu" -> if (isSuru) {
        ConjugatedOutputs(
          "${prefixK}すべからず", "${prefixR}すべからず",
          extraKanji = listOf("${prefixK}するべからず"),
          extraKana = listOf("${prefixR}するべからず"),
          stepRule = "Irregular! する drops る before べからず → ${prefixK}すべからず (するべからず also accepted).",
        )
      } else {
        ConjugatedOutputs(
          "${dictK}べからず", "${dictR}べからず",
          stepRule = "Attach べからず to dictionary form「$dictK」→ ${dictK}べからず.",
        )
      }
      "n1_sobireru" -> ConjugatedOutputs(
        "${s.masuK}そびれる", "${s.masuR}そびれる",
        extraKanji = listOf("${s.masuK}そびれた", "${s.masuK}そびれます"),
        extraKana = listOf("${s.masuR}そびれた", "${s.masuR}そびれます"),
        stepRule = "Take ます-stem「${s.masuK}」and attach そびれる → ${s.masuK}そびれる.",
      )
      "n1_tsukusu" -> ConjugatedOutputs(
        "${s.masuK}尽くす", "${s.masuR}つくす",
        extraKanji = listOf("${s.masuK}つくす", "${s.masuK}尽くした", "${s.masuK}つくした"),
        extraKana = listOf("${s.masuR}つくした"),
        stepRule = "Take ます-stem「${s.masuK}」and attach 尽くす (つくす) → ${s.masuK}尽くす.",
      )
      "n1_gahayaika" -> ConjugatedOutputs(
        "${dictK}が早いか", "${dictR}がはやいか",
        extraKanji = listOf("${dictK}がはやいか"),
        extraKana = listOf("${dictR}がはやいか"),
        stepRule = "Attach が早いか (がはやいか) to dictionary form「$dictK」.",
      )
      "n1_yainaya" -> ConjugatedOutputs(
        "${dictK}や否や", "${dictR}やいなや",
        extraKanji = listOf("${dictK}やいなや"),
        extraKana = listOf("${dictR}やいなや"),
        stepRule = "Attach や否や (やいなや) to dictionary form「$dictK」.",
      )
      "n1_niatatte" -> ConjugatedOutputs(
        "${dictK}にあたって", "${dictR}にあたって",
        extraKanji = listOf("${dictK}に当たって", "${dictK}にあたり"),
        extraKana = listOf("${dictR}にあたり"),
        stepRule = "Attach にあたって to dictionary form「$dictK」→ ${dictK}にあたって.",
      )
      "n1_nisaishite" -> ConjugatedOutputs(
        "${dictK}に際して", "${dictR}にさいして",
        extraKanji = listOf("${dictK}にさいして", "${dictK}に際し"),
        extraKana = listOf("${dictR}にさいし"),
        stepRule = "Attach に際して (にさいして) to dictionary form「$dictK」.",
      )
      "n1_kotonaku" -> ConjugatedOutputs(
        "${dictK}ことなく", "${dictR}ことなく",
        stepRule = "Attach ことなく to dictionary form「$dictK」→ ${dictK}ことなく.",
      )
      "n1_teyamanai" -> ConjugatedOutputs(
        "${s.teK}やまない", "${s.teR}やまない",
        extraKanji = listOf("${s.teK}やみません", "${s.teK}止まない"),
        extraKana = listOf("${s.teR}やみません"),
        stepRule = "Take て-form「${s.teK}」and attach やまない → ${s.teK}やまない.",
      )
      "n1_tatokorode" -> ConjugatedOutputs(
        "${s.taK}ところで", "${s.taR}ところで",
        stepRule = "Take plain past「${s.taK}」and attach ところで → ${s.taK}ところで.",
      )
      "n1_monono" -> ConjugatedOutputs(
        "${dictK}ものの", "${dictR}ものの",
        stepRule = "Attach ものの to plain form「$dictK」→ ${dictK}ものの.",
      )
      "n1_karatoitte" -> ConjugatedOutputs(
        "${dictK}からといって", "${dictR}からといって",
        extraKanji = listOf("${dictK}からって"),
        extraKana = listOf("${dictR}からって"),
        stepRule = "Attach からといって to plain form「$dictK」→ ${dictK}からといって.",
      )
      "n1_nikoshitakotowanai" -> ConjugatedOutputs(
        "${dictK}に越したことはない", "${dictR}にこしたことはない",
        extraKanji = listOf("${dictK}にこしたことはない", "${dictK}に越したことはありません"),
        extraKana = listOf("${dictR}にこしたことはありません"),
        stepRule = "Attach に越したことはない (にこしたことはない) to dictionary form「$dictK」.",
      )
      "n1_nitsukete" -> ConjugatedOutputs(
        "${dictK}につけて", "${dictR}につけて",
        extraKanji = listOf("${dictK}につけても"),
        extraKana = listOf("${dictR}につけても"),
        stepRule = "Attach につけて to plain form「$dictK」→ ${dictK}につけて.",
      )
      "n1_toareba" -> ConjugatedOutputs(
        "${dictK}とあれば", "${dictR}とあれば",
        stepRule = "Attach とあれば to plain form「$dictK」→ ${dictK}とあれば.",
      )
      else -> ConjugatedOutputs(dictK, dictR, stepRule = "Use dictionary form $dictK.")
    }
  }

  private fun conjugateIAdjective(word: VocabWord, formId: String): ConjugatedOutputs {
    val dictK = word.kanji
    val dictR = word.reading
    val stemK = if (word.isYoiException) "よ" else dictK.dropLast(1)
    val stemR = if (word.isYoiException) "よ" else dictR.dropLast(1)
    val yoiAltKanji = if (word.isYoiException) "良" else stemK

    fun withYoiAlt(suffix: String, rule: String, extraK: List<String> = emptyList(), extraR: List<String> = emptyList()): ConjugatedOutputs {
      val altK = if (word.isYoiException) listOf("$yoiAltKanji$suffix") else emptyList()
      return ConjugatedOutputs(
        primaryKanji = "$stemK$suffix",
        primaryKana = "$stemR$suffix",
        extraKanji = altK + extraK,
        extraKana = extraR,
        stepRule = rule,
      )
    }

    return when (formId) {
      "n5_masu" -> ConjugatedOutputs(
        "${dictK}です", "${dictR}です",
        extraKanji = if (word.isYoiException) listOf("よいです", "良いです") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいです") else emptyList(),
        stepRule = "い-adjective polite non-past: keep い and add です → ${dictK}です.",
      )
      "n5_masen" -> withYoiAlt(
        "くないです",
        "い-adjective polite negative: replace い with くないです${if (word.isYoiException) " (いい uses stem よ)" else ""} → ${stemK}くないです.",
        extraK = listOf("${stemK}くありません"),
        extraR = listOf("${stemR}くありません"),
      )
      "n5_mashita" -> withYoiAlt(
        "かったです",
        "い-adjective polite past: replace い with かったです → ${stemK}かったです.",
      )
      "n5_masendeshita" -> withYoiAlt(
        "くなかったです",
        "い-adjective polite past negative: replace い with くなかったです → ${stemK}くなかったです.",
        extraK = listOf("${stemK}くありませんでした"),
        extraR = listOf("${stemR}くありませんでした"),
      )
      "n5_nai" -> withYoiAlt(
        "くない",
        "い-adjective plain negative: replace い with くない → ${stemK}くない.",
      )
      "n5_ta" -> withYoiAlt(
        "かった",
        "い-adjective plain past: replace い with かった → ${stemK}かった.",
      )
      "n5_nakatta" -> withYoiAlt(
        "くなかった",
        "い-adjective plain past negative: replace い with くなかった → ${stemK}くなかった.",
      )
      "n5_te" -> withYoiAlt(
        "くて",
        "い-adjective て-form: replace い with くて → ${stemK}くて.",
      )
      "n5_temoii" -> withYoiAlt(
        "くてもいい",
        "い-adjective permission: replace い with くてもいい → ${stemK}くてもいい.",
        extraK = listOf("${stemK}くてもいいです"),
        extraR = listOf("${stemR}くてもいいです"),
      )
      "n4_ba" -> withYoiAlt(
        "ければ",
        "い-adjective ば-conditional: replace い with ければ → ${stemK}ければ.",
      )
      "n4_tara" -> withYoiAlt(
        "かったら",
        "い-adjective たら-conditional: replace い with かったら → ${stemK}かったら.",
      )
      "n4_nara" -> ConjugatedOutputs(
        "${dictK}なら", "${dictR}なら",
        extraKanji = if (word.isYoiException) listOf("よいなら", "良いなら") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいなら") else emptyList(),
        stepRule = "Keep い and add なら → ${dictK}なら.",
      )
      "n4_nakereba" -> withYoiAlt(
        "くなければならない",
        "Replace い with くなければならない → ${stemK}くなければならない.",
        extraK = listOf("${stemK}くなくてはいけない"),
        extraR = listOf("${stemR}くなくてはいけない"),
      )
      "n4_nakutemoii" -> withYoiAlt(
        "くなくてもいい",
        "Replace い with くなくてもいい → ${stemK}くなくてもいい.",
        extraK = listOf("${stemK}くなくてもいいです"),
        extraR = listOf("${stemR}くなくてもいいです"),
      )
      "n4_souda_looks" -> if (word.isYoiException) {
        ConjugatedOutputs(
          "よさそうだ", "よさそうだ",
          extraKanji = listOf("良さそうだ", "よさそうです", "良さそうです"),
          extraKana = listOf("よさそうです"),
          stepRule = "Exception! いい adds さ before そうだ → よさそうだ (not よそうだ).",
        )
      } else {
        ConjugatedOutputs(
          "${stemK}そうだ", "${stemR}そうだ",
          extraKanji = listOf("${stemK}そうです"),
          extraKana = listOf("${stemR}そうです"),
          stepRule = "Drop final い and add そうだ → ${stemK}そうだ.",
        )
      }
      "n4_sugiru" -> withYoiAlt(
        "すぎる",
        "Drop final い and add すぎる → ${stemK}すぎる.",
        extraK = listOf("${stemK}すぎます"),
        extraR = listOf("${stemR}すぎます"),
      )
      "n4_kamoshirenai" -> ConjugatedOutputs(
        "${dictK}かもしれない", "${dictR}かもしれない",
        extraKanji = listOf("${dictK}かもしれません") + if (word.isYoiException) listOf("よいかもしれない", "良いかもしれない") else emptyList(),
        extraKana = listOf("${dictR}かもしれません") + if (word.isYoiException) listOf("よいかもしれない") else emptyList(),
        stepRule = "Attach かもしれない to plain い-adjective「$dictK」.",
      )
      "n3_hazuda" -> ConjugatedOutputs(
        "${dictK}はずだ", "${dictR}はずだ",
        extraKanji = listOf("${dictK}はずです") + if (word.isYoiException) listOf("よいはずだ", "良いはずだ") else emptyList(),
        extraKana = listOf("${dictR}はずです") + if (word.isYoiException) listOf("よいはずだ") else emptyList(),
        stepRule = "Attach はずだ directly after い-adjective「$dictK」.",
      )
      "n3_youda" -> ConjugatedOutputs(
        "${dictK}ようだ", "${dictR}ようだ",
        extraKanji = listOf("${dictK}ようです") + if (word.isYoiException) listOf("よいようだ", "良いようだ") else emptyList(),
        extraKana = listOf("${dictR}ようです") + if (word.isYoiException) listOf("よいようだ") else emptyList(),
        stepRule = "Attach ようだ directly after い-adjective「$dictK」.",
      )
      "n3_rashii" -> ConjugatedOutputs(
        "${dictK}らしい", "${dictR}らしい",
        extraKanji = listOf("${dictK}らしいです") + if (word.isYoiException) listOf("よいらしい", "良いらしい") else emptyList(),
        extraKana = listOf("${dictR}らしいです") + if (word.isYoiException) listOf("よいらしい") else emptyList(),
        stepRule = "Attach らしい directly after い-adjective「$dictK」.",
      )
      "n3_temo" -> withYoiAlt(
        "くても",
        "Replace final い with くても → ${stemK}くても.",
      )
      "n3_wakeganai" -> ConjugatedOutputs(
        "${dictK}わけがない", "${dictR}わけがない",
        extraKanji = listOf("${dictK}わけがありません") + if (word.isYoiException) listOf("よいわけがない", "良いわけがない") else emptyList(),
        extraKana = listOf("${dictR}わけがありません") + if (word.isYoiException) listOf("よいわけがない") else emptyList(),
        stepRule = "Attach わけがない directly after い-adjective「$dictK」.",
      )
      "n3_noni" -> ConjugatedOutputs(
        "${dictK}のに", "${dictR}のに",
        extraKanji = if (word.isYoiException) listOf("よいのに", "良いのに") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいのに") else emptyList(),
        stepRule = "Attach のに directly after い-adjective「$dictK」.",
      )
      "n3_nichigainai" -> ConjugatedOutputs(
        "${dictK}に違いない", "${dictR}に違いない",
        extraKanji = listOf("${dictK}にちがいない", "${dictK}に違いありません"),
        extraKana = listOf("${dictR}にちがいない", "${dictR}にちがいありません"),
        stepRule = "Attach に違いない directly after い-adjective「$dictK」.",
      )
      "n2_tetamaranai" -> withYoiAlt(
        "くてたまらない",
        "Replace い with くてたまらない → ${stemK}くてたまらない.",
        extraK = listOf("${stemK}くてたまりません"),
        extraR = listOf("${stemR}くてたまりません"),
      )
      "n2_tenaranai" -> withYoiAlt(
        "くてならない",
        "Replace い with くてならない → ${stemK}くてならない.",
        extraK = listOf("${stemK}くてなりません"),
        extraR = listOf("${stemR}くてなりません"),
      )
      "n2_monoda" -> ConjugatedOutputs(
        "${dictK}ものだ", "${dictR}ものだ",
        extraKanji = listOf("${dictK}ものです") + if (word.isYoiException) listOf("よいものだ", "良いものだ") else emptyList(),
        extraKana = listOf("${dictR}ものです") + if (word.isYoiException) listOf("よいものだ") else emptyList(),
        stepRule = "Attach ものだ directly after い-adjective「$dictK」.",
      )
      "n2_monoka" -> ConjugatedOutputs(
        "${dictK}ものか", "${dictR}ものか",
        extraKanji = listOf("${dictK}もんか") + if (word.isYoiException) listOf("よいものか", "良いものか") else emptyList(),
        extraKana = listOf("${dictR}もんか") + if (word.isYoiException) listOf("よいものか") else emptyList(),
        stepRule = "Attach ものか directly after い-adjective「$dictK」.",
      )
      "n2_kuseni" -> ConjugatedOutputs(
        "${dictK}くせに", "${dictR}くせに",
        extraKanji = if (word.isYoiException) listOf("よいくせに", "良いくせに") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいくせに") else emptyList(),
        stepRule = "Attach くせに directly after い-adjective「$dictK」.",
      )
      "n2_dokoroka" -> ConjugatedOutputs(
        "${dictK}どころか", "${dictR}どころか",
        extraKanji = if (word.isYoiException) listOf("よいどころか", "良いどころか") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいどころか") else emptyList(),
        stepRule = "Attach どころか directly after い-adjective「$dictK」.",
      )
      "n2_ueni" -> ConjugatedOutputs(
        "${dictK}上に", "${dictR}うえに",
        extraKanji = listOf("${dictK}うえに") + if (word.isYoiException) listOf("よい上に", "良い上に") else emptyList(),
        extraKana = listOf("${dictR}うえに") + if (word.isYoiException) listOf("よいうえに") else emptyList(),
        stepRule = "Attach 上に (うえに) directly after い-adjective「$dictK」.",
      )
      "n2_kagiri" -> ConjugatedOutputs(
        "${dictK}限り", "${dictR}かぎり",
        extraKanji = listOf("${dictK}かぎり") + if (word.isYoiException) listOf("よい限り", "良い限り") else emptyList(),
        extraKana = listOf("${dictR}かぎり") + if (word.isYoiException) listOf("よいかぎり") else emptyList(),
        stepRule = "Attach 限り (かぎり) directly after い-adjective「$dictK」.",
      )
      "n1_tatokorode" -> withYoiAlt(
        "かったところで",
        "Take past かった-form「${stemK}かった」and add ところで → ${stemK}かったところで.",
      )
      "n1_monono" -> ConjugatedOutputs(
        "${dictK}ものの", "${dictR}ものの",
        extraKanji = if (word.isYoiException) listOf("よいものの", "良いものの") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいものの") else emptyList(),
        stepRule = "Attach ものの directly after い-adjective「$dictK」.",
      )
      "n1_karatoitte" -> ConjugatedOutputs(
        "${dictK}からといって", "${dictR}からといって",
        extraKanji = if (word.isYoiException) listOf("よいからといって", "良いからといって") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいからといって") else emptyList(),
        stepRule = "Attach からといって directly after い-adjective「$dictK」.",
      )
      "n1_nikoshitakotowanai" -> ConjugatedOutputs(
        "${dictK}に越したことはない", "${dictR}にこしたことはない",
        extraKanji = listOf("${dictK}にこしたことはない") + if (word.isYoiException) listOf("よいに越したことはない", "よいにこしたことはない") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいにこしたことはない") else emptyList(),
        stepRule = "Attach に越したことはない directly after い-adjective「$dictK」.",
      )
      "n1_nitsukete" -> ConjugatedOutputs(
        "${dictK}につけて", "${dictR}につけて",
        extraKanji = listOf("${dictK}につけても") + if (word.isYoiException) listOf("よいにつけて", "良いにつけて") else emptyList(),
        extraKana = listOf("${dictR}につけても") + if (word.isYoiException) listOf("よいにつけて") else emptyList(),
        stepRule = "Attach につけて directly after い-adjective「$dictK」.",
      )
      "n1_toareba" -> ConjugatedOutputs(
        "${dictK}とあれば", "${dictR}とあれば",
        extraKanji = if (word.isYoiException) listOf("よいとあれば", "良いとあれば") else emptyList(),
        extraKana = if (word.isYoiException) listOf("よいとあれば") else emptyList(),
        stepRule = "Attach とあれば directly after い-adjective「$dictK」.",
      )
      else -> ConjugatedOutputs(dictK, dictR, stepRule = "Keep plain form $dictK.")
    }
  }

  private fun conjugateNominal(word: VocabWord, formId: String, isNaAdjective: Boolean): ConjugatedOutputs {
    val k = word.kanji
    val r = word.reading
    val typeName = if (isNaAdjective) "な-adjective" else "Noun"
    val linker = if (isNaAdjective) "な" else "の"

    return when (formId) {
      "n5_masu" -> ConjugatedOutputs("${k}です", "${r}です", stepRule = "$typeName + です → ${k}です.")
      "n5_masen" -> ConjugatedOutputs(
        "${k}じゃないです", "${r}じゃないです",
        extraKanji = listOf("${k}ではありません", "${k}じゃありません"),
        extraKana = listOf("${r}ではありません", "${r}じゃありません"),
        stepRule = "$typeName polite negative: add じゃないです (or ではありません) → ${k}じゃないです.",
      )
      "n5_mashita" -> ConjugatedOutputs("${k}でした", "${r}でした", stepRule = "$typeName polite past: add でした → ${k}でした.")
      "n5_masendeshita" -> ConjugatedOutputs(
        "${k}じゃなかったです", "${r}じゃなかったです",
        extraKanji = listOf("${k}ではありませんでした", "${k}じゃありませんでした"),
        extraKana = listOf("${r}ではありませんでした", "${r}じゃありませんでした"),
        stepRule = "$typeName polite past negative: add じゃなかったです (or ではありませんでした).",
      )
      "n5_nai" -> ConjugatedOutputs(
        "${k}じゃない", "${r}じゃない",
        extraKanji = listOf("${k}ではない"),
        extraKana = listOf("${r}ではない"),
        stepRule = "$typeName plain negative: add じゃない (or ではない) → ${k}じゃない.",
      )
      "n5_ta" -> ConjugatedOutputs("${k}だった", "${r}だった", stepRule = "$typeName plain past: add だった → ${k}だった.")
      "n5_nakatta" -> ConjugatedOutputs(
        "${k}じゃなかった", "${r}じゃなかった",
        extraKanji = listOf("${k}ではなかった"),
        extraKana = listOf("${r}ではなかった"),
        stepRule = "$typeName plain past negative: add じゃなかった (or ではなかった).",
      )
      "n5_te" -> ConjugatedOutputs("${k}で", "${r}で", stepRule = "$typeName て-form: add で → ${k}で.")
      "n5_temoii" -> ConjugatedOutputs(
        "${k}でもいい", "${r}でもいい",
        extraKanji = listOf("${k}でもいいです"),
        extraKana = listOf("${r}でもいいです"),
        stepRule = "$typeName + でもいい → ${k}でもいい.",
      )
      "n4_ba" -> ConjugatedOutputs(
        "${k}なら", "${r}なら",
        extraKanji = listOf("${k}であれば"),
        extraKana = listOf("${r}であれば"),
        stepRule = "$typeName conditional: add なら (or であれば) → ${k}なら.",
      )
      "n4_tara" -> ConjugatedOutputs("${k}だったら", "${r}だったら", stepRule = "$typeName + だったら → ${k}だったら.")
      "n4_nara" -> ConjugatedOutputs("${k}なら", "${r}なら", stepRule = "$typeName + なら → ${k}なら.")
      "n4_nakereba" -> ConjugatedOutputs(
        "${k}じゃなければならない", "${r}じゃなければならない",
        extraKanji = listOf("${k}でなければならない", "${k}じゃなくてはいけない"),
        extraKana = listOf("${r}でなければならない", "${r}じゃなくてはいけない"),
        stepRule = "$typeName + じゃなければならない (or でなければならない).",
      )
      "n4_nakutemoii" -> ConjugatedOutputs(
        "${k}じゃなくてもいい", "${r}じゃなくてもいい",
        extraKanji = listOf("${k}でなくてもいい", "${k}じゃなくてもいいです"),
        extraKana = listOf("${r}でなくてもいい", "${r}じゃなくてもいいです"),
        stepRule = "$typeName + じゃなくてもいい (or でなくてもいい).",
      )
      "n4_souda_looks" -> ConjugatedOutputs(
        "${k}そうだ", "${r}そうだ",
        extraKanji = listOf("${k}そうです"),
        extraKana = listOf("${r}そうです"),
        stepRule = "な-adjective stem「$k」+ そうだ → ${k}そうだ.",
      )
      "n4_sugiru" -> ConjugatedOutputs(
        "${k}すぎる", "${r}すぎる",
        extraKanji = listOf("${k}すぎます"),
        extraKana = listOf("${r}すぎます"),
        stepRule = "な-adjective stem「$k」+ すぎる → ${k}すぎる.",
      )
      "n4_kamoshirenai" -> ConjugatedOutputs(
        "${k}かもしれない", "${r}かもしれない",
        extraKanji = listOf("${k}かもしれません"),
        extraKana = listOf("${r}かもしれません"),
        stepRule = "$typeName drops だ before かもしれない → ${k}かもしれない.",
      )
      "n3_hazuda" -> ConjugatedOutputs(
        "${k}${linker}はずだ", "${r}${linker}はずだ",
        extraKanji = listOf("${k}${linker}はずです"),
        extraKana = listOf("${r}${linker}はずです"),
        stepRule = "$typeName takes「$linker」before はずだ → ${k}${linker}はずだ.",
      )
      "n3_gachida" -> ConjugatedOutputs(
        "${k}がちだ", "${r}がちだ",
        extraKanji = listOf("${k}がちです", "${k}がち"),
        extraKana = listOf("${r}がちです", "${r}がち"),
        stepRule = "Attach がちだ directly to noun「$k」→ ${k}がちだ.",
      )
      "n3_youda" -> ConjugatedOutputs(
        "${k}${linker}ようだ", "${r}${linker}ようだ",
        extraKanji = listOf("${k}${linker}ようです"),
        extraKana = listOf("${r}${linker}ようです"),
        stepRule = "$typeName takes「$linker」before ようだ → ${k}${linker}ようだ.",
      )
      "n3_rashii" -> ConjugatedOutputs(
        "${k}らしい", "${r}らしい",
        extraKanji = listOf("${k}らしいです"),
        extraKana = listOf("${r}らしいです"),
        stepRule = "$typeName drops だ/な/の before らしい → ${k}らしい.",
      )
      "n3_temo" -> ConjugatedOutputs("${k}でも", "${r}でも", stepRule = "$typeName + でも → ${k}でも.")
      "n3_wakeganai" -> ConjugatedOutputs(
        "${k}${linker}わけがない", "${r}${linker}わけがない",
        extraKanji = listOf("${k}${linker}わけがありません"),
        extraKana = listOf("${r}${linker}わけがありません"),
        stepRule = "$typeName takes「$linker」before わけがない → ${k}${linker}わけがない.",
      )
      "n3_noni" -> ConjugatedOutputs(
        "${k}なのに", "${r}なのに",
        stepRule = "Both な-adjectives and nouns require な before のに → ${k}なのに.",
      )
      "n3_nichigainai" -> ConjugatedOutputs(
        "${k}に違いない", "${r}に違いない",
        extraKanji = listOf("${k}にちがいない", "${k}に違いありません"),
        extraKana = listOf("${r}にちがいない", "${r}にちがいありません"),
        stepRule = "$typeName drops だ before に違いない → ${k}に違いない.",
      )
      "n2_tetamaranai" -> ConjugatedOutputs(
        "${k}でたまらない", "${r}でたまらない",
        extraKanji = listOf("${k}でたまりません"),
        extraKana = listOf("${r}でたまりません"),
        stepRule = "な-adjective stem「$k」+ でたまらない → ${k}でたまらない.",
      )
      "n2_tenaranai" -> ConjugatedOutputs(
        "${k}でならない", "${r}でならない",
        extraKanji = listOf("${k}でなりません"),
        extraKana = listOf("${r}でなりません"),
        stepRule = "な-adjective stem「$k」+ でならない → ${k}でならない.",
      )
      "n2_monoda" -> ConjugatedOutputs(
        "${k}なものだ", "${r}なものだ",
        extraKanji = listOf("${k}なものです"),
        extraKana = listOf("${r}なものです"),
        stepRule = "な-adjective takes な before ものだ → ${k}なものだ.",
      )
      "n2_monoka" -> ConjugatedOutputs(
        "${k}なものか", "${r}なものか",
        extraKanji = listOf("${k}なもんか"),
        extraKana = listOf("${r}なもんか"),
        stepRule = "な-adjective takes な before ものか → ${k}なものか.",
      )
      "n2_kuseni" -> ConjugatedOutputs(
        "${k}${linker}くせに", "${r}${linker}くせに",
        stepRule = "$typeName takes「$linker」before くせに → ${k}${linker}くせに.",
      )
      "n2_dokoroka" -> ConjugatedOutputs(
        "${k}どころか", "${r}どころか",
        stepRule = "$typeName attaches どころか directly to stem「$k」→ ${k}どころか.",
      )
      "n2_osoregaaru" -> ConjugatedOutputs(
        "${k}の恐れがある", "${r}のおそれがある",
        extraKanji = listOf("${k}のおそれがある", "${k}の恐れがあります"),
        extraKana = listOf("${r}のおそれがあります"),
        stepRule = "Noun takes の before 恐れがある → ${k}の恐れがある.",
      )
      "n2_ueni" -> ConjugatedOutputs(
        "${k}${linker}上に", "${r}${linker}うえに",
        extraKanji = listOf("${k}${linker}うえに"),
        extraKana = listOf("${r}${linker}うえに"),
        stepRule = "$typeName takes「$linker」before 上に (うえに) → ${k}${linker}上に.",
      )
      "n2_kagiri" -> ConjugatedOutputs(
        "${k}${linker}限り", "${r}${linker}かぎり",
        extraKanji = listOf("${k}${linker}かぎり", "${k}である限り"),
        extraKana = listOf("${r}${linker}かぎり", "${r}であるかぎり"),
        stepRule = "$typeName takes「$linker」(or である) before 限り → ${k}${linker}限り.",
      )
      "n1_niatatte" -> ConjugatedOutputs(
        "${k}にあたって", "${r}にあたって",
        extraKanji = listOf("${k}に当たって", "${k}にあたり"),
        extraKana = listOf("${r}にあたり"),
        stepRule = "Noun + にあたって → ${k}にあたって.",
      )
      "n1_nisaishite" -> ConjugatedOutputs(
        "${k}に際して", "${r}にさいして",
        extraKanji = listOf("${k}にさいして", "${k}に際し"),
        extraKana = listOf("${r}にさいし"),
        stepRule = "Noun + に際して (にさいして) → ${k}に際して.",
      )
      "n1_tatokorode" -> ConjugatedOutputs(
        "${k}だったところで", "${r}だったところで",
        stepRule = "$typeName takes だった before ところで → ${k}だったところで.",
      )
      "n1_monono" -> if (isNaAdjective) {
        ConjugatedOutputs(
          "${k}なものの", "${r}なものの",
          extraKanji = listOf("${k}であるものの"),
          extraKana = listOf("${r}であるものの"),
          stepRule = "な-adjective takes な (or である) before ものの → ${k}なものの.",
        )
      } else {
        ConjugatedOutputs(
          "${k}であるものの", "${r}であるものの",
          extraKanji = listOf("${k}なものの"),
          extraKana = listOf("${r}なものの"),
          stepRule = "Noun takes である before ものの → ${k}であるものの.",
        )
      }
      "n1_karatoitte" -> ConjugatedOutputs(
        "${k}だからといって", "${r}だからといって",
        extraKanji = listOf("${k}だからって"),
        extraKana = listOf("${r}だからって"),
        stepRule = "$typeName takes だ before からといって → ${k}だからといって.",
      )
      "n1_nikoshitakotowanai" -> ConjugatedOutputs(
        "${k}に越したことはない", "${r}にこしたことはない",
        extraKanji = listOf("${k}にこしたことはない"),
        stepRule = "$typeName stem「$k」+ に越したことはない → ${k}に越したことはない.",
      )
      "n1_nitsukete" -> ConjugatedOutputs(
        "${k}につけて", "${r}につけて",
        extraKanji = listOf("${k}につけても"),
        extraKana = listOf("${r}につけても"),
        stepRule = "Noun + につけて → ${k}につけて.",
      )
      "n1_kiwamarinai" -> ConjugatedOutputs(
        "${k}極まりない", "${r}きわまりない",
        extraKanji = listOf("${k}きわまりない", "${k}極まりないです"),
        extraKana = listOf("${r}きわまりないです"),
        stepRule = "な-adjective stem「$k」+ 極まりない (きわまりない) → ${k}極まりない.",
      )
      "n1_toareba" -> ConjugatedOutputs(
        "${k}とあれば", "${r}とあれば",
        stepRule = "$typeName stem「$k」+ とあれば → ${k}とあれば.",
      )
      else -> ConjugatedOutputs(k, r, stepRule = "Base form $k.")
    }
  }

  private fun teTaRuleExplanation(word: VocabWord, result: String, isTe: Boolean): String {
    val label = if (isTe) "て-form" else "た-form"
    val suffix = if (isTe) "て" else "た"
    val dSuffix = if (isTe) "で" else "だ"
    return when (word.wordType) {
      WordType.ICHIDAN -> "Ichidan $label: drop る and add $suffix → $result."
      WordType.IRREGULAR -> if (word.reading.endsWith("くる")) {
        "Irregular $label: 来る → $result."
      } else {
        "Irregular $label: する → $result."
      }
      WordType.GODAN -> {
        if (word.isIkuException) {
          "Exception! 行く uses っ$suffix instead of い$suffix → $result."
        } else {
          when (word.godanEnding) {
            GodanEnding.U, GodanEnding.TSU, GodanEnding.RU ->
              "Godan う/つ/る $label: replace ending with っ$suffix → $result."
            GodanEnding.MU, GodanEnding.BU, GodanEnding.NU ->
              "Godan む/ぶ/ぬ $label: replace ending with ん$dSuffix → $result."
            GodanEnding.KU ->
              "Godan く $label: replace く with い$suffix → $result."
            GodanEnding.GU ->
              "Godan ぐ $label: replace ぐ with い$dSuffix → $result."
            GodanEnding.SU ->
              "Godan す $label: replace す with し$suffix → $result."
            null -> "Godan $label → $result."
          }
        }
      }
      else -> "$label → $result."
    }
  }

  private data class Tuple6(
    val a: String,
    val i: String,
    val e: String,
    val o: String,
    val te: String,
    val ta: String,
  )
}
