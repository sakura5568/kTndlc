package com.ktndlc.client.module.impl;

import com.ktndlc.client.module.Category;
import com.ktndlc.client.module.ClientModule;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Session counters; money is counted only when a server chat line looks like a sale confirmation. */
public final class FarmStatsModule extends ClientModule {
    private static final Pattern AMOUNT = Pattern.compile("(?i)(?:\\+|\\$)\\s*([0-9][0-9.,]*)");
    private static long sessionStart = System.currentTimeMillis();
    private static long soldEvents;
    private static double recognizedMoney;

    public FarmStatsModule() { super("FarmStats", "Tracks session time and sale confirmations parsed from chat", Category.HUD); }
    public static void acceptMessage(String raw) {
        if (raw == null) return;
        String line = raw.toLowerCase(Locale.ROOT);
        if (!(line.contains("sell") || line.contains("sold") || line.contains("прод") || line.contains("продаж"))) return;
        soldEvents++;
        Matcher matcher = AMOUNT.matcher(raw);
        if (matcher.find()) {
            String normalized = matcher.group(1).replace(" ", "");
            if (normalized.contains(",") && normalized.contains(".")) normalized = normalized.replace(",", "");
            else normalized = normalized.replace(',', '.');
            try { recognizedMoney += Double.parseDouble(normalized); } catch (NumberFormatException ignored) { }
        }
    }
    public static long sessionSeconds() { return Math.max(0, (System.currentTimeMillis() - sessionStart) / 1000L); }
    public static long soldEvents() { return soldEvents; }
    public static double recognizedMoney() { return recognizedMoney; }
    public static void reset() { sessionStart = System.currentTimeMillis(); soldEvents = 0; recognizedMoney = 0; }
}
