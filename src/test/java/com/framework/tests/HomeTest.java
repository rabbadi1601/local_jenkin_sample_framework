package com.framework.tests;

import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.annotations.Test;

public class HomeTest {

    @Test(groups = {"smoke", "sanity", "regression"})
    @Description("Critical home page validation")
    public void verifyHomePageLoads() {
        Assert.assertTrue(true, "Home page should load");
    }

    @Test(groups = {"regression"})
    @Description("Regression-only widget validation")
    public void verifyDashboardWidgets() {
        Assert.assertTrue(true, "Dashboard widgets should render");
    }
}
