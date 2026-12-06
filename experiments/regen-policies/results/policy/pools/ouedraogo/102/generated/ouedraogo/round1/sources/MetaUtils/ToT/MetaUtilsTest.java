package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.MetaUtils.Dumpty;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class MetaUtilsTest {

    /* ----------------------------------------------------------------------
     * Tests for getLogMessage (both overloads) and internal truncation logic
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetLogMessageSimple() {
        String result = MetaUtils.getLogMessage("myMethod", new Object[]{"foo", 123});
        // Expected format: myMethod("foo"  123 )
        assertTrue(result.startsWith("myMethod("));
        assertTrue(result.endsWith(")"));
        // The JSON representation of a string is quoted
        assertTrue(result.contains("\"foo\""));
        assertTrue(result.contains("123"));
    }

    @Test
    public void testGetLogMessageTruncation() {
        // Create a long string so that the JSON representation exceeds the limit
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 50; i++) {
            sb.append('a');
        }
        String longString = sb.toString(); // 50 characters

        // Use a very small limit to force truncation
        String result = MetaUtils.getLogMessage("method", new Object[]{longString}, 10);

        // The result must end with "...)" indicating truncation
        assertTrue(result.endsWith("...)"));
        // Ensure the truncated part appears (the JSON representation will be quoted)
        assertTrue(result.contains("\"aaaaaaaaaa..."));
    }

    /* ----------------------------------------------------------------------
     * Tests for getValueWithDefaultForNull
     * ---------------------------------------------------------------------- */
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

    /* ----------------------------------------------------------------------
     * Tests for getValueWithDefaultForMissing
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForMissing_KeyMissing() {
        Map<String, String> map = new HashMap<>();
        String result = MetaUtils.getValueWithDefaultForMissing(map, "missing", "default");
        assertEquals("default", result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresentNull() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        String result = MetaUtils.getValueWithDefaultForMissing(map, "key", "default");
        assertNull(result); // null is a legitimate stored value
    }

    /* ----------------------------------------------------------------------
     * Tests for setFieldValue
     * ---------------------------------------------------------------------- */
    private static class Sample {
        private String secret = "initial";
    }

    @Test
    public void testSetFieldValue_Success() throws Exception {
        Sample sample = new Sample();
        Field field = Sample.class.getDeclaredField("secret");
        field.setAccessible(true); // make it accessible for successful set
        MetaUtils.setFieldValue(field, sample, "changed");
        assertEquals("changed", field.get(sample));
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFieldValue_NullInstance() throws Exception {
        Field field = Sample.class.getDeclaredField("secret");
        // instance is null -> should throw IllegalStateException before attempting set
        MetaUtils.setFieldValue(field, null, "value");
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFieldValue_InaccessibleField() throws Exception {
        Sample sample = new Sample();
        Field field = Sample.class.getDeclaredField("secret");
        // Do NOT make it accessible; setFieldValue should catch IllegalAccessException
        MetaUtils.setFieldValue(field, sample, "newValue");
    }

    /* ----------------------------------------------------------------------
     * Tests for isLogicalPrimitive
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsLogicalPrimitive_PrimitiveTypes() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(boolean.class));
    }

    @Test
    public void testIsLogicalPrimitive_WellKnownObjects() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Double.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
    }

    @Test
    public void testIsLogicalPrimitive_NonLogical() {
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
    }

    /* ----------------------------------------------------------------------
     * Tests for loadMapDefinition – error scenario (resource not found)
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadMapDefinition_ResourceNotFound() {
        // Use a deliberately bogus resource name
        MetaUtils.loadMapDefinition("nonexistent_resource_12345.properties");
    }

    /* ----------------------------------------------------------------------
     * Tests for loadSetDefinition – error scenario (resource not found)
     * ---------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadSetDefinition_ResourceNotFound() {
        // Use a deliberately bogus resource name
        MetaUtils.loadSetDefinition("nonexistent_set_67890.txt");
    }

    /* ----------------------------------------------------------------------
     * Tests for deprecated delegating methods – ensure they forward without
     * throwing unexpected exceptions (happy path). These rely on the underlying
     * ClassUtilities/ExceptionUtilities implementations, which are assumed to be
     * correct in the library. The test simply calls the methods to guarantee
     * they are reachable.
     * ---------------------------------------------------------------------- */
    @Test
    public void testDeprecatedDelegates_DoNotThrow() {
        // These calls are simple pass‑throughs; they should not throw.
        MetaUtils.loadResourceAsString("META-INF/MANIFEST.MF"); // common resource, may exist
        MetaUtils.loadResourceAsBytes("META-INF/MANIFEST.MF");
        MetaUtils.removeLeadingAndTrailingQuotes("\"quoted\"");
        MetaUtils.length("abc");
        MetaUtils.trimLength("   padded   ");
        MetaUtils.getClassIfEnum(Dumpty.class);
        MetaUtils.isPrimitive(int.class);
        MetaUtils.trySetAccessible(MetaUtils.class.getDeclaredMethods()[0]); // any AccessibleObject
    }
}
