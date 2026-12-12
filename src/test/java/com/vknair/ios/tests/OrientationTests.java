package com.vknair.ios.tests;

import com.vknair.ios.screens.BagScreen;
import com.vknair.ios.screens.CatalogScreen;
import com.vknair.ios.support.Driver;
import org.openqa.selenium.ScreenOrientation;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

public class OrientationTests extends BaseTest {

    @Test(description = "The shop works in landscape, and the bag survives rotation")
    public void shopWorksInLandscape() {
        CatalogScreen catalog = catalog().add("lamp");

        Driver.get().rotate(ScreenOrientation.LANDSCAPE);

        assertThat(catalog.searchFieldShown()).isTrue();
        assertThat(catalog.bagCount()).as("bag kept after rotating").isEqualTo(1);

        BagScreen bag = catalog.add("mug").openBag();
        assertThat(bag.total()).isEqualByComparingTo("63.99"); // 45.00 + 14.25 + 8% tax 4.74
    }
}
