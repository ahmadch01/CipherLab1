import java.util.*;

/**
 * Trifid cipher (Felix Delastelle, 1901).
 * 27 symbols (A-Z and '.') are placed in a 3x3x3 cube. Each letter becomes 3 digits (layer, row, column).
 * Digits of a whole block (the "period") are written in three rows, read off in triples, and turned back into letters.
 */
public class Trifid {

    private static final String BASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ.";

    /** Like Util.clean, but also keeps '.', the 27th symbol of the cube. */
    private static String cleanT(String s) {
        StringBuilder sb = new StringBuilder();
        for (char c : s.toUpperCase().toCharArray()) {
            if (BASE.indexOf(c) >= 0) sb.append(c);
        }
        return sb.toString();
    }

    public static String encrypt(String text, String key, int period) {
        String cube = Util.keyedAlphabet(key, BASE);
        text = cleanT(text);
        StringBuilder out = new StringBuilder();
        for (int start = 0; start < text.length(); start += period) {
            String block = text.substring(start, Math.min(start + period, text.length()));
            int n = block.length();
            int[] digits = new int[3 * n];
            for (int i = 0; i < n; i++) {
                int pos = cube.indexOf(block.charAt(i));
                digits[i] = pos / 9;            // layer  (row 1)
                digits[n + i] = (pos / 3) % 3;  // row    (row 2)
                digits[2 * n + i] = pos % 3;    // column (row 3)
            }
            for (int i = 0; i < n; i++) {       // read the digits three at a time
                out.append(cube.charAt(digits[3 * i] * 9 + digits[3 * i + 1] * 3 + digits[3 * i + 2]));
            }
        }
        return out.toString();
    }

    public static String decrypt(String cipher, String key, int period) {
        String cube = Util.keyedAlphabet(key, BASE);
        cipher = cleanT(cipher);
        StringBuilder out = new StringBuilder();
        for (int start = 0; start < cipher.length(); start += period) {
            String block = cipher.substring(start, Math.min(start + period, cipher.length()));
            int n = block.length();
            int[] flat = new int[3 * n];
            for (int i = 0; i < n; i++) {
                int pos = cube.indexOf(block.charAt(i));
                flat[3 * i] = pos / 9;
                flat[3 * i + 1] = (pos / 3) % 3;
                flat[3 * i + 2] = pos % 3;
            }
            for (int i = 0; i < n; i++) {       // first n digits = layers, next n = rows, last n = columns
                out.append(cube.charAt(flat[i] * 9 + flat[n + i] * 3 + flat[2 * n + i]));
            }
        }
        return out.toString();
    }

    /** Attack: dictionary keywords x periods 2..12. */
    public static String attack(String cipher) {
        List<Util.Result> all = new ArrayList<>();
        for (String k : Util.WORDS) {
            for (int p = 2; p <= 12; p++) {
                String plain = decrypt(cipher, k, p);
                all.add(new Util.Result("key = " + k + ", period = " + p, plain, Util.score(plain)));
            }
        }
        // also the plain alphabet (no keyword at all)
        for (int p = 2; p <= 12; p++) {
            String plain = decrypt(cipher, "", p);
            all.add(new Util.Result("no keyword, period = " + p, plain, Util.score(plain)));
        }
        return "Tried " + all.size() + " combinations of keyword and period.\n\n" + Util.top(all, 5);
    }
}
