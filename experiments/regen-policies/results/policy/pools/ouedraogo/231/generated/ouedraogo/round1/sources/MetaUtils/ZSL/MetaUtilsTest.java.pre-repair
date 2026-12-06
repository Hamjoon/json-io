package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.MetaUtils.Dumpty;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ExceptionUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;

public class MetaUtilsTest {

    /* ---------------------------------------------------------------------- */
    /*  Tests for getLogMessage (both overloads)                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetLogMessageDefaultLength() {
        String[] args = new String[]{"abc", "def"};
        String result = MetaUtils.getLogMessage("myMethod", args);
        // Should contain method name and both arguments in JSON form
        assertTrue(result.startsWith("myMethod("));
        assertTrue(result.contains("\"abc\""));
        assertTrue(result.contains("\"def\""));
        assertTrue(result.endsWith(")"));
    }

    @Test
    public void testGetLogMessageTruncation() {
        String longString = "abcdefghijklmnopqrstuvwxyz";
        Object[] args = new Object[]{longString};
        // Very small max length to force truncation
        String result = MetaUtils.getLogMessage("myMethod", args, 10);
        assertTrue(result.startsWith("myMethod("));
        // The JSON representation will be quoted, then truncated with "..."
        assertTrue(result.contains("..."));
        assertTrue(result.endsWith(")"));
        // Ensure truncation really happened (original length > 10)
        assertTrue(result.length() < longString.length() + 20);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getValueWithDefaultForNull                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValueWithDefaultForNull() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("keyWithNull", null);
        map.put("keyWithValue", "value");

        assertEquals("default", MetaUtils.getValueWithDefaultForNull(map, "keyWithNull", "default"));
        assertEquals("value", MetaUtils.getValueWithDefaultForNull(map, "keyWithValue", "default"));
        // Missing key behaves like null -> default
        assertEquals("default", MetaUtils.getValueWithDefaultForNull(map, "missing", "default"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for getValueWithDefaultForMissing                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValueWithDefaultForMissing() {
        Map<String, String> map = new LinkedHashMap<>();
        map.put("present", "yes");
        map.put("presentNull", null);

        assertEquals("yes", MetaUtils.getValueWithDefaultForMissing(map, "present", "no"));
        // Key exists but value is null -> returns null (not the default)
        assertNull(MetaUtils.getValueWithDefaultForMissing(map, "presentNull", "no"));
        // Missing key -> default
        assertEquals("no", MetaUtils.getValueWithDefaultForMissing(map, "absent", "no"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for setFieldValue                                                */
    /* ---------------------------------------------------------------------- */

    private static class FieldTestClass {
        private String hidden = "original";

        public String getHidden() {
            return hidden;
        }
    }

    @Test
    public void testSetFieldValueSuccess() throws Exception {
        Field field = FieldTestClass.class.getDeclaredField("hidden");
        field.setAccessible(true);
        FieldTestClass instance = new FieldTestClass();

        MetaUtils.setFieldValue(field, instance, "changed");
        assertEquals("changed", instance.getHidden());
    }

    @Test
    public void testSetFieldValueInstanceNull() throws Exception {
        Field field = FieldTestClass.class.getDeclaredField("hidden");
        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> MetaUtils.setFieldValue(field, null, "value"));
        assertTrue(ex.getMessage().contains("Attempting to set field"));
    }

    @Test
    public void testSetFieldValueIllegalAccess() throws Exception {
        // Do NOT make the field accessible; expect IllegalStateException wrapping IllegalAccessException
        Field field = FieldTestClass.class.getDeclaredField("hidden");
        FieldTestClass instance = new FieldTestClass();

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> MetaUtils.setFieldValue(field, instance, "new"));
        assertTrue(ex.getMessage().toLowerCase().contains("cannot set field"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for isLogicalPrimitive                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsLogicalPrimitive() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(java.util.Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));

        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for loadMapDefinition & loadSetDefinition (error paths)          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLoadMapDefinitionMissingResource() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> MetaUtils.loadMapDefinition("nonexistent_resource_foobar"));
        assertTrue(ex.getMessage().contains("Error reading in"));
    }

    @Test
    public void testLoadSetDefinitionMissingResource() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> MetaUtils.loadSetDefinition("nonexistent_resource_foobar"));
        assertTrue(ex.getMessage().contains("Error reading in"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for deprecated wrapper methods                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLengthAndTrimLength() {
        assertEquals(0, MetaUtils.length(null));
        assertEquals(3, MetaUtils.length("abc"));

        // trimLength should behave like StringUtilities.trimLength (safe length after trim)
        // For a simple case we just ensure no exception and expected value.
        assertEquals(3, MetaUtils.trimLength(" abc "));
        assertEquals(0, MetaUtils.trimLength("   "));
        assertEquals(0, MetaUtils.trimLength(null));
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("'hello'"));
        assertEquals("noquotes", MetaUtils.removeLeadingAndTrailingQuotes("noquotes"));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));
        assertNull(MetaUtils.removeLeadingAndTrailingQuotes(null));
    }

    @Test
    public void testFindClosest() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "number");
        map.put(Integer.class, "integer");

        // Exact match
        assertEquals("integer", MetaUtils.findClosest(Integer.class, map, "default"));
        // Closest superclass match
        assertEquals("number", MetaUtils.findClosest(Double.class, map, "default"));
        // No match -> default
        assertEquals("default", MetaUtils.findClosest(String.class, map, "default"));
    }

    @Test
    public void testSetUseUnsafeDoesNotThrow() {
        // The method is a simple delegate; just ensure it can be called.
        MetaUtils.setUseUnsafe(true);
        MetaUtils.setUseUnsafe(false);
    }

    @Test
    public void testNewInstanceDelegate() {
        // Use a simple class with a no‑arg constructor.
        class Simple {
        }
        // Pass an empty collection; converter can be null because ClassUtilities may not use it for no‑arg.
        Object instance = MetaUtils.newInstance(null, Simple.class, Collections.emptyList());
        assertNotNull(instance);
        assertTrue(instance instanceof Simple);
    }

    @Test
    public void testSafelyIgnoreExceptionCallable() {
        // Callable that throws
        Callable<String> throwing = () -> {
            throw new RuntimeException("boom");
        };
        String result = MetaUtils.safelyIgnoreException(throwing, "fallback");
        assertEquals("fallback", result);

        // Callable that succeeds
        Callable<String> success = () -> "ok";
        assertEquals("ok", MetaUtils.safelyIgnoreException(success, "fallback"));
    }

    @Test
    public void testSafelyIgnoreExceptionRunnable() {
        // Runnable that throws should be ignored
        Runnable throwing = () -> {
            throw new RuntimeException("ignored");
        };
        // No exception should escape
        MetaUtils.safelyIgnoreException(throwing);

        // Runnable that runs normally
        final boolean[] executed = {false};
        Runnable ok = () -> executed[0] = true;
        MetaUtils.safelyIgnoreException(ok);
        assertTrue(executed[0]);
    }

    @Test
    public void testGetClassIfEnum() {
        // Enum class returns itself
        assertEquals(Dumpty.class, MetaUtils.getClassIfEnum(Dumpty.class));
        // Non‑enum returns null
        assertNull(MetaUtils.getClassIfEnum(String.class));
    }

    @Test
    public void testIsPrimitiveDelegate() {
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));
        assertFalse(MetaUtils.isPrimitive(String.class));
    }

    @Test
    public void testTrySetAccessible() throws Exception {
        Field field = FieldTestClass.class.getDeclaredField("hidden");
        assertFalse(field.canAccess(null)); // should be inaccessible by default
        MetaUtils.trySetAccessible(field);
        // After the call the field should be accessible (setAccessible(true) succeeded)
        assertTrue(field.canAccess(new FieldTestClass()));
    }

    @Test
    public void testLoadResourceAsStringAndBytes() {
        // These delegate to ClassUtilities. We just verify they do not throw for a known resource.
        // Using a resource that is almost always present: the class file of this test itself.
        String resource = "com/cedarsoftware/io/MetaUtilsTest.class";
        String content = MetaUtils.loadResourceAsString(resource);
        assertNotNull(content);
        assertTrue(content.length() > 0);

        byte[] bytes = MetaUtils.loadResourceAsBytes(resource);
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
    }
}
