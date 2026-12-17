package com.bunpou.drill.domain

object RomajiConverter {

  private val multiMap = linkedMapOf(
    // 4-char & special small-tsu / sokuon helpers
    "ltsu" to "っ",
    "xtsu" to "っ",
    // 3-char yoon & special
    "kya" to "きゃ", "kyu" to "きゅ", "kyo" to "きょ",
    "gya" to "ぎゃ", "gyu" to "ぎゅ", "gyo" to "ぎょ",
    "sha" to "しゃ", "shi" to "し", "shu" to "しゅ", "sho" to "しょ",
    "sya" to "しゃ", "syu" to "しゅ", "syo" to "しょ",
    "ja" to "じゃ", "ji" to "じ", "ju" to "じゅ", "jo" to "じょ",
    "jya" to "じゃ", "jyu" to "じゅ", "jyo" to "じょ",
    "zya" to "じゃ", "zyu" to "じゅ", "zyo" to "じょ",
    "cha" to "ちゃ", "chi" to "ち", "chu" to "ちゅ", "cho" to "ちょ",
    "tya" to "ちゃ", "tyu" to "ちゅ", "tyo" to "ちょ",
    "cya" to "ちゃ", "cyu" to "ちゅ", "cyo" to "ちょ",
    "dya" to "ぢゃ", "dyu" to "ぢゅ", "dyo" to "ぢょ",
    "nya" to "にゃ", "nyu" to "にゅ", "nyo" to "にょ",
    "hya" to "ひゃ", "hyu" to "ひゅ", "hyo" to "ひょ",
    "bya" to "びゃ", "byu" to "びゅ", "byo" to "びょ",
    "pya" to "ぴゃ", "pyu" to "ぴゅ", "pyo" to "ぴょ",
    "mya" to "みゃ", "myu" to "みゅ", "myo" to "みょ",
    "rya" to "りゃ", "ryu" to "りゅ", "ryo" to "りょ",
    "tsu" to "つ", "dzu" to "づ",
    "xtu" to "っ", "ltu" to "っ",
    "xya" to "ゃ", "xyu" to "ゅ", "xyo" to "ょ",
    "lya" to "ゃ", "lyu" to "ゅ", "lyo" to "ょ",
    "she" to "しぇ", "che" to "ちぇ", "je" to "じぇ",
    // 2-char kana
    "ka" to "か", "ki" to "き", "ku" to "く", "ke" to "け", "ko" to "こ",
    "ga" to "が", "gi" to "ぎ", "gu" to "ぐ", "ge" to "げ", "go" to "ご",
    "sa" to "さ", "si" to "し", "su" to "す", "se" to "せ", "so" to "そ",
    "za" to "ざ", "zi" to "じ", "zu" to "ず", "ze" to "ぜ", "zo" to "ぞ",
    "ta" to "た", "ti" to "ち", "tu" to "つ", "te" to "て", "to" to "と",
    "da" to "だ", "di" to "ぢ", "du" to "づ", "de" to "で", "do" to "ど",
    "na" to "な", "ni" to "に", "nu" to "ぬ", "ne" to "ね", "no" to "の",
    "ha" to "は", "hi" to "ひ", "hu" to "ふ", "fu" to "ふ", "he" to "へ", "ho" to "ほ",
    "ba" to "ば", "bi" to "び", "bu" to "ぶ", "be" to "べ", "bo" to "ぼ",
    "pa" to "ぱ", "pi" to "ぴ", "pu" to "ぷ", "pe" to "ぺ", "po" to "ぽ",
    "ma" to "ま", "mi" to "み", "mu" to "む", "me" to "め", "mo" to "も",
    "ya" to "や", "yu" to "ゆ", "yo" to "よ",
    "ra" to "ら", "ri" to "り", "ru" to "る", "re" to "れ", "ro" to "ろ",
    "wa" to "わ", "wi" to "ゐ", "we" to "ゑ", "wo" to "を",
    "xa" to "ぁ", "xi" to "ぃ", "xu" to "ぅ", "xe" to "ぇ", "xo" to "ぉ",
    "la" to "ぁ", "li" to "ぃ", "lu" to "ぅ", "le" to "ぇ", "lo" to "ぉ",
    "nn" to "ん", "n'" to "ん",
  )

  private val vowelMap = mapOf(
    'a' to 'あ',
    'i' to 'い',
    'u' to 'う',
    'e' to 'え',
    'o' to 'お',
  )

  private val hiraganaToRomajiMap = mapOf(
    "きゃ" to "kya", "きゅ" to "kyu", "きょ" to "kyo",
    "ぎゃ" to "gya", "ぎゅ" to "gyu", "ぎょ" to "gyo",
    "しゃ" to "sha", "しゅ" to "shu", "しょ" to "sho",
    "じゃ" to "ja", "じゅ" to "ju", "じょ" to "jo",
    "ちゃ" to "cha", "ちゅ" to "chu", "ちょ" to "cho",
    "ぢゃ" to "dya", "ぢゅ" to "dyu", "ぢょ" to "dyo",
    "にゃ" to "nya", "にゅ" to "nyu", "にょ" to "nyo",
    "ひゃ" to "hya", "ひゅ" to "hyu", "ひょ" to "hyo",
    "びゃ" to "bya", "びゅ" to "byu", "びょ" to "byo",
    "ぴゃ" to "pya", "ぴゅ" to "pyu", "ぴょ" to "pyo",
    "みゃ" to "mya", "みゅ" to "myu", "みょ" to "myo",
    "りゃ" to "rya", "りゅ" to "ryu", "りょ" to "ryo",
    "あ" to "a", "い" to "i", "う" to "u", "え" to "e", "お" to "o",
    "か" to "ka", "き" to "ki", "く" to "ku", "け" to "ke", "こ" to "ko",
    "が" to "ga", "ぎ" to "gi", "ぐ" to "gu", "げ" to "ge", "ご" to "go",
    "さ" to "sa", "し" to "shi", "す" to "su", "せ" to "se", "そ" to "so",
    "ざ" to "za", "じ" to "ji", "ず" to "zu", "ぜ" to "ze", "ぞ" to "zo",
    "た" to "ta", "ち" to "chi", "つ" to "tsu", "て" to "te", "と" to "to",
    "だ" to "da", "ぢ" to "ji", "づ" to "zu", "で" to "de", "ど" to "do",
    "な" to "na", "に" to "ni", "ぬ" to "nu", "ね" to "ne", "の" to "no",
    "は" to "ha", "ひ" to "hi", "ふ" to "fu", "へ" to "he", "ほ" to "ho",
    "ば" to "ba", "び" to "bi", "ぶ" to "bu", "べ" to "be", "ぼ" to "bo",
    "ぱ" to "pa", "ぴ" to "pi", "ぷ" to "pu", "ぺ" to "pe", "ぽ" to "po",
    "ま" to "ma", "み" to "mi", "む" to "mu", "め" to "me", "も" to "mo",
    "や" to "ya", "ゆ" to "yu", "よ" to "yo",
    "ら" to "ra", "り" to "ri", "る" to "ru", "れ" to "re", "ろ" to "ro",
    "わ" to "wa", "を" to "wo", "ん" to "n",
    "ー" to "-",
  )

  fun normalizeJapanese(input: String): String {
    val sb = StringBuilder(input.length)
    for (ch in input) {
      when {
        ch.isWhitespace() -> continue
        ch in listOf('。', '、', '？', '！', '?', '!', '.', ',', '・', '「', '」', '~', '〜') -> continue
        ch in '\u30A1'..'\u30F6' -> sb.append((ch.code - 0x60).toChar()) // Katakana -> Hiragana
        else -> sb.append(ch)
      }
    }
    return sb.toString()
  }

  fun containsLatinLetters(input: String): Boolean =
    input.any { it in 'a'..'z' || it in 'A'..'Z' || it in listOf('ā', 'ī', 'ū', 'ē', 'ō', 'Ā', 'Ī', 'Ū', 'Ē', 'Ō') }

  fun toHiragana(input: String, commitTrailingN: Boolean = true): String {
    val normalized = preprocessMacrons(input.lowercase())
    val out = StringBuilder()
    var i = 0
    while (i < normalized.length) {
      val ch = normalized[i]
      if (ch.isWhitespace() || ch in listOf('。', '、', '？', '！', '?', '!', '.', ',', '・')) {
        i++
        continue
      }
      // Preserve existing Japanese characters (katakana converted to hiragana)
      if (ch in '\u30A1'..'\u30F6') {
        out.append((ch.code - 0x60).toChar())
        i++
        continue
      }
      if (ch !in 'a'..'z' && ch != '\'') {
        out.append(ch)
        i++
        continue
      }

      // Handle 'tch' / 'cch' -> っち...
      if (i + 2 < normalized.length && (normalized.startsWith("tch", i) || normalized.startsWith("cch", i))) {
        out.append('っ')
        i++
        continue
      }

      // Handle 'n'
      if (ch == 'n') {
        if (i + 1 >= normalized.length) {
          if (commitTrailingN) out.append('ん') else out.append('n')
          i++
          continue
        }
        val next = normalized[i + 1]
        if (next == 'n' || next == '\'') {
          out.append('ん')
          i += 2
          continue
        }
        if (next != 'y' && next !in vowelMap) {
          out.append('ん')
          i++
          continue
        }
      }

      // Handle traditional Hepburn 'm' before 'b' or 'p' -> ん
      if (ch == 'm' && i + 1 < normalized.length && (normalized[i + 1] == 'b' || normalized[i + 1] == 'p')) {
        out.append('ん')
        i++
        continue
      }

      // Handle double consonant (sokuon)
      if (i + 1 < normalized.length && ch in 'b'..'z' && ch != 'n' && ch != 'y' && normalized[i + 1] == ch && ch !in vowelMap) {
        out.append('っ')
        i++
        continue
      }

      // Try 4, 3, 2-char romaji matches
      var matched = false
      for (len in 4 downTo 2) {
        if (i + len <= normalized.length) {
          val sub = normalized.substring(i, i + len)
          val mapped = multiMap[sub]
          if (mapped != null) {
            out.append(mapped)
            i += len
            matched = true
            break
          }
        }
      }
      if (matched) continue

      // Try single vowel
      val vowel = vowelMap[ch]
      if (vowel != null) {
        out.append(vowel)
        i++
        continue
      }

      // Unmatched character (e.g. partial romaji while typing)
      out.append(ch)
      i++
    }
    return out.toString()
  }

  fun hiraganaToRomaji(hiragana: String): String {
    val clean = normalizeJapanese(hiragana)
    val out = StringBuilder()
    var i = 0
    while (i < clean.length) {
      val ch = clean[i]
      if (ch == 'っ') {
        if (i + 1 < clean.length) {
          val nextRomaji = lookupNextRomaji(clean, i + 1)
          if (nextRomaji.isNotEmpty()) {
            val first = nextRomaji.first()
            out.append(if (nextRomaji.startsWith("ch")) 't' else first)
          }
        }
        i++
        continue
      }
      if (i + 1 < clean.length) {
        val pair = clean.substring(i, i + 2)
        val mapped = hiraganaToRomajiMap[pair]
        if (mapped != null) {
          out.append(mapped)
          i += 2
          continue
        }
      }
      val single = hiraganaToRomajiMap[ch.toString()]
      if (single != null) {
        if (ch == 'ん' && i + 1 < clean.length) {
          val nextRomaji = lookupNextRomaji(clean, i + 1)
          if (nextRomaji.startsWith("a") || nextRomaji.startsWith("i") ||
            nextRomaji.startsWith("u") || nextRomaji.startsWith("e") ||
            nextRomaji.startsWith("o") || nextRomaji.startsWith("y")
          ) {
            out.append("n'")
          } else {
            out.append("n")
          }
        } else {
          out.append(single)
        }
        i++
        continue
      }
      out.append(ch)
      i++
    }
    return out.toString()
  }

  private fun lookupNextRomaji(clean: String, index: Int): String {
    if (index + 1 < clean.length) {
      val pair = clean.substring(index, index + 2)
      hiraganaToRomajiMap[pair]?.let { return it }
    }
    return hiraganaToRomajiMap[clean[index].toString()] ?: ""
  }

  private fun preprocessMacrons(text: String): String =
    text
      .replace("ā", "aa")
      .replace("ī", "ii")
      .replace("ū", "uu")
      .replace("ē", "ei")
      .replace("ō", "ou")
}
