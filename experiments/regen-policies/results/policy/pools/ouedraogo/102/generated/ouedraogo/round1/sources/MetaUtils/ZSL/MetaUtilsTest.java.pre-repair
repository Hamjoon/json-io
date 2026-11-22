package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.MetaUtils.Dumpty;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class MetaUtilsTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /* ----------------------------------------------------------------------
     * Tests for getLogMessage(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetLogMessageSimple() {
        String method = "myMethod";
        Object[] args = new Object[] { "abc", 123 };
        String result = MetaUtils.getLogMessage(method, args);
        // Expected format: myMethod("abc"  123 )
        assertTrue(result.startsWith(method + "("));
        assertTrue(result.endsWith(")"));
        // there should be exactly two arguments separated by two spaces each
        assertTrue(result.contains("\"abc\""));
        assertTrue(result.contains("123"));
    }

    @Test
    public void testGetLogMessageTruncation() {
        String method = "longMethod";
        // a long string that will be JSON‑encoded as a quoted string; the JSON length will be > 20
        String longString = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Object[] args = new Object[] { longString };
        // set a small limit to force truncation
        String result = MetaUtils.getLogMessage(method, args, 20);
        // The JSON representation will start with a quote, then characters, then "...)" at the end
        assertTrue(result.startsWith(method + "("));
        assertTrue(result.endsWith("...)"));
        // Ensure the truncated part is exactly 20 characters (including the opening quote)
        String inside = result.substring(method.length() + 1, result.length() - 1); // strip method( and trailing )
        assertTrue(inside.endsWith("..."));
        assertEquals(20 + 3, inside.length()); // 20 chars + "..."
    }

    /* ----------------------------------------------------------------------
     * Tests for getValueWithDefaultForNull(...)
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

    @Test
    public void testGetValueWithDefaultForNull_KeyMissing() {
        Map<String, String> map = new HashMap<>();
        String result = MetaUtils.getValueWithDefaultForNull(map, "missing", "default");
        assertEquals("default", result);
    }

    /* ----------------------------------------------------------------------
     * Tests for getValueWithDefaultForMissing(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("one", 1);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "one", 99);
        assertEquals(Integer.valueOf(1), result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyMissing() {
        Map<String, Integer> map = new HashMap<>();
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "missing", 99);
        assertEquals(Integer.valueOf(99), result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_ValueNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("nullKey", null);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "nullKey", 99);
        // The method returns the stored null, not the default, because the key exists
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * Tests for setFieldValue(...)
     * ---------------------------------------------------------------------- */

    public static class Sample {
        public String data;
    }

    @Test
    public void testSetFieldValue_SetsPublicField() throws NoSuchFieldException {
        Sample sample = new Sample();
        Field field = Sample.class.getDeclaredField("data");
        MetaUtils.setFieldValue(field, sample, "hello");
        assertEquals("hello", sample.data);
    }

    @Test
    public void testSetFieldValue_NullInstanceThrows() throws NoSuchFieldException {
        thrown.expect(IllegalStateException.class);
        thrown.expectMessage("Attempting to set field: data on null object.");
        Field field = Sample.class.getDeclaredField("data");
        MetaUtils.setFieldValue(field, null, "won't work");
    }

    /* ----------------------------------------------------------------------
     * Tests for isLogicalPrimitive(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsLogicalPrimitive_PrimitiveTypes() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(boolean.class));
        assertTrue(MetaUtils.isLogicalPrimitive(double.class));
    }

    @Test
    public void testIsLogicalPrimitive_WellKnownClasses() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Long.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
    }

    @Test
    public void testIsLogicalPrimitive_NonLogical() {
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Map.Entry.class));
    }

    /* ----------------------------------------------------------------------
     * Tests for loadMapDefinition(...) – error path
     * ---------------------------------------------------------------------- */

    @Test
    public void testLoadMapDefinition_NonexistentResourceThrows() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Error reading in");
        MetaUtils.loadMapDefinition("nonexistent_file_which_does_not_exist.properties");
    }

    /* ----------------------------------------------------------------------
     * Tests for loadSetDefinition(...) – error path
     * ---------------------------------------------------------------------- */

    @Test
    public void testLoadSetDefinition_NonexistentResourceThrows() {
        thrown.expect(IllegalArgumentException.class);
        thrown.expectMessage("Error reading in");
        MetaUtils.loadSetDefinition("nonexistent_file_which_does_not_exist.txt");
    }

    /* ----------------------------------------------------------------------
     * Tests for trySetAccessible(...)
     * ---------------------------------------------------------------------- */

    private static class PrivateMember {
        private final String secret = "hidden";
    }

    @Test
    public void testTrySetAccessible_MakesFieldAccessible() throws NoSuchFieldException, IllegalAccessException {
        Field field = PrivateMember.class.getDeclaredField("secret");
        assertFalse(field.isAccessible());
        MetaUtils.trySetAccessible(field);
        // After the call, the field should be accessible (or at least not throw when we try to get)
        assertTrue(field.isAccessible());
        PrivateMember pm = new PrivateMember();
        Object value = field.get(pm);
        assertEquals("hidden", value);
    }

    /* ----------------------------------------------------------------------
     * Tests for deprecated delegation methods – they are thin wrappers.
     * We verify that they delegate without throwing (the underlying utilities are assumed to be present).
     * ---------------------------------------------------------------------- */

    @Test
    public void testDeprecatedMethodsDoNotThrow() {
        // loadResourceAsString – delegate to ClassUtilities, which may return null for unknown resources.
        // The test only ensures that the call completes without an exception.
        String result = MetaUtils.loadResourceAsString("META-INF/MANIFEST.MF");
        // result may be null if the resource does not exist; we simply assert that no exception was thrown.
        // (No further assertions needed.)

        // loadResourceAsBytes – similar check.
        byte[] bytes = MetaUtils.loadResourceAsBytes("META-INF/MANIFEST.MF");
        // bytes may be null; we just ensure the method call succeeded.

        // removeLeadingAndTrailingQuotes – simple functional test.
        assertEquals("test", MetaUtils.removeLeadingAndTrailingQuotes("\"test\""));
        assertEquals("test", MetaUtils.removeLeadingAndTrailingQuotes("test"));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));

        // length and trimLength – use StringUtilities indirectly.
        assertEquals(4, MetaUtils.length("test"));
        assertEquals(0, MetaUtils.length(null));
        assertEquals(4, MetaUtils.trimLength("  test  "));
        assertEquals(0, MetaUtils.trimLength(null));

        // isPrimitive – delegate to ClassUtilities.
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(String.class));

        // getClassIfEnum – should return enum class itself or null.
        assertEquals(Dumpty.class, MetaUtils.getClassIfEnum(Dumpty.class));
        assertNull(MetaUtils.getClassIfEnum(String.class));

        // setUseUnsafe – just call (no observable effect in test).
        MetaUtils.setUseUnsafe(true);
        MetaUtils.setUseUnsafe(false);
    }
}
