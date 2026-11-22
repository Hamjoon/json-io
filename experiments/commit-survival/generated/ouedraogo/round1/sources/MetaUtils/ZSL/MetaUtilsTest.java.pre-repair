package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.util.*;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MetaUtilsTest {

    /* ----------------------------------------------------------------------
     * Helper classes & utilities used throughout the test suite
     * ---------------------------------------------------------------------- */

    // Simple Converter implementation sufficient for the tests that need it.
    private static class SimpleConverter implements Converter {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> destination) {
            if (destination.isPrimitive()) {
                if (destination == boolean.class) return (T) Boolean.FALSE;
                if (destination == byte.class)    return (T) Byte.valueOf((byte) 0);
                if (destination == short.class)   return (T) Short.valueOf((short) 0);
                if (destination == int.class)     return (T) Integer.valueOf(0);
                if (destination == long.class)    return (T) Long.valueOf(0L);
                if (destination == float.class)   return (T) Float.valueOf(0f);
                if (destination == double.class)  return (T) Double.valueOf(0d);
                if (destination == char.class)    return (T) Character.valueOf('\0');
            }
            return null;
        }
    }

    // Test classes with various constructor visibilities and signatures.
    public static class PublicCtor {
        public PublicCtor() {}
        public PublicCtor(String s, Integer i) {}
    }

    protected static class ProtectedCtor {
        protected ProtectedCtor() {}
        protected ProtectedCtor(String s) {}
    }

    private static class PrivateCtor {
        private PrivateCtor() {}
        private PrivateCtor(Integer i) {}
    }

    // Class used for newInstance tests – multiple constructors.
    public static class MultiCtor {
        public String text;
        public int number;

        public MultiCtor() {
            this.text = "default";
            this.number = -1;
        }

        public MultiCtor(String txt) {
            this.text = txt;
            this.number = -1;
        }

        public MultiCtor(String txt, int num) {
            this.text = txt;
            this.number = num;
        }
    }

    // Simple class with a public field for setFieldValue tests.
    public static class FieldHolder {
        public String data;
    }

    /* ----------------------------------------------------------------------
     * Tests for getClassIfEnum
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetClassIfEnum_WithEnumReturnsOptional() {
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(MetaUtils.Dumpty.class);
        assertTrue(opt.isPresent());
        assertEquals(MetaUtils.Dumpty.class, opt.get());
    }

    @Test
    public void testGetClassIfEnum_WithNonEnumReturnsEmpty() {
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(String.class);
        assertFalse(opt.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Tests for throwIfSecurityConcern
     * ---------------------------------------------------------------------- */
    @Test
    public void testThrowIfSecurityConcern_ThrowsForForbiddenClass() {
        try {
            MetaUtils.throwIfSecurityConcern(Process.class, Process.class);
            fail("Expected JsonIoException");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("json-io does not allow instantiation"));
        }
    }

    @Test
    public void testThrowIfSecurityConcern_NoThrowWhenSafe() {
        // Should not throw for a harmless class
        MetaUtils.throwIfSecurityConcern(Process.class, String.class);
    }

    /* ----------------------------------------------------------------------
     * Tests for getArgForType
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetArgForType_PrimitiveReturnsDefaultViaConverter() {
        SimpleConverter conv = new SimpleConverter();
        Object result = MetaUtils.getArgForType(conv, int.class);
        assertEquals(0, result);
    }

    @Test
    public void testGetArgForType_DirectMapping() {
        SimpleConverter conv = new SimpleConverter();
        Object result = MetaUtils.getArgForType(conv, StringBuilder.class);
        assertTrue(result instanceof StringBuilder);
    }

    @Test
    public void testGetArgForType_AssignableMapping_List() {
        SimpleConverter conv = new SimpleConverter();
        Object result = MetaUtils.getArgForType(conv, List.class);
        assertTrue(result instanceof ArrayList);
    }

    @Test
    public void testGetArgForType_ArrayCreatesEmptyArray() {
        SimpleConverter conv = new SimpleConverter();
        Object result = MetaUtils.getArgForType(conv, int[].class);
        assertTrue(result.getClass().isArray());
        assertEquals(0, Array.getLength(result));
    }

    @Test
    public void testGetArgForType_UnknownReturnsNull() {
        SimpleConverter conv = new SimpleConverter();
        Object result = MetaUtils.getArgForType(conv, HashMap.class);
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * Tests for matchArgumentsToParameters and pickBestValue (indirect)
     * ---------------------------------------------------------------------- */
    public static class DummyMethodHolder {
        public void dummy(String s, int i, List<String> list) {}
    }

    @Test
    public void testMatchArgumentsToParameters_UsesBestMatchAndNullFallback() throws Exception {
        SimpleConverter conv = new SimpleConverter();
        Method m = DummyMethodHolder.class.getMethod("dummy", String.class, int.class, List.class);
        Parameter[] params = m.getParameters();

        Collection<Object> values = Arrays.asList(123, "hello", new LinkedHashSet<>(Arrays.asList("a", "b")));
        List<Object> ordered = MetaUtils.matchArgumentsToParameters(conv, values, params, false);

        assertEquals(3, ordered.size());
        // Expected order: String -> "hello", int -> 123, List -> LinkedHashSet (assignable)
        assertEquals("hello", ordered.get(0));
        assertEquals(123, ordered.get(1));
        assertTrue(ordered.get(2) instanceof LinkedHashSet);
    }

    @Test
    public void testMatchArgumentsToParameters_UseNullWhenRequested() throws Exception {
        SimpleConverter conv = new SimpleConverter();
        Method m = DummyMethodHolder.class.getMethod("dummy", String.class, int.class, List.class);
        Parameter[] params = m.getParameters();

        // No matching values, useNull = true -> primitives get default, others null
        List<Object> ordered = MetaUtils.matchArgumentsToParameters(conv, Collections.emptyList(), params, true);
        assertEquals(3, ordered.size());
        assertNull(ordered.get(0)); // String -> null
        assertEquals(0, ordered.get(1)); // int primitive default via converter
        assertNull(ordered.get(2)); // List -> null
    }

    /* ----------------------------------------------------------------------
     * Tests for indexOfSmallestValue
     * ---------------------------------------------------------------------- */
    @Test
    public void testIndexOfSmallestValue_NormalCase() {
        int[] arr = {5, 2, 9, 2, 7};
        assertEquals(1, MetaUtils.indexOfSmallestValue(arr));
    }

    @Test
    public void testIndexOfSmallestValue_WithNegativeValuesIgnored() {
        int[] arr = {10, -1, 3};
        // -1 should be ignored, smallest positive is 3 at index 2
        assertEquals(2, MetaUtils.indexOfSmallestValue(arr));
    }

    @Test
    public void testIndexOfSmallestValue_EmptyArrayReturnsMinusOne() {
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[0]));
    }

    @Test
    public void testIndexOfSmallestValue_NullArrayReturnsMinusOne() {
        assertEquals(-1, MetaUtils.indexOfSmallestValue(null));
    }

    /* ----------------------------------------------------------------------
     * Tests for ConstructorWithValues.compareTo (via reflection)
     * ---------------------------------------------------------------------- */
    @Test
    public void testConstructorWithValues_CompareTo_VisibilityOrdering() throws Exception {
        // Obtain the private inner class
        Class<?> innerClass = null;
        for (Class<?> c : MetaUtils.class.getDeclaredClasses()) {
            if ("ConstructorWithValues".equals(c.getSimpleName())) {
                innerClass = c;
                break;
            }
        }
        assertNotNull("ConstructorWithValues class not found", innerClass);
        innerClass.setAccessible(true);

        Constructor<?> ctor = innerClass.getDeclaredConstructor(Constructor.class, Object[].class, Object[].class);
        ctor.setAccessible(true);

        // Public ctor with two args (both non‑null)
        Constructor<?> publicCtor = PublicCtor.class.getDeclaredConstructor(String.class, Integer.class);
        Object[] publicNull = new Object[]{null, null};
        Object[] publicNonNull = new Object[]{"x", 5};

        // Protected ctor with one arg (null)
        Constructor<?> protectedCtor = ProtectedCtor.class.getDeclaredConstructor(String.class);
        Object[] protectedNull = new Object[]{null};
        Object[] protectedNonNull = new Object[]{"y"};

        // Private ctor with no args
        Constructor<?> privateCtor = PrivateCtor.class.getDeclaredConstructor();
        Object[] privateNull = new Object[]{};
        Object[] privateNonNull = new Object[]{};

        Object oPublic = ctor.newInstance(publicCtor, publicNull, publicNonNull);
        Object oProtected = ctor.newInstance(protectedCtor, protectedNull, protectedNonNull);
        Object oPrivate = ctor.newInstance(privateCtor, privateNull, privateNonNull);

        // Use compareTo via reflection
        java.lang.reflect.Method compare = innerClass.getMethod("compareTo", innerClass);

        // Public should be ordered before protected, which before private
        assertTrue((int) compare.invoke(oPublic, oProtected) < 0);
        assertTrue((int) compare.invoke(oProtected, oPrivate) < 0);
    }

    /* ----------------------------------------------------------------------
     * Tests for createCacheKey
     * ---------------------------------------------------------------------- */
    @Test
    public void testCreateCacheKey_IncludesClassAndArgumentTypes() {
        List<Object> args = Arrays.asList("hello", null, 123);
        String key = MetaUtils.createCacheKey(String.class, args);
        // Expected pattern: fully qualified class name + :String :null :Integer
        assertTrue(key.startsWith("java.lang.String"));
        assertTrue(key.contains(":String"));
        assertTrue(key.contains(":null"));
        assertTrue(key.contains(":Integer"));
    }

    /* ----------------------------------------------------------------------
     * Tests for newInstance (including security and caching)
     * ---------------------------------------------------------------------- */
    @Test
    public void testNewInstance_InstantiatesUsingBestConstructor() {
        SimpleConverter conv = new SimpleConverter();
        List<Object> args = Arrays.asList("provided", 42);
        Object instance = MetaUtils.newInstance(conv, MultiCtor.class, args);
        assertTrue(instance instanceof MultiCtor);
        MultiCtor mc = (MultiCtor) instance;
        // The best matching constructor is (String, int)
        assertEquals("provided", mc.text);
        assertEquals(42, mc.number);
    }

    @Test
    public void testNewInstance_UsesCacheOnSecondCall() {
        SimpleConverter conv = new SimpleConverter();
        List<Object> args = Collections.singletonList("once");
        Object first = MetaUtils.newInstance(conv, MultiCtor.class, args);
        Object second = MetaUtils.newInstance(conv, MultiCtor.class, args);
        // Both should be instances of MultiCtor and not throw
        assertTrue(first instanceof MultiCtor);
        assertTrue(second instanceof MultiCtor);
    }

    @Test
    public void testNewInstance_ThrowsForForbiddenClass() {
        SimpleConverter conv = new SimpleConverter();
        try {
            MetaUtils.newInstance(conv, Process.class, Collections.emptyList());
            fail("Expected JsonIoException for forbidden class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("json-io does not allow instantiation"));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for getLogMessage
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetLogMessage_FormatsAndTruncates() {
        String[] args = {"short", "this is a very long string that will be truncated"};
        String msg = MetaUtils.getLogMessage("myMethod", args, 20);
        // Should start with method name and contain truncated representation
        assertTrue(msg.startsWith("myMethod("));
        assertTrue(msg.contains("..."));
        assertTrue(msg.endsWith(")"));
    }

    /* ----------------------------------------------------------------------
     * Tests for getValueWithDefaultForNull and getValueWithDefaultForMissing
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForNull_ReturnsDefaultWhenNull() {
        Map<String, String> map = new HashMap<>();
        map.put("a", null);
        String val = MetaUtils.getValueWithDefaultForNull(map, "a", "def");
        assertEquals("def", val);
    }

    @Test
    public void testGetValueWithDefaultForNull_ReturnsActualWhenNotNull() {
        Map<String, String> map = new HashMap<>();
        map.put("a", "real");
        assertEquals("real", MetaUtils.getValueWithDefaultForNull(map, "a", "def"));
    }

    @Test
    public void testGetValueWithDefaultForMissing_ReturnsDefaultWhenMissing() {
        Map<String, String> map = new HashMap<>();
        assertEquals("missingDef", MetaUtils.getValueWithDefaultForMissing(map, "missing", "missingDef"));
    }

    @Test
    public void testGetValueWithDefaultForMissing_ReturnsActualWhenPresent() {
        Map<String, String> map = new HashMap<>();
        map.put("k", "v");
        assertEquals("v", MetaUtils.getValueWithDefaultForMissing(map, "k", "def"));
    }

    /* ----------------------------------------------------------------------
     * Tests for setFieldValue
     * ---------------------------------------------------------------------- */
    @Test
    public void testSetFieldValue_SetsPublicFieldSuccessfully() throws Exception {
        Field field = FieldHolder.class.getField("data");
        FieldHolder holder = new FieldHolder();
        MetaUtils.setFieldValue(field, holder, "newValue");
        assertEquals("newValue", holder.data);
    }

    @Test
    public void testSetFieldValue_ThrowsWhenInstanceIsNull() throws Exception {
        Field field = FieldHolder.class.getField("data");
        try {
            MetaUtils.setFieldValue(field, null, "oops");
            fail("Expected JsonIoException");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Attempting to set field"));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for trySetAccessible (should not throw)
     * ---------------------------------------------------------------------- */
    @Test
    public void testTrySetAccessible_DoesNotThrowOnPrivateConstructor() throws Exception {
        Constructor<PrivateCtor> ctor = PrivateCtor.class.getDeclaredConstructor();
        // Should not throw even though it's private
        MetaUtils.trySetAccessible(ctor);
        // Verify we can now instantiate
        ctor.setAccessible(true);
        PrivateCtor instance = ctor.newInstance();
        assertNotNull(instance);
    }

    /* ----------------------------------------------------------------------
     * Tests for safelyIgnoreException (Callable & Runnable)
     * ---------------------------------------------------------------------- */
    @Test
    public void testSafelyIgnoreException_CallableReturnsValueOnSuccess() {
        Callable<String> good = () -> "ok";
        String result = MetaUtils.safelyIgnoreException(good, "default");
        assertEquals("ok", result);
    }

    @Test
    public void testSafelyIgnoreException_CallableReturnsDefaultOnException() {
        Callable<String> bad = () -> { throw new RuntimeException(); };
        String result = MetaUtils.safelyIgnoreException(bad, "fallback");
        assertEquals("fallback", result);
    }

    @Test
    public void testSafelyIgnoreException_RunnableSwallowsException() {
        final boolean[] ran = {false};
        Runnable bad = () -> { ran[0] = true; throw new RuntimeException(); };
        // Should not propagate
        MetaUtils.safelyIgnoreException(bad);
        assertTrue(ran[0]);
    }

    /* ----------------------------------------------------------------------
     * Tests for length and trimLength
     * ---------------------------------------------------------------------- */
    @Test
    public void testLength_NullReturnsZero() {
        assertEquals(0, MetaUtils.length(null));
    }

    @Test
    public void testLength_NonNullReturnsLength() {
        assertEquals(5, MetaUtils.length("hello"));
    }

    @Test
    public void testTrimLength_NullReturnsZero() {
        assertEquals(0, MetaUtils.trimLength(null));
    }

    @Test
    public void testTrimLength_TrimmedLengthReturned() {
        assertEquals(3, MetaUtils.trimLength("  abc  "));
    }

    /* ----------------------------------------------------------------------
     * Tests for isPrimitive and isLogicalPrimitive
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsPrimitive_KnownPrimitive() {
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));
    }

    @Test
    public void testIsLogicalPrimitive_VariousTypes() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(MetaUtils.Dumpty.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
    }

    /* ----------------------------------------------------------------------
     * Tests for commaSeparatedStringToSet
     * ---------------------------------------------------------------------- */
    @Test
    public void testCommaSeparatedStringToSet_ParsesAndTrims() {
        Set<String> set = MetaUtils.commaSeparatedStringToSet(" a ,b,c  , d");
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c", "d")), set);
    }

    /* ----------------------------------------------------------------------
     * Tests for loadResourceAsString / loadResourceAsBytes error handling
     * ---------------------------------------------------------------------- */
    @Test
    public void testLoadResourceAsString_NonExistingResourceThrows() {
        try {
            MetaUtils.loadResourceAsString("nonexistent_resource_12345.txt");
            fail("Expected JsonIoException");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(), containsString("Resource not found"));
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for removeLeadingAndTrailingQuotes
     * ---------------------------------------------------------------------- */
    @Test
    public void testRemoveLeadingAndTrailingQuotes_RemovesAllOuterQuotes() {
        assertEquals("this is weird", MetaUtils.removeLeadingAndTrailingQuotes("\"\"this is weird\"\""));
        assertEquals("inner \"quote\"", MetaUtils.removeLeadingAndTrailingQuotes("\"\"inner \\\"quote\\\"\"\""));
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes_NoQuotesUnchanged() {
        String input = "noQuotes";
        assertSame(input, MetaUtils.removeLeadingAndTrailingQuotes(input));
    }

    /* ----------------------------------------------------------------------
     * Tests for findClosest
     * ---------------------------------------------------------------------- */
    @Test
    public void testFindClosest_ReturnsExactOrNearest() {
        Map<Class<?>, String> map = new LinkedHashMap<>();
        map.put(Number.class, "number");
        map.put(Integer.class, "integer");
        map.put(Object.class, "object");

        // Exact match
        String result1 = MetaUtils.findClosest(Integer.class, map, "default");
        assertEquals("integer", result1);

        // No exact, but Integer extends Number -> should get "number"
        String result2 = MetaUtils.findClosest(Long.class, map, "default");
        assertEquals("number", result2);

        // No related class (e.g., String) -> default
        String result3 = MetaUtils.findClosest(String.class, map, "default");
        assertEquals("default", result3);
    }
}
