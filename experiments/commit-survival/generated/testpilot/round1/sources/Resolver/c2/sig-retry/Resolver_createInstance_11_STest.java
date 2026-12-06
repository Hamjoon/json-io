package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ResolverImpl;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstance_11_STest {

    // Simple POJO used for the test
    public static class SimpleBean {
        public int value = 42;
        public SimpleBean() { }
    }

    @Test
    public void testCreateInstance() {
        // Arrange: build a JsonObject that represents a SimpleBean instance
        JsonObject json = new JsonObject();
        // Use the constant that actually exists in the library for the type field
        json.put(JsonWriter.TYPE, SimpleBean.class.getName()); // "$type" entry

        // Act: ask the concrete Resolver implementation to create an instance from the JsonObject
        Resolver resolver = new ResolverImpl();
        Object result = resolver.createInstance(json);

        // Assert: the result should be a non‑null instance of SimpleBean
        assertNotNull("Resolver returned null", result);
        assertTrue("Resolver did not create a SimpleBean", result instanceof SimpleBean);

        // Additional sanity check: the default field value should be as defined
        SimpleBean bean = (SimpleBean) result;
        assertEquals("Default field value not as expected", 42, bean.value);
    }
}
