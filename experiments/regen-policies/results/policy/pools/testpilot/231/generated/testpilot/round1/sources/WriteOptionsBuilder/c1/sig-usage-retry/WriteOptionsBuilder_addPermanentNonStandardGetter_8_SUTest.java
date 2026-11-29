package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SUTest {

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1. Obtain the private static map that stores the permanent getters.
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, Accessor>> permanentMap =
                (Map<Class<?>, Map<String, Accessor>>) mapField.get(null);

        // Ensure a clean state for the class we are about to test.
        permanentMap.remove(Instant.class);

        // -----------------------------------------------------------------
        // 2. Register a non‑standard getter for Instant: field "second"
        //    should be obtained via the method "getEpochSecond".
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(
                Instant.class,
                "second",
                "getEpochSecond"
        );

        // -----------------------------------------------------------------
        // 3. Verify that the internal map now contains an entry for the class
        //    and field name we added.
        // -----------------------------------------------------------------
        Map<String, Accessor> instantGetters = permanentMap.get(Instant.class);
        assertNotNull("The map for Instant should have been created", instantGetters);
        Accessor accessor = instantGetters.get("second");
        assertNotNull("Accessor for field 'second' should be present", accessor);

        // -----------------------------------------------------------------
        // 4. Use the accessor to read the value from an Instant instance and
        //    confirm it matches the expected epoch‑second.
        // -----------------------------------------------------------------
        Instant sample = Instant.ofEpochSecond(1_234_567L);

        // The Accessor class does not expose a compile‑time `get(Object)` method
        // in a way that the compiler can see, so we invoke it via reflection.
        Method getMethod = accessor.getClass().getMethod("get", Object.class);
        Object value = getMethod.invoke(accessor, sample);

        assertEquals("Accessor should return the epoch second", 1_234_567L, value);

        // -----------------------------------------------------------------
        // 5. Clean up – remove the entry so other tests are not affected.
        // -----------------------------------------------------------------
        permanentMap.remove(Instant.class);
    }
}
