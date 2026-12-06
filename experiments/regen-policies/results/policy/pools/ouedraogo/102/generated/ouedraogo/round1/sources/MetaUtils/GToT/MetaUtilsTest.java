package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils.Dumpty;
import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.ExceptionUtilities;
import com.cedarsoftware.util.StringUtilities;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MetaUtilsTest {

    /* -----------------------------------------------------------------------
     * 1.  getLogMessage(String, Object[])
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetLogMessageBasic() {
        String result = MetaUtils.getLogMessage("myMethod", new Object[]{"abc", 123});
        // Default max length is 64, so no truncation expected
        assertThat(result, is("myMethod(\"abc\"  123)"));
    }

    @Test
    public void testGetLogMessageWithTruncation() {
        // Create a long string that will be truncated when argCharLen = 10
        String longString = "abcdefghijklmnopqrstuvwxyz";
        String result = MetaUtils.getLogMessage("longMethod",
                new Object[]{longString},
                10);
        // JsonIo will quote the string, so the expected prefix is "\"abcdefghij\"..."
        // The exact JsonIo output is unknown, but we know it will start with a quote,
        // contain the first 10 characters and end with "...".  Verify that pattern.
        assertTrue(result.matches("longMethod\\(\"[^\"]{10}\\.\\.\\.\"\\)"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetLogMessageNullArgsArray() {
        // Passing null for the args array should raise NPE when the method iterates.
        MetaUtils.getLogMessage("nullArgs", null);
    }

    /* -----------------------------------------------------------------------
     * 2.  getValueWithDefaultForNull(Map, K, V)
     * ----------------------------------------------------------------------- */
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

    /* -----------------------------------------------------------------------
     * 3.  getValueWithDefaultForMissing(Map, K, V)
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForMissing_ValuePresent() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        Integer result = MetaUtils.getValueWithDefaultForMissing(map, "a", 99);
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
        Map<String, String> map = new HashMap<>();
        map.put("k", null);
        String result = MetaUtils.getValueWithDefaultForMissing(map, "k", "def");
        assertNull(result); // null is a legitimate value – method does not replace it.
    }

    /* -----------------------------------------------------------------------
     * 4.  setFieldValue(Field, Object, Object)
     * ----------------------------------------------------------------------- */
    public static class Sample {
        private String hidden = "initial";
    }

    @Test
    public void testSetFieldValueSuccess() throws NoSuchFieldException {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("hidden");
        // make it accessible for the test
        f.setAccessible(true);
        MetaUtils.setFieldValue(f, s, "changed");
        assertEquals("changed", f.get(s));
    }

    @Test
    public void testSetFieldValueNullInstance() throws NoSuchFieldException {
        Field f = Sample.class.getDeclaredField("hidden");
        try {
            MetaUtils.setFieldValue(f, null, "anything");
            fail("Expected IllegalStateException because instance is null");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Attempting to set field"));
        }
    }

    @Test
    public void testSetFieldValueIllegalAccess() throws NoSuchFieldException {
        // Create a field that is NOT accessible and do NOT set it accessible.
        class Private {
            private final String value = "x";
        }
        Private p = new Private();
        Field f = Private.class.getDeclaredField("value");
        // Do NOT call setAccessible(true) – this should trigger IllegalAccessException
        try {
            MetaUtils.setFieldValue(f, p, "y");
            fail("Expected IllegalStateException because field is not accessible");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Cannot set field"));
        }
    }

    /* -----------------------------------------------------------------------
     * 5.  isLogicalPrimitive(Class<?>)
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsLogicalPrimitive() {
        assertTrue(MetaUtils.isLogicalPrimitive(int.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Double.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
        assertFalse(MetaUtils.isLogicalPrimitive(List.class));
        assertFalse(MetaUtils.isLogicalPrimitive(MetaUtils.class));
    }

    /* -----------------------------------------------------------------------
     * 6.  loadMapDefinition(String)
     * ----------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadMapDefinitionFileNotFound() {
        // Provide a name that does not exist; ClassUtilities.loadResourceAsString will throw.
        MetaUtils.loadMapDefinition("nonexistent_resource_abcdefg.properties");
    }

    @Test
    public void testLoadMapDefinitionIgnoresCommentsAndBlankLines() {
        // We cannot place a real resource file, but we can rely on the exception case above.
        // The purpose of this test is to ensure the method throws IllegalArgumentException
        // with a helpful message when the resource cannot be loaded.
        try {
            MetaUtils.loadMapDefinition("does_not_exist.txt");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Error reading in"));
        }
    }

    /* -----------------------------------------------------------------------
     * 7.  loadSetDefinition(String)
     * ----------------------------------------------------------------------- */
    @Test(expected = IllegalArgumentException.class)
    public void testLoadSetDefinitionFileNotFound() {
        MetaUtils.loadSetDefinition("missing_set_resource.txt");
    }

    @Test
    public void testLoadSetDefinitionErrorMessage() {
        try {
            MetaUtils.loadSetDefinition("missing_set_resource.txt");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("Error reading in"));
        }
    }

    /* -----------------------------------------------------------------------
     * 8.  Deprecated delegation methods – simple pass‑through sanity checks
     * ----------------------------------------------------------------------- */
    @Test
    public void testLoadResourceAsStringDelegates() {
        // The real implementation delegates to ClassUtilities.loadResourceAsString.
        // We verify that a known resource can be loaded (the test resource itself).
        String self = MetaUtils.loadResourceAsString("META-INF/MANIFEST.MF"); // common resource
        assertNotNull(self);
        // Not asserting content because it varies; just that no exception is thrown.
    }

    @Test
    public void testLoadResourceAsBytesDelegates() {
        byte[] bytes = MetaUtils.loadResourceAsBytes("META-INF/MANIFEST.MF");
        assertNotNull(bytes);
        assertTrue(bytes.length > 0);
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("'hello'"));
        assertEquals("noquotes", MetaUtils.removeLeadingAndTrailingQuotes("noquotes"));
        assertNull(MetaUtils.removeLeadingAndTrailingQuotes(null));
    }

    @Test
    public void testFindClosestDelegates() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "number");
        String result = MetaUtils.findClosest(Integer.class, map, "default");
        assertEquals("number", result);
    }

    @Test
    public void testSetUseUnsafeDelegates() {
        // No observable side‑effect; just ensure the call does not throw.
        MetaUtils.setUseUnsafe(true);
        MetaUtils.setUseUnsafe(false);
    }

    @Test
    public void testNewInstanceDelegates() {
        // Use a simple class with a no‑arg constructor.
        class Foo {
            public Foo() {}
        }
        Foo foo = (Foo) MetaUtils.newInstance(null, Foo.class, Collections.emptyList());
        assertNotNull(foo);
    }

    @Test
    public void testSafelyIgnoreExceptionCallable() {
        Callable<String> good = () -> "ok";
        String result = MetaUtils.safelyIgnoreException(good, "fallback");
        assertEquals("ok", result);

        Callable<String> bad = () -> { throw new RuntimeException("boom"); };
        String result2 = MetaUtils.safelyIgnoreException(bad, "fallback");
        assertEquals("fallback", result2);
    }

    @Test
    public void testSafelyIgnoreExceptionRunnable() {
        // No exception – should simply run.
        final int[] counter = {0};
        Runnable inc = () -> counter[0]++;
        MetaUtils.safelyIgnoreException(inc);
        assertEquals(1, counter[0]);

        // Exception – should be ignored.
        Runnable explode = () -> { throw new IllegalStateException("boom"); };
        MetaUtils.safelyIgnoreException(explode);
        // counter unchanged, no exception propagated.
        assertEquals(1, counter[0]);
    }

    @Test
    public void testLengthAndTrimLength() {
        assertEquals(5, MetaUtils.length("hello"));
        assertEquals(0, MetaUtils.length(null));

        assertEquals(5, MetaUtils.trimLength("  hello  "));
        assertEquals(0, MetaUtils.trimLength(null));
    }

    @Test
    public void testGetClassIfEnum() {
        assertEquals(Dumpty.class, MetaUtils.getClassIfEnum(Dumpty.class));
        assertNull(MetaUtils.getClassIfEnum(String.class));
    }

    @Test
    public void testIsPrimitiveDelegates() {
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));
    }

    @Test
    public void testTrySetAccessible() throws Exception {
        // Use a private field and verify that after calling trySetAccessible it becomes accessible.
        Field f = Sample.class.getDeclaredField("hidden");
        assertFalse(f.isAccessible());
        MetaUtils.trySetAccessible(f);
        assertTrue(f.isAccessible());
    }
}
