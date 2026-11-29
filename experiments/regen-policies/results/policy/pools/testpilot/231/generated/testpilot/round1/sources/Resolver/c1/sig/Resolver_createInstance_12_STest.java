package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstance_12_STest {

    /** Simple POJO used for the test – must have a public no‑arg constructor. */
    public static class SimpleBean {
        public String value = "default";
    }

    @Test
    public void testCreateInstance() {
        // Arrange – build a JsonObject that mimics the JSON representation
        // produced by json‑io for an instance of SimpleBean.
        JsonObject json = new JsonObject();
        json.put("$type", SimpleBean.class.getName());

        // Act – ask the Resolver to create an instance from the JsonObject.
        Resolver resolver = new Resolver();
        Object result = resolver.createInstance(json);

        // Assert – the returned object must be a SimpleBean and not null.
        assertNotNull("Resolver returned null", result);
        assertTrue("Resolver did not create a SimpleBean", result instanceof SimpleBean);

        // Additional sanity check – the default field value should be present.
        SimpleBean bean = (SimpleBean) result;
        assertEquals("default", bean.value);
    }
}
