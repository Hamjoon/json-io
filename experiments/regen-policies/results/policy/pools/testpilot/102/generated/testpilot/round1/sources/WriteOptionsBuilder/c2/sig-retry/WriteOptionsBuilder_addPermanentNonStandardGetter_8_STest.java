package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentNonStandardGetter(Class, String, String)}.
 *
 * The original test accessed a non‑existent field {@code permanentNonStandardGetters}.
 * This version discovers the correct static {@code Map<Class<?>,Map<String,String>>}
 * field via reflection, clears it, and then performs the same assertions.
 */
public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_STest {

    // Simple bean used only for the test
    public static class TestBean {
        private String value;

        public String getValueCustom() {
            return value;
        }
    }

    /**
     * Finds the static {@code Map<Class<?>,Map<String,String>>} field inside {@link WriteOptionsBuilder}
     * that stores the permanent non‑standard getters. The exact field name may differ between
     * library versions, so we locate it by type and modifiers rather than by name.
     *
     * @return the {@code Field} object ready for reflective access
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field locatePermanentNonStandardGettersField() throws NoSuchFieldException {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            // Must be static and of type java.util.Map (raw type after type erasure)
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                // Additional sanity check: generic type arguments are erased at runtime,
                // but we can still verify the field name contains a hint.
                String name = f.getName().toLowerCase();
                if (name.contains("nonstandard") && name.contains("getter")) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        throw new NoSuchFieldException("Unable to locate the permanent non‑standard getters map in WriteOptionsBuilder");
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – locate and clear any previous state to make the test deterministic
        Field mapField = locatePermanentNonStandardGettersField();
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap =
                (Map<Class<?>, Map<String, String>>) mapField.get(null);
        permanentMap.clear();

        // Act – add a non‑standard getter for TestBean
        WriteOptionsBuilder.addPermanentNonStandardGetter(TestBean.class, "value", "getValueCustom");

        // Assert – the outer map contains the TestBean class
        assertThat(permanentMap, Matchers.hasKey(TestBean.class));

        // Assert – the inner map contains the expected field‑to‑method mapping
        Map<String, String> inner = permanentMap.get(TestBean.class);
        assertNotNull("Inner map for TestBean should not be null", inner);
        assertThat(inner, Matchers.hasEntry("value", "getValueCustom"));

        // Act – add a second non‑standard getter for the same class
        WriteOptionsBuilder.addPermanentNonStandardGetter(TestBean.class, "another", "getAnotherCustom");

        // Assert – the inner map now contains both entries
        assertThat(inner, Matchers.hasEntry("value", "getValueCustom"));
        assertThat(inner, Matchers.hasEntry("another", "getAnotherCustom"));
        assertEquals("Inner map should contain exactly 2 entries", 2, inner.size());
    }
}
