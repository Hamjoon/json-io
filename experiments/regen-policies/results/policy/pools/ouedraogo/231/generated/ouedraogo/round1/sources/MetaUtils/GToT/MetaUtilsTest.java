package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.*;

public class MetaUtilsTest {

    /* -------------------------------------------------------------
     *  1.  getLogMessage(String, Object[])
     * ------------------------------------------------------------- */
    @Test
    public void testGetLogMessage_BasicFormatting() {
        String result = MetaUtils.getLogMessage("myMethod", new Object[] { "abc", 123 });
        // JsonIo will serialize strings with quotes, numbers without.
        // Expected format: myMethod("abc"  123 )
        // We only check that method name and the two serialized arguments appear
        assertTrue(result.startsWith("myMethod("));
        assertTrue(result.contains("abc"));
        assertTrue(result.contains("123"));
        assertTrue(result.endsWith(")"));
    }

    @Test
    public void testGetLogMessage_Truncation() {
        // Build a very long string argument
        char[] chars = new char[200];
        Arrays.fill(chars, 'x');
        String longString = new String(chars);

        String result = MetaUtils.getLogMessage("big", new Object[] { longString }, 10);
        // The JSON representation of the string will be quoted, e.g. "xxxxxxxxxx..."
        // Ensure the result contains the truncation marker "..."
        assertThat(result, containsString("..."));
    }

    /* -------------------------------------------------------------
     *  2.  getValueWithDefaultForNull(Map, K, V)
     * ------------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForNull_ValuePresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 5);
        Integer val = MetaUtils.getValueWithDefaultForNull(map, "a", 99);
        assertEquals(Integer.valueOf(5), val);
    }

    @Test
    public void testGetValueWithDefaultForNull_ValueNullUsesDefault() {
        Map<String, Integer> map = new HashMap<>();
        map.put("b", null);
        Integer val = MetaUtils.getValueWithDefaultForNull(map, "b", 42);
        assertEquals(Integer.valueOf(42), val);
    }

    @Test
    public void testGetValueWithDefaultForNull_KeyMissingUsesDefault() {
        Map<String, Integer> map = new HashMap<>();
        Integer val = MetaUtils.getValueWithDefaultForNull(map, "missing", 7);
        assertEquals(Integer.valueOf(7), val);
    }

    /* -------------------------------------------------------------
     *  3.  getValueWithDefaultForMissing(Map, K, V)
     * ------------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForMissing_ValuePresent() {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        String val = MetaUtils.getValueWithDefaultForMissing(map, "k", "default");
        assertEquals("v", val);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyMissingReturnsDefault() {
        Map<String, String> map = new HashMap<>();
        String val = MetaUtils.getValueWithDefaultForMissing(map, "nokey", "default");
        assertEquals("default", val);
    }

    @Test
    public void testGetValueWithDefaultForMissing_ValueIsNullReturnsNull() {
        Map<String, String> map = new HashMap<>();
        map.put("nullKey", null);
        String val = MetaUtils.getValueWithDefaultForMissing(map, "nullKey", "def");
        assertNull(val);
    }

    /* -------------------------------------------------------------
     *  4.  setFieldValue(Field, Object, Object)
     * ------------------------------------------------------------- */
    public static class Sample {
        private String hidden = "original";
    }

    @Test
    public void testSetFieldValue_SuccessfulSet() throws NoSuchFieldException {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("hidden");
        f.setAccessible(true);
        MetaUtils.setFieldValue(f, s, "changed");
        assertEquals("changed", f.get(s));
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFieldValue_NullInstanceThrows() throws NoSuchFieldException {
        Field f = Sample.class.getDeclaredField("hidden");
        f.setAccessible(true);
        MetaUtils.setFieldValue(f, null, "value");
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFieldValue_InaccessibleFieldThrows() throws NoSuchFieldException {
        // Create a field that is not accessible and do NOT set it accessible.
        // The method will attempt to set it and cause IllegalAccessException,
        // which is wrapped in IllegalStateException.
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("hidden"); // private, not accessible
        // Do NOT call f.setAccessible(true);
        MetaUtils.setFieldValue(f, s, "new");
    }

    /* -------------------------------------------------------------
     *  5.  isLogicalPrimitive(Class<?>)
     * ------------------------------------------------------------- */
    @Test
    public void testIsLogicalPrimitive_PrimitiveTypes() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(boolean.class));
    }

    @Test
    public void testIsLogicalPrimitive_WrapperAndCommonTypes() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Number.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
    }

    @Test
    public void testIsLogicalPrimitive_EnumAndOther() {
        assertTrue(MetaUtils.isLogicalPrimitive(MetaUtils.Dumpty.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
    }

    /* -------------------------------------------------------------
     *  6.  loadMapDefinition(String) – error path
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadMapDefinition_NonExistingResourceThrows() {
        MetaUtils.loadMapDefinition("nonexistent_resource_foobar.properties");
    }

    /* -------------------------------------------------------------
     *  7.  loadSetDefinition(String) – error path
     * ------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadSetDefinition_NonExistingResourceThrows() {
        MetaUtils.loadSetDefinition("nonexistent_set_resource_foobar.txt");
    }

    /* -------------------------------------------------------------
     *  8.  Deprecated forwarding methods – basic sanity checks
     * ------------------------------------------------------------- */
    @Test
    public void testDeprecatedMethods_DoNotThrow() {
        // These methods delegate to other utilities. We simply invoke them
        // to ensure they do not throw unexpected exceptions in the test
        // environment (they may return null or default values).

        // loadResourceAsString – will throw if resource missing, so we use a known existing resource.
        // As we cannot guarantee a resource, we just verify that calling it with a bogus name throws
        // the same IllegalArgumentException as ClassUtilities would (the method simply forwards).
        try {
            MetaUtils.loadResourceAsString("does_not_exist.txt");
            fail("Expected IllegalArgumentException from missing resource");
        } catch (IllegalArgumentException ignored) {
        }

        // loadResourceAsBytes – same expectation
        try {
            MetaUtils.loadResourceAsBytes("does_not_exist.bin");
            fail("Expected IllegalArgumentException from missing resource");
        } catch (IllegalArgumentException ignored) {
        }

        // removeLeadingAndTrailingQuotes – simple behaviour check
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        assertEquals("noQuotes", MetaUtils.removeLeadingAndTrailingQuotes("noQuotes"));

        // length and trimLength – null safety
        assertEquals(0, MetaUtils.length(null));
        assertEquals(0, MetaUtils.trimLength(null));

        // isPrimitive – primitive wrapper
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(String.class));
    }

    /* -------------------------------------------------------------
     *  9.  findClosest – basic delegation test
     * ------------------------------------------------------------- */
    @Test
    public void testFindClosest_DelegatesCorrectly() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "number");
        map.put(Integer.class, "integer");
        String result = MetaUtils.findClosest(Integer.class, map, "default");
        assertEquals("integer", result);
    }

    /* -------------------------------------------------------------
     * 10. trySetAccessible – ensure no exception is thrown for accessible objects
     * ------------------------------------------------------------- */
    @Test
    public void testTrySetAccessible_NoException() throws NoSuchMethodException {
        java.lang.reflect.Method m = MetaUtilsTest.class.getDeclaredMethod("testTrySetAccessible_NoException");
        // The method is already accessible, but calling trySetAccessible should not fail
        MetaUtils.trySetAccessible(m);
        // If we reach here, the test passes
        assertTrue(true);
    }
}
