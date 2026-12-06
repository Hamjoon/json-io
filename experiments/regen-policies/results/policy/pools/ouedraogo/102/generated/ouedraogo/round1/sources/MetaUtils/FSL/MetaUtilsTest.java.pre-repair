package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.MetaUtils.Dumpty;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class MetaUtilsTest {

    /* -------------------------------------------------------
     *  Tests for getLogMessage(...)
     * ------------------------------------------------------- */
    @Test
    public void testGetLogMessageSimpleArguments() {
        String result = MetaUtils.getLogMessage("myMethod", new Object[]{"a", 123, true});
        // Expected format: methodName(arg1  arg2  arg3)
        assertTrue(result.startsWith("myMethod("));
        assertTrue(result.endsWith(")"));
        // each argument should be separated by two spaces
        assertEquals("myMethod(\"a\"  123  true)", result);
    }

    @Test
    public void testGetLogMessageTruncatesLongArgument() {
        // Build a long string (> 20 chars)
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 30; i++) sb.append('x');
        String longStr = sb.toString();

        // Use a very small limit to force truncation
        String result = MetaUtils.getLogMessage("method", new Object[]{longStr}, 10);
        // JsonIo will quote the string, so we expect something like "\"xxxxxxxxxx...\""
        assertTrue(result.startsWith("method("));
        assertTrue(result.endsWith(")"));
        // The part inside the parentheses should contain the truncation marker "..."
        assertTrue(result.contains("..."));
    }

    /* -------------------------------------------------------
     *  Tests for getValueWithDefaultForNull(...)
     * ------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForNull_KeyExistsButValueIsNull() {
        Map<String, String> map = new HashMap<>();
        map.put("k1", null);
        String defaultVal = "default";
        String result = MetaUtils.getValueWithDefaultForNull(map, "k1", defaultVal);
        assertEquals(defaultVal, result);
    }

    @Test
    public void testGetValueWithDefaultForNull_KeyExistsAndNonNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("age", 42);
        Integer result = MetaUtils.getValueWithDefaultForNull(map, "age", 0);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testGetValueWithDefaultForNull_KeyMissing() {
        Map<String, String> map = new HashMap<>();
        String result = MetaUtils.getValueWithDefaultForNull(map, "missing", "fallback");
        assertEquals("fallback", result);
    }

    /* -------------------------------------------------------
     *  Tests for getValueWithDefaultForMissing(...)
     * ------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForMissing_KeyMissing() {
        Map<String, String> map = new HashMap<>();
        String result = MetaUtils.getValueWithDefaultForMissing(map, "absent", "default");
        assertEquals("default", result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresentWithNullValue() {
        Map<String, String> map = new HashMap<>();
        map.put("present", null);
        String result = MetaUtils.getValueWithDefaultForMissing(map, "present", "default");
        // containsKey is true, so we get the stored null (no default substitution)
        assertNull(result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresentNonNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("num", 99);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "num", 0);
        assertEquals(Integer.valueOf(99), result);
    }

    /* -------------------------------------------------------
     *  Tests for setFieldValue(...)
     * ------------------------------------------------------- */
    private static class Sample {
        public String pubField = "initial";
        private String privField = "secret";
    }

    @Test
    public void testSetFieldValue_PublicField() throws Exception {
        Sample obj = new Sample();
        Field f = Sample.class.getField("pubField");
        MetaUtils.setFieldValue(f, obj, "changed");
        assertEquals("changed", obj.pubField);
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFieldValue_NullInstanceThrows() throws Exception {
        Sample obj = new Sample();
        Field f = Sample.class.getField("pubField");
        MetaUtils.setFieldValue(f, null, "nope");
    }

    @Test
    public void testSetFieldValue_PrivateField_IllegalAccess() throws Exception {
        Sample obj = new Sample();
        Field f = Sample.class.getDeclaredField("privField"); // private field, not accessible
        try {
            MetaUtils.setFieldValue(f, obj, "newSecret");
            fail("Expected IllegalStateException due to IllegalAccessException");
        } catch (IllegalStateException e) {
            // Verify that the message mentions the field name
            assertTrue(e.getMessage().contains("privField"));
        }
    }

    /* -------------------------------------------------------
     *  Tests for isLogicalPrimitive(...)
     * ------------------------------------------------------- */
    @Test
    public void testIsLogicalPrimitive_PrimitiveWrapper() {
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Double.class));
    }

    @Test
    public void testIsLogicalPrimitive_StringAndDate() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
    }

    @Test
    public void testIsLogicalPrimitive_EnumAndClass() {
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
    }

    @Test
    public void testIsLogicalPrimitive_NonLogical() {
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
    }

    /* -------------------------------------------------------
     *  Tests for loadMapDefinition / loadSetDefinition error handling
     * ------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadMapDefinition_NonExistingResourceThrows() {
        MetaUtils.loadMapDefinition("nonexistent_map_file.properties");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testLoadSetDefinition_NonExistingResourceThrows() {
        MetaUtils.loadSetDefinition("nonexistent_set_file.txt");
    }

    /* -------------------------------------------------------
     *  Tests for deprecated wrappers that delegate to utilities
     * ------------------------------------------------------- */
    @Test
    public void testDeprecatedLengthDelegatesToStringUtilities() {
        // Null safe length should be 0
        assertEquals(0, MetaUtils.length(null));
        // Normal string length
        assertEquals(5, MetaUtils.length("hello"));
    }

    @Test
    public void testDeprecatedTrimLengthDelegatesToStringUtilities() {
        assertEquals(3, MetaUtils.trimLength("  abc  "));
        assertEquals(0, MetaUtils.trimLength("   "));
    }

    @Test
    public void testDeprecatedTrySetAccessibleDoesNotThrow() throws Exception {
        // Use a private field; the wrapper should swallow any IllegalAccessException
        Field f = Sample.class.getDeclaredField("privField");
        // The call should not propagate any exception
        MetaUtils.trySetAccessible(f);
        // After the call the field should be accessible (setAccessible(true) was attempted)
        assertTrue(f.isAccessible());
    }
}
