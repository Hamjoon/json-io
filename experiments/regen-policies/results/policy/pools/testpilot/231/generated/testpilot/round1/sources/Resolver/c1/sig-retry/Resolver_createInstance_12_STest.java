package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Test that {@link Resolver#createInstance(java.util.Map)} correctly creates a new instance
 * of a simple POJO when supplied with a map that mimics the JSON representation produced
 * by json‑io.
 */
public class Resolver_createInstance_12_STest {

    /** Simple POJO used for the test – must have a public no‑arg constructor. */
    public static class SimpleBean {
        public String value = "default";
    }

    @Test
    public void testCreateInstance() {
        // Arrange – build a map that mimics the JSON representation
        // produced by json‑io for an instance of SimpleBean.
        Map<String, Object> json = new HashMap<>();
        json.put("$type", SimpleBean.class.getName());

        // Act – ask the Resolver to create an instance from the map.
        // Resolver.createInstance is a static utility method; no need to instantiate Resolver.
        Object result = Resolver.createInstance(json);

        // Assert – the returned object must be a SimpleBean and not null.
        assertNotNull("Resolver returned null", result);
        assertTrue("Resolver did not create a SimpleBean", result instanceof SimpleBean);

        // Additional sanity check – the default field value should be present.
        SimpleBean bean = (SimpleBean) result;
        assertEquals("default", bean.value);
    }
}
