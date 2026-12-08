package vn.restauranthub.modules.chatbot.intent;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import vn.restauranthub.modules.chatbot.intent.ProductSearchParser.ParsedProductQuery;

class KeywordProductSearchParserTest {

    private final KeywordProductSearchParser parser = new KeywordProductSearchParser();

    @Test
    void parsesVietnamesePriceAndFoodKeywordQuery() {
        ParsedProductQuery parsed = parser.parse("Có món gà dưới 100.000 đồng không?");

        assertThat(parsed.keyword()).isEqualTo("ga");
        assertThat(parsed.maxPrice()).isEqualTo(100_000L);
        assertThat(parsed.minPrice()).isNull();
        assertThat(parsed.spicy()).isNull();
        assertThat(parsed.availableOnly()).isTrue();
    }

    @Test
    void parsesShorthandKPriceAndSpiciness() {
        ParsedProductQuery parsed = parser.parse("Có món cơm cay từ 50k dưới 80k không?");

        assertThat(parsed.keyword()).isEqualTo("com");
        assertThat(parsed.minPrice()).isEqualTo(50_000L);
        assertThat(parsed.maxPrice()).isEqualTo(80_000L);
        assertThat(parsed.spicy()).isTrue();
    }
}
