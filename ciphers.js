/*
 * CipherLab - JavaScript version of the four ciphers.
 * This is a direct port of the Java classes in /src (Porta, Baconian, FourSquare, Trifid, Util),
 * so the same input gives the same output in both versions.
 */
const Ciphers = (function () {

  const WORDS = ["KEY","SECRET","CIPHER","SECURITY","PASSWORD","MONARCHY","EXAMPLE","KEYWORD","CRYPTO","LEMON",
    "HELLO","WORLD","SYSTEM","NETWORK","SERVER","CLIENT","SCHOOL","STUDENT","COMPUTER","SCIENCE",
    "PYTHON","JAVA","PAKISTAN","DUBAI","UNIVERSITY","INFOSEC","PRIVACY","HIDDEN","SHADOW","LOCK",
    "ZEBRA","PLAYFAIR","DELASTELLE","PORTA","BACON","TRIFID","SQUARE","CUBE","ALPHA","BRAVO",
    "CHARLIE","DELTA","ENIGMA","VIGENERE","CAESAR","MATRIX","BINARY","SIGNAL","ATTACK","DEFEND",
    "FRIEND","FAMILY","HOUSE","MONEY","POWER","QUEEN","KING","TIGER","FLOWER","GARDEN",
    "WINTER","SUMMER","SPRING","AUTUMN","RIVER","OCEAN","MOUNTAIN","DESERT","FOREST","ISLAND",
    "ABC","ONE","TWO","SUN","MOON","STAR","FIRE","WATER","EARTH","WIND"];

  const TRIGRAMS = ["THE","AND","ING","ION","ENT","FOR","TIO","ERE","HER","ATE","VER","TER","THA","ATI","HAT","ERS",
    "HIS","RES","ARE","CON","NCE","ALL","EVE","ITH","TED","AIN","EST","MAN","IVE","OUR","WAS","OUT","NOT"];
  const BIGRAMS = ["TH","HE","IN","ER","AN","RE","ON","AT","EN","ND","TI","ES","OR","TE","OF","ED","IS","IT","AL","AR","ST","TO","NT","NG"];

  // ---------- helpers (Util.java) ----------
  function clean(s) { return s.toUpperCase().replace(/[^A-Z]/g, ""); }

  function keyedAlphabet(key, alphabet) {
    let out = "";
    for (const c of key.toUpperCase() + alphabet) {
      if (alphabet.indexOf(c) >= 0 && out.indexOf(c) < 0) out += c;
    }
    return out;
  }

  function count(text, part) {
    let n = 0, i = 0;
    while ((i = text.indexOf(part, i)) >= 0) { n++; i++; }
    return n;
  }

  function score(text) {
    let s = 0;
    for (const t of TRIGRAMS) s += 3 * count(text, t);
    for (const b of BIGRAMS) s += count(text, b);
    return s;
  }

  function top(list, howMany) {
    list.sort((x, y) => y.score - x.score);
    let out = "";
    for (let i = 0; i < Math.min(howMany, list.length); i++) {
      const r = list[i];
      const shown = r.text.length > 80 ? r.text.substring(0, 80) + "..." : r.text;
      out += (i + 1) + ". " + r.label + "   (score " + r.score + ")\n   " + shown + "\n";
    }
    return out;
  }

  // ---------- Porta ----------
  function porta(text, key) {
    text = clean(text); key = clean(key);
    if (!key) throw new Error("Key must contain letters");
    let out = "";
    for (let i = 0; i < text.length; i++) {
      const p = text.charCodeAt(i) - 65;
      const row = Math.floor((key.charCodeAt(i % key.length) - 65) / 2);
      const c = p < 13 ? 13 + (p + row) % 13 : ((p - 13) - row + 13) % 13;
      out += String.fromCharCode(65 + c);
    }
    return out;
  }

  function portaAttack(cipher) {
    cipher = clean(cipher);
    const all = [];
    for (let len = 1; len <= 3; len++) {
      const total = Math.pow(26, len);
      for (let n = 0; n < total; n++) {
        let k = "", x = n;
        for (let j = 0; j < len; j++) { k += String.fromCharCode(65 + x % 26); x = Math.floor(x / 26); }
        const plain = porta(cipher, k);
        all.push({ label: "key = " + k, text: plain, score: score(plain) });
      }
    }
    for (const w of WORDS) {
      const plain = porta(cipher, w);
      all.push({ label: "key = " + w + " (dictionary)", text: plain, score: score(plain) });
    }
    return "Tried " + all.length + " keys (all keys up to 3 letters + dictionary words)\n\n" + top(all, 5);
  }

  // ---------- Baconian ----------
  const ALPHA_26 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
  const ALPHA_24 = "ABCDEFGHIKLMNOPQRSTUWXYZ";
  const baconAlpha = v => v === "24" ? ALPHA_24 : ALPHA_26;

  function baconEncrypt(text, variant) {
    const alpha = baconAlpha(variant);
    text = clean(text);
    if (variant === "24") text = text.replace(/J/g, "I").replace(/V/g, "U");
    const groups = [];
    for (const ch of text) {
      const idx = alpha.indexOf(ch);
      let g = "";
      for (let bit = 4; bit >= 0; bit--) g += ((idx >> bit) & 1) === 0 ? "A" : "B";
      groups.push(g);
    }
    return groups.join(" ");
  }

  function baconDecode(cipher, variant, swap) {
    const alpha = baconAlpha(variant);
    let bits = "";
    for (const c of cipher.toUpperCase()) {
      if (c === "A" || c === "B") bits += swap ? (c === "A" ? "B" : "A") : c;
    }
    let out = "";
    for (let i = 0; i + 5 <= bits.length; i += 5) {
      let idx = 0;
      for (let j = 0; j < 5; j++) idx = idx * 2 + (bits[i + j] === "B" ? 1 : 0);
      out += idx < alpha.length ? alpha[idx] : "?";
    }
    return out;
  }

  function baconAttack(cipher) {
    const all = [];
    for (const v of ["26", "24"]) {
      for (const swap of [false, true]) {
        const plain = baconDecode(cipher, v, swap);
        all.push({ label: v + "-letter alphabet, A/B " + (swap ? "swapped" : "normal"), text: plain, score: score(plain) });
      }
    }
    return "No key exists - only 4 readings are possible, so it breaks instantly.\n\n" + top(all, 4);
  }

  // ---------- Four-Square ----------
  const FS_PLAIN = "ABCDEFGHIKLMNOPQRSTUVWXYZ";
  const fsPrep = t => clean(t).replace(/J/g, "I");
  const fsSquare = key => keyedAlphabet(fsPrep(key), FS_PLAIN);

  function fsEncrypt(text, key1, key2) {
    const tr = fsSquare(key1), bl = fsSquare(key2);
    text = fsPrep(text);
    if (text.length % 2 === 1) text += "X";
    let out = "";
    for (let i = 0; i < text.length; i += 2) {
      const a = FS_PLAIN.indexOf(text[i]), b = FS_PLAIN.indexOf(text[i + 1]);
      const r1 = Math.floor(a / 5), c1 = a % 5, r2 = Math.floor(b / 5), c2 = b % 5;
      out += tr[r1 * 5 + c2] + bl[r2 * 5 + c1];
    }
    return out;
  }

  function fsDecrypt(cipher, key1, key2) {
    const tr = fsSquare(key1), bl = fsSquare(key2);
    cipher = fsPrep(cipher);
    let out = "";
    for (let i = 0; i + 1 < cipher.length; i += 2) {
      const x = tr.indexOf(cipher[i]), y = bl.indexOf(cipher[i + 1]);
      const r1 = Math.floor(x / 5), c2 = x % 5, r2 = Math.floor(y / 5), c1 = y % 5;
      out += FS_PLAIN[r1 * 5 + c1] + FS_PLAIN[r2 * 5 + c2];
    }
    return out;
  }

  function fsAttack(cipher) {
    const all = [];
    for (const k1 of WORDS) for (const k2 of WORDS) {
      const plain = fsDecrypt(cipher, k1, k2);
      all.push({ label: "key1 = " + k1 + ", key2 = " + k2, text: plain, score: score(plain) });
    }
    return "Tried " + all.length + " keyword pairs from the dictionary.\n" +
      "(Full key space is about 2.4 x 10^50, so brute force is impossible - only weak keywords fall.)\n\n" + top(all, 5);
  }

  // ---------- Trifid ----------
  const TF_BASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ.";
  const tfClean = s => s.toUpperCase().split("").filter(c => TF_BASE.indexOf(c) >= 0).join("");

  function trifidEncrypt(text, key, period) {
    const cube = keyedAlphabet(key, TF_BASE);
    text = tfClean(text);
    let out = "";
    for (let start = 0; start < text.length; start += period) {
      const block = text.substring(start, start + period), n = block.length;
      const d = new Array(3 * n);
      for (let i = 0; i < n; i++) {
        const pos = cube.indexOf(block[i]);
        d[i] = Math.floor(pos / 9);
        d[n + i] = Math.floor(pos / 3) % 3;
        d[2 * n + i] = pos % 3;
      }
      for (let i = 0; i < n; i++) out += cube[d[3 * i] * 9 + d[3 * i + 1] * 3 + d[3 * i + 2]];
    }
    return out;
  }

  function trifidDecrypt(cipher, key, period) {
    const cube = keyedAlphabet(key, TF_BASE);
    cipher = tfClean(cipher);
    let out = "";
    for (let start = 0; start < cipher.length; start += period) {
      const block = cipher.substring(start, start + period), n = block.length;
      const f = new Array(3 * n);
      for (let i = 0; i < n; i++) {
        const pos = cube.indexOf(block[i]);
        f[3 * i] = Math.floor(pos / 9);
        f[3 * i + 1] = Math.floor(pos / 3) % 3;
        f[3 * i + 2] = pos % 3;
      }
      for (let i = 0; i < n; i++) out += cube[f[i] * 9 + f[n + i] * 3 + f[2 * n + i]];
    }
    return out;
  }

  function trifidAttack(cipher) {
    const all = [];
    for (const k of WORDS) for (let p = 2; p <= 12; p++) {
      const plain = trifidDecrypt(cipher, k, p);
      all.push({ label: "key = " + k + ", period = " + p, text: plain, score: score(plain) });
    }
    for (let p = 2; p <= 12; p++) {
      const plain = trifidDecrypt(cipher, "", p);
      all.push({ label: "no keyword, period = " + p, text: plain, score: score(plain) });
    }
    return "Tried " + all.length + " combinations of keyword and period.\n\n" + top(all, 5);
  }

  // ---------- one entry point used by the page (same logic as Main.compute in Java) ----------
  function compute(p) {
    const cipher = p.cipher, mode = p.mode || "encrypt", text = p.text || "";
    const key1 = p.key1 || "", key2 = p.key2 || "", variant = p.variant || "26";
    let period = parseInt(p.period || "5", 10);
    if (isNaN(period)) period = 5;
    if (period < 1 || period > 100) throw new Error("Period must be between 1 and 100");
    if (!clean(text) && cipher !== "bacon") throw new Error("Please enter some text");

    switch (cipher) {
      case "porta":
        return mode === "attack" ? portaAttack(text) : porta(text, key1);
      case "bacon":
        if (mode === "attack") return baconAttack(text);
        return mode === "encrypt" ? baconEncrypt(text, variant) : baconDecode(text, variant, false);
      case "foursquare":
        if (mode === "attack") return fsAttack(text);
        return mode === "encrypt" ? fsEncrypt(text, key1, key2) : fsDecrypt(text, key1, key2);
      case "trifid":
        if (mode === "attack") return trifidAttack(text);
        return mode === "encrypt" ? trifidEncrypt(text, key1, period) : trifidDecrypt(text, key1, period);
      default:
        throw new Error("Unknown cipher");
    }
  }

  return { compute };
})();

if (typeof module !== "undefined") module.exports = Ciphers;
