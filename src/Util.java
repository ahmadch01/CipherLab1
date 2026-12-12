import java.util.*;

/** Small helpers shared by all four ciphers. */
public class Util {

    /** One guess made by an attack: which key, what it decrypts to, how English-like it looks. */
    public static class Result {
        String label;
        String text;
        int score;
        Result(String label, String text, int score) {
            this.label = label; this.text = text; this.score = score;
        }
    }

    // Common English words people use as keywords (this is what a dictionary attack tries)
    public static final String[] WORDS = {
        "KEY","SECRET","CIPHER","SECURITY","PASSWORD","MONARCHY","EXAMPLE","KEYWORD","CRYPTO","LEMON",
        "HELLO","WORLD","SYSTEM","NETWORK","SERVER","CLIENT","SCHOOL","STUDENT","COMPUTER","SCIENCE",
        "PYTHON","JAVA","PAKISTAN","DUBAI","UNIVERSITY","INFOSEC","PRIVACY","HIDDEN","SHADOW","LOCK",
        "ZEBRA","PLAYFAIR","DELASTELLE","PORTA","BACON","TRIFID","SQUARE","CUBE","ALPHA","BRAVO",
        "CHARLIE","DELTA","ENIGMA","VIGENERE","CAESAR","MATRIX","BINARY","SIGNAL","ATTACK","DEFEND",
        "FRIEND","FAMILY","HOUSE","MONEY","POWER","QUEEN","KING","TIGER","FLOWER","GARDEN",
        "WINTER","SUMMER","SPRING","AUTUMN","RIVER","OCEAN","MOUNTAIN","DESERT","FOREST","ISLAND",
        "ABC","ONE","TWO","SUN","MOON","STAR","FIRE","WATER","EARTH","WIND"
    };

    private static final String[] TRIGRAMS = {"THE","AND","ING","ION","ENT","FOR","TIO","ERE","HER","ATE","VER","TER",
        "THA","ATI","HAT","ERS","HIS","RES","ARE","CON","NCE","ALL","EVE","ITH","TED","AIN","EST","MAN","IVE","OUR","WAS","OUT","NOT"};
    private static final String[] BIGRAMS = {"TH","HE","IN","ER","AN","RE","ON","AT","EN","ND","TI","ES","OR","TE","OF","ED","IS","IT","AL","AR","ST","TO","NT","NG"};

    /** Keep only letters and make them uppercase. */
    public static String clean(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toUpperCase().toCharArray()) {
            if (c >= 'A' && c <= 'Z') sb.append(c);
        }
        return sb.toString();
    }

    /** Build a keyed alphabet: key letters first (no repeats), then the rest of the alphabet in order. */
    public static String keyedAlphabet(String key, String alphabet) {
        StringBuilder sb = new StringBuilder();
        for (char c : (key.toUpperCase() + alphabet).toCharArray()) {
            if (alphabet.indexOf(c) >= 0 && sb.indexOf(String.valueOf(c)) < 0) sb.append(c);
        }
        return sb.toString();
    }

    /** Very simple "does this look like English?" score: counts common trigrams and bigrams. */
    public static int score(String text) {
        int s = 0;
        for (String t : TRIGRAMS) s += 3 * count(text, t);
        for (String b : BIGRAMS) s += count(text, b);
        return s;
    }

    private static int count(String text, String part) {
        int n = 0, i = 0;
        while ((i = text.indexOf(part, i)) >= 0) { n++; i++; }
        return n;
    }

    /** Sort by score and keep the best few. */
    public static String top(List<Result> list, int howMany) {
        list.sort((x, y) -> y.score - x.score);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < Math.min(howMany, list.size()); i++) {
            Result r = list.get(i);
            String shown = r.text.length() > 80 ? r.text.substring(0, 80) + "..." : r.text;
            sb.append(i + 1).append(". ").append(r.label).append("   (score ").append(r.score).append(")\n   ")
              .append(shown).append("\n");
        }
        return sb.toString();
    }
}
