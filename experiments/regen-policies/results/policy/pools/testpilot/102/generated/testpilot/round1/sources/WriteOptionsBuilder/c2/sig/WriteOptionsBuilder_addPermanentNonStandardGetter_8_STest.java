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
 */
public class WriteOptionsBuilder_addPermanentNonStandardGetter_8_STest {

    // Simple bean used only for the test
    public static class TestBean {
        private String value;

        public String getValueCustom() {
            return value;
        }
    }

    @Test
    public void testAddPermanentNonStandardGetter() throws Exception {
        // Arrange – clear any previous state to make the test deterministic
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentNonStandardGetters");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> permanentMap = (Map<Class<?>, Map<String, String>>) mapField.get(null);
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
