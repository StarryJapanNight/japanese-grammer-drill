import { GRAMMAR_FORMS, VOCAB_WORDS, WORD_TYPE_LABELS } from "./catalog.js";

const ARU_BLOCKED_FORMS = new Set([
  "n5_tai", "n5_tekudasai", "n5_naidekudasai", "n5_tewaikenai", "n5_mashou",
  "n4_volitional", "n4_imperative", "n4_prohibitive", "n4_passive",
  "n4_causative", "n4_causative_passive", "n4_temiru", "n4_teoku",
  "n3_nagara", "n3_bekida", "n3_youtosuru", "n3_tearu", "n3_tebakariiru", "n3_ppanashi",
  "n2_kanenai", "n2_kaneru", "n2_kirenai", "n2_gatai", "n2_shidai", "n2_tsutsuaru",
  "n2_zaruwoenai", "n2_zuniwairarenai", "n2_tetamaranai", "n2_tenaranai",
  "n1_beku", "n1_bekarazu", "n1_sobireru", "n1_tsukusu", "n1_teyamanai",
]);

const STRIP_CHARS = new Set(["。", "、", "？", "！", "?", "!", ".", ",", "・", "「", "」", "~", "〜"]);

function unique(arr) {
  return [...new Set(arr)];
}

export function sentencePrefix(word, showKanji) {
  const template = showKanji ? word.sentenceTemplateKanji : word.sentenceTemplateKana;
  const idx = template.indexOf("___");
  return idx >= 0 ? template.slice(0, idx) : "";
}

export function normalizeJapanese(input) {
  let out = "";
  for (const ch of input) {
    if (/\s/.test(ch) || STRIP_CHARS.has(ch)) continue;
    const code = ch.charCodeAt(0);
    if (code >= 0x30A1 && code <= 0x30F6) {
      out += String.fromCharCode(code - 0x60);
    } else {
      out += ch;
    }
  }
  return out;
}

export function canConjugate(word, form) {
  if (!form.supportedWordTypes.includes(word.wordType)) return false;
  if (word.isAruException && ARU_BLOCKED_FORMS.has(form.id)) return false;
  return true;
}

function out(primaryKanji, primaryKana, { extraKanji = [], extraKana = [], stepRule = "" } = {}) {
  return { primaryKanji, primaryKana, extraKanji, extraKana, stepRule };
}

function teTaRuleExplanation(word, result, isTe) {
  const label = isTe ? "て-form" : "た-form";
  const suffix = isTe ? "て" : "た";
  const dSuffix = isTe ? "で" : "だ";
  switch (word.wordType) {
    case "ICHIDAN":
      return `Ichidan ${label}: drop る and add ${suffix} → ${result}.`;
    case "IRREGULAR":
      return word.reading.endsWith("くる")
        ? `Irregular ${label}: 来る → ${result}.`
        : `Irregular ${label}: する → ${result}.`;
    case "GODAN": {
      if (word.isIkuException) {
        return `Exception! 行く uses っ${suffix} instead of い${suffix} → ${result}.`;
      }
      switch (word.godanEnding) {
        case "U":
        case "TSU":
        case "RU":
          return `Godan う/つ/る ${label}: replace ending with っ${suffix} → ${result}.`;
        case "MU":
        case "BU":
        case "NU":
          return `Godan む/ぶ/ぬ ${label}: replace ending with ん${dSuffix} → ${result}.`;
        case "KU":
          return `Godan く ${label}: replace く with い${suffix} → ${result}.`;
        case "GU":
          return `Godan ぐ ${label}: replace ぐ with い${dSuffix} → ${result}.`;
        case "SU":
          return `Godan す ${label}: replace す with し${suffix} → ${result}.`;
        default:
          return `Godan ${label} → ${result}.`;
      }
    }
    default:
      return `${label} → ${result}.`;
  }
}

function buildVerbStems(word) {
  if (word.wordType === "ICHIDAN") {
    const k = word.kanji.slice(0, -1);
    const r = word.reading.slice(0, -1);
    return {
      masuK: k, masuR: r,
      aK: k, aR: r,
      eK: k, eR: r,
      oK: k, oR: r,
      teK: `${k}て`, teR: `${r}て`,
      taK: `${k}た`, taR: `${r}た`,
    };
  }
  if (word.wordType === "IRREGULAR") {
    if (word.reading.endsWith("くる")) {
      const prefixK = word.kanji.slice(0, -2);
      const prefixR = word.reading.slice(0, -2);
      return {
        masuK: `${prefixK}来`, masuR: `${prefixR}き`,
        aK: `${prefixK}来`, aR: `${prefixR}こ`,
        eK: `${prefixK}来`, eR: `${prefixR}く`,
        oK: `${prefixK}来`, oR: `${prefixR}こ`,
        teK: `${prefixK}来て`, teR: `${prefixR}きて`,
        taK: `${prefixK}来た`, taR: `${prefixR}きた`,
      };
    }
    const prefixK = word.kanji.slice(0, -2);
    const prefixR = word.reading.slice(0, -2);
    return {
      masuK: `${prefixK}し`, masuR: `${prefixR}し`,
      aK: `${prefixK}し`, aR: `${prefixR}し`,
      eK: `${prefixK}す`, eR: `${prefixR}す`,
      oK: `${prefixK}し`, oR: `${prefixR}し`,
      teK: `${prefixK}して`, teR: `${prefixR}して`,
      taK: `${prefixK}した`, taR: `${prefixR}した`,
    };
  }
  const kBase = word.kanji.slice(0, -1);
  const rBase = word.reading.slice(0, -1);
  const ending = word.godanEnding || "U";
  const table = {
    U: ["わ", "い", "え", "お", "って", "った"],
    KU: word.isIkuException ? ["か", "き", "け", "こ", "って", "った"] : ["か", "き", "け", "こ", "いて", "いた"],
    GU: ["が", "ぎ", "げ", "ご", "いで", "いだ"],
    SU: ["さ", "し", "せ", "そ", "して", "した"],
    TSU: ["た", "ち", "て", "と", "って", "った"],
    NU: ["な", "に", "ね", "の", "んで", "んだ"],
    BU: ["ば", "び", "べ", "ぼ", "んで", "んだ"],
    MU: ["ま", "み", "め", "も", "んで", "んだ"],
    RU: ["ら", "り", "れ", "ろ", "って", "った"],
  };
  const [aEnd, iEnd, eEnd, oEnd, teEnd, taEnd] = table[ending];
  return {
    masuK: `${kBase}${iEnd}`, masuR: `${rBase}${iEnd}`,
    aK: `${kBase}${aEnd}`, aR: `${rBase}${aEnd}`,
    eK: `${kBase}${eEnd}`, eR: `${rBase}${eEnd}`,
    oK: `${kBase}${oEnd}`, oR: `${rBase}${oEnd}`,
    teK: `${kBase}${teEnd}`, teR: `${rBase}${teEnd}`,
    taK: `${kBase}${taEnd}`, taR: `${rBase}${taEnd}`,
  };
}

function conjugateVerb(word, formId) {
  const s = buildVerbStems(word);
  const dictK = word.kanji;
  const dictR = word.reading;
  const isKuru = word.wordType === "IRREGULAR" && word.reading.endsWith("くる");
  const isSuru = word.wordType === "IRREGULAR" && !isKuru;
  const prefixK = (isSuru || isKuru) ? word.kanji.slice(0, -2) : "";
  const prefixR = (isSuru || isKuru) ? word.reading.slice(0, -2) : "";
  const typeLabel = WORD_TYPE_LABELS[word.wordType];

  const naiParts = () => word.isAruException ? ["ない", "ない"] : [`${s.aK}ない`, `${s.aR}ない`];
  const naiStemParts = () => word.isAruException ? ["", ""] : [s.aK, s.aR];
  const volitionalParts = () => {
    if (word.wordType === "ICHIDAN") return [`${s.masuK}よう`, `${s.masuR}よう`];
    if (word.wordType === "GODAN") return [`${s.oK}う`, `${s.oR}う`];
    if (word.wordType === "IRREGULAR") {
      return isKuru ? [`${prefixK}来よう`, `${prefixR}こよう`] : [`${prefixK}しよう`, `${prefixR}しよう`];
    }
    return [dictK, dictR];
  };

  switch (formId) {
    case "n5_masu":
      return out(`${s.masuK}ます`, `${s.masuR}ます`, {
        stepRule: `${word.kanji} (${typeLabel}) → ます-stem「${s.masuK}」+ ます = ${s.masuK}ます.`,
      });
    case "n5_masen":
      return out(`${s.masuK}ません`, `${s.masuR}ません`, {
        stepRule: `${word.kanji} → ます-stem「${s.masuK}」+ ません = ${s.masuK}ません.`,
      });
    case "n5_mashita":
      return out(`${s.masuK}ました`, `${s.masuR}ました`, {
        stepRule: `${word.kanji} → ます-stem「${s.masuK}」+ ました = ${s.masuK}ました.`,
      });
    case "n5_masendeshita":
      return out(`${s.masuK}ませんでした`, `${s.masuR}ませんでした`, {
        stepRule: `${word.kanji} → ます-stem「${s.masuK}」+ ませんでした = ${s.masuK}ませんでした.`,
      });
    case "n5_nai": {
      const [nk, nr] = naiParts();
      const note = word.isAruException
        ? "ある is irregular for negative: ある → ない."
        : `${word.kanji} → a-stem「${s.aK}」+ ない = ${nk}.`;
      return out(nk, nr, { stepRule: note });
    }
    case "n5_ta":
      return out(s.taK, s.taR, { stepRule: teTaRuleExplanation(word, s.taK, false) });
    case "n5_nakatta": {
      const [nk, nr] = naiStemParts();
      return out(`${nk}なかった`, `${nr}なかった`, {
        stepRule: `Take plain negative「${nk}ない」and replace い with かった → ${nk}なかった.`,
      });
    }
    case "n5_te":
      return out(s.teK, s.teR, { stepRule: teTaRuleExplanation(word, s.teK, true) });
    case "n5_teiru":
      return out(`${s.teK}いる`, `${s.teR}いる`, {
        extraKanji: [`${s.teK}います`, `${s.teK}る`],
        extraKana: [`${s.teR}います`, `${s.teR}る`],
        stepRule: `Take て-form「${s.teK}」and attach いる → ${s.teK}いる.`,
      });
    case "n5_tai":
      return out(`${s.masuK}たい`, `${s.masuR}たい`, {
        extraKanji: [`${s.masuK}たいです`],
        extraKana: [`${s.masuR}たいです`],
        stepRule: `Take ます-stem「${s.masuK}」and attach たい → ${s.masuK}たい.`,
      });
    case "n5_tekudasai":
      return out(`${s.teK}ください`, `${s.teR}ください`, {
        stepRule: `Take て-form「${s.teK}」and attach ください → ${s.teK}ください.`,
      });
    case "n5_naidekudasai": {
      const [nk, nr] = naiParts();
      return out(`${nk}でください`, `${nr}でください`, {
        stepRule: `Take plain negative「${nk}」and attach でください → ${nk}でください.`,
      });
    }
    case "n5_temoii":
      return out(`${s.teK}もいい`, `${s.teR}もいい`, {
        extraKanji: [`${s.teK}もいいです`, `${s.teK}もいいですか`],
        extraKana: [`${s.teR}もいいです`, `${s.teR}もいいですか`],
        stepRule: `Take て-form「${s.teK}」and attach もいい → ${s.teK}もいい.`,
      });
    case "n5_tewaikenai":
      return out(`${s.teK}はいけない`, `${s.teR}はいけない`, {
        extraKanji: [`${s.teK}はいけません`, `${s.teK}はだめ`, `${s.teK}はだめだ`],
        extraKana: [`${s.teR}はいけません`, `${s.teR}はだめ`, `${s.teR}はだめだ`],
        stepRule: `Take て-form「${s.teK}」and attach はいけない → ${s.teK}はいけない.`,
      });
    case "n5_mashou":
      return out(`${s.masuK}ましょう`, `${s.masuR}ましょう`, {
        stepRule: `Take ます-stem「${s.masuK}」and attach ましょう → ${s.masuK}ましょう.`,
      });
    case "n5_takoto":
      return out(`${s.taK}ことがある`, `${s.taR}ことがある`, {
        extraKanji: [`${s.taK}ことがあります`],
        extraKana: [`${s.taR}ことがあります`],
        stepRule: `Take plain past「${s.taK}」and attach ことがある → ${s.taK}ことがある.`,
      });
    case "n4_potential":
      if (word.wordType === "ICHIDAN") {
        return out(`${s.masuK}られる`, `${s.masuR}られる`, {
          extraKanji: [`${s.masuK}れる`],
          extraKana: [`${s.masuR}れる`],
          stepRule: `Ichidan: drop る and add られる → ${s.masuK}られる (colloquial ${s.masuK}れる also accepted).`,
        });
      }
      if (word.wordType === "GODAN") {
        return out(`${s.eK}る`, `${s.eR}る`, {
          stepRule: `Godan: shift -u to -e row「${s.eK}」and add る → ${s.eK}る.`,
        });
      }
      if (word.wordType === "IRREGULAR") {
        if (isKuru) {
          return out(`${prefixK}来られる`, `${prefixR}こられる`, {
            extraKanji: [`${prefixK}来れる`],
            extraKana: [`${prefixR}これる`],
            stepRule: "Irregular 来る → 来られる (こられる); colloquial 来れる also accepted.",
          });
        }
        return out(`${prefixK}できる`, `${prefixR}できる`, {
          extraKanji: [`${prefixK}出来る`, `${prefixK}することができる`],
          extraKana: [`${prefixR}できる`, `${prefixR}することができる`],
          stepRule: `Irregular する becomes できる (${prefixK}できる).`,
        });
      }
      return out(dictK, dictR);
    case "n4_volitional": {
      const [vk, vr] = volitionalParts();
      let rule = "";
      if (word.wordType === "ICHIDAN") rule = `Ichidan: drop る and add よう → ${vk}.`;
      else if (word.wordType === "GODAN") rule = `Godan: shift -u to -o row「${s.oK}」and add う → ${vk}.`;
      else if (word.wordType === "IRREGULAR") rule = isKuru ? "Irregular: 来る → 来よう (こよう)." : `Irregular: する → ${prefixK}しよう.`;
      return out(vk, vr, { stepRule: rule });
    }
    case "n4_imperative":
      if (word.wordType === "ICHIDAN") {
        return out(`${s.masuK}ろ`, `${s.masuR}ろ`, {
          extraKanji: [`${s.masuK}よ`],
          extraKana: [`${s.masuR}よ`],
          stepRule: `Ichidan imperative: drop る and add ろ → ${s.masuK}ろ.`,
        });
      }
      if (word.wordType === "GODAN") {
        return out(s.eK, s.eR, {
          stepRule: `Godan imperative: shift final -u to -e row → ${s.eK}.`,
        });
      }
      if (word.wordType === "IRREGULAR") {
        if (isKuru) {
          return out(`${prefixK}来い`, `${prefixR}こい`, { stepRule: "Irregular imperative: 来る → 来い (こい)." });
        }
        return out(`${prefixK}しろ`, `${prefixR}しろ`, {
          extraKanji: [`${prefixK}せよ`],
          extraKana: [`${prefixR}せよ`],
          stepRule: `Irregular imperative: する → ${prefixK}しろ (or せよ).`,
        });
      }
      return out(dictK, dictR);
    case "n4_prohibitive":
      return out(`${dictK}な`, `${dictR}な`, {
        stepRule: `Attach な directly to dictionary form「${dictK}」→ ${dictK}な.`,
      });
    case "n4_ba":
      if (word.wordType === "ICHIDAN") {
        return out(`${s.masuK}れば`, `${s.masuR}れば`, {
          stepRule: `Ichidan ba-conditional: drop る and add れば → ${s.masuK}れば.`,
        });
      }
      if (word.wordType === "GODAN") {
        return out(`${s.eK}ば`, `${s.eR}ば`, {
          stepRule: `Godan ba-conditional: shift -u to -e row「${s.eK}」and add ば → ${s.eK}ば.`,
        });
      }
      if (word.wordType === "IRREGULAR") {
        return isKuru
          ? out(`${prefixK}来れば`, `${prefixR}くれば`, { stepRule: "Irregular: 来る → 来れば (くれば)." })
          : out(`${prefixK}すれば`, `${prefixR}すれば`, { stepRule: `Irregular: する → ${prefixK}すれば.` });
      }
      return out(dictK, dictR);
    case "n4_tara":
      return out(`${s.taK}ら`, `${s.taR}ら`, {
        stepRule: `Take plain past「${s.taK}」and add ら → ${s.taK}ら.`,
      });
    case "n4_nara":
      return out(`${dictK}なら`, `${dictR}なら`, {
        stepRule: `Attach なら to plain form「${dictK}」→ ${dictK}なら.`,
      });
    case "n4_nakereba": {
      const [nk, nr] = naiStemParts();
      return out(`${nk}なければならない`, `${nr}なければならない`, {
        extraKanji: [`${nk}なくてはいけない`, `${nk}なければなりません`, `${nk}なくてはいけません`],
        extraKana: [`${nr}なくてはいけない`, `${nr}なければなりません`, `${nr}なくてはいけません`],
        stepRule: `Take ない-stem「${nk}」and add なければならない → ${nk}なければならない.`,
      });
    }
    case "n4_nakutemoii": {
      const [nk, nr] = naiStemParts();
      return out(`${nk}なくてもいい`, `${nr}なくてもいい`, {
        extraKanji: [`${nk}なくてもいいです`],
        extraKana: [`${nr}なくてもいいです`],
        stepRule: `Take ない-stem「${nk}」and add くてもいい → ${nk}なくてもいい.`,
      });
    }
    case "n4_passive":
      if (word.wordType === "ICHIDAN") {
        return out(`${s.masuK}られる`, `${s.masuR}られる`, {
          stepRule: `Ichidan passive: drop る and add られる → ${s.masuK}られる.`,
        });
      }
      if (word.wordType === "GODAN") {
        return out(`${s.aK}れる`, `${s.aR}れる`, {
          stepRule: `Godan passive: take a-stem「${s.aK}」and add れる → ${s.aK}れる.`,
        });
      }
      if (word.wordType === "IRREGULAR") {
        return isKuru
          ? out(`${prefixK}来られる`, `${prefixR}こられる`, { stepRule: "Irregular passive: 来る → 来られる (こられる)." })
          : out(`${prefixK}される`, `${prefixR}される`, { stepRule: `Irregular passive: する → ${prefixK}される.` });
      }
      return out(dictK, dictR);
    case "n4_causative":
      if (word.wordType === "ICHIDAN") {
        return out(`${s.masuK}させる`, `${s.masuR}させる`, {
          stepRule: `Ichidan causative: drop る and add させる → ${s.masuK}させる.`,
        });
      }
      if (word.wordType === "GODAN") {
        return out(`${s.aK}せる`, `${s.aR}せる`, {
          stepRule: `Godan causative: take a-stem「${s.aK}」and add せる → ${s.aK}せる.`,
        });
      }
      if (word.wordType === "IRREGULAR") {
        return isKuru
          ? out(`${prefixK}来させる`, `${prefixR}こさせる`, { stepRule: "Irregular causative: 来る → 来させる (こさせる)." })
          : out(`${prefixK}させる`, `${prefixR}させる`, { stepRule: `Irregular causative: する → ${prefixK}させる.` });
      }
      return out(dictK, dictR);
    case "n4_causative_passive":
      if (word.wordType === "ICHIDAN") {
        return out(`${s.masuK}させられる`, `${s.masuR}させられる`, {
          stepRule: `Ichidan causative-passive: drop る and add させられる → ${s.masuK}させられる.`,
        });
      }
      if (word.wordType === "GODAN") {
        if (word.godanEnding === "SU") {
          return out(`${s.aK}せられる`, `${s.aR}せられる`, {
            stepRule: `Godan -す verbs do not contract: a-stem「${s.aK}」+ せられる → ${s.aK}せられる.`,
          });
        }
        return out(`${s.aK}される`, `${s.aR}される`, {
          extraKanji: [`${s.aK}せられる`],
          extraKana: [`${s.aR}せられる`],
          stepRule: `Godan causative-passive: a-stem「${s.aK}」+ される (or uncontracted せられる) → ${s.aK}される.`,
        });
      }
      if (word.wordType === "IRREGULAR") {
        return isKuru
          ? out(`${prefixK}来させられる`, `${prefixR}こさせられる`, { stepRule: "Irregular: 来る → 来させられる (こさせられる)." })
          : out(`${prefixK}させられる`, `${prefixR}させられる`, { stepRule: `Irregular: する → ${prefixK}させられる.` });
      }
      return out(dictK, dictR);
    case "n4_temiru":
      return out(`${s.teK}みる`, `${s.teR}みる`, {
        extraKanji: [`${s.teK}みます`],
        extraKana: [`${s.teR}みます`],
        stepRule: `Take て-form「${s.teK}」and attach みる → ${s.teK}みる.`,
      });
    case "n4_teshimau":
      return out(`${s.teK}しまう`, `${s.teR}しまう`, {
        extraKanji: [`${s.teK}しまった`, `${s.teK}います`, `${s.teK}ちゃう`],
        extraKana: [`${s.teR}しまった`, `${s.teR}います`, `${s.teR}ちゃう`],
        stepRule: `Take て-form「${s.teK}」and attach しまう → ${s.teK}しまう.`,
      });
    case "n4_teoku":
      return out(`${s.teK}おく`, `${s.teR}おく`, {
        extraKanji: [`${s.teK}おきます`, `${s.teK}とく`],
        extraKana: [`${s.teR}おきます`, `${s.teR}とく`],
        stepRule: `Take て-form「${s.teK}」and attach おく → ${s.teK}おく.`,
      });
    case "n4_souda_looks":
      return out(`${s.masuK}そうだ`, `${s.masuR}そうだ`, {
        extraKanji: [`${s.masuK}そうです`],
        extraKana: [`${s.masuR}そうです`],
        stepRule: `Take ます-stem「${s.masuK}」and attach そうだ → ${s.masuK}そうだ.`,
      });
    case "n4_yasui":
      return out(`${s.masuK}やすい`, `${s.masuR}やすい`, {
        extraKanji: [`${s.masuK}やすいです`],
        extraKana: [`${s.masuR}やすいです`],
        stepRule: `Take ます-stem「${s.masuK}」and attach やすい → ${s.masuK}やすい.`,
      });
    case "n4_nikui":
      return out(`${s.masuK}にくい`, `${s.masuR}にくい`, {
        extraKanji: [`${s.masuK}にくいです`],
        extraKana: [`${s.masuR}にくいです`],
        stepRule: `Take ます-stem「${s.masuK}」and attach にくい → ${s.masuK}にくい.`,
      });
    case "n4_sugiru":
      return out(`${s.masuK}すぎる`, `${s.masuR}すぎる`, {
        extraKanji: [`${s.masuK}すぎます`],
        extraKana: [`${s.masuR}すぎます`],
        stepRule: `Take ます-stem「${s.masuK}」and attach すぎる → ${s.masuK}すぎる.`,
      });
    case "n4_kamoshirenai":
      return out(`${dictK}かもしれない`, `${dictR}かもしれない`, {
        extraKanji: [`${dictK}かもしれません`],
        extraKana: [`${dictR}かもしれません`],
        stepRule: `Attach かもしれない to plain dictionary form「${dictK}」→ ${dictK}かもしれない.`,
      });
    case "n3_nagara":
      return out(`${s.masuK}ながら`, `${s.masuR}ながら`, {
        stepRule: `Take ます-stem「${s.masuK}」and attach ながら → ${s.masuK}ながら.`,
      });
    case "n3_tabakari":
      return out(`${s.taK}ばかり`, `${s.taR}ばかり`, {
        extraKanji: [`${s.taK}ばかりだ`, `${s.taK}ばかりです`],
        extraKana: [`${s.taR}ばかりだ`, `${s.taR}ばかりです`],
        stepRule: `Take plain past「${s.taK}」and attach ばかり → ${s.taK}ばかり.`,
      });
    case "n3_hazuda":
      return out(`${dictK}はずだ`, `${dictR}はずだ`, {
        extraKanji: [`${dictK}はずです`],
        extraKana: [`${dictR}はずです`],
        stepRule: `Attach はずだ directly to plain form「${dictK}」→ ${dictK}はずだ.`,
      });
    case "n3_bekida":
      if (isSuru) {
        return out(`${prefixK}すべきだ`, `${prefixR}すべきだ`, {
          extraKanji: [`${prefixK}するべきだ`, `${prefixK}すべきです`, `${prefixK}するべきです`],
          extraKana: [`${prefixR}するべきだ`, `${prefixR}すべきです`, `${prefixR}するべきです`],
          stepRule: `Irregular する drops る before べきだ → ${prefixK}すべきだ (するべきだ also accepted).`,
        });
      }
      return out(`${dictK}べきだ`, `${dictR}べきだ`, {
        extraKanji: [`${dictK}べきです`],
        extraKana: [`${dictR}べきです`],
        stepRule: `Attach べきだ directly to dictionary form「${dictK}」→ ${dictK}べきだ.`,
      });
    case "n3_gachida":
      return out(`${s.masuK}がちだ`, `${s.masuR}がちだ`, {
        extraKanji: [`${s.masuK}がちです`, `${s.masuK}がち`],
        extraKana: [`${s.masuR}がちです`, `${s.masuR}がち`],
        stepRule: `Take ます-stem「${s.masuK}」and attach がちだ → ${s.masuK}がちだ.`,
      });
    case "n3_youda":
      return out(`${dictK}ようだ`, `${dictR}ようだ`, {
        extraKanji: [`${dictK}ようです`],
        extraKana: [`${dictR}ようです`],
        stepRule: `Attach ようだ to plain form「${dictK}」→ ${dictK}ようだ.`,
      });
    case "n3_rashii":
      return out(`${dictK}らしい`, `${dictR}らしい`, {
        extraKanji: [`${dictK}らしいです`],
        extraKana: [`${dictR}らしいです`],
        stepRule: `Attach らしい to plain form「${dictK}」→ ${dictK}らしい.`,
      });
    case "n3_zuni":
      if (isSuru) {
        return out(`${prefixK}せずに`, `${prefixR}せずに`, {
          stepRule: `Irregular: する becomes せずに (${prefixK}せずに) instead of しずに!`,
        });
      }
      {
        const [nk, nr] = naiStemParts();
        return out(`${nk}ずに`, `${nr}ずに`, {
          stepRule: `Take ない-stem「${nk}」and attach ずに → ${nk}ずに.`,
        });
      }
    case "n3_temo":
      return out(`${s.teK}も`, `${s.teR}も`, {
        stepRule: `Take て-form「${s.teK}」and attach も → ${s.teK}も.`,
      });
    case "n3_wakeniwaikanai":
      return out(`${dictK}わけにはいかない`, `${dictR}わけにはいかない`, {
        extraKanji: [`${dictK}わけにはいきません`],
        extraKana: [`${dictR}わけにはいきません`],
        stepRule: `Attach わけにはいかない to dictionary form「${dictK}」→ ${dictK}わけにはいかない.`,
      });
    case "n3_wakeganai":
      return out(`${dictK}わけがない`, `${dictR}わけがない`, {
        extraKanji: [`${dictK}わけがありません`, `${dictK}わけはない`],
        extraKana: [`${dictR}わけがありません`, `${dictR}わけはない`],
        stepRule: `Attach わけがない to plain form「${dictK}」→ ${dictK}わけがない.`,
      });
    case "n3_tatotan":
      return out(`${s.taK}とたん`, `${s.taR}とたん`, {
        extraKanji: [`${s.taK}とたんに`],
        extraKana: [`${s.taR}とたんに`],
        stepRule: `Take plain past「${s.taK}」and attach とたん(に) → ${s.taK}とたん.`,
      });
    case "n3_youtosuru": {
      const [vk, vr] = volitionalParts();
      return out(`${vk}とする`, `${vr}とする`, {
        extraKanji: [`${vk}とします`, `${vk}とした`],
        extraKana: [`${vr}とします`, `${vr}とした`],
        stepRule: `Take plain volitional「${vk}」and attach とする → ${vk}とする.`,
      });
    }
    case "n3_tearu":
      return out(`${s.teK}ある`, `${s.teR}ある`, {
        extraKanji: [`${s.teK}あります`],
        extraKana: [`${s.teR}あります`],
        stepRule: `Take て-form「${s.teK}」and attach ある → ${s.teK}ある.`,
      });
    case "n3_noni":
      return out(`${dictK}のに`, `${dictR}のに`, {
        stepRule: `Attach のに directly to plain form「${dictK}」→ ${dictK}のに.`,
      });
    case "n3_nichigainai":
      return out(`${dictK}に違いない`, `${dictR}に違いない`, {
        extraKanji: [`${dictK}にちがいない`, `${dictK}に違いありません`],
        extraKana: [`${dictR}にちがいない`, `${dictR}にちがいありません`],
        stepRule: `Attach に違いない to plain form「${dictK}」→ ${dictK}に違いない.`,
      });
    case "n3_tebakariiru":
      return out(`${s.teK}ばかりいる`, `${s.teR}ばかりいる`, {
        extraKanji: [`${s.teK}ばかりいます`],
        extraKana: [`${s.teR}ばかりいます`],
        stepRule: `Take て-form「${s.teK}」and attach ばかりいる → ${s.teK}ばかりいる.`,
      });
    case "n3_ppanashi":
      return out(`${s.masuK}っぱなし`, `${s.masuR}っぱなし`, {
        extraKanji: [`${s.masuK}っぱなしだ`, `${s.masuK}っぱなしです`],
        extraKana: [`${s.masuR}っぱなしだ`, `${s.masuR}っぱなしです`],
        stepRule: `Take ます-stem「${s.masuK}」and attach っぱなし → ${s.masuK}っぱなし.`,
      });
    case "n2_kanenai":
      return out(`${s.masuK}かねない`, `${s.masuR}かねない`, {
        extraKanji: [`${s.masuK}かねません`],
        extraKana: [`${s.masuR}かねません`],
        stepRule: `Take ます-stem「${s.masuK}」and attach かねない → ${s.masuK}かねない.`,
      });
    case "n2_kaneru":
      return out(`${s.masuK}かねる`, `${s.masuR}かねる`, {
        extraKanji: [`${s.masuK}かねます`],
        extraKana: [`${s.masuR}かねます`],
        stepRule: `Take ます-stem「${s.masuK}」and attach かねる → ${s.masuK}かねる.`,
      });
    case "n2_kirenai":
      return out(`${s.masuK}きれない`, `${s.masuR}きれない`, {
        extraKanji: [`${s.masuK}きれません`],
        extraKana: [`${s.masuR}きれません`],
        stepRule: `Take ます-stem「${s.masuK}」and attach きれない → ${s.masuK}きれない.`,
      });
    case "n2_gatai":
      return out(`${s.masuK}がたい`, `${s.masuR}がたい`, {
        extraKanji: [`${s.masuK}がたいです`],
        extraKana: [`${s.masuR}がたいです`],
        stepRule: `Take ます-stem「${s.masuK}」and attach がたい → ${s.masuK}がたい.`,
      });
    case "n2_shidai":
      return out(`${s.masuK}次第`, `${s.masuR}しだい`, {
        extraKanji: [`${s.masuK}しだい`],
        extraKana: [`${s.masuR}しだい`],
        stepRule: `Take ます-stem「${s.masuK}」and attach 次第 (しだい) → ${s.masuK}次第.`,
      });
    case "n2_tsutsuaru":
      return out(`${s.masuK}つつある`, `${s.masuR}つつある`, {
        extraKanji: [`${s.masuK}つつあります`],
        extraKana: [`${s.masuR}つつあります`],
        stepRule: `Take ます-stem「${s.masuK}」and attach つつある → ${s.masuK}つつある.`,
      });
    case "n2_bakarida":
      return out(`${dictK}ばかりだ`, `${dictR}ばかりだ`, {
        extraKanji: [`${dictK}ばかりです`],
        extraKana: [`${dictR}ばかりです`],
        stepRule: `Attach ばかりだ to dictionary form「${dictK}」→ ${dictK}ばかりだ.`,
      });
    case "n2_zaruwoenai":
      if (isSuru) {
        return out(`${prefixK}せざるを得ない`, `${prefixR}せざるをえない`, {
          extraKanji: [`${prefixK}せざるをえない`, `${prefixK}せざるを得ません`, `${prefixK}せざるをえません`],
          extraKana: [`${prefixR}せざるをえません`],
          stepRule: `Irregular! する becomes せざるを得ない (${prefixK}せざるを得ない) instead of しざるを得ない.`,
        });
      }
      {
        const [nk, nr] = naiStemParts();
        return out(`${nk}ざるを得ない`, `${nr}ざるをえない`, {
          extraKanji: [`${nk}ざるをえない`, `${nk}ざるを得ません`, `${nk}ざるをえません`],
          extraKana: [`${nr}ざるをえません`],
          stepRule: `Take ない-stem「${nk}」and attach ざるを得ない (ざるをえない) → ${nk}ざるを得ない.`,
        });
      }
    case "n2_zuniwairarenai":
      if (isSuru) {
        return out(`${prefixK}せずにはいられない`, `${prefixR}せずにはいられない`, {
          extraKanji: [`${prefixK}しないではいられない`],
          extraKana: [`${prefixR}しないではいられない`],
          stepRule: `Irregular! する becomes せずにはいられない (${prefixK}せずにはいられない).`,
        });
      }
      {
        const [nk, nr] = naiStemParts();
        return out(`${nk}ずにはいられない`, `${nr}ずにはいられない`, {
          extraKanji: [`${nk}ないではいられない`],
          extraKana: [`${nr}ないではいられない`],
          stepRule: `Take ない-stem「${nk}」and attach ずにはいられない → ${nk}ずにはいられない.`,
        });
      }
    case "n2_tetamaranai":
      return out(`${s.teK}たまらない`, `${s.teR}たまらない`, {
        extraKanji: [`${s.teK}たまりません`],
        extraKana: [`${s.teR}たまりません`],
        stepRule: `Take て-form「${s.teK}」and attach たまらない → ${s.teK}たまらない.`,
      });
    case "n2_tenaranai":
      return out(`${s.teK}ならない`, `${s.teR}ならない`, {
        extraKanji: [`${s.teK}なりません`],
        extraKana: [`${s.teR}なりません`],
        stepRule: `Take て-form「${s.teK}」and attach ならない → ${s.teK}ならない.`,
      });
    case "n2_monoda":
      return out(`${dictK}ものだ`, `${dictR}ものだ`, {
        extraKanji: [`${dictK}ものです`],
        extraKana: [`${dictR}ものです`],
        stepRule: `Attach ものだ to plain form「${dictK}」→ ${dictK}ものだ.`,
      });
    case "n2_monoka":
      return out(`${dictK}ものか`, `${dictR}ものか`, {
        extraKanji: [`${dictK}もんか`],
        extraKana: [`${dictR}もんか`],
        stepRule: `Attach ものか (or もんか) to plain form「${dictK}」→ ${dictK}ものか.`,
      });
    case "n2_kuseni":
      return out(`${dictK}くせに`, `${dictR}くせに`, {
        stepRule: `Attach くせに directly to plain form「${dictK}」→ ${dictK}くせに.`,
      });
    case "n2_dokoroka":
      return out(`${dictK}どころか`, `${dictR}どころか`, {
        stepRule: `Attach どころか to plain form「${dictK}」→ ${dictK}どころか.`,
      });
    case "n2_osoregaaru":
      return out(`${dictK}恐れがある`, `${dictR}おそれがある`, {
        extraKanji: [`${dictK}おそれがある`, `${dictK}恐れがあります`, `${dictK}おそれがあります`],
        extraKana: [`${dictR}おそれがあります`],
        stepRule: `Attach 恐れがある (おそれがある) to dictionary form「${dictK}」.`,
      });
    case "n2_ueni":
      return out(`${dictK}上に`, `${dictR}うえに`, {
        extraKanji: [`${dictK}うえに`],
        extraKana: [`${dictR}うえに`],
        stepRule: `Attach 上に (うえに) to plain form「${dictK}」→ ${dictK}上に.`,
      });
    case "n2_kagiri":
      return out(`${dictK}限り`, `${dictR}かぎり`, {
        extraKanji: [`${dictK}かぎり`, `${dictK}限りだ`],
        extraKana: [`${dictR}かぎり`, `${dictR}かぎりだ`],
        stepRule: `Attach 限り (かぎり) to plain form「${dictK}」→ ${dictK}限り.`,
      });
    case "n1_mai":
      if (word.wordType === "ICHIDAN") {
        return out(`${s.masuK}まい`, `${s.masuR}まい`, {
          extraKanji: [`${dictK}まい`],
          extraKana: [`${dictR}まい`],
          stepRule: `Ichidan: stem + まい (or dictionary form + まい) → ${s.masuK}まい / ${dictK}まい.`,
        });
      }
      if (word.wordType === "GODAN") {
        return out(`${dictK}まい`, `${dictR}まい`, {
          stepRule: `Godan: attach まい to dictionary form「${dictK}」→ ${dictK}まい.`,
        });
      }
      if (word.wordType === "IRREGULAR") {
        if (isKuru) {
          return out(`${prefixK}来まい`, `${prefixR}こまい`, {
            extraKanji: [`${prefixK}来るまい`],
            extraKana: [`${prefixR}くるまい`],
            stepRule: "Irregular 来る → 来まい (こまい) or 来るまい (くるまい).",
          });
        }
        return out(`${prefixK}するまい`, `${prefixR}するまい`, {
          extraKanji: [`${prefixK}しまい`],
          extraKana: [`${prefixR}しまい`],
          stepRule: `Irregular する → ${prefixK}するまい (or ${prefixK}しまい).`,
        });
      }
      return out(`${dictK}まい`, `${dictR}まい`);
    case "n1_beku":
      if (isSuru) {
        return out(`${prefixK}すべく`, `${prefixR}すべく`, {
          extraKanji: [`${prefixK}するべく`],
          extraKana: [`${prefixR}するべく`],
          stepRule: `Irregular! する drops る before べく → ${prefixK}すべく (するべく also accepted).`,
        });
      }
      return out(`${dictK}べく`, `${dictR}べく`, {
        stepRule: `Attach べく to dictionary form「${dictK}」→ ${dictK}べく.`,
      });
    case "n1_bekarazu":
      if (isSuru) {
        return out(`${prefixK}すべからず`, `${prefixR}すべからず`, {
          extraKanji: [`${prefixK}するべからず`],
          extraKana: [`${prefixR}するべからず`],
          stepRule: `Irregular! する drops る before べからず → ${prefixK}すべからず (するべからず also accepted).`,
        });
      }
      return out(`${dictK}べからず`, `${dictR}べからず`, {
        stepRule: `Attach べからず to dictionary form「${dictK}」→ ${dictK}べからず.`,
      });
    case "n1_sobireru":
      return out(`${s.masuK}そびれる`, `${s.masuR}そびれる`, {
        extraKanji: [`${s.masuK}そびれた`, `${s.masuK}そびれます`],
        extraKana: [`${s.masuR}そびれた`, `${s.masuR}そびれます`],
        stepRule: `Take ます-stem「${s.masuK}」and attach そびれる → ${s.masuK}そびれる.`,
      });
    case "n1_tsukusu":
      return out(`${s.masuK}尽くす`, `${s.masuR}つくす`, {
        extraKanji: [`${s.masuK}つくす`, `${s.masuK}尽くした`, `${s.masuK}つくした`],
        extraKana: [`${s.masuR}つくした`],
        stepRule: `Take ます-stem「${s.masuK}」and attach 尽くす (つくす) → ${s.masuK}尽くす.`,
      });
    case "n1_gahayaika":
      return out(`${dictK}が早いか`, `${dictR}がはやいか`, {
        extraKanji: [`${dictK}がはやいか`],
        extraKana: [`${dictR}がはやいか`],
        stepRule: `Attach が早いか (がはやいか) to dictionary form「${dictK}」.`,
      });
    case "n1_yainaya":
      return out(`${dictK}や否や`, `${dictR}やいなや`, {
        extraKanji: [`${dictK}やいなや`],
        extraKana: [`${dictR}やいなや`],
        stepRule: `Attach や否や (やいなや) to dictionary form「${dictK}」.`,
      });
    case "n1_niatatte":
      return out(`${dictK}にあたって`, `${dictR}にあたって`, {
        extraKanji: [`${dictK}に当たって`, `${dictK}にあたり`],
        extraKana: [`${dictR}にあたり`],
        stepRule: `Attach にあたって to dictionary form「${dictK}」→ ${dictK}にあたって.`,
      });
    case "n1_nisaishite":
      return out(`${dictK}に際して`, `${dictR}にさいして`, {
        extraKanji: [`${dictK}にさいして`, `${dictK}に際し`],
        extraKana: [`${dictR}にさいし`],
        stepRule: `Attach に際して (にさいして) to dictionary form「${dictK}」.`,
      });
    case "n1_kotonaku":
      return out(`${dictK}ことなく`, `${dictR}ことなく`, {
        stepRule: `Attach ことなく to dictionary form「${dictK}」→ ${dictK}ことなく.`,
      });
    case "n1_teyamanai":
      return out(`${s.teK}やまない`, `${s.teR}やまない`, {
        extraKanji: [`${s.teK}やみません`, `${s.teK}止まない`],
        extraKana: [`${s.teR}やみません`],
        stepRule: `Take て-form「${s.teK}」and attach やまない → ${s.teK}やまない.`,
      });
    case "n1_tatokorode":
      return out(`${s.taK}ところで`, `${s.taR}ところで`, {
        stepRule: `Take plain past「${s.taK}」and attach ところで → ${s.taK}ところで.`,
      });
    case "n1_monono":
      return out(`${dictK}ものの`, `${dictR}ものの`, {
        stepRule: `Attach ものの to plain form「${dictK}」→ ${dictK}ものの.`,
      });
    case "n1_karatoitte":
      return out(`${dictK}からといって`, `${dictR}からといって`, {
        extraKanji: [`${dictK}からって`],
        extraKana: [`${dictR}からって`],
        stepRule: `Attach からといって to plain form「${dictK}」→ ${dictK}からといって.`,
      });
    case "n1_nikoshitakotowanai":
      return out(`${dictK}に越したことはない`, `${dictR}にこしたことはない`, {
        extraKanji: [`${dictK}にこしたことはない`, `${dictK}に越したことはありません`],
        extraKana: [`${dictR}にこしたことはありません`],
        stepRule: `Attach に越したことはない (にこしたことはない) to dictionary form「${dictK}」.`,
      });
    case "n1_nitsukete":
      return out(`${dictK}につけて`, `${dictR}につけて`, {
        extraKanji: [`${dictK}につけても`],
        extraKana: [`${dictR}につけても`],
        stepRule: `Attach につけて to plain form「${dictK}」→ ${dictK}につけて.`,
      });
    case "n1_toareba":
      return out(`${dictK}とあれば`, `${dictR}とあれば`, {
        stepRule: `Attach とあれば to plain form「${dictK}」→ ${dictK}とあれば.`,
      });
    default:
      return out(dictK, dictR, { stepRule: `Use dictionary form ${dictK}.` });
  }
}

function conjugateIAdjective(word, formId) {
  const dictK = word.kanji;
  const dictR = word.reading;
  const stemK = word.isYoiException ? "よ" : dictK.slice(0, -1);
  const stemR = word.isYoiException ? "よ" : dictR.slice(0, -1);
  const yoiAltKanji = word.isYoiException ? "良" : stemK;

  const withYoiAlt = (suffix, rule, extraK = [], extraR = []) => {
    const altK = word.isYoiException ? [`${yoiAltKanji}${suffix}`] : [];
    return out(`${stemK}${suffix}`, `${stemR}${suffix}`, {
      extraKanji: [...altK, ...extraK],
      extraKana: extraR,
      stepRule: rule,
    });
  };

  switch (formId) {
    case "n5_masu":
      return out(`${dictK}です`, `${dictR}です`, {
        extraKanji: word.isYoiException ? ["よいです", "良いです"] : [],
        extraKana: word.isYoiException ? ["よいです"] : [],
        stepRule: `い-adjective polite non-past: keep い and add です → ${dictK}です.`,
      });
    case "n5_masen":
      return withYoiAlt(
        "くないです",
        `い-adjective polite negative: replace い with くないです${word.isYoiException ? " (いい uses stem よ)" : ""} → ${stemK}くないです.`,
        [`${stemK}くありません`],
        [`${stemR}くありません`],
      );
    case "n5_mashita":
      return withYoiAlt("かったです", `い-adjective polite past: replace い with かったです → ${stemK}かったです.`);
    case "n5_masendeshita":
      return withYoiAlt(
        "くなかったです",
        `い-adjective polite past negative: replace い with くなかったです → ${stemK}くなかったです.`,
        [`${stemK}くありませんでした`],
        [`${stemR}くありませんでした`],
      );
    case "n5_nai":
      return withYoiAlt("くない", `い-adjective plain negative: replace い with くない → ${stemK}くない.`);
    case "n5_ta":
      return withYoiAlt("かった", `い-adjective plain past: replace い with かった → ${stemK}かった.`);
    case "n5_nakatta":
      return withYoiAlt("くなかった", `い-adjective plain past negative: replace い with くなかった → ${stemK}くなかった.`);
    case "n5_te":
      return withYoiAlt("くて", `い-adjective て-form: replace い with くて → ${stemK}くて.`);
    case "n5_temoii":
      return withYoiAlt(
        "くてもいい",
        `い-adjective permission: replace い with くてもいい → ${stemK}くてもいい.`,
        [`${stemK}くてもいいです`],
        [`${stemR}くてもいいです`],
      );
    case "n4_ba":
      return withYoiAlt("ければ", `い-adjective ば-conditional: replace い with ければ → ${stemK}ければ.`);
    case "n4_tara":
      return withYoiAlt("かったら", `い-adjective たら-conditional: replace い with かったら → ${stemK}かったら.`);
    case "n4_nara":
      return out(`${dictK}なら`, `${dictR}なら`, {
        extraKanji: word.isYoiException ? ["よいなら", "良いなら"] : [],
        extraKana: word.isYoiException ? ["よいなら"] : [],
        stepRule: `Keep い and add なら → ${dictK}なら.`,
      });
    case "n4_nakereba":
      return withYoiAlt(
        "くなければならない",
        `Replace い with くなければならない → ${stemK}くなければならない.`,
        [`${stemK}くなくてはいけない`],
        [`${stemR}くなくてはいけない`],
      );
    case "n4_nakutemoii":
      return withYoiAlt(
        "くなくてもいい",
        `Replace い with くなくてもいい → ${stemK}くなくてもいい.`,
        [`${stemK}くなくてもいいです`],
        [`${stemR}くなくてもいいです`],
      );
    case "n4_souda_looks":
      if (word.isYoiException) {
        return out("よさそうだ", "よさそうだ", {
          extraKanji: ["良さそうだ", "よさそうです", "良さそうです"],
          extraKana: ["よさそうです"],
          stepRule: "Exception! いい adds さ before そうだ → よさそうだ (not よそうだ).",
        });
      }
      return out(`${stemK}そうだ`, `${stemR}そうだ`, {
        extraKanji: [`${stemK}そうです`],
        extraKana: [`${stemR}そうです`],
        stepRule: `Drop final い and add そうだ → ${stemK}そうだ.`,
      });
    case "n4_sugiru":
      return withYoiAlt("すぎる", `Drop final い and add すぎる → ${stemK}すぎる.`, [`${stemK}すぎます`], [`${stemR}すぎます`]);
    case "n4_kamoshirenai":
      return out(`${dictK}かもしれない`, `${dictR}かもしれない`, {
        extraKanji: [`${dictK}かもしれません`, ...(word.isYoiException ? ["よいかもしれない", "良いかもしれない"] : [])],
        extraKana: [`${dictR}かもしれません`, ...(word.isYoiException ? ["よいかもしれない"] : [])],
        stepRule: `Attach かもしれない to plain い-adjective「${dictK}」.`,
      });
    case "n3_hazuda":
      return out(`${dictK}はずだ`, `${dictR}はずだ`, {
        extraKanji: [`${dictK}はずです`, ...(word.isYoiException ? ["よいはずだ", "良いはずだ"] : [])],
        extraKana: [`${dictR}はずです`, ...(word.isYoiException ? ["よいはずだ"] : [])],
        stepRule: `Attach はずだ directly after い-adjective「${dictK}」.`,
      });
    case "n3_youda":
      return out(`${dictK}ようだ`, `${dictR}ようだ`, {
        extraKanji: [`${dictK}ようです`, ...(word.isYoiException ? ["よいようだ", "良いようだ"] : [])],
        extraKana: [`${dictR}ようです`, ...(word.isYoiException ? ["よいようだ"] : [])],
        stepRule: `Attach ようだ directly after い-adjective「${dictK}」.`,
      });
    case "n3_rashii":
      return out(`${dictK}らしい`, `${dictR}らしい`, {
        extraKanji: [`${dictK}らしいです`, ...(word.isYoiException ? ["よいらしい", "良いらしい"] : [])],
        extraKana: [`${dictR}らしいです`, ...(word.isYoiException ? ["よいらしい"] : [])],
        stepRule: `Attach らしい directly after い-adjective「${dictK}」.`,
      });
    case "n3_temo":
      return withYoiAlt("くても", `Replace final い with くても → ${stemK}くても.`);
    case "n3_wakeganai":
      return out(`${dictK}わけがない`, `${dictR}わけがない`, {
        extraKanji: [`${dictK}わけがありません`, ...(word.isYoiException ? ["よいわけがない", "良いわけがない"] : [])],
        extraKana: [`${dictR}わけがありません`, ...(word.isYoiException ? ["よいわけがない"] : [])],
        stepRule: `Attach わけがない directly after い-adjective「${dictK}」.`,
      });
    case "n3_noni":
      return out(`${dictK}のに`, `${dictR}のに`, {
        extraKanji: word.isYoiException ? ["よいのに", "良いのに"] : [],
        extraKana: word.isYoiException ? ["よいのに"] : [],
        stepRule: `Attach のに directly after い-adjective「${dictK}」.`,
      });
    case "n3_nichigainai":
      return out(`${dictK}に違いない`, `${dictR}に違いない`, {
        extraKanji: [`${dictK}にちがいない`, `${dictK}に違いありません`],
        extraKana: [`${dictR}にちがいない`, `${dictR}にちがいありません`],
        stepRule: `Attach に違いない directly after い-adjective「${dictK}」.`,
      });
    case "n2_tetamaranai":
      return withYoiAlt("くてたまらない", `Replace い with くてたまらない → ${stemK}くてたまらない.`, [`${stemK}くてたまりません`], [`${stemR}くてたまりません`]);
    case "n2_tenaranai":
      return withYoiAlt("くてならない", `Replace い with くてならない → ${stemK}くてならない.`, [`${stemK}くてなりません`], [`${stemR}くてなりません`]);
    case "n2_monoda":
      return out(`${dictK}ものだ`, `${dictR}ものだ`, {
        extraKanji: [`${dictK}ものです`, ...(word.isYoiException ? ["よいものだ", "良いものだ"] : [])],
        extraKana: [`${dictR}ものです`, ...(word.isYoiException ? ["よいものだ"] : [])],
        stepRule: `Attach ものだ directly after い-adjective「${dictK}」.`,
      });
    case "n2_monoka":
      return out(`${dictK}ものか`, `${dictR}ものか`, {
        extraKanji: [`${dictK}もんか`, ...(word.isYoiException ? ["よいものか", "良いものか"] : [])],
        extraKana: [`${dictR}もんか`, ...(word.isYoiException ? ["よいものか"] : [])],
        stepRule: `Attach ものか directly after い-adjective「${dictK}」.`,
      });
    case "n2_kuseni":
      return out(`${dictK}くせに`, `${dictR}くせに`, {
        extraKanji: word.isYoiException ? ["よいくせに", "良いくせに"] : [],
        extraKana: word.isYoiException ? ["よいくせに"] : [],
        stepRule: `Attach くせに directly after い-adjective「${dictK}」.`,
      });
    case "n2_dokoroka":
      return out(`${dictK}どころか`, `${dictR}どころか`, {
        extraKanji: word.isYoiException ? ["よいどころか", "良いどころか"] : [],
        extraKana: word.isYoiException ? ["よいどころか"] : [],
        stepRule: `Attach どころか directly after い-adjective「${dictK}」.`,
      });
    case "n2_ueni":
      return out(`${dictK}上に`, `${dictR}うえに`, {
        extraKanji: [`${dictK}うえに`, ...(word.isYoiException ? ["よい上に", "良い上に"] : [])],
        extraKana: [`${dictR}うえに`, ...(word.isYoiException ? ["よいうえに"] : [])],
        stepRule: `Attach 上に (うえに) directly after い-adjective「${dictK}」.`,
      });
    case "n2_kagiri":
      return out(`${dictK}限り`, `${dictR}かぎり`, {
        extraKanji: [`${dictK}かぎり`, ...(word.isYoiException ? ["よい限り", "良い限り"] : [])],
        extraKana: [`${dictR}かぎり`, ...(word.isYoiException ? ["よいかぎり"] : [])],
        stepRule: `Attach 限り (かぎり) directly after い-adjective「${dictK}」.`,
      });
    case "n1_tatokorode":
      return withYoiAlt("かったところで", `Take past かった-form「${stemK}かった」and add ところで → ${stemK}かったところで.`);
    case "n1_monono":
      return out(`${dictK}ものの`, `${dictR}ものの`, {
        extraKanji: word.isYoiException ? ["よいものの", "良いものの"] : [],
        extraKana: word.isYoiException ? ["よいものの"] : [],
        stepRule: `Attach ものの directly after い-adjective「${dictK}」.`,
      });
    case "n1_karatoitte":
      return out(`${dictK}からといって`, `${dictR}からといって`, {
        extraKanji: word.isYoiException ? ["よいからといって", "良いからといって"] : [],
        extraKana: word.isYoiException ? ["よいからといって"] : [],
        stepRule: `Attach からといって directly after い-adjective「${dictK}」.`,
      });
    case "n1_nikoshitakotowanai":
      return out(`${dictK}に越したことはない`, `${dictR}にこしたことはない`, {
        extraKanji: [`${dictK}にこしたことはない`, ...(word.isYoiException ? ["よいに越したことはない", "よいにこしたことはない"] : [])],
        extraKana: word.isYoiException ? ["よいにこしたことはない"] : [],
        stepRule: `Attach に越したことはない directly after い-adjective「${dictK}」.`,
      });
    case "n1_nitsukete":
      return out(`${dictK}につけて`, `${dictR}につけて`, {
        extraKanji: [`${dictK}につけても`, ...(word.isYoiException ? ["よいにつけて", "良いにつけて"] : [])],
        extraKana: [`${dictR}につけても`, ...(word.isYoiException ? ["よいにつけて"] : [])],
        stepRule: `Attach につけて directly after い-adjective「${dictK}」.`,
      });
    case "n1_toareba":
      return out(`${dictK}とあれば`, `${dictR}とあれば`, {
        extraKanji: word.isYoiException ? ["よいとあれば", "良いとあれば"] : [],
        extraKana: word.isYoiException ? ["よいとあれば"] : [],
        stepRule: `Attach とあれば directly after い-adjective「${dictK}」.`,
      });
    default:
      return out(dictK, dictR, { stepRule: `Keep plain form ${dictK}.` });
  }
}

function conjugateNominal(word, formId, isNaAdjective) {
  const k = word.kanji;
  const r = word.reading;
  const typeName = isNaAdjective ? "な-adjective" : "Noun";
  const linker = isNaAdjective ? "な" : "の";

  switch (formId) {
    case "n5_masu":
      return out(`${k}です`, `${r}です`, { stepRule: `${typeName} + です → ${k}です.` });
    case "n5_masen":
      return out(`${k}じゃないです`, `${r}じゃないです`, {
        extraKanji: [`${k}ではありません`, `${k}じゃありません`],
        extraKana: [`${r}ではありません`, `${r}じゃありません`],
        stepRule: `${typeName} polite negative: add じゃないです (or ではありません) → ${k}じゃないです.`,
      });
    case "n5_mashita":
      return out(`${k}でした`, `${r}でした`, { stepRule: `${typeName} polite past: add でした → ${k}でした.` });
    case "n5_masendeshita":
      return out(`${k}じゃなかったです`, `${r}じゃなかったです`, {
        extraKanji: [`${k}ではありませんでした`, `${k}じゃありませんでした`],
        extraKana: [`${r}ではありませんでした`, `${r}じゃありませんでした`],
        stepRule: `${typeName} polite past negative: add じゃなかったです (or ではありませんでした).`,
      });
    case "n5_nai":
      return out(`${k}じゃない`, `${r}じゃない`, {
        extraKanji: [`${k}ではない`],
        extraKana: [`${r}ではない`],
        stepRule: `${typeName} plain negative: add じゃない (or ではない) → ${k}じゃない.`,
      });
    case "n5_ta":
      return out(`${k}だった`, `${r}だった`, { stepRule: `${typeName} plain past: add だった → ${k}だった.` });
    case "n5_nakatta":
      return out(`${k}じゃなかった`, `${r}じゃなかった`, {
        extraKanji: [`${k}ではなかった`],
        extraKana: [`${r}ではなかった`],
        stepRule: `${typeName} plain past negative: add じゃなかった (or ではなかった).`,
      });
    case "n5_te":
      return out(`${k}で`, `${r}で`, { stepRule: `${typeName} て-form: add で → ${k}で.` });
    case "n5_temoii":
      return out(`${k}でもいい`, `${r}でもいい`, {
        extraKanji: [`${k}でもいいです`],
        extraKana: [`${r}でもいいです`],
        stepRule: `${typeName} + でもいい → ${k}でもいい.`,
      });
    case "n4_ba":
      return out(`${k}なら`, `${r}なら`, {
        extraKanji: [`${k}であれば`],
        extraKana: [`${r}であれば`],
        stepRule: `${typeName} conditional: add なら (or であれば) → ${k}なら.`,
      });
    case "n4_tara":
      return out(`${k}だったら`, `${r}だったら`, { stepRule: `${typeName} + だったら → ${k}だったら.` });
    case "n4_nara":
      return out(`${k}なら`, `${r}なら`, { stepRule: `${typeName} + なら → ${k}なら.` });
    case "n4_nakereba":
      return out(`${k}じゃなければならない`, `${r}じゃなければならない`, {
        extraKanji: [`${k}でなければならない`, `${k}じゃなくてはいけない`],
        extraKana: [`${r}でなければならない`, `${r}じゃなくてはいけない`],
        stepRule: `${typeName} + じゃなければならない (or でなければならない).`,
      });
    case "n4_nakutemoii":
      return out(`${k}じゃなくてもいい`, `${r}じゃなくてもいい`, {
        extraKanji: [`${k}でなくてもいい`, `${k}じゃなくてもいいです`],
        extraKana: [`${r}でなくてもいい`, `${r}じゃなくてもいいです`],
        stepRule: `${typeName} + じゃなくてもいい (or でなくてもいい).`,
      });
    case "n4_souda_looks":
      return out(`${k}そうだ`, `${r}そうだ`, {
        extraKanji: [`${k}そうです`],
        extraKana: [`${r}そうです`],
        stepRule: `な-adjective stem「${k}」+ そうだ → ${k}そうだ.`,
      });
    case "n4_sugiru":
      return out(`${k}すぎる`, `${r}すぎる`, {
        extraKanji: [`${k}すぎます`],
        extraKana: [`${r}すぎます`],
        stepRule: `な-adjective stem「${k}」+ すぎる → ${k}すぎる.`,
      });
    case "n4_kamoshirenai":
      return out(`${k}かもしれない`, `${r}かもしれない`, {
        extraKanji: [`${k}かもしれません`],
        extraKana: [`${r}かもしれません`],
        stepRule: `${typeName} drops だ before かもしれない → ${k}かもしれない.`,
      });
    case "n3_hazuda":
      return out(`${k}${linker}はずだ`, `${r}${linker}はずだ`, {
        extraKanji: [`${k}${linker}はずです`],
        extraKana: [`${r}${linker}はずです`],
        stepRule: `${typeName} takes「${linker}」before はずだ → ${k}${linker}はずだ.`,
      });
    case "n3_gachida":
      return out(`${k}がちだ`, `${r}がちだ`, {
        extraKanji: [`${k}がちです`, `${k}がち`],
        extraKana: [`${r}がちです`, `${r}がち`],
        stepRule: `Attach がちだ directly to noun「${k}」→ ${k}がちだ.`,
      });
    case "n3_youda":
      return out(`${k}${linker}ようだ`, `${r}${linker}ようだ`, {
        extraKanji: [`${k}${linker}ようです`],
        extraKana: [`${r}${linker}ようです`],
        stepRule: `${typeName} takes「${linker}」before ようだ → ${k}${linker}ようだ.`,
      });
    case "n3_rashii":
      return out(`${k}らしい`, `${r}らしい`, {
        extraKanji: [`${k}らしいです`],
        extraKana: [`${r}らしいです`],
        stepRule: `${typeName} drops だ/な/の before らしい → ${k}らしい.`,
      });
    case "n3_temo":
      return out(`${k}でも`, `${r}でも`, { stepRule: `${typeName} + でも → ${k}でも.` });
    case "n3_wakeganai":
      return out(`${k}${linker}わけがない`, `${r}${linker}わけがない`, {
        extraKanji: [`${k}${linker}わけがありません`],
        extraKana: [`${r}${linker}わけがありません`],
        stepRule: `${typeName} takes「${linker}」before わけがない → ${k}${linker}わけがない.`,
      });
    case "n3_noni":
      return out(`${k}なのに`, `${r}なのに`, {
        stepRule: `Both な-adjectives and nouns require な before のに → ${k}なのに.`,
      });
    case "n3_nichigainai":
      return out(`${k}に違いない`, `${r}に違いない`, {
        extraKanji: [`${k}にちがいない`, `${k}に違いありません`],
        extraKana: [`${r}にちがいない`, `${r}にちがいありません`],
        stepRule: `${typeName} drops だ before に違いない → ${k}に違いない.`,
      });
    case "n2_tetamaranai":
      return out(`${k}でたまらない`, `${r}でたまらない`, {
        extraKanji: [`${k}でたまりません`],
        extraKana: [`${r}でたまりません`],
        stepRule: `な-adjective stem「${k}」+ でたまらない → ${k}でたまらない.`,
      });
    case "n2_tenaranai":
      return out(`${k}でならない`, `${r}でならない`, {
        extraKanji: [`${k}でなりません`],
        extraKana: [`${r}でなりません`],
        stepRule: `な-adjective stem「${k}」+ でならない → ${k}でならない.`,
      });
    case "n2_monoda":
      return out(`${k}なものだ`, `${r}なものだ`, {
        extraKanji: [`${k}なものです`],
        extraKana: [`${r}なものです`],
        stepRule: `な-adjective takes な before ものだ → ${k}なものだ.`,
      });
    case "n2_monoka":
      return out(`${k}なものか`, `${r}なものか`, {
        extraKanji: [`${k}なもんか`],
        extraKana: [`${r}なもんか`],
        stepRule: `な-adjective takes な before ものか → ${k}なものか.`,
      });
    case "n2_kuseni":
      return out(`${k}${linker}くせに`, `${r}${linker}くせに`, {
        stepRule: `${typeName} takes「${linker}」before くせに → ${k}${linker}くせに.`,
      });
    case "n2_dokoroka":
      return out(`${k}どころか`, `${r}どころか`, {
        stepRule: `${typeName} attaches どころか directly to stem「${k}」→ ${k}どころか.`,
      });
    case "n2_osoregaaru":
      return out(`${k}の恐れがある`, `${r}のおそれがある`, {
        extraKanji: [`${k}のおそれがある`, `${k}の恐れがあります`],
        extraKana: [`${r}のおそれがあります`],
        stepRule: `Noun takes の before 恐れがある → ${k}の恐れがある.`,
      });
    case "n2_ueni":
      return out(`${k}${linker}上に`, `${r}${linker}うえに`, {
        extraKanji: [`${k}${linker}うえに`],
        extraKana: [`${r}${linker}うえに`],
        stepRule: `${typeName} takes「${linker}」before 上に (うえに) → ${k}${linker}上に.`,
      });
    case "n2_kagiri":
      return out(`${k}${linker}限り`, `${r}${linker}かぎり`, {
        extraKanji: [`${k}${linker}かぎり`, `${k}である限り`],
        extraKana: [`${r}${linker}かぎり`, `${r}であるかぎり`],
        stepRule: `${typeName} takes「${linker}」(or である) before 限り → ${k}${linker}限り.`,
      });
    case "n1_niatatte":
      return out(`${k}にあたって`, `${r}にあたって`, {
        extraKanji: [`${k}に当たって`, `${k}にあたり`],
        extraKana: [`${r}にあたり`],
        stepRule: `Noun + にあたって → ${k}にあたって.`,
      });
    case "n1_nisaishite":
      return out(`${k}に際して`, `${r}にさいして`, {
        extraKanji: [`${k}にさいして`, `${k}に際し`],
        extraKana: [`${r}にさいし`],
        stepRule: `Noun + に際して (にさいして) → ${k}に際して.`,
      });
    case "n1_tatokorode":
      return out(`${k}だったところで`, `${r}だったところで`, {
        stepRule: `${typeName} takes だった before ところで → ${k}だったところで.`,
      });
    case "n1_monono":
      if (isNaAdjective) {
        return out(`${k}なものの`, `${r}なものの`, {
          extraKanji: [`${k}であるものの`],
          extraKana: [`${r}であるものの`],
          stepRule: `な-adjective takes な (or である) before ものの → ${k}なものの.`,
        });
      }
      return out(`${k}であるものの`, `${r}であるものの`, {
        extraKanji: [`${k}なものの`],
        extraKana: [`${r}なものの`],
        stepRule: `Noun takes である before ものの → ${k}であるものの.`,
      });
    case "n1_karatoitte":
      return out(`${k}だからといって`, `${r}だからといって`, {
        extraKanji: [`${k}だからって`],
        extraKana: [`${r}だからって`],
        stepRule: `${typeName} takes だ before からといって → ${k}だからといって.`,
      });
    case "n1_nikoshitakotowanai":
      return out(`${k}に越したことはない`, `${r}にこしたことはない`, {
        extraKanji: [`${k}にこしたことはない`],
        stepRule: `${typeName} stem「${k}」+ に越したことはない → ${k}に越したことはない.`,
      });
    case "n1_nitsukete":
      return out(`${k}につけて`, `${r}につけて`, {
        extraKanji: [`${k}につけても`],
        extraKana: [`${r}につけても`],
        stepRule: `Noun + につけて → ${k}につけて.`,
      });
    case "n1_kiwamarinai":
      return out(`${k}極まりない`, `${r}きわまりない`, {
        extraKanji: [`${k}きわまりない`, `${k}極まりないです`],
        extraKana: [`${r}きわまりないです`],
        stepRule: `な-adjective stem「${k}」+ 極まりない (きわまりない) → ${k}極まりない.`,
      });
    case "n1_toareba":
      return out(`${k}とあれば`, `${r}とあれば`, {
        stepRule: `${typeName} stem「${k}」+ とあれば → ${k}とあれば.`,
      });
    default:
      return out(k, r, { stepRule: `Base form ${k}.` });
  }
}

export function conjugate(word, form) {
  let outputs;
  switch (word.wordType) {
    case "ICHIDAN":
    case "GODAN":
    case "IRREGULAR":
      outputs = conjugateVerb(word, form.id);
      break;
    case "I_ADJECTIVE":
      outputs = conjugateIAdjective(word, form.id);
      break;
    case "NA_ADJECTIVE":
      outputs = conjugateNominal(word, form.id, true);
      break;
    case "NOUN":
      outputs = conjugateNominal(word, form.id, false);
      break;
    default:
      outputs = out(word.kanji, word.reading);
  }

  const kanjiVariants = unique([outputs.primaryKanji, ...outputs.extraKanji]);
  const kanaVariants = unique([outputs.primaryKana, ...outputs.extraKana]);

  const prefix = outputs.primaryKana.length >= 2 ? outputs.primaryKana.slice(0, 2) : outputs.primaryKana.slice(0, 1);
  const rulePreview = form.rulesByType[word.wordType] || "";
  const hint = `Starts with 「${prefix}…」 (${WORD_TYPE_LABELS[word.wordType]}). ${rulePreview}`;

  const exKanji = word.sentenceTemplateKanji.includes("___")
    ? word.sentenceTemplateKanji.replace("___", outputs.primaryKanji)
    : outputs.primaryKanji;
  const exKana = word.sentenceTemplateKana.includes("___")
    ? word.sentenceTemplateKana.replace("___", outputs.primaryKana)
    : outputs.primaryKana;
  const exEnglish = word.sentenceEnglish
    ? `${word.english} (${word.sentenceEnglish}) — ${form.englishMeaning}`
    : `${word.english} — ${form.englishMeaning}`;

  return {
    kanjiForm: outputs.primaryKanji,
    kanaForm: outputs.primaryKana,
    acceptedKanjiVariants: kanjiVariants,
    acceptedKanaVariants: kanaVariants,
    stepByStepRule: outputs.stepRule,
    hint,
    exampleSentenceKanji: exKanji,
    exampleSentenceKana: exKana,
    exampleSentenceEnglish: exEnglish,
  };
}

export function evaluateAnswer(item, rawInput) {
  const trimmed = rawInput.trim();
  const normalizedRaw = normalizeJapanese(trimmed);
  const wordVariants = unique([
    ...item.result.acceptedKanjiVariants.map(normalizeJapanese),
    ...item.result.acceptedKanaVariants.map(normalizeJapanese),
  ]);

  const kanjiTemplate = item.word.sentenceTemplateKanji;
  const kanaTemplate = item.word.sentenceTemplateKana || kanjiTemplate;

  const acceptedSet = new Set();
  if (kanjiTemplate.includes("___")) {
    const [kanjiPrefixRaw, kanjiSuffixRaw] = kanjiTemplate.split("___");
    const [kanaPrefixRaw, kanaSuffixRaw] = kanaTemplate.includes("___")
      ? kanaTemplate.split("___")
      : [kanjiPrefixRaw, kanjiSuffixRaw];
    const prefixes = unique([normalizeJapanese(kanjiPrefixRaw), normalizeJapanese(kanaPrefixRaw)]);
    const suffixes = unique([normalizeJapanese(kanjiSuffixRaw), normalizeJapanese(kanaSuffixRaw)]);
    for (const prefix of prefixes) {
      for (const variant of wordVariants) {
        for (const suffix of suffixes) {
          acceptedSet.add(`${prefix}${variant}${suffix}`);
        }
      }
    }
  } else {
    for (const v of wordVariants) acceptedSet.add(v);
  }

  return {
    isCorrect: normalizedRaw.length > 0 && acceptedSet.has(normalizedRaw),
    userRawInput: rawInput,
    expectedPrimary: item.result.exampleSentenceKanji,
    expectedKana: item.result.exampleSentenceKana,
    ruleBreakdown: item.result.stepByStepRule,
    formExplanation: item.form.explanation,
    exampleSentenceKanji: item.result.exampleSentenceKanji,
    exampleSentenceKana: item.result.exampleSentenceKana,
    exampleSentenceEnglish: item.result.exampleSentenceEnglish,
  };
}

function shuffle(arr) {
  const copy = [...arr];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

export function generateDrill(settings, weakFormIds = new Set()) {
  const activeLevels = settings.selectedLevels.size > 0 ? settings.selectedLevels : new Set(["N5", "N4", "N3", "N2", "N1"]);
  const activeWordTypes = settings.selectedWordTypes.size > 0
    ? settings.selectedWordTypes
    : new Set(["ICHIDAN", "GODAN", "IRREGULAR", "I_ADJECTIVE", "NA_ADJECTIVE", "NOUN"]);

  let candidateForms = GRAMMAR_FORMS.filter((form) => {
    const levelOk = activeLevels.has(form.jlptLevel);
    const explicitOk = settings.selectedFormIds.size === 0 || settings.selectedFormIds.has(form.id);
    const weakOk = !settings.weakSpotsOnly || weakFormIds.size === 0 || weakFormIds.has(form.id);
    return levelOk && explicitOk && weakOk;
  });
  if (candidateForms.length === 0) candidateForms = GRAMMAR_FORMS.filter((f) => activeLevels.has(f.jlptLevel));
  if (candidateForms.length === 0) candidateForms = GRAMMAR_FORMS;

  let candidateWords = VOCAB_WORDS.filter((w) => activeWordTypes.has(w.wordType) && activeLevels.has(w.jlptLevel));
  if (candidateWords.length === 0) candidateWords = VOCAB_WORDS.filter((w) => activeWordTypes.has(w.wordType));
  if (candidateWords.length === 0) candidateWords = VOCAB_WORDS;

  let pairs = [];
  for (const form of candidateForms) {
    for (const word of candidateWords) {
      if (canConjugate(word, form)) pairs.push([word, form]);
    }
  }
  if (pairs.length === 0) {
    for (const form of candidateForms) {
      for (const word of VOCAB_WORDS) {
        if (canConjugate(word, form)) pairs.push([word, form]);
      }
    }
  }

  const shuffled = shuffle(pairs);
  const count = settings.questionCount <= 0 ? 30 : settings.questionCount;
  let selectedPairs = [];
  if (settings.questionCount <= 0) {
    selectedPairs = shuffled.slice(0, 30);
  } else if (shuffled.length >= count) {
    const pool = [...shuffled];
    let lastFormId = null;
    while (selectedPairs.length < count && pool.length > 0) {
      let idx = pool.findIndex((p) => p[1].id !== lastFormId);
      if (idx < 0) idx = 0;
      const [picked] = pool.splice(idx, 1);
      selectedPairs.push(picked);
      lastFormId = picked[1].id;
    }
  } else {
    while (selectedPairs.length < count) {
      selectedPairs.push(...shuffled);
    }
    selectedPairs = selectedPairs.slice(0, count);
  }

  return selectedPairs.map(([word, form]) => ({
    word,
    form,
    result: conjugate(word, form),
  }));
}
