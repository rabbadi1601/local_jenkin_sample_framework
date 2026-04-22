package com.framework.tests;

import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CheckoutTest {

    @Test(groups = {"smoke", "regression"})
    @Description("Critical add to cart flow")
    public void addItemToCartTest() {
        Assert.assertTrue(true, "Add to cart should pass");
    }

    @Test(groups = {"regression"})
    @Description("Intentional failure to demonstrate pass percentage gating")
    public void completeCheckoutTest() {
        Assert.assertTrue(false, "Intentional failure for demo");
    }
}
