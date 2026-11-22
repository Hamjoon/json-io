package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils.Dumpty;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MetaUtilsTest {

    /* -------------------------------------------------------
     *  Helper classes used in the tests
     * ------------------------------------------------------- */
    private static class SimpleBean {
        private String hidden = "initial";
    }

    private enum SampleEnum { ONE, TWO }

    /* -------------------------------------------------------
     *  1. Tests for getLogMessage(String, Object[])
     * ------------------------------------------------------- */
    @Test
    public void testGetLogMessageBasicFormatting() {
        String result = MetaUtils.getLogMessage("myMethod", new Object[]{1, "abc"});
        // Default argCharLen is 64, so no truncation expected
        assertThat(result, startsWith("myMethod("));
        assertThat(result, endsWith(")"));
        // The JSON representation of 1 and "abc" should appear
        assertThat(result, containsString("1"));
        assertThat(result, containsString("\"abc\""));
    }

    @Test
    public void testGetLogMessageWithTruncation() {
        // Create a long string to force truncation
        String longString = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        String result = MetaUtils.getLogMessage("test", new Object[]{longString}, 20);
        // The JSON string will be quoted, so length includes quotes
        // Expect truncated output ending with "..."
        assertThat(result, containsString("..."));
        // Ensure the result still ends with ')'
        assertTrue(result.endsWith(")"));
    }

    @Test
    public void testGetLogMessageNullArgsArray() {
        try {
            MetaUtils.getLogMessage("foo", null);
            fail("Expected NullPointerException when args array is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    /* -------------------------------------------------------
     *  2. Tests for getValueWithDefaultForNull(Map, K, V)
     * ------------------------------------------------------- */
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

    /* -------------------------------------------------------
     *  3. Tests for getValueWithDefaultForMissing(Map, K, V)
     * ------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForMissing_KeyMissing() {
        Map<String, Integer> map = new HashMap<>();
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "absent", 42);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresent_NullValue() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", null);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "present", 99);
        // Because the key exists, the method returns the map value (null) even if it's null
        assertNull(result);
    }

    @Test
    public void testGetValueWithDefaultForMissing_KeyPresent_NonNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 7);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "present", 99);
        assertEquals(Integer.valueOf(7), result);
    }

    /* -------------------------------------------------------
     *  4. Tests for setFieldValue(Field, Object, Object)
     * ------------------------------------------------------- */
    @Test
    public void testSetFieldValue_SuccessfulSet() throws Exception {
        SimpleBean bean = new SimpleBean();
        Field field = SimpleBean.class.getDeclaredField("hidden");
        // Ensure the field is not accessible to trigger the reflective set path
        assertFalse(field.isAccessible());

        MetaUtils.setFieldValue(field, bean, "changed");
        // Verify the private field now holds the new value
        field.setAccessible(true);
        assertEquals("changed", field.get(bean));
    }

    @Test
    public void testSetFieldValue_InstanceIsNull() throws Exception {
        Field field = SimpleBean.class.getDeclaredField("hidden");
        try {
            MetaUtils.setFieldValue(field, null, "value");
            fail("Expected IllegalStateException when instance is null");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Attempting to set field"));
        }
    }

    @Test
    public void testSetFieldValue_IllegalAccessThrowsIllegalStateException() throws Exception {
        // Use a final field which cannot be modified via reflection without setAccessible
        class FinalFieldBean {
            private final String finalField = "original";
        }
        FinalFieldBean bean = new FinalFieldBean();
        Field field = FinalFieldBean.class.getDeclaredField("finalField");
        // Do NOT make it accessible; calling set should throw IllegalAccessException
        try {
            MetaUtils.setFieldValue(field, bean, "newValue");
            fail("Expected IllegalStateException wrapping IllegalAccessException");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Cannot set field"));
            assertNotNull(e.getCause());
            assertTrue(e.getCause() instanceof IllegalAccessException);
        }
    }

    /* -------------------------------------------------------
     *  5. Tests for isLogicalPrimitive(Class<?>)
     * ------------------------------------------------------- */
    @Test
    public void testIsLogicalPrimitive_PrimitiveTypesAndWrappers() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(SampleEnum.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
    }

    /* -------------------------------------------------------
     *  6. Tests for loadMapDefinition(String) – error handling
     * ------------------------------------------------------- */
    @Test
    public void testLoadMapDefinition_NonExistingResourceThrowsException() {
        try {
            MetaUtils.loadMapDefinition("nonexistent_resource_12345.properties");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Error reading in"));
        }
    }

    /* -------------------------------------------------------
     *  7. Tests for loadSetDefinition(String) – error handling
     * ------------------------------------------------------- */
    @Test
    public void testLoadSetDefinition_NonExistingResourceThrowsException() {
        try {
            MetaUtils.loadSetDefinition("nonexistent_set_98765.txt");
            fail("Expected IllegalArgumentException for missing resource");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Error reading in"));
        }
    }

    /* -------------------------------------------------------
     *  8. Tests for deprecated delegation methods
     * ------------------------------------------------------- */
    @Test
    public void testLengthHandlesNullGracefully() {
        int len = MetaUtils.length(null);
        // StringUtilities.length returns 0 for null; we assert non‑negative result
        assertEquals(0, len);
    }

    @Test
    public void testTrimLengthHandlesNullGracefully() {
        int len = MetaUtils.trimLength(null);
        assertEquals(0, len);
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        String quoted = "\"hello\"";
        String unquoted = MetaUtils.removeLeadingAndTrailingQuotes(quoted);
        assertEquals("hello", unquoted);
    }

    @Test
    public void testFindClosestReturnsDefaultWhenNoMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "NumberWorker");
        String result = MetaUtils.findClosest(String.class, map, "DefaultWorker");
        assertEquals("DefaultWorker", result);
    }

    @Test
    public void testSafelyIgnoreExceptionCallableReturnsDefaultOnException() {
        Callable<String> throwingCallable = () -> { throw new RuntimeException("boom"); };
        String result = MetaUtils.safelyIgnoreException(throwingCallable, "fallback");
        assertEquals("fallback", result);
    }

    @Test
    public void testSafelyIgnoreExceptionRunnableSwallowsException() {
        final boolean[] executed = {false};
        Runnable runnable = () -> {
            executed[0] = true;
            throw new RuntimeException("ignored");
        };
        // Should not propagate
        MetaUtils.safelyIgnoreException(runnable);
        assertTrue(executed[0]);
    }

    @Test
    public void testTrySetAccessibleMakesObjectAccessible() throws Exception {
        Field field = SimpleBean.class.getDeclaredField("hidden");
        assertFalse(field.isAccessible());
        MetaUtils.trySetAccessible(field);
        assertTrue(field.isAccessible());
    }

    @Test
    public void testLoadResourceAsStringDelegatesToClassUtilities() {
        // This test simply verifies that the method returns a non‑null string for a known resource.
        // We use a resource that is guaranteed to exist in the test classpath: the current class file.
        String resourceName = "com/cedarsoftware/io/MetaUtils.class";
        String content = MetaUtils.loadResourceAsString(resourceName);
        assertNotNull(content);
        assertThat(content, containsString("public class MetaUtils"));
    }

    @Test
    public void testLoadResourceAsBytesDelegatesToClassUtilities() {
        String resourceName = "com/cedarsoftware/io/MetaUtils.class";
        byte[] bytes = MetaUtils.loadResourceAsBytes(resourceName);
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
    }

    @Test
    public void testNewInstanceDelegatesToClassUtilities() {
        // Use a simple class with a no‑arg constructor.
        class Dummy { }
        Object instance = MetaUtils.newInstance(null, Dummy.class, Collections.emptyList());
        assertNotNull(instance);
        assertTrue(instance instanceof Dummy);
    }

    @Test
    public void testGetClassIfEnum() {
        Class<?> enumClass = MetaUtils.getClassIfEnum(SampleEnum.class);
        assertEquals(SampleEnum.class, enumClass);
        Class<?> nonEnum = MetaUtils.getClassIfEnum(String.class);
        assertNull(nonEnum);
    }

    @Test
    public void testIsPrimitiveDelegatesToClassUtilities() {
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(String.class));
    }

    @Test
    public void testSetUseUnsafeDoesNotThrow() {
        // This method simply forwards the call; ensure no exception is thrown.
        MetaUtils.setUseUnsafe(true);
        MetaUtils.setUseUnsafe(false);
    }

    @Test
    public void testDumptyEnumExists() {
        // Verify that the enum is accessible and has no values.
        assertEquals(0, Dumpty.values().length);
    }
}
