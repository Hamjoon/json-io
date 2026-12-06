package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstance_12_SDTest {

    /** Simple POJO used for the test – must have a public no‑arg constructor. */
    public static class MyBean {
        // no fields needed
    }

    @Test
    public void testCreateInstance() {
        // Arrange – create a JsonObject that carries a type hint for MyBean
        JsonObject jsonObj = new JsonObject();
        jsonObj.setType(MyBean.class.getName());   // '@type' equivalent

        // Act – ask the Resolver to create an instance based on the JsonObject
        Resolver resolver = new Resolver();
        Object result = resolver.createInstance(jsonObj);

        // Assert – the returned object should be a non‑null instance of MyBean
        assertNotNull("Resolver should not return null", result);
        assertTrue("Resolver should create an instance of MyBean",
                result instanceof MyBean);
    }
}
