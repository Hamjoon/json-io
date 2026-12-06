package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.MetaUtils.Dumpty;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtilsTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for getLogMessage / internal truncation logic                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetLogMessageSimple() {
        String result = MetaUtils.getLogMessage("myMethod", new Object[]{1, "abc"});
        // Should contain method name and opening parenthesis
        assertTrue(result.startsWith("myMethod("));
        // Should end with a closing parenthesis
        assertTrue(result.endsWith(")"));
        // Arguments should appear (JSON representation) separated by two spaces
        // For simple values JsonIo produces: 1  "abc"
        assertTrue(result.contains("1"));
        assertTrue(result.contains("\"abc\""));
    }

    @Test
    public void testGetLogMessageTruncatesLongArgument() {
        // Create a long string that will be longer than the limit (64 chars)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            sb.append('x');
        }
        String longString = sb.toString();

        // Use a small limit to force truncation
        String result = MetaUtils.getLogMessage("bigMethod", new Object[]{longString}, 10);

        // Result must end with "...)" because truncation adds "..."
        assertTrue(result.endsWith("...)"));
        // The JSON representation includes surrounding quotes, so we should see at least one quote before the ellipsis
        assertTrue(result.contains("\""));
        // Ensure the method name is present
        assertTrue(result.startsWith("bigMethod("));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getValueWithDefaultForNull                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValueWithDefaultForNull_ValuePresent() {
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        String result = MetaUtils.getValueWithDefaultForNull(map, "key", "default");
        assertEquals("value", result);
    }

    @Test
    public void testGetValueWithDefaultForNull_ValueNullUsesDefault() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        String result = MetaUtils.getValueWithDefaultForNull(map, "key", "default");
        assertEquals("default", result);
    }

    @Test
    public void testGetValueWithDefaultForNull_KeyMissingUsesDefault() {
        Map<String, String> map = new HashMap<>();
        String result = MetaUtils.getValueWithDefaultForNull(map, "missing", "default");
        assertEquals("default", result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getValueWithDefaultForMissing                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresent() {
        Map<String, Integer> map = Collections.singletonMap("a", 10);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "a", 99);
        assertEquals(Integer.valueOf(10), result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyMissingUsesDefault() {
        Map<String, Integer> map = Collections.emptyMap();
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "b", 99);
        assertEquals(Integer.valueOf(99), result);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for setFieldValue                                               */
    /* --------------------------------------------------------------------- */

    public static class SimpleBean {
        public String publicField;
        private int privateField;

        public int getPrivateField() {
            return privateField;
        }
    }

    @Test
    public void testSetFieldValue_PublicField() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field field = SimpleBean.class.getField("publicField");
        MetaUtils.setFieldValue(field, bean, "hello");
        assertEquals("hello", bean.publicField);
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFieldValue_NullInstanceThrows() throws Exception {
        Field field = SimpleBean.class.getField("publicField");
        MetaUtils.setFieldValue(field, null, "oops");
    }

    @Test
    public void testSetFieldValue_PrivateFieldIllegalAccess() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field privateField = SimpleBean.class.getDeclaredField("privateField");
        try {
            MetaUtils.setFieldValue(privateField, bean, 42);
            fail("Expected IllegalStateException because field is not accessible");
        } catch (IllegalStateException e) {
            // Verify that the cause is an IllegalAccessException
            assertTrue(e.getCause() instanceof IllegalAccessException);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for isLogicalPrimitive                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsLogicalPrimitive_PrimitiveTypes() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(double.class));
    }

    @Test
    public void testIsLogicalPrimitive_WellKnownObjects() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Long.class));
        assertTrue(MetaUtils.isLogicalPrimitive(java.util.Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
    }

    @Test
    public void testIsLogicalPrimitive_EnumAndOther() {
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for loadMapDefinition (error path)                              */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testLoadMapDefinition_NonExistingResource() {
        // The resource name is deliberately bogus; the method must throw IllegalArgumentException
        MetaUtils.loadMapDefinition("nonexistent_resource_file.map");
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for loadSetDefinition (error path)                              */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testLoadSetDefinition_NonExistingResource() {
        MetaUtils.loadSetDefinition("nonexistent_resource_file.set");
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for deprecated delegating methods (basic sanity checks)         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDeprecatedLengthDelegates() {
        // StringUtilities.length returns 0 for null and the length for non‑null strings.
        // We verify that the deprecated method mirrors that behaviour.
        assertEquals(0, MetaUtils.length(null));
        assertEquals(5, MetaUtils.length("hello"));
    }

    @Test
    public void testDeprecatedTrimLengthDelegates() {
        // StringUtilities.trimLength returns the length after trimming.
        assertEquals(3, MetaUtils.trimLength("  abc  "));
        assertEquals(0, MetaUtils.trimLength("   "));
    }

    @Test
    public void testDeprecatedRemoveLeadingAndTrailingQuotes() {
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        assertEquals("noQuotes", MetaUtils.removeLeadingAndTrailingQuotes("noQuotes"));
    }

    @Test
    public void testDeprecatedFindClosestDelegates() {
        // Simple scenario: map contains a single entry that matches exactly.
        Map<Class<?>, String> map = Collections.singletonMap(Number.class, "numberWorker");
        String result = MetaUtils.findClosest(Integer.class, map, "defaultWorker");
        // Since Integer extends Number, the closest match should be "numberWorker"
        assertEquals("numberWorker", result);
    }

    @Test
    public void testDeprecatedTrySetAccessible() throws Exception {
        // Create a private field and ensure it becomes accessible after the call.
        Field field = SimpleBean.class.getDeclaredField("privateField");
        assertFalse(field.isAccessible());
        MetaUtils.trySetAccessible(field);
        // After the call, the field should be accessible (setAccessible(true) succeeded)
        assertTrue(field.isAccessible());
    }
}
