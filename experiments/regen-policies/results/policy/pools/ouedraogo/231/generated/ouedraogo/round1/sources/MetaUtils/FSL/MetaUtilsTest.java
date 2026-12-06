package com.cedarsoftware.io;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;


import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.MetaUtils.Dumpty;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ExceptionUtilities;
import com.cedarsoftware.util.WriteOptionsBuilder;
import com.cedarsoftware.util.WriteOptions;
import com.cedarsoftware.io.JsonIo;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;

public class MetaUtilsTest {

    /* --------------------------------------------------------------------
     * Helper classes for reflection tests
     * -------------------------------------------------------------------- */
    public static class SimpleBean {
        public String publicField;
        private int privateInt;

        public SimpleBean() {
            this.publicField = "initial";
            this.privateInt = 42;
        }
    }

    /* --------------------------------------------------------------------
     * Tests for getLogMessage (including truncation logic)
     * -------------------------------------------------------------------- */
    @Test
    public void testGetLogMessageSimpleArguments() {
        String result = MetaUtils.getLogMessage("doWork", new Object[]{1, "abc"});
        // Expected format: methodName(arg1  arg2 )
        assertTrue(result.startsWith("doWork("));
        assertTrue(result.endsWith(")"));
        // The JSON representation of 1 is "1" and of "abc" is "\"abc\""
        assertThat(result, containsString("1"));
        assertThat(result, containsString("\"abc\""));
    }

    @Test
    public void testGetLogMessageTruncation() {
        // Build a long string argument (over 50 chars)
        String longString = String.join("", Collections.nCopies(30, "x"));
        // Use a small max length to force truncation
        int maxLen = 15;
        String result = MetaUtils.getLogMessage("process", new Object[]{longString}, maxLen);

        // Compute the expected JSON string using the same options that MetaUtils uses
        WriteOptions options = new WriteOptionsBuilder().shortMetaKeys(true).showTypeInfoNever().build();
        String json = JsonIo.toJson(longString, options);
        String expectedTruncated = json.length() > maxLen ? json.substring(0, maxLen) + "..." : json;

        // Verify that the truncated version appears inside the result
        assertThat(result, startsWith("process("));
        assertThat(result, endsWith(")"));
        assertThat(result, containsString(expectedTruncated));
        // Ensure that the original (untruncated) JSON does NOT appear
        assertThat(result, not(containsString(json)));
    }

    /* --------------------------------------------------------------------
     * Tests for getValueWithDefaultForNull and getValueWithDefaultForMissing
     * -------------------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForNull_ValuePresent() {
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        String result = MetaUtils.getValueWithDefaultForNull(map, "key", "default");
        assertEquals("value", result);
    }

    @Test
    public void testGetValueWithDefaultForNull_ValueNull() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        String result = MetaUtils.getValueWithDefaultForNull(map, "key", "default");
        assertEquals("default", result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyMissing() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "b", 99);
        assertEquals(Integer.valueOf(99), result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "a", 99);
        assertEquals(Integer.valueOf(1), result);
    }

    /* --------------------------------------------------------------------
     * Tests for isLogicalPrimitive (deprecated legacy method)
     * -------------------------------------------------------------------- */
    @Test
    public void testIsLogicalPrimitive_PrimitiveTypes() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(boolean.class));
        assertTrue(MetaUtils.isLogicalPrimitive(double.class));
    }

    @Test
    public void testIsLogicalPrimitive_WrapperAndString() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Long.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Float.class));
    }

    @Test
    public void testIsLogicalPrimitive_DateAndEnumAndClass() {
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
    }

    @Test
    public void testIsLogicalPrimitive_NonLogical() {
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
    }

    /* --------------------------------------------------------------------
     * Tests for setFieldValue (including error handling)
     * -------------------------------------------------------------------- */
    @Test
    public void testSetFieldValue_SetsPublicField() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field field = SimpleBean.class.getField("publicField");
        MetaUtils.setFieldValue(field, bean, "changed");
        assertEquals("changed", bean.publicField);
    }

    @Test
    public void testSetFieldValue_NullInstanceThrows() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field field = SimpleBean.class.getField("publicField");
        try {
            MetaUtils.setFieldValue(field, null, "oops");
            fail("Expected IllegalStateException due to null instance");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Attempting to set field"));
            assertThat(e.getMessage(), containsString(field.getName()));
        }
    }

    /* --------------------------------------------------------------------
     * Tests for trySetAccessible (makes a private field accessible)
     * -------------------------------------------------------------------- */
    @Test
    public void testTrySetAccessible_MakesPrivateFieldWritable() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field privateField = SimpleBean.class.getDeclaredField("privateInt");
        // Ensure the field is not accessible before calling trySetAccessible
        assertFalse(privateField.isAccessible());

        // Invoke the deprecated utility method
        MetaUtils.trySetAccessible(privateField);

        // Now we should be able to set the value without IllegalAccessException
        privateField.set(bean, 123);
        // Verify the new value via reflection (since there is no getter)
        int updatedValue = (int) privateField.get(bean);
        assertEquals(123, updatedValue);
    }

    /* --------------------------------------------------------------------
     * Tests for deprecated delegating methods (sanity checks)
     * -------------------------------------------------------------------- */
    @Test
    public void testDeprecatedDelegates_DoNotThrow() {
        // These methods simply delegate to other utilities. We verify that
        // they return the same result as the underlying utility for a few
        // representative inputs.

        // length()
        assertEquals(0, MetaUtils.length(""));
        assertEquals(5, MetaUtils.length("hello"));
        assertEquals(0, MetaUtils.length(null));

        // trimLength()
        assertEquals(0, MetaUtils.trimLength(""));
        assertEquals(5, MetaUtils.trimLength(" hello "));
        assertEquals(0, MetaUtils.trimLength(null));

        // isPrimitive()
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(String.class));

        // getClassIfEnum()
        assertEquals(Dumpty.class, MetaUtils.getClassIfEnum(Dumpty.class));
        assertNull(MetaUtils.getClassIfEnum(String.class));
    }

    /* --------------------------------------------------------------------
     * Tests for loadResourceAsString & loadResourceAsBytes (delegates)
     * Note: these only verify that the call forwards to ClassUtilities.
     * The actual loading is not exercised here to keep the test self‑contained.
     * -------------------------------------------------------------------- */
    @Test
    public void testLoadResourceDelegates() {
        // The methods are thin wrappers; we just ensure they return what the
        // underlying ClassUtilities returns. The actual content depends on the
        // test resources placed on the classpath. For this unit test we call them
        // with a known non‑existent resource and verify the exception type.
        try {
            MetaUtils.loadResourceAsString("nonexistent.resource");
            fail("Expected IllegalArgumentException from underlying ClassUtilities");
        } catch (Exception ignored) {
            // Expected – the exact exception type is not part of MetaUtils contract.
        }

        try {
            MetaUtils.loadResourceAsBytes("nonexistent.resource");
            fail("Expected IllegalArgumentException from underlying ClassUtilities");
        } catch (Exception ignored) {
            // Expected
        }
    }
}
