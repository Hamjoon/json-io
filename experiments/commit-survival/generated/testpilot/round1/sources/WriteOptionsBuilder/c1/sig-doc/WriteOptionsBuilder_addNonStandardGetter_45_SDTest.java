package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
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

        // Verify that the map entry for Dummy.class contains the expected field name.
        @SuppressWarnings("unchecked")
        Map<String, Accessor> innerMap = (Map<String, Accessor>) mapField.get(builder).get(Dummy.class);
        assertNotNull("Inner map for Dummy class should not be null", innerMap);
        assertTrue("Inner map should contain the registered field name 'value'", innerMap.containsKey("value"));

        // Verify that the Accessor stored refers to the correct method name.
        Accessor accessor = innerMap.get("value");
        assertNotNull("Accessor for field 'value' should not be null", accessor);
        // The Accessor interface does not expose the method name directly, but we can
        // invoke it on a Dummy instance and check the returned value.
        Dummy dummy = new Dummy();
        Object result = accessor.get(dummy);
        assertEquals("Accessor should invoke the custom getter and return the hidden value",
                "secret", result);
    }
}
