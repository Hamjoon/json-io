package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils.Dumpty;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.util.*;

public class MetaUtilsTest {

    /* -------------------------------------------------------------
     *  Tests for getLogMessage(...)
     * ------------------------------------------------------------- */

    @Test
    public void testGetLogMessageBasic() {
        String method = "foo";
        Object[] args = new Object[]{"bar", 123};
        String result = MetaUtils.getLogMessage(method, args);
        // Expected JSON for a string is quoted, for a number is plain
        assertEquals("foo(\"bar\"  123)", result);
    }

    @Test
    public void testGetLogMessageWithCustomLengthTruncates() {
        String method = "longMethod";
        // a long string that will be truncated
        String longString = "abcdefghijklmnopqrstuvwxyz";
        Object[] args = new Object[]{ longString };
        // Use a very small max length to force truncation
        String result = MetaUtils.getLogMessage(method, args, 10);
        // The JSON representation will start with a quote, then be cut off and end with "...")"
        assertTrue(result.startsWith("longMethod(\""));
        assertTrue(result.endsWith("...)"));
    }

    @Test
    public void testGetLogMessageWithEmptyArgs() {
        String result = MetaUtils.getLogMessage("empty", new Object[]{});
        assertEquals("empty()", result);
    }

    @Test
    public void testGetLogMessageWithNullMethodName() {
        Object[] args = new Object[]{"test"};
        String result = MetaUtils.getLogMessage(null, args);
        // Null method name is converted to the string "null"
        assertEquals("null(\"test\")", result);
    }

    /* -------------------------------------------------------------
     *  Tests for getValueWithDefaultForNull(...)
     * ------------------------------------------------------------- */

    @Test
    public void testGetValueWithDefaultForNull_ValuePresent() {
        Map<String, String> map = new HashMap<>();
        map.put("key", "value");
        String result = MetaUtils.getValueWithDefaultForNull(map, "key", "default");
        assertEquals("value", result);
    }

    @Test
    public void testGetValueWithDefaultForNull_ValueIsNull() {
        Map<String, String> map = new HashMap<>();
        map.put("key", null);
        String result = MetaUtils.getValueWithDefaultForNull(map, "key", "default");
        assertEquals("default", result);
    }

    @Test
    public void testGetValueWithDefaultForNull_KeyMissing() {
        Map<String, String> map = new HashMap<>();
        String result = MetaUtils.getValueWithDefaultForNull(map, "missing", "default");
        assertEquals("default", result);
    }

    @Test(expected = NullPointerException.class)
    public void testGetValueWithDefaultForNull_NullMap() {
        MetaUtils.getValueWithDefaultForNull(null, "any", "default");
    }

    /* -------------------------------------------------------------
     *  Tests for getValueWithDefaultForMissing(...)
     * ------------------------------------------------------------- */

    @Test
    public void testGetValueWithDefaultForMissing_KeyMissing() {
        Map<String, Integer> map = new HashMap<>();
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "missing", 99);
        assertEquals(Integer.valueOf(99), result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresentWithNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", null);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "key", 42);
        assertNull(result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresentNonNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("key", 7);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "key", 42);
        assertEquals(Integer.valueOf(7), result);
    }

    @Test(expected = NullPointerException.class)
    public void testGetValueWithDefaultForMissing_NullMap() {
        MetaUtils.getValueWithDefaultForMissing(null, "any", "default");
    }

    /* -------------------------------------------------------------
     *  Tests for setFieldValue(...)
     * ------------------------------------------------------------- */

    public static class Sample {
        public int x;
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFieldValue_InstanceIsNull() throws Exception {
        Field field = Sample.class.getField("x");
        MetaUtils.setFieldValue(field, null, 10);
    }

    @Test
    public void testSetFieldValue_SetsPublicField() throws Exception {
        Sample s = new Sample();
        Field field = Sample.class.getField("x");
        MetaUtils.setFieldValue(field, s, 55);
        assertEquals(55, s.x);
    }

    /* -------------------------------------------------------------
     *  Tests for isLogicalPrimitive(...)
     * ------------------------------------------------------------- */

    @Test
    public void testIsLogicalPrimitive_PrimitiveAndCommonTypes() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Double.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));

        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
    }

    /* -------------------------------------------------------------
     *  Tests for loadMapDefinition(...)
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testLoadMapDefinition_NonExistingResource() {
        MetaUtils.loadMapDefinition("does_not_exist.properties");
    }

    /* -------------------------------------------------------------
     *  Tests for loadSetDefinition(...)
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testLoadSetDefinition_NonExistingResource() {
        MetaUtils.loadSetDefinition("no_such_file.txt");
    }

    /* -------------------------------------------------------------
     *  Tests for deprecated string utilities
     * ------------------------------------------------------------- */

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        assertEquals("world", MetaUtils.removeLeadingAndTrailingQuotes("'world'"));
        // No quotes – should return the same string
        assertEquals("plain", MetaUtils.removeLeadingAndTrailingQuotes("plain"));
        // Null input – expect null (StringUtilities returns null for null)
        assertNull(MetaUtils.removeLeadingAndTrailingQuotes(null));
    }

    @Test
    public void testLengthAndTrimLength() {
        assertEquals(0, MetaUtils.length(null));
        assertEquals(3, MetaUtils.length("abc"));

        assertEquals(0, MetaUtils.trimLength(null));
        assertEquals(3, MetaUtils.trimLength(" abc "));
    }

    /* -------------------------------------------------------------
     *  Tests for trySetAccessible(...)
     * ------------------------------------------------------------- */

    public static class PrivateFieldHolder {
        private int secret = 0;
    }

    @Test
    public void testTrySetAccessible_MakesPrivateFieldWritable() throws Exception {
        PrivateFieldHolder holder = new PrivateFieldHolder();
        Field secretField = PrivateFieldHolder.class.getDeclaredField("secret");
        // Initially not accessible
        assertFalse(secretField.isAccessible());

        // Use the utility to make it accessible without throwing
        MetaUtils.trySetAccessible(secretField);

        // Now we should be able to set the value via reflection
        secretField.set(holder, 123);
        assertEquals(123, secretField.getInt(holder));
    }
}
