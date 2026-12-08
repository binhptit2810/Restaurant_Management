package vn.restauranthub.modules.menu;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;
import vn.restauranthub.modules.menu.domain.MenuCategoryEntity;
import vn.restauranthub.modules.menu.domain.MenuItemEntity;
import vn.restauranthub.modules.menu.repository.MenuCategoryRepository;
import vn.restauranthub.modules.menu.repository.MenuItemRepository;
import vn.restauranthub.support.AbstractIntegrationTest;

class MenuSliceIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MenuCategoryRepository categoryRepository;

    @Autowired
    private MenuItemRepository itemRepository;

    private MenuCategoryEntity chickenCategory;
    private MenuCategoryEntity drinkCategory;

    @BeforeEach
    void setUpMenuData() {
        itemRepository.deleteAll();
        categoryRepository.deleteAll();

        chickenCategory = new MenuCategoryEntity();
        chickenCategory.setName("Gà");
        chickenCategory.setSlug("ga");
        chickenCategory.setDisplayOrder(1);
        chickenCategory = categoryRepository.save(chickenCategory);

        drinkCategory = new MenuCategoryEntity();
        drinkCategory.setName("Đồ uống");
        drinkCategory.setSlug("do-uong");
        drinkCategory.setDisplayOrder(2);
        drinkCategory = categoryRepository.save(drinkCategory);

        saveItem(chickenCategory, "Gà rán giòn cay", "ga-ran-gion-cay", 65000, true);
        saveItem(chickenCategory, "Gà nướng mật ong", "ga-nuong-mat-ong", 95000, true);
        saveItem(chickenCategory, "Gà hấp hết hàng", "ga-hap-het-hang", 120000, false);
        saveItem(drinkCategory, "Trà đào cam sả", "tra-dao-cam-sa", 35000, true);
    }

    @Test
    void listsCategoriesAndFiltersMenuItemsByPriceCategoryAvailabilitySearchAndPagination() throws Exception {
        mockMvc.perform(get("/api/menu-categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].slug").value("ga"))
                .andExpect(jsonPath("$[1].slug").value("do-uong"));

        // Accent-insensitive Vietnamese search: "ga" must match "Gà ..."
        mockMvc.perform(get("/api/menu-items").param("q", "ga").param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].name", hasItem("Gà rán giòn cay")))
                .andExpect(jsonPath("$.content[*].name", hasItem("Gà nướng mật ong")));

        // Filter by category and price range
        mockMvc.perform(get("/api/menu-items")
                        .param("categoryId", String.valueOf(chickenCategory.getId()))
                        .param("minPrice", "60000")
                        .param("maxPrice", "100000")
                        .param("available", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.content[*].price", everyItem(greaterThanOrEqualTo(60000))))
                .andExpect(jsonPath("$.content[*].price", everyItem(lessThanOrEqualTo(100000))));

        // Pagination and ascending price sort
        mockMvc.perform(get("/api/menu-items")
                        .param("available", "true")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "price,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].price").value(35000))
                .andExpect(jsonPath("$.content[1].price").value(65000));
    }

    private void saveItem(MenuCategoryEntity category, String name, String slug, long price, boolean available) {
        MenuItemEntity item = new MenuItemEntity();
        item.setCategory(category);
        item.setName(name);
        item.setSlug(slug);
        item.setPrice(price);
        item.setAvailable(available);
        item.setActive(true);
        itemRepository.save(item);
    }
}
