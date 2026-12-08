package vn.restauranthub.modules.chatbot.intent;

public interface ProductSearchParser {

    ParsedProductQuery parse(String naturalLanguageQuery);

    record ParsedProductQuery(
            String keyword,
            Long minPrice,
            Long maxPrice,
            Boolean spicy,
            Boolean availableOnly
    ) {
    }
}
