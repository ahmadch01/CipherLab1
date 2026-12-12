import java.util.*;

/**
 * Four-square cipher (Felix Delastelle, 1902).
 * Four 5x5 squares: top-left and bottom-right are plain alphabets (J merged into I),
 * top-right is built from key 1, bottom-left from key 2. Letters are encrypted in pairs.
 */
public class FourSquare {

    private static final String PLAIN = "ABCDEFGHIKLMNOPQRSTUVWXYZ";

    private static String prepare(String text) {
        return Util.clean(text).replace('J', 'I');
    }

    private static String square(String key) {
        return Util.keyedAlphabet(prepare(key), PLAIN);
    }

    public static String encrypt(String text, String key1, String key2) {
        String tr = square(key1), bl = square(key2);
        text = prepare(text);
        if (text.length() % 2 == 1) text += "X";          // pad so we always have pairs
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i += 2) {
            int a = PLAIN.indexOf(text.charAt(i));
            int b = PLAIN.indexOf(text.charAt(i + 1));
            int r1 = a / 5, c1 = a % 5, r2 = b / 5, c2 = b % 5;
            out.append(tr.charAt(r1 * 5 + c2));
            out.append(bl.charAt(r2 * 5 + c1));
        }
        return out.toString();
    }

    public static String decrypt(String cipher, String key1, String key2) {
        String tr = square(key1), bl = square(key2);
        cipher = prepare(cipher);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i + 1 < cipher.length(); i += 2) {
            int x = tr.indexOf(cipher.charAt(i));
            int y = bl.indexOf(cipher.charAt(i + 1));
            int r1 = x / 5, c2 = x % 5, r2 = y / 5, c1 = y % 5;
            out.append(PLAIN.charAt(r1 * 5 + c1));
            out.append(PLAIN.charAt(r2 * 5 + c2));
        }
        return out.toString();
    }

    /** Attack: dictionary attack over every pair of keywords. (A real attack would use hill climbing.) */
    public static String attack(String cipher) {
        List<Util.Result> all = new ArrayList<>();
        for (String k1 : Util.WORDS) {
            for (String k2 : Util.WORDS) {
                String plain = decrypt(cipher, k1, k2);
                all.add(new Util.Result("key1 = " + k1 + ", key2 = " + k2, plain, Util.score(plain)));
            }
        }
        return "Tried " + all.size() + " keyword pairs from the dictionary.\n"
             + "(Full key space is about 2.4 x 10^50, so brute force is impossible - only weak keywords fall.)\n\n"
             + Util.top(all, 5);
    }
}
