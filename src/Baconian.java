import java.util.*;

/**
 * Baconian cipher (Francis Bacon, 1605).
 * Every letter becomes a group of five symbols made of A and B.
 * Two variants: 26-letter (every letter has its own code) and 24-letter (I=J, U=V, the classic one).
 */
public class Baconian {

    private static final String ALPHA_26 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String ALPHA_24 = "ABCDEFGHIKLMNOPQRSTUWXYZ";

    private static String alphabet(String variant) {
        return variant.equals("24") ? ALPHA_24 : ALPHA_26;
    }

    public static String encrypt(String text, String variant) {
        String alpha = alphabet(variant);
        text = Util.clean(text);
        if (variant.equals("24")) text = text.replace('J', 'I').replace('V', 'U');
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            int idx = alpha.indexOf(text.charAt(i));
            for (int bit = 4; bit >= 0; bit--) {
                out.append(((idx >> bit) & 1) == 0 ? 'A' : 'B');
            }
            if (i < text.length() - 1) out.append(' ');
        }
        return out.toString();
    }

    public static String decrypt(String cipher, String variant) {
        return decode(cipher, variant, false);
    }

    private static String decode(String cipher, String variant, boolean swap) {
        String alpha = alphabet(variant);
        StringBuilder bits = new StringBuilder();
        for (char c : cipher.toUpperCase().toCharArray()) {
            if (c == 'A' || c == 'B') bits.append(swap ? (c == 'A' ? 'B' : 'A') : c);
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i + 5 <= bits.length(); i += 5) {
            int idx = 0;
            for (int j = 0; j < 5; j++) idx = idx * 2 + (bits.charAt(i + j) == 'B' ? 1 : 0);
            out.append(idx < alpha.length() ? alpha.charAt(idx) : '?');
        }
        return out.toString();
    }

    /** Attack: there is no secret key, so we just try all four ways of reading the symbols. */
    public static String attack(String cipher) {
        List<Util.Result> all = new ArrayList<>();
        for (String v : new String[]{"26", "24"}) {
            for (boolean swap : new boolean[]{false, true}) {
                String plain = decode(cipher, v, swap);
                all.add(new Util.Result(v + "-letter alphabet, A/B " + (swap ? "swapped" : "normal"), plain, Util.score(plain)));
            }
        }
        return "No key exists - only 4 readings are possible, so it breaks instantly.\n\n" + Util.top(all, 4);
    }
}
