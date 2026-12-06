package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_45_SDTest {

    // A simple dummy class with a non‑standard getter method.
    public static class Dummy {
        private final String hidden = "secret";

        // Non‑standard getter (does not follow getX / isX convention)
        public String customGet() {
            return hidden;
        }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Build the options and register the non‑standard getter.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.addNonStandardGetter(Dummy.class, "value", "customGet");

        // The method should return the same builder to allow chaining.
        assertSame("addNonStandardGetter should return the same builder instance", builder, returned);

        // Use reflection to locate the internal map that stores the non‑standard getters.
        // The exact field name is not part of the public API, so we search for a Map field
        // that contains an entry for Dummy.class after the call.
        Field mapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<?, ?> candidate = (Map<?, ?>) f.get(builder);
                if (candidate != null && candidate.containsKey(Dummy.class)) {
                    mapField = f;
                    break;
                }
            }
        }

        assertNotNull("WriteOptionsBuilder should contain a Map field holding non‑standard getters", mapField);

        // Retrieve the outer map (class -> inner map) and then the inner map (field name -> Accessor)
        Object outerMapObj = mapField.get(builder);
        assertTrue("The field should hold a Map instance", outerMapObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Object> outerMap = (Map<Object, Object>) outerMapObj;

        Object innerMapObj = outerMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy class should not be null", innerMapObj);
        assertTrue("Inner map should be a Map instance", innerMapObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<String, Object> innerMap = (Map<String, Object>) innerMapObj;

        // Verify that the inner map contains the registered field name.
        assertTrue("Inner map should contain the registered field name 'value'", innerMap.containsKey("value"));

        // Retrieve the Accessor object and invoke its getter via reflection.
        Object accessorObj = innerMap.get("value");
        assertNotNull("Accessor for field 'value' should not be null", accessorObj);

        // The Accessor interface defines a method `Object get(Object target)`.
        // Use reflection to call it, avoiding compile‑time coupling to the exact type.
        Method getMethod = accessorObj.getClass().getMethod("get", Object.class);
        Dummy dummy = new Dummy();
        Object result = getMethod.invoke(accessorObj, dummy);

        assertEquals("Accessor should invoke the custom getter and return the hidden value",
                "secret", result);
    }
}
