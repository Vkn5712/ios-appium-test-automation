package com.vknair.ios.tests;

import com.vknair.ios.screens.BagScreen;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class BagTests extends BaseTest {

    @Test(description = "Line totals, subtotal, 8% tax and total are correct")
    public void bagTotalsAreCorrect() {
        BagScreen bag = catalog().add("lamp").add("mug").add("mug").add("mug").openBag();

        assertThat(bag.quantity("mug")).isEqualTo(3);
        assertThat(bag.lineTotal("lamp")).isEqualByComparingTo("45.00");
        assertThat(bag.lineTotal("mug")).isEqualByComparingTo("42.75");
        assertThat(bag.subtotal()).isEqualByComparingTo("87.75");
        assertThat(bag.tax()).isEqualByComparingTo("7.02");
        assertThat(bag.total()).isEqualByComparingTo("94.77");
    }

    @Test(description = "Changing quantities in the bag recalculates every total")
    public void changingQuantitiesRecalculatesTotals() {
        BagScreen bag = catalog().add("lamp").add("mug").add("mug").add("mug").openBag();

        bag.increase("lamp").decrease("mug");

        assertThat(bag.quantity("lamp")).isEqualTo(2);
        assertThat(bag.quantity("mug")).isEqualTo(2);
        assertThat(bag.subtotal()).isEqualByComparingTo("118.50");
        assertThat(bag.tax()).isEqualByComparingTo("9.48");
        assertThat(bag.total()).isEqualByComparingTo("127.98");
        assertThat(bag.back().bagCount()).as("bag count on the catalogue").isEqualTo(4);
    }

    @Test(description = "Removing the last item empties the bag and blocks checkout")
    public void emptyBagCannotCheckOut() {
        BagScreen bag = catalog().add("charger").openBag();
        assertThat(bag.canCheckOut()).isTrue();

        bag.remove("charger");

        assertThat(bag.isEmpty()).isTrue();
        assertThat(bag.canCheckOut()).isFalse();
    }

    @Test(description = "Taking the quantity to zero removes the line")
    public void decreasingToZeroRemovesLine() {
        BagScreen bag = catalog().add("speaker").add("case").openBag();

        bag.decrease("speaker");

        assertThat(bag.isEmpty()).isFalse();
        assertThat(bag.subtotal()).isEqualByComparingTo("39.99");
        assertThat(bag.back().bagCount()).as("bag count on the catalogue").isEqualTo(1);
    }
}
