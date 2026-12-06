package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnumClassFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class EnumClassFactory_newInstance_1_STest {

    // Simple enum used for testing – must be public (or at least package‑private) and static
    // so that EnumClassFactory can locate it via reflection.
    public static enum Color {
        RED, GREEN, BLUE
    }

    @Test
    public void testNewInstance() {
        EnumClassFactory factory = new EnumClassFactory();

        // ---------- successful creation ----------
        JsonObject goodObj = new JsonObject();
        // Json-io stores the enum constant name under the "$value" key
        goodObj.put("$value", "GREEN");

        Object result = factory.newInstance(Color.class, goodObj, (Resolver) null);
        assertTrue("Result should be an instance of Color", result instanceof Color);
        assertEquals("Enum constant should be GREEN", Color.GREEN, result);

        // ---------- failure when value is missing ----------
        JsonObject missingValueObj = new JsonObject(); // no "$value" entry
        try {
            factory.newInstance(Color.class, missingValueObj, (Resolver) null);
            fail("Expected JsonIoException due to missing $value");
        } catch (JsonIoException e) {
            // Expected path – verify the message mentions $value
            assertThat(e.getMessage(), Matchers.containsString("$value"));
        }

        // ---------- failure when value does not match any constant ----------
        JsonObject badValueObj = new JsonObject();
        badValueObj.put("$value", "PURPLE"); // not a valid constant
        try {
            factory.newInstance(Color.class, badValueObj, (Resolver) null);
            fail("Expected JsonIoException due to invalid enum constant");
        } catch (JsonIoException e) {
            // Expected path – verify the message mentions the invalid constant
            assertThat(e.getMessage(), Matchers.containsString("PURPLE"));
        }
    }
}
