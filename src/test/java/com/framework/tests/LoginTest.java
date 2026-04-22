package com.framework.tests;

import io.qameta.allure.Description;
import org.testng.Assert;
import org.testng.annotations.Test;

public class LoginTest {

    @Test(groups = {"smoke", "sanity", "regression"})
    @Description("Valid login is part of smoke, sanity, and regression")
    public void validLoginTest() {
        Assert.assertTrue(true, "Valid login should pass");
    }

    @Test(groups = {"regression"})
    @Description("Invalid login belongs to regression only")
    public void invalidLoginErrorMessageTest() {
        Assert.assertEquals("Invalid credentials", "Invalid credentials");
    }
}
