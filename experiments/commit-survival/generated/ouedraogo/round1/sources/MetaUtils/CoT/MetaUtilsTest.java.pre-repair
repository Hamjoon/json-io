package com.cedarsoftware.io;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MetaUtilsTest {

    private Converter converter;

    @Before
    public void setUp() {
        // The library provides a default constructor for Converter
        converter = new Converter();
        // Ensure unsafe is turned off for all tests (global static state)
        MetaUtils.setUseUnsafe(false);
    }

    @After
    public void tearDown() {
        MetaUtils.setUseUnsafe(false);
    }

    /* ---------------------------------------------------------------------- */
    /* 1.  Public method signatures (extracted for reference)                */
    /* ---------------------------------------------------------------------- */
    // public static void setUseUnsafe(boolean state)
    // public static Optional<Class<?>> getClassIfEnum(Class<?> c)
    // public static List<Object> matchArgumentsToParameters(Converter converter,
    //        Collection<Object> values, Parameter[] parameterTypes, boolean useNull)
    // public static int indexOfSmallestValue(int[] array)
    // public static Object newInstance(Converter converter, Class<?> c,
    //        Collection<?> argumentValues)
    // public static String createCacheKey(Class<?> c, Collection<?> args)
    // public static String getLogMessage(String methodName, Object[] args)
    // public static String getLogMessage(String methodName, Object[] args, int argCharLen)
    // public static <K,V> V getValueWithDefaultForNull(Map map, K key, V defaultValue)
    // public static <K,V> V getValueWithDefaultForMissing(Map map, K key, V defaultValue)
    // public static void setFieldValue(Field field, Object instance, Object value)
    // public static void trySetAccessible(AccessibleObject object)
    // public static <T> T safelyIgnoreException(Callable<T> callable, T defaultValue)
    // public static void safelyIgnoreException(Runnable runnable)
    // public static int length(String s)
    // public static int trimLength(String s)
    // public static boolean isPrimitive(Class<?> c)
    // public static boolean isLogicalPrimitive(Class<?> c)
    // static Set<String> commaSeparatedStringToSet(String commaSeparatedString)
    // public static Map<String,String> loadMapDefinition(String resName)
    // public static Set<String> loadSetDefinition(String resName)
    // public static String loadResourceAsString(String resourceName)
    // public static byte[] loadResourceAsBytes(String resourceName)
    // public static String removeLeadingAndTrailingQuotes(String input)
    // public static <T> T findClosest(Class<?> clazz, Map<Class<?>,T> workerClasses, T defaultClass)

    /* ---------------------------------------------------------------------- */
    /* 2.  Basic functionality tests                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetUseUnsafe_TogglesFlagWithoutException() {
        // Turn on – should not throw
        MetaUtils.setUseUnsafe(true);
        // Turn off – should not throw
        MetaUtils.setUseUnsafe(false);
    }

    @Test
    public void testGetClassIfEnum_WithEnumAndNestedEnum() {
        // Direct enum
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(TestEnum.class);
        assertTrue(opt.isPresent());
        assertEquals(TestEnum.class, opt.get());

        // Nested enum inside a non‑enum class
        Optional<Class<?>> optNested = MetaUtils.getClassIfEnum(NestedEnumHolder.InnerEnum.class);
        assertTrue(optNested.isPresent());
        assertEquals(NestedEnumHolder.class, optNested.get());

        // Non‑enum class returns empty
        assertFalse(MetaUtils.getClassIfEnum(String.class).isPresent());
    }

    @Test(expected = NullPointerException.class)
    public void testGetClassIfEnum_NullArgument() {
        MetaUtils.getClassIfEnum(null);
    }

    @Test
    public void testIndexOfSmallestValue_NormalAndEdgeCases() {
        int[] normal = {5, 2, 9, 2, 7};
        assertThat(MetaUtils.indexOfSmallestValue(normal), anyOf(is(1), is(3)));

        int[] containsNegatives = {3, -1, 4};
        assertEquals(0, MetaUtils.indexOfSmallestValue(containsNegatives)); // -1 ignored

        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[0]));
        assertEquals(-1, MetaUtils.indexOfSmallestValue(null));
    }

    @Test
    public void testMatchArgumentsToParameters_BasicMatching() throws Exception {
        // Method: public void sample(Integer i, String s)
        MethodSample sample = new MethodSample();
        Parameter[] params = sample.getClass()
                .getMethod("sampleMethod", Integer.class, String.class)
                .getParameters();

        List<Object> values = Arrays.asList("hello", 42);
        List<Object> ordered = MetaUtils.matchArgumentsToParameters(converter, values, params, false);

        assertEquals(2, ordered.size());
        // Expect Integer first (42) then String ("hello")
        assertTrue(ordered.get(0) instanceof Integer);
        assertEquals(42, ordered.get(0));
        assertTrue(ordered.get(1) instanceof String);
        assertEquals("hello", ordered.get(1));
    }

    @Test
    public void testMatchArgumentsToParameters_UseNullAndDefaults() throws Exception {
        // Method: public void primitiveMethod(int i, String s)
        PrimitiveSample sample = new PrimitiveSample();
        Parameter[] params = sample.getClass()
                .getMethod("primitiveMethod", int.class, String.class)
                .getParameters();

        // No supplied values, useNull = false -> defaults for primitive and null for String
        List<Object> ordered = MetaUtils.matchArgumentsToParameters(converter, Collections.emptyList(), params, false);
        assertEquals(2, ordered.size());
        assertEquals(0, ordered.get(0)); // default int from converter
        assertNull(ordered.get(1));

        // useNull = true -> null for non‑primitive, but primitive still gets default via converter
        ordered = MetaUtils.matchArgumentsToParameters(converter, Collections.emptyList(), params, true);
        assertEquals(2, ordered.size());
        assertEquals(0, ordered.get(0));
        assertNull(ordered.get(1));
    }

    @Test
    public void testCreateCacheKey_VariousArguments() {
        List<Object> args = Arrays.asList("abc", null, 123);
        String key = MetaUtils.createCacheKey(String.class, args);
        assertEquals("java.lang.String:String:null:Integer", key);
    }

    @Test
    public void testGetLogMessage_Truncation() {
        String longString = "abcdefghijklmnopqrstuvwxyz";
        String[] args = {longString};
        String msg = MetaUtils.getLogMessage("testMethod", args, 10);
        // JsonIo will produce a quoted JSON string; we just verify that it ends with "..."
        assertTrue(msg.startsWith("testMethod("));
        assertTrue(msg.contains("..."));
        assertTrue(msg.endsWith(")"));
    }

    @Test
    public void testGetValueWithDefaultForNullAndMissing() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", null);
        map.put("b", 2);

        assertEquals(Integer.valueOf(99), MetaUtils.getValueWithDefaultForNull(map, "a", 99));
        assertEquals(Integer.valueOf(2), MetaUtils.getValueWithDefaultForNull(map, "b", 99));
        assertEquals(Integer.valueOf(99), MetaUtils.getValueWithDefaultForMissing(map, "c", 99));
        assertEquals(Integer.valueOf(2), MetaUtils.getValueWithDefaultForMissing(map, "b", 99));
    }

    @Test
    public void testSetFieldValue_AndTrySetAccessible() throws Exception {
        PrivateFields target = new PrivateFields();
        Field f = PrivateFields.class.getDeclaredField("secret");
        // initially not accessible
        assertFalse(f.canAccess(target));
        MetaUtils.trySetAccessible(f);
        assertTrue(f.canAccess(target));

        MetaUtils.setFieldValue(f, target, "newSecret");
        assertEquals("newSecret", target.getSecret());
    }

    @Test(expected = JsonIoException.class)
    public void testSetFieldValue_NullInstanceThrows() throws Exception {
        PrivateFields target = new PrivateFields();
        Field f = PrivateFields.class.getDeclaredField("secret");
        MetaUtils.trySetAccessible(f);
        MetaUtils.setFieldValue(f, null, "boom");
    }

    @Test
    public void testSafelyIgnoreException_CallableAndRunnable() {
        Callable<String> badCallable = () -> { throw new RuntimeException("bad"); };
        String result = MetaUtils.safelyIgnoreException(badCallable, "default");
        assertEquals("default", result);

        final boolean[] ran = {false};
        Runnable badRunnable = () -> { ran[0] = true; throw new RuntimeException("bad"); };
        MetaUtils.safelyIgnoreException(badRunnable);
        assertTrue(ran[0]); // runnable executed, exception ignored
    }

    @Test
    public void testLengthAndTrimLength() {
        assertEquals(0, MetaUtils.length(null));
        assertEquals(3, MetaUtils.length("abc"));

        assertEquals(0, MetaUtils.trimLength(null));
        assertEquals(0, MetaUtils.trimLength("   "));
        assertEquals(3, MetaUtils.trimLength("  abc  "));
    }

    @Test
    public void testIsPrimitiveAndIsLogicalPrimitive() {
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));

        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(TestEnum.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));

        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
    }

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> set = MetaUtils.commaSeparatedStringToSet(" a, b ,c ,  d ");
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c", "d")), set);
    }

    @Test(expected = JsonIoException.class)
    public void testLoadResourceAsBytes_NotFoundThrows() {
        MetaUtils.loadResourceAsBytes("nonexistent_resource.txt");
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("'''hello'''"));
        assertEquals("he\"llo", MetaUtils.removeLeadingAndTrailingQuotes("\"he\"llo\""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("noquotes", MetaUtils.removeLeadingAndTrailingQuotes("noquotes"));
    }

    @Test
    public void testFindClosest() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        map.put(Object.class, "Object");

        String result = MetaUtils.findClosest(Double.class, map, "Default");
        // Closest superclass to Double among map keys is Number
        assertEquals("Number", result);

        result = MetaUtils.findClosest(String.class, map, "Default");
        // No superclass in map, should return default
        assertEquals("Default", result);
    }

    /* ---------------------------------------------------------------------- */
    /* 3.  newInstance tests – constructor selection and security checks       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNewInstance_NoArgsUsesNoArgConstructor() {
        Object o = MetaUtils.newInstance(converter, SimpleClass.class, null);
        assertTrue(o instanceof SimpleClass);
        assertEquals("no-arg", ((SimpleClass) o).getCreatedBy());
    }

    @Test
    public void testNewInstance_WithMatchingArgument() {
        List<Object> args = Collections.singletonList("hello");
        Object o = MetaUtils.newInstance(converter, SimpleClass.class, args);
        assertTrue(o instanceof SimpleClass);
        assertEquals("hello", ((SimpleClass) o).getCreatedBy());
    }

    @Test
    public void testNewInstance_ProtectedConstructorChosenWhenNoPublicMatch() {
        List<Object> args = Collections.singletonList(42);
        Object o = MetaUtils.newInstance(converter, SimpleClass.class, args);
        // Since there is a public String constructor that matches, the protected int
        // constructor is only used when no public match exists.
        // Provide an int but no String to force protected constructor.
        List<Object> intArg = Collections.singletonList(7);
        Object o2 = MetaUtils.newInstance(converter, SimpleClass.class, intArg);
        assertTrue(o2 instanceof SimpleClass);
        assertEquals("int:7", ((SimpleClass) o2).getCreatedBy());
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_SecurityConcernProcessBuilder() {
        MetaUtils.newInstance(converter, ProcessBuilder.class, Collections.emptyList());
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_InterfaceCannotBeInstantiated() {
        MetaUtils.newInstance(converter, List.class, Collections.emptyList());
    }

    /* ---------------------------------------------------------------------- */
    /* 4.  Helper classes used in tests                                      */
    /* ---------------------------------------------------------------------- */

    // Simple enum for getClassIfEnum tests
    enum TestEnum { ONE, TWO }

    // Holder for a nested enum (inner enum inside a non‑enum class)
    static class NestedEnumHolder {
        enum InnerEnum { A, B }
    }

    // Sample class with a method used to obtain Parameter[] objects
    public static class MethodSample {
        public void sampleMethod(Integer i, String s) { /* no‑op */ }
    }

    // Sample class with primitive parameters
    public static class PrimitiveSample {
        public void primitiveMethod(int i, String s) { /* no‑op */ }
    }

    // Class with multiple constructors of varying visibility
    public static class SimpleClass {
        private final String createdBy;

        public SimpleClass() {
            this.createdBy = "no-arg";
        }

        public SimpleClass(String s) {
            this.createdBy = s;
        }

        protected SimpleClass(Integer i) {
            this.createdBy = "int:" + i;
        }

        private SimpleClass(Double d) {
            this.createdBy = "double:" + d;
        }

        public String getCreatedBy() {
            return createdBy;
        }
    }

    // Class with a private field for setFieldValue tests
    public static class PrivateFields {
        private String secret = "initial";

        public String getSecret() {
            return secret;
        }
    }
}
