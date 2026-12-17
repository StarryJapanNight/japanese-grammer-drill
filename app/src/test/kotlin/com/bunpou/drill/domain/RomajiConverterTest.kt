package com.bunpou.drill.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class RomajiConverterTest {

  @Test
  fun convertsStandardAndSokuonRomajiToHiragana() {
    assertEquals("たべない", RomajiConverter.toHiragana("tabenai"))
    assertEquals("いった", RomajiConverter.toHiragana("itta"))
    assertEquals("まって", RomajiConverter.toHiragana("matte"))
    assertEquals("まっちゃ", RomajiConverter.toHiragana("matcha"))
    assertEquals("しんぱい", RomajiConverter.toHiragana("shimpai"))
    assertEquals("かんたん", RomajiConverter.toHiragana("kantan"))
    assertEquals("ほんや", RomajiConverter.toHiragana("hon'ya"))
    assertEquals("たべなければならない", RomajiConverter.toHiragana("tabenakerebanaranai"))
  }

  @Test
  fun convertsTrailingNOnlyWhenCommitted() {
    assertEquals("かんたn", RomajiConverter.toHiragana("kantan", commitTrailingN = false))
    assertEquals("かんたん", RomajiConverter.toHiragana("kantan", commitTrailingN = true))
  }

  @Test
  fun convertsHiraganaToRomaji() {
    assertEquals("tabenai", RomajiConverter.hiraganaToRomaji("たべない"))
    assertEquals("itte", RomajiConverter.hiraganaToRomaji("いって"))
    assertEquals("benkyou", RomajiConverter.hiraganaToRomaji("べんきょう"))
  }
}
