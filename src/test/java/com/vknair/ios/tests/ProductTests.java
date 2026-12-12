package com.vknair.ios.tests;

import com.vknair.ios.screens.CatalogScreen;
import com.vknair.ios.screens.ProductScreen;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class ProductTests extends BaseTest {

    @Test(description = "The product page shows the same name and price as the list")
    public void productPageMatchesListing() {
        CatalogScreen catalog = catalog();
        String name = catalog.productName("headphones");
        var price = catalog.productPrice("headphones");

        ProductScreen product = catalog.open("headphones");

        assertThat(product.name()).isEqualTo(name);
        assertThat(product.price()).isEqualByComparingTo(price);
    }

    @Test(description = "Quantity never goes below 1, and the chosen quantity is added to the bag")
    public void quantityControlsAddChosenAmount() {
        ProductScreen product = catalog().open("tote");

        product.decrease(1);
        assertThat(product.quantity()).as("cannot go below 1").isEqualTo(1);

        product.increase(2).addToBag();
        assertThat(product.quantity()).isEqualTo(3);
        assertThat(product.bagCount()).isEqualTo(3);
        assertThat(product.back().bagCount()).as("count is kept on the way back").isEqualTo(3);
    }
}
