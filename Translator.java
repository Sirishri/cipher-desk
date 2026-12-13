import java.util.*;

public class Translator {
    static final Map<Character, String> TO_MORSE = new HashMap<>();
    static final Map<String, Character> FROM_MORSE = new HashMap<>();

    static {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String[] codes = {".-","-...","-.-.","-..",".","..-.","--.","....","..",
          ".---","-.-",".-..","--","-.","---",".--.","--.-",".-.","...","-",
          "..-","...-",".--","-..-","-.--","--..",
          "-----",".----","..---","...--","....-",".....","-....","--...","---..","----."};
        for (int i = 0; i < letters.length(); i++) {
            TO_MORSE.put(letters.charAt(i), codes[i]);
            FROM_MORSE.put(codes[i], letters.charAt(i));
        }
    }

    public static String toMorse(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toUpperCase().toCharArray()) {
            if (c == ' ') sb.append("/ ");
            else if (TO_MORSE.containsKey(c)) sb.append(TO_MORSE.get(c)).append(' ');
        }
        return sb.toString().trim();
    }

    public static String fromMorse(String morse) {
        StringBuilder sb = new StringBuilder();
        for (String w : morse.trim().split(" / ")) {
            for (String code : w.trim().split("\\s+"))
                sb.append(FROM_MORSE.getOrDefault(code, '?'));
            sb.append(' ');
        }
        return sb.toString().trim();
    }

    public static String caesar(String text, int shift) {
        StringBuilder sb = new StringBuilder();
        shift = ((shift % 26) + 26) % 26;
        for (char c : text.toCharArray()) {
            if (Character.isUpperCase(c)) sb.append((char) ('A' + (c - 'A' + shift) % 26));
            else if (Character.isLowerCase(c)) sb.append((char) ('a' + (c - 'a' + shift) % 26));
            else sb.append(c);
        }
        return sb.toString();
    }

    public static String vigenere(String text, String key, boolean encrypt) {
        StringBuilder sb = new StringBuilder();
        key = key.toUpperCase().replaceAll("[^A-Z]", "");
        if (key.isEmpty()) return text;
        int k = 0;
        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                int s = key.charAt(k++ % key.length()) - 'A';
                if (!encrypt) s = 26 - s;
                char base = Character.isUpperCase(c) ? 'A' : 'a';
                sb.append((char) (base + (c - base + s) % 26));
            } else sb.append(c);
        }
        return sb.toString();
    }
    
    public static String crack(String text) {
        StringBuilder sb = new StringBuilder();
        for (int s = 1; s < 26; s++) {
            sb.append("Shift ").append(s).append(": ")
              .append(caesar(text, -s)).append("\n");
        }
        return sb.toString();
    }
    public static String atbash(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            if (Character.isUpperCase(c)) sb.append((char) ('Z' - (c - 'A')));
            else if (Character.isLowerCase(c)) sb.append((char) ('z' - (c - 'a')));
            else sb.append(c);
        }
        return sb.toString();
    }

    static int englishScore(String s) {
        int score = 0;
        for (char c : s.toUpperCase().toCharArray()) {
            if ("ETAOINSHR".indexOf(c) >= 0) score++;
        }
        return score;
    }

    public static String detect(String text) {
        String t = text.trim();
        if (t.isEmpty()) return "Type or paste something first.";
        if (t.matches("[.\\-/ ]+")) return "Looks like Morse code.\nDecoded: " + fromMorse(t);
        if (t.matches("[01 ]+")) return "Looks like binary.";
        if (t.length() >= 8 && t.length() % 4 == 0 && t.matches("[A-Za-z0-9+/]+={0,2}") && t.matches(".*[0-9+/=].*")) {
            try {
                String dec = new String(Base64.getDecoder().decode(t), java.nio.charset.StandardCharsets.UTF_8);
                return "Looks like Base64.\nDecoded: " + dec;
            } catch (Exception e) { }
        }
        int letters = 0;
        for (char c : t.toCharArray()) if (Character.isLetter(c)) letters++;
        if (letters < 4) return "Not enough text to tell.";
        int base = englishScore(t), best = base, bestShift = 0;
        for (int s = 1; s < 26; s++) {
            int sc = englishScore(caesar(t, -s));
            if (sc > best) { best = sc; bestShift = s; }
        }
        if (bestShift != 0 && best * 10 > base * 12) {
            return "Possibly a Caesar cipher (shift " + bestShift + ").\nDecoded: " + caesar(t, -bestShift);
        }
        return "Looks like plain text, or a cipher I can't identify.";
    }
}


