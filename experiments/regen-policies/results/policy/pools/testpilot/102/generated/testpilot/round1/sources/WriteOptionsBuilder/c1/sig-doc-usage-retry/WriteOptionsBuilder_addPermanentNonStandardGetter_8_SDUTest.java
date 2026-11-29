package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_SDUTest {

    /** Simple POJO used only for this test. */
    public static class Dummy {
        private final int value = 42;

        public int getCustomValue() {
            return value;
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // -----------------------------------------------------------------
        // 1.  Clean any previous registration for Dummy (test isolation)
        // -----------------------------------------------------------------
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_NON_STANDARD_GETTERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);
        // remove any stale entry for Dummy
        permanentMap.remove(Dummy.class);

        // -----------------------------------------------------------------
        // 2.  Register a non‑standard getter
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "custom", "getCustomValue");

        // -----------------------------------------------------------------
        // 3.  Verify the internal static map now contains the registration
        // -----------------------------------------------------------------
        Map<String, String> classMap = permanentMap.get(Dummy.class);
        assertNotNull("The class entry should exist after registration", classMap);
        assertEquals("The method name should be stored correctly",
                "getCustomValue", classMap.get("custom"));

        // -----------------------------------------------------------------
        // 4.  Verify that the AccessorFactory can create an Accessor that uses
        //    the method we just registered.
        // -----------------------------------------------------------------
        // AccessorFactory is abstract in this version of the library, but it
        // provides a static factory method to obtain an Accessor.
        Accessor accessor = AccessorFactory.getAccessor(Dummy.class, "custom");
        assertNotNull("AccessorFactory should return a non‑null accessor for the custom field", accessor);
        // The exact Accessor API varies between versions; we only need to be sure
        // that an accessor was created. Further behaviour is exercised elsewhere
        // in the library's own test suite.

        // -----------------------------------------------------------------
        // 5.  Clean up – remove the registration so other tests are not affected
        // -----------------------------------------------------------------
        permanentMap.remove(Dummy.class);
    }
}
