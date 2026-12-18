package com.bunpou.drill.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ConjugationEngineTest {

  private fun conjugate(wordId: String, formId: String): ConjugationResult {
    val word = VocabularyCatalog.findById(wordId) ?: error("Missing word $wordId")
    val form = GrammarCatalog.findById(formId) ?: error("Missing form $formId")
    return ConjugationEngine.conjugate(word, form)
  }

  @Test
  fun godanAllNineEndingsTeFormAndExceptions() {
    assertEquals("買って", conjugate("v_kau", "n5_te").kanjiForm)
    assertEquals("書いて", conjugate("v_kaku", "n5_te").kanjiForm)
    assertEquals("行って", conjugate("v_iku", "n5_te").kanjiForm)
    assertEquals("いって", conjugate("v_iku", "n5_te").kanaForm)
    assertEquals("泳いで", conjugate("v_oyogu", "n5_te").kanjiForm)
    assertEquals("話して", conjugate("v_hanasu", "n5_te").kanjiForm)
    assertEquals("待って", conjugate("v_matsu", "n5_te").kanjiForm)
    assertEquals("死んで", conjugate("v_shinu", "n5_te").kanjiForm)
    assertEquals("遊んで", conjugate("v_asobu", "n5_te").kanjiForm)
    assertEquals("読んで", conjugate("v_yomu", "n5_te").kanjiForm)
    assertEquals("帰って", conjugate("v_kaeru", "n5_te").kanjiForm)
  }

  @Test
  fun irregularVerbsSuruAndKuruN5ToN3() {
    // 来る
    assertEquals("来ます", conjugate("v_kuru", "n5_masu").kanjiForm)
    assertEquals("きます", conjugate("v_kuru", "n5_masu").kanaForm)
    assertEquals("来ない", conjugate("v_kuru", "n5_nai").kanjiForm)
    assertEquals("こない", conjugate("v_kuru", "n5_nai").kanaForm)
    assertEquals("来た", conjugate("v_kuru", "n5_ta").kanjiForm)
    assertEquals("きた", conjugate("v_kuru", "n5_ta").kanaForm)
    assertEquals("来よう", conjugate("v_kuru", "n4_volitional").kanjiForm)
    assertEquals("こられる", conjugate("v_kuru", "n4_potential").kanaForm)
    assertEquals("こさせる", conjugate("v_kuru", "n4_causative").kanaForm)
    assertEquals("こい", conjugate("v_kuru", "n4_imperative").kanaForm)
    assertEquals("こずに", conjugate("v_kuru", "n3_zuni").kanaForm)

    // 勉強する
    assertEquals("勉強できる", conjugate("v_benkyousuru", "n4_potential").kanjiForm)
    assertEquals("勉強すべきだ", conjugate("v_benkyousuru", "n3_bekida").kanjiForm)
    assertTrue("勉強するべきだ" in conjugate("v_benkyousuru", "n3_bekida").acceptedKanjiVariants)
    assertEquals("勉強せずに", conjugate("v_benkyousuru", "n3_zuni").kanjiForm)
  }

  @Test
  fun causativePassiveGodanSuVsOtherGodan() {
    // 話す (-su) must NOT contract to 話される
    val hanasu = conjugate("v_hanasu", "n4_causative_passive")
    assertEquals("話させられる", hanasu.kanjiForm)
    assertFalse("話される" in hanasu.acceptedKanjiVariants)

    // 飲む (-mu) contracts to 飲まされる and accepts 飲ませられる
    val nomu = conjugate("v_nomu", "n4_causative_passive")
    assertEquals("飲まされる", nomu.kanjiForm)
    assertTrue("飲ませられる" in nomu.acceptedKanjiVariants)
  }

  @Test
  fun adjectivesAndNounsN5ToN3() {
    // いい irregular stem よ
    assertEquals("よくない", conjugate("a_ii", "n5_nai").kanjiForm)
    assertEquals("よかった", conjugate("a_ii", "n5_ta").kanjiForm)
    assertEquals("よければ", conjugate("a_ii", "n4_ba").kanjiForm)
    assertEquals("よさそうだ", conjugate("a_ii", "n4_souda_looks").kanjiForm)
    assertEquals("いいはずだ", conjugate("a_ii", "n3_hazuda").kanjiForm)

    // な-adjective 静か
    assertEquals("静かじゃない", conjugate("na_shizuka", "n5_nai").kanjiForm)
    assertEquals("静かなはずだ", conjugate("na_shizuka", "n3_hazuda").kanjiForm)
    assertEquals("静かなのに", conjugate("na_shizuka", "n3_noni").kanjiForm)

    // Noun 雨
    assertEquals("雨だった", conjugate("n_ame", "n5_ta").kanjiForm)
    assertEquals("雨のはずだ", conjugate("n_ame", "n3_hazuda").kanjiForm)
    assertEquals("雨なのに", conjugate("n_ame", "n3_noni").kanjiForm)
    assertEquals("雨らしい", conjugate("n_ame", "n3_rashii").kanjiForm)
  }

  @Test
  fun evaluateAnswerAcceptsFullSentenceKanjiAndKanaOnly() {
    val word = VocabularyCatalog.findById("v_taberu")!! // 朝ごはんを___。
    val form = GrammarCatalog.findById("n4_nakereba")!!
    val item = DrillItem(word, form, ConjugationEngine.conjugate(word, form))

    // Full sentence in Kanji and Kana is accepted; romaji or ending-only is rejected
    assertTrue(ConjugationEngine.evaluateAnswer(item, "朝ごはんを食べなければならない。").isCorrect)
    assertTrue(ConjugationEngine.evaluateAnswer(item, "朝ごはんを食べなければならない").isCorrect)
    assertTrue(ConjugationEngine.evaluateAnswer(item, "あさごはんをたべなければならない").isCorrect)
    assertTrue(ConjugationEngine.evaluateAnswer(item, "朝ごはんを食べなくてはいけない").isCorrect)
    assertFalse(ConjugationEngine.evaluateAnswer(item, "朝ごはんをtabenakerebanaranai").isCorrect)
    assertFalse(ConjugationEngine.evaluateAnswer(item, "asagohanwotabenakerebanaranai").isCorrect)
    // Ending verb alone without the sentence prefix is rejected
    assertFalse(ConjugationEngine.evaluateAnswer(item, "食べなければならない").isCorrect)

    val kuru = VocabularyCatalog.findById("v_kuru")!! // 日本へ___。
    val tewa = GrammarCatalog.findById("n5_tewaikenai")!!
    val tewaItem = DrillItem(kuru, tewa, ConjugationEngine.conjugate(kuru, tewa))
    assertTrue(ConjugationEngine.evaluateAnswer(tewaItem, "日本へ来てはいけない").isCorrect)
    assertTrue(ConjugationEngine.evaluateAnswer(tewaItem, "にほんへきてはいけない").isCorrect)
    assertFalse(ConjugationEngine.evaluateAnswer(tewaItem, "日本へkitewaikenai").isCorrect)
    assertFalse(ConjugationEngine.evaluateAnswer(tewaItem, "きてはいけない").isCorrect)
  }

  @Test
  fun jlptN2FormsConjugateAndEvaluateCorrectly() {
    // Verb ます-stem & ない-stem N2 forms
    assertEquals("認めざるを得ない", conjugate("v_mitomeru", "n2_zaruwoenai").kanjiForm)
    assertEquals("判断せざるを得ない", conjugate("v_handansuru", "n2_zaruwoenai").kanjiForm)
    assertEquals("こざるをえない", conjugate("v_kuru", "n2_zaruwoenai").kanaForm)
    assertEquals("想像せずにはいられない", conjugate("v_souzousuru", "n2_zuniwairarenai").kanjiForm)
    assertEquals("減りつつある", conjugate("v_heru", "n2_tsutsuaru").kanjiForm)
    assertEquals("断りかねない", conjugate("v_kotowaru", "n2_kanenai").kanjiForm)
    assertEquals("引き受けかねる", conjugate("v_hikiukeru", "n2_kaneru").kanjiForm)

    // Adjectives & Nouns N2 forms
    assertEquals("羨ましくてたまらない", conjugate("a_urayamashii", "n2_tetamaranai").kanjiForm)
    assertEquals("重大でならない", conjugate("na_juudai", "n2_tenaranai").kanjiForm)
    assertEquals("当然なものだ", conjugate("na_touzen", "n2_monoda").kanjiForm)
    assertEquals("簡単なくせに", conjugate("na_kantan", "n2_kuseni").kanjiForm)
    assertEquals("学生のくせに", conjugate("n_gakusei", "n2_kuseni").kanjiForm)
    assertEquals("休みどころか", conjugate("n_yasumi", "n2_dokoroka").kanjiForm)
    assertEquals("失敗の恐れがある", conjugate("n_shippai", "n2_osoregaaru").kanjiForm)
    assertEquals("便利な上に", conjugate("na_benri", "n2_ueni").kanjiForm)
    assertEquals("学生の限り", conjugate("n_gakusei", "n2_kagiri").kanjiForm)

    val handan = VocabularyCatalog.findById("v_handansuru")!! // 状況を___。
    val zuni = GrammarCatalog.findById("n2_zuniwairarenai")!!
    val zuniItem = DrillItem(handan, zuni, ConjugationEngine.conjugate(handan, zuni))
    assertTrue(ConjugationEngine.evaluateAnswer(zuniItem, "状況を判断せずにはいられない").isCorrect)
    assertTrue(ConjugationEngine.evaluateAnswer(zuniItem, "じょうきょうをはんだんせずにはいられない").isCorrect)
    assertFalse(ConjugationEngine.evaluateAnswer(zuniItem, "状況をhandansezuniwairarenai").isCorrect)
  }

  @Test
  fun jlptN1FormsConjugateAndEvaluateCorrectly() {
    // Irregulars & verb conjugations
    assertEquals("するまい", conjugate("v_suru", "n1_mai").kanjiForm)
    assertTrue("しまい" in conjugate("v_suru", "n1_mai").acceptedKanjiVariants)
    assertEquals("こまい", conjugate("v_kuru", "n1_mai").kanaForm)
    assertTrue("くるまい" in conjugate("v_kuru", "n1_mai").acceptedKanaVariants)
    assertEquals("徹底すべく", conjugate("v_tetteisuru", "n1_beku").kanjiForm)
    assertEquals("克服すべからず", conjugate("v_kokufukusuru", "n1_bekarazu").kanjiForm)
    assertEquals("試みそびれる", conjugate("v_kokoromiru", "n1_sobireru").kanjiForm)
    assertEquals("使い尽くす", conjugate("v_tsukau", "n1_tsukusu").kanjiForm)
    assertEquals("挑んでやまない", conjugate("v_idomu", "n1_teyamanai").kanjiForm)
    assertEquals("陥ったところで", conjugate("v_ochiiru", "n1_tatokorode").kanjiForm)

    // Adjectives & Nouns
    assertEquals("甚だしかったところで", conjugate("a_hanahadashii", "n1_tatokorode").kanjiForm)
    assertEquals("顕著極まりない", conjugate("na_kencho", "n1_kiwamarinai").kanjiForm)
    assertEquals("莫大なものの", conjugate("na_bakudai", "n1_monono").kanjiForm)
    assertEquals("妥協であるものの", conjugate("n_dakyou", "n1_monono").kanjiForm)
    assertEquals("偏見だからといって", conjugate("n_henken", "n1_karatoitte").kanjiForm)
    assertEquals("妥協に際して", conjugate("n_dakyou", "n1_nisaishite").kanjiForm)

    val tettei = VocabularyCatalog.findById("v_tetteisuru")!! // 安全対策を___。
    val beku = GrammarCatalog.findById("n1_beku")!!
    val bekuItem = DrillItem(tettei, beku, ConjugationEngine.conjugate(tettei, beku))
    assertTrue(ConjugationEngine.evaluateAnswer(bekuItem, "安全対策を徹底すべく").isCorrect)
    assertTrue(ConjugationEngine.evaluateAnswer(bekuItem, "あんぜんたいさくをてっていすべく").isCorrect)
    assertFalse(ConjugationEngine.evaluateAnswer(bekuItem, "安全対策をtetteisubeku").isCorrect)
  }

  @Test
  fun allFormsConjugateCleanlyForSupportedWords() {
    for (form in GrammarCatalog.allForms) {
      val matchingWords = VocabularyCatalog.allWords.filter { ConjugationEngine.canConjugate(it, form) }
      assertTrue("Form ${form.id} has no matching words", matchingWords.isNotEmpty())
      for (word in matchingWords) {
        val result = ConjugationEngine.conjugate(word, form)
        assertTrue("Empty kanjiForm for ${word.id} + ${form.id}", result.kanjiForm.isNotBlank())
        assertTrue("Empty kanaForm for ${word.id} + ${form.id}", result.kanaForm.isNotBlank())
      }
    }
  }

  @Test
  fun vocabularyCatalogHas195UniqueWordsThatConjugateCleanly() {
    val words = VocabularyCatalog.allWords
    assertEquals(195, words.size)
    assertEquals(195, words.map { it.id }.toSet().size)
    for (word in words) {
      assertTrue("Missing blank in kanji template for ${word.id}", word.sentenceTemplateKanji.contains("___"))
      assertTrue("Missing blank in kana template for ${word.id}", word.sentenceTemplateKana.contains("___"))
    }
    val kariru = VocabularyCatalog.findById("v_kariru")!!
    assertEquals("借りない", ConjugationEngine.conjugate(kariru, GrammarCatalog.findById("n5_nai")!!).kanjiForm)
    val nugu = VocabularyCatalog.findById("v_nugu")!!
    assertEquals("脱いで", ConjugationEngine.conjugate(nugu, GrammarCatalog.findById("n5_te")!!).kanjiForm)
    val yoyaku = VocabularyCatalog.findById("v_yoyakusuru")!!
    assertEquals("予約できる", ConjugationEngine.conjugate(yoyaku, GrammarCatalog.findById("n4_potential")!!).kanjiForm)
    val utsukushii = VocabularyCatalog.findById("a_utsukushii")!!
    assertEquals("美しくない", ConjugationEngine.conjugate(utsukushii, GrammarCatalog.findById("n5_nai")!!).kanjiForm)
    val kaiteki = VocabularyCatalog.findById("na_kaiteki")!!
    val kaitekiNai = ConjugationEngine.conjugate(kaiteki, GrammarCatalog.findById("n5_nai")!!)
    assertEquals("快適じゃない", kaitekiNai.kanjiForm)
    assertTrue(kaitekiNai.acceptedKanjiVariants.contains("快適ではない"))
    val genkai = VocabularyCatalog.findById("n_genkai")!!
    assertEquals("限界だった", ConjugationEngine.conjugate(genkai, GrammarCatalog.findById("n5_ta")!!).kanjiForm)
  }
}
