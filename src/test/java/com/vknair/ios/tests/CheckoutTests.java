package com.vknair.ios.tests;

import com.vknair.ios.screens.BagScreen;
import com.vknair.ios.screens.CatalogScreen;
import com.vknair.ios.screens.CheckoutScreen;
import com.vknair.ios.screens.ConfirmationScreen;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

public class CheckoutTests extends BaseTest {

    @Test(description = "A valid order is confirmed with an order number and the bag total, then the bag is emptied")
    public void validOrderIsConfirmed() {
        BagScreen bag = catalog().add("speaker").add("charger").openBag();
        BigDecimal bagTotal = bag.total();

        CheckoutScreen checkout = bag.checkOut();
        assertThat(checkout.total()).isEqualByComparingTo(bagTotal);

        ConfirmationScreen confirmation = checkout.fill("Asha Menon", "asha@example.com", "560001").placeOrder();

        assertThat(confirmation.title()).isEqualTo("Order placed");
        assertThat(confirmation.orderNumber()).matches("PS-\\d{6}");
        assertThat(confirmation.total()).isEqualByComparingTo("118.21");

        CatalogScreen catalog = confirmation.continueShopping();
        assertThat(catalog.bagCount()).isZero();
    }

    @DataProvider
    public Object[][] invalidForms() {
        return new Object[][]{
                {"missing name", "", "asha@example.com", "560001", "Enter your full name."},
                {"email without @", "Asha Menon", "asha.example.com", "560001", "Enter a valid email address."},
                {"email without domain", "Asha Menon", "asha@example", "560001", "Enter a valid email address."},
                {"letters in postal code", "Asha Menon", "asha@example.com", "56A001", "Enter a valid postal code."},
                {"short postal code", "Asha Menon", "asha@example.com", "1234", "Enter a valid postal code."},
        };
    }

    @Test(dataProvider = "invalidForms", description = "Checkout explains what is wrong and places no order")
    public void invalidFormIsRefused(String scenario, String name, String email, String postalCode, String expected) {
        CheckoutScreen checkout = catalog().add("mug").openBag().checkOut().fill(name, email, postalCode);

        assertThat(checkout.placeOrderExpectingError()).as(scenario).isEqualTo(expected);
        assertThat(checkout.total()).as("bag is kept: one mug plus tax").isEqualByComparingTo("15.39");
    }
}
