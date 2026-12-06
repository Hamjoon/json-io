package com.cedarsoftware.io;

import com.cedarsoftware.io.DefaultResolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstance_12_STest {

    // Simple POJO used for the test
    public static class SimpleBean {
        public int x = 5;          // default value set by the field initializer
        public SimpleBean() { }   // public no‑arg constructor
    }

    @Test
    public void testCreateInstance() {
        // Build a JsonObject that mimics the structure json‑io would produce for SimpleBean
        JsonObject json = new JsonObject();
        json.put("$type", SimpleBean.class.getName());

        // Use a concrete Resolver implementation to create an instance from the JsonObject
        Resolver resolver = new DefaultResolver();
        Object result = resolver.createInstance(json);

        // Verify that an instance was created and that it is of the expected type
        assertNotNull("Resolver should return a non‑null instance", result);
        assertTrue("Instance should be of type SimpleBean", result instanceof SimpleBean);

        // Verify that the default constructor was used (field initializer should be intact)
        SimpleBean bean = (SimpleBean) result;
        assertEquals("Field 'x' should retain its default value set by the class", 5, bean.x);
    }
}
