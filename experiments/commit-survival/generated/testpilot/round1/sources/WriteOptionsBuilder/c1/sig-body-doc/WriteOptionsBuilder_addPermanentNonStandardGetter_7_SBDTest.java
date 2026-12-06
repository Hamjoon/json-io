package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonStandardGetter(Class, String, String)}.
 */
public class WriteOptionsBuilder_addPermanentNonStandardGetter_7_SBDTest {

    // A simple dummy class used only for the test.
    public static class Dummy {
        public String getFoo() { return "bar"; }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange: ensure the internal map is clean for the Dummy class
        Field baseField = WriteOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_GETTERS");
        baseField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> baseMap = (Map<Class<?>, Map<String, String>>) baseField.get(null);
        // Remove any previous entries for a clean start
        baseMap.remove(Dummy.class);

        // Act: add a non‑standard getter
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "foo", "getFoo");

        // Assert: the outer map now contains the Dummy class
        assertThat("BASE_NONSTANDARD_GETTERS should contain the Dummy class",
                baseMap, hasKey(Dummy.class));

        // Retrieve the inner map for Dummy
        Map<String, String> inner = baseMap.get(Dummy.class);
        assertNotNull("Inner map for Dummy should not be null", inner);

        // Verify the field‑to‑method mapping
        assertThat("Inner map should contain the field 'foo' mapped to 'getFoo'",
                inner, allOf(hasKey("foo"), hasEntry("foo", "getFoo")));

        // Cleanup: remove the test entry to avoid side‑effects on other tests
        baseMap.remove(Dummy.class);
    }
}
