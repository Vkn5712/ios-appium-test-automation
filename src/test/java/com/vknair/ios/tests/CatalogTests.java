package com.vknair.ios.tests;

import com.vknair.ios.screens.CatalogScreen;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

public class CatalogTests extends BaseTest {

    private static final Map<String, String> PRICES = Map.of(
            "earbuds", "129.00", "speaker", "79.50", "headphones", "199.99", "lamp", "45.00",
            "mug", "14.25", "tote", "24.00", "case", "39.99", "charger", "29.95");

    @Test(description = "The catalogue lists every product at its price")
    public void catalogueListsAllProductsWithPrices() {
        CatalogScreen catalog = catalog();

        assertThat(catalog.productIds()).containsExactlyInAnyOrderElementsOf(PRICES.keySet());
        PRICES.forEach((id, price) ->
                assertThat(catalog.productPrice(id)).as(id).isEqualByComparingTo(price));
    }

    @DataProvider
    public Object[][] categories() {
        return new Object[][]{
                {"Audio", List.of("earbuds", "speaker", "headphones")},
                {"Home", List.of("lamp", "mug")},
                {"Accessories", List.of("tote", "case", "charger")},
        };
    }

    @Test(dataProvider = "categories", description = "Each category filter shows only that category")
    public void categoryFilterShowsOnlyThatCategory(String category, List<String> expected) {
        CatalogScreen catalog = catalog().filterBy(category);

        assertThat(catalog.productIds()).containsExactlyElementsOf(expected);
    }

    @Test(description = "Search narrows the list, ignoring case")
    public void searchNarrowsList() {
        CatalogScreen catalog = catalog().search("MUG");

        assertThat(catalog.productIds()).containsExactly("mug");
        assertThat(catalog.productName("mug")).isEqualTo("Ceramic Mug");
    }

    @Test(description = "A search with no match says so")
    public void searchWithNoMatchSaysSo() {
        CatalogScreen catalog = catalog().search("telescope");

        assertThat(catalog.productIds()).isEmpty();
        assertThat(catalog.showsNoResults()).isTrue();
    }

    @Test(description = "Adding from the list updates the bag count")
    public void addingFromListUpdatesBagCount() {
        CatalogScreen catalog = catalog().add("lamp").add("mug").add("mug");

        assertThat(catalog.bagCount()).isEqualTo(3);
    }

    @Test(description = "Search and filter combine")
    public void searchAndFilterCombine() {
        CatalogScreen catalog = catalog().filterBy("Accessories").search("case");

        assertThat(catalog.productIds()).containsExactly("case");
        assertThat(catalog.productPrice("case")).isEqualByComparingTo(new BigDecimal("39.99"));
    }
}
