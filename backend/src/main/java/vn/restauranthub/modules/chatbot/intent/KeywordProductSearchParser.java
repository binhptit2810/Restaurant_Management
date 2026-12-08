package vn.restauranthub.modules.chatbot.intent;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class KeywordProductSearchParser implements ProductSearchParser {

    private static final Pattern MAX_PRICE_PATTERN =
            Pattern.compile("(?:duoi|<=|<|toi da|khong qua)\\s*(\\d+(?:[.,]\\d{3})*)\\s*(k|nghin|ngan|dong|vnd|d)?");
    private static final Pattern MIN_PRICE_PATTERN =
            Pattern.compile("(?:tren|>=|>|tu|toi thieu)\\s*(\\d+(?:[.,]\\d{3})*)\\s*(k|nghin|ngan|dong|vnd|d)?");
    private static final List<String> FOOD_KEYWORDS = List.of(
            "ga", "com", "tra", "nuoc", "salad", "suon", "bo", "canh", "coca");

    @Override
    public ParsedProductQuery parse(String naturalLanguageQuery) {
        if (naturalLanguageQuery == null || naturalLanguageQuery.isBlank()) {
            return new ParsedProductQuery(null, null, null, null, true);
        }

        String normalized = normalizeAscii(naturalLanguageQuery);
        Long maxPrice = extractPrice(MAX_PRICE_PATTERN, normalized);
        Long minPrice = extractPrice(MIN_PRICE_PATTERN, normalized);

        Boolean spicy = null;
        if (normalized.contains("khong cay")) {
            spicy = false;
        } else if (normalized.contains("cay")) {
            spicy = true;
        }

        String keyword = FOOD_KEYWORDS.stream()
                .filter(k -> containsWord(normalized, k))
                .findFirst()
                .orElse(null);

        // TODO(chatbot): Extend parser with 5-turn session context or LLM adapter behind app.features.chatbox-context, xem docs/module-checklist.md
        return new ParsedProductQuery(keyword, minPrice, maxPrice, spicy, true);
    }

    private Long extractPrice(Pattern pattern, String normalized) {
        Matcher matcher = pattern.matcher(normalized);
        if (!matcher.find()) {
            return null;
        }
        String digitsOnly = matcher.group(1).replace(".", "").replace(",", "");
        long value = Long.parseLong(digitsOnly);
        String unit = matcher.group(2);
        if ("k".equals(unit) || "nghin".equals(unit) || "ngan".equals(unit)) {
            return value * 1000L;
        }
        return value;
    }

    private boolean containsWord(String text, String word) {
        return Pattern.compile("(^|\\s)" + Pattern.quote(word) + "($|\\s|[?!.,])").matcher(text).find();
    }

    private String normalizeAscii(String input) {
        String replaced = input.replace('đ', 'd').replace('Đ', 'D');
        String decomposed = Normalizer.normalize(replaced, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
