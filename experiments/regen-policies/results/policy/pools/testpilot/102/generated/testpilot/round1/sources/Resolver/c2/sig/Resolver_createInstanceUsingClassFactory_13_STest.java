package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_createInstanceUsingClassFactory_13_STest {

    // Simple class with a public no‑arg constructor
    public static class SimpleClass {
        public int value;
        public SimpleClass() { }
    }

    // Class that provides a static factory method taking a JsonObject
    public static class FactoryClass {
        public int value;
        private FactoryClass(int v) { this.value = v; }

        // The json‑io library looks for a static method named "create"
        // that accepts a JsonObject and returns an instance.
        public static FactoryClass create(JsonObject obj) {
            // JsonObject stores values as Objects; we expect an Integer here.
            Object raw = obj.get("value");
            int v = (raw instanceof Number) ? ((Number) raw).intValue() : 0;
            return new FactoryClass(v);
        }
    }

    @Test
    public void testCreateInstanceUsingClassFactory() {
        Resolver resolver = new Resolver();

        // Prepare a JsonObject with a single field "value" = 42
        JsonObject json = new JsonObject();
        json.put("value", 42);

        // 1. Verify that a class without a factory method is instantiated via its default constructor
        Object simpleInstance = resolver.createInstanceUsingClassFactory(SimpleClass.class, json);
        assertNotNull("Resolver should create an instance of SimpleClass", simpleInstance);
        assertTrue("Instance should be of type SimpleClass", simpleInstance instanceof SimpleClass);
        // The field is not populated by the factory method; it should retain its default value (0)
        assertEquals("Default field value should be 0", 0, ((SimpleClass) simpleInstance).value);

        // 2. Verify that a class with a static factory method is instantiated via that method
        Object factoryInstance = resolver.createInstanceUsingClassFactory(FactoryClass.class, json);
        assertNotNull("Resolver should create an instance of FactoryClass", factoryInstance);
        assertTrue("Instance should be of type FactoryClass", factoryInstance instanceof FactoryClass);
        // The factory method should have set the field to the value from the JsonObject
        assertEquals("Factory method should initialise value to 42", 42, ((FactoryClass) factoryInstance).value);
    }
}
