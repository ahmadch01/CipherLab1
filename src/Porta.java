import java.util.*;

/**
 * Porta cipher (Giovanni Battista della Porta, 1563).
 * Polyalphabetic, 13 alphabets. Each pair of key letters (AB, CD, ... YZ) picks one alphabet.
 * It is reciprocal: running the same function again decrypts.
 */
public class Porta {

    /** Encrypts and decrypts (same operation). */
    public static String process(String text, String key) {
        text = Util.clean(text);
        key = Util.clean(key);
        if (key.isEmpty()) throw new IllegalArgumentException("Key must contain letters");
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            int p = text.charAt(i) - 'A';
            int row = (key.charAt(i % key.length()) - 'A') / 2;   // 0..12
            int c;
            if (p < 13) c = 13 + (p + row) % 13;                   // A-M  ->  N-Z
            else        c = ((p - 13) - row + 13) % 13;            // N-Z  ->  A-M
            out.append((char) ('A' + c));
        }
        return out.toString();
    }

    /** Attack: try every key of length 1-3 and every dictionary word, rank by English-ness. */
    public static String attack(String cipher) {
        cipher = Util.clean(cipher);
        List<Util.Result> all = new ArrayList<>();
        for (int len = 1; len <= 3; len++) {
            int total = (int) Math.pow(26, len);
            for (int n = 0; n < total; n++) {
                StringBuilder k = new StringBuilder();
                int x = n;
                for (int j = 0; j < len; j++) { k.append((char) ('A' + x % 26)); x /= 26; }
                String plain = process(cipher, k.toString());
                all.add(new Util.Result("key = " + k, plain, Util.score(plain)));
            }
        }
        for (String w : Util.WORDS) {
            String plain = process(cipher, w);
            all.add(new Util.Result("key = " + w + " (dictionary)", plain, Util.score(plain)));
        }
        return "Tried " + all.size() + " keys (all keys up to 3 letters + dictionary words)\n\n" + Util.top(all, 5);
    }
}
