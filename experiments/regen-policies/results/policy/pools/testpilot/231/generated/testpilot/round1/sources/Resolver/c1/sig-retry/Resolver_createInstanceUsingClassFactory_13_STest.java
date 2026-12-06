package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstanceUsingClassFactory_13_STest {

    /**
     * Simple POJO that is instantiated via a static factory method.
     * The factory method receives a JsonObject and populates the instance.
     */
    public static class FactoryBean {
        private int value;

        private FactoryBean() { }

        public static FactoryBean create(JsonObject json) {
            FactoryBean bean = new FactoryBean();
            // JsonObject is a Map‑like structure; retrieve the raw value and coerce to int
            Object raw = json.get("value");
            bean.value = raw instanceof Number ? ((Number) raw).intValue() : 0;
            return bean;
        }

        public int getValue() {
            return value;
        }
    }

    @Test
    public void testCreateInstanceUsingClassFactory() {
        // Build a JsonObject that matches the factory method's expectations.
        // JsonReader.read returns a generic Object; we know the JSON represents a map,
        // so we cast it to JsonObject (the concrete map implementation used by json‑io).
        JsonObject json = (JsonObject) JsonReader.read("{\"value\":42}");

        // Resolver is abstract; instantiate an anonymous concrete subclass.
        Resolver resolver = new Resolver() { };

        // Resolve an instance using the class‑factory mechanism.
        Object result = resolver.createInstanceUsingClassFactory(FactoryBean.class, json);

        // Verify that the returned object is of the expected type and correctly populated.
        assertNotNull("Resolver should return a non‑null instance", result);
        assertTrue("Result should be an instance of FactoryBean", result instanceof FactoryBean);
        FactoryBean bean = (FactoryBean) result;
        assertEquals("FactoryBean should have its value set from the JsonObject", 42, bean.getValue());
    }
}
