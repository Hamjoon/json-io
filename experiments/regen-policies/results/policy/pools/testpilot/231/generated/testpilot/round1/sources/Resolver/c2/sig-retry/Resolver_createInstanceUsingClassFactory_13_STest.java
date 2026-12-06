package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstanceUsingClassFactory_13_STest {

    // Simple POJO used for the test
    public static class SimpleBean {
        public int value = 42;
        public SimpleBean() { /* default constructor */ }
    }

    @Test
    public void testCreateInstanceUsingClassFactory() throws Exception {
        // Arrange: create an empty JsonObject (no fields needed for this test)
        // JsonObject is a non‑static inner class of JsonReader, so we need an instance of JsonReader
        JsonReader reader = new JsonReader();
        JsonReader.JsonObject json = reader.new JsonObject();

        // Act: ask the Resolver to create an instance of SimpleBean using the class‑factory mechanism
        // createInstanceUsingClassFactory is an instance method, so we need a Resolver object
        Resolver resolver = new Resolver();
        Object result = resolver.createInstanceUsingClassFactory(SimpleBean.class, json);

        // Assert: the result should be a non‑null instance of SimpleBean
        assertNotNull("Resolver should not return null", result);
        assertTrue("Result should be an instance of SimpleBean", result instanceof SimpleBean);

        // Additional sanity check: the default field value should be intact
        SimpleBean bean = (SimpleBean) result;
        assertEquals("Default field value should be preserved", 42, bean.value);
    }
}
