package group02.m01.support;

import java.util.Random;

public class TestData {
    private static final Random R = new Random();
    private static final String ALNUM = "abcdefghijklmnopqrstuvwxyz0123456789";

    /** Random username of the exact length: letters and digits, starting with a letter. */
    public static String uniqueUsername(int length) {
        StringBuilder sb = new StringBuilder();
        sb.append((char) ('a' + R.nextInt(26)));
        while (sb.length() < length) sb.append(ALNUM.charAt(R.nextInt(ALNUM.length())));
        return sb.toString();
    }

    public static String uniqueEmail() {
        return "auto" + System.nanoTime() + "@test.com";
    }

    /** Turns the token {sp} into a real space (Cucumber trims spaces in table cells). */
    public static String expand(String s) { return s.replace("{sp}", " "); }

    /** Unique email of exactly this length, ending in @test.com. */
    public static String emailOfLength(int length) {
        String domain = "@test.com";                                   // 9 characters
        StringBuilder local = new StringBuilder("a" + System.nanoTime()); // unique prefix
        while (local.length() < length - domain.length())
            local.append(ALNUM.charAt(R.nextInt(ALNUM.length())));
        return local.substring(0, length - domain.length()) + domain;
    }

    public static String digits(int n) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(R.nextInt(10));
        return sb.toString();
    }

    public static String emailWithLocalLength(int totalLength, int localLength) {
        String local = ("a" + System.nanoTime() + "x".repeat(localLength)).substring(0, localLength);
        int domainLength = totalLength - localLength - 1 - ".com".length();
        StringBuilder domain = new StringBuilder();
        while (domain.length() < domainLength) {
            if (domain.length() > 0) domain.append('.');
            int label = Math.min(60, domainLength - domain.length());
            if (label < 1) break;
            domain.append("d".repeat(label));
        }
        return local + "@" + domain + ".com";
    }

    public static String expandRepeats(String s) {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{(.)\\*(\\d+)\\}").matcher(s);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String repeated = m.group(1).repeat(Integer.parseInt(m.group(2)));
            m.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(repeated));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
