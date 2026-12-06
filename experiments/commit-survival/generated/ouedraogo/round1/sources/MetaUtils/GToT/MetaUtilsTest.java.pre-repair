package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class MetaUtilsTest {

    /*** Helper Converter implementation used in many tests ***/
    private static class SimpleConverter implements Converter {
        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object value, Class<T> type) {
            // Very small subset: return default primitive values, otherwise null
            if (type.isPrimitive()) {
                if (type == boolean.class) return (T) Boolean.FALSE;
                if (type == byte.class) return (T) Byte.valueOf((byte) 0);
                if (type == short.class) return (T) Short.valueOf((short) 0);
                if (type == int.class) return (T) Integer.valueOf(0);
                if (type == long.class) return (T) Long.valueOf(0L);
                if (type == float.class) return (T) Float.valueOf(0f);
                if (type == double.class) return (T) Double.valueOf(0d);
                if (type == char.class) return (T) Character.valueOf('\0');
            }
            return null;
        }
    }

    private final Converter converter = new SimpleConverter();

    /* ---------------------------------------------------------------------- */
    /*  1. setUseUnsafe / tryUnsafeInstantiation                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSetUseUnsafeEnablesUnsafe() {
        MetaUtils.setUseUnsafe(true);
        // The unsafe instance is private; we just verify that no exception is thrown.
        // Subsequent call to newInstance on a class without a public ctor will succeed via unsafe.
        class PrivateClass {
            private PrivateClass() {}
        }
        Object o = MetaUtils.newInstance(converter, PrivateClass.class, Collections.emptyList());
        assertNotNull("Instance should be created via unsafe", o);
        assertTrue(o instanceof PrivateClass);
        // Reset for other tests
        MetaUtils.setUseUnsafe(false);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstanceSecurityConcernProcessBuilder() {
        MetaUtils.newInstance(converter, ProcessBuilder.class, Collections.emptyList());
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstanceCannotInstantiateInterface() {
        MetaUtils.newInstance(converter, List.class, Collections.emptyList());
    }

    /* ---------------------------------------------------------------------- */
    /*  2. getClassIfEnum                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetClassIfEnum() {
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(Thread.State.class);
        assertTrue(opt.isPresent());
        assertEquals(Thread.State.class, opt.get());

        Optional<Class<?>> notEnum = MetaUtils.getClassIfEnum(String.class);
        assertFalse(notEnum.isPresent());

        // Enum defined inside another enum (synthetic case)
        enum Outer { INNER }
        Optional<Class<?>> inner = MetaUtils.getClassIfEnum(Outer.INNER.getClass());
        assertTrue(inner.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  3. indexOfSmallestValue                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIndexOfSmallestValueNormal() {
        int[] arr = {5, 2, 9, 2, 3};
        int idx = MetaUtils.indexOfSmallestValue(arr);
        // first occurrence of smallest positive value (2) is index 1
        assertEquals(1, idx);
    }

    @Test
    public void testIndexOfSmallestValueAllNegativeOrEmpty() {
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[]{}));
        assertEquals(-1, MetaUtils.indexOfSmallestValue(null));
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[]{-5, -2, -3}));
    }

    /* ---------------------------------------------------------------------- */
    /*  4. createCacheKey                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCreateCacheKey() {
        List<Object> args = Arrays.asList("foo", 10, null);
        String key = MetaUtils.createCacheKey(String.class, args);
        assertTrue(key.startsWith("java.lang.String"));
        assertTrue(key.contains(":String"));
        assertTrue(key.contains(":Integer"));
        assertTrue(key.contains(":null"));
    }

    /* ---------------------------------------------------------------------- */
    /*  5. getLogMessage (both overloads)                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetLogMessageSimple() {
        String msg = MetaUtils.getLogMessage("myMethod", new Object[]{1, "abc"});
        assertTrue(msg.startsWith("myMethod("));
        assertTrue(msg.contains("1"));
        assertTrue(msg.contains("abc"));
        assertTrue(msg.endsWith(")"));
    }

    @Test
    public void testGetLogMessageTruncation() {
        // Create a long string argument
        char[] chars = new char[200];
        Arrays.fill(chars, 'x');
        String longStr = new String(chars);
        String msg = MetaUtils.getLogMessage("big", new Object[]{longStr}, 20);
        // Should be truncated with "..."
        assertTrue(msg.contains("..."));
    }

    /* ---------------------------------------------------------------------- */
    /*  6. getValueWithDefaultForNull / getValueWithDefaultForMissing          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testGetValueWithDefaultForNull() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", null);
        map.put("b", 5);
        assertEquals(Integer.valueOf(10), MetaUtils.getValueWithDefaultForNull(map, "a", 10));
        assertEquals(Integer.valueOf(5), MetaUtils.getValueWithDefaultForNull(map, "b", 10));
        assertEquals(Integer.valueOf(20), MetaUtils.getValueWithDefaultForNull(map, "c", 20));
    }

    @Test
    public void testGetValueWithDefaultForMissing() {
        Map<String, Integer> map = new HashMap<>();
        map.put("a", null);
        assertEquals(Integer.valueOf(7), MetaUtils.getValueWithDefaultForMissing(map, "a", 7));
        assertEquals(Integer.valueOf(8), MetaUtils.getValueWithDefaultForMissing(map, "b", 8));
    }

    /* ---------------------------------------------------------------------- */
    /*  7. setFieldValue / exception handling                                   */
    /* ---------------------------------------------------------------------- */
    static class SimpleBean {
        public int value;
    }

    @Test
    public void testSetFieldValueSuccess() throws NoSuchFieldException {
        SimpleBean bean = new SimpleBean();
        Field f = SimpleBean.class.getField("value");
        MetaUtils.setFieldValue(f, bean, 42);
        assertEquals(42, bean.value);
    }

    @Test(expected = JsonIoException.class)
    public void testSetFieldValueNullInstance() throws NoSuchFieldException {
        Field f = SimpleBean.class.getField("value");
        MetaUtils.setFieldValue(f, null, 5);
    }

    /* ---------------------------------------------------------------------- */
    /*  8. trySetAccessible / safelyIgnoreException (Callable & Runnable)     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testTrySetAccessibleDoesNotThrow() throws NoSuchMethodException {
        Constructor<String> ctor = String.class.getDeclaredConstructor(byte[].class, int.class, int.class);
        // Private constructor – we just ensure no exception bubbles up
        MetaUtils.trySetAccessible(ctor);
    }

    @Test
    public void testSafelyIgnoreExceptionCallable() {
        String result = MetaUtils.safelyIgnoreException(() -> {
            throw new IOException("boom");
        }, "fallback");
        assertEquals("fallback", result);
    }

    @Test
    public void testSafelyIgnoreExceptionRunnable() {
        // No exception should propagate
        MetaUtils.safelyIgnoreException(() -> {
            throw new RuntimeException("ignored");
        });
        // If we reach here, test passes
    }

    /* ---------------------------------------------------------------------- */
    /*  9. length / trimLength                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testLengthAndTrimLength() {
        assertEquals(0, MetaUtils.length(null));
        assertEquals(5, MetaUtils.length("hello"));
        assertEquals(0, MetaUtils.trimLength(null));
        assertEquals(0, MetaUtils.trimLength("   "));
        assertEquals(3, MetaUtils.trimLength("  abc  "));
    }

    /* ---------------------------------------------------------------------- */
    /* 10. isPrimitive / isLogicalPrimitive                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testIsPrimitive() {
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertTrue(MetaUtils.isPrimitive(boolean.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));
    }

    @Test
    public void testIsLogicalPrimitive() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Thread.State.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
    }

    /* ---------------------------------------------------------------------- */
    /* 11. commaSeparatedStringToSet                                             */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> set = MetaUtils.commaSeparatedStringToSet("a, b ,c");
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c")), set);
    }

    /* ---------------------------------------------------------------------- */
    /* 12. loadMapDefinition / loadSetDefinition (error paths)                 */
    /* ---------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testLoadMapDefinitionMissingResource() {
        MetaUtils.loadMapDefinition("nonexistent.map");
    }

    @Test(expected = JsonIoException.class)
    public void testLoadSetDefinitionMissingResource() {
        MetaUtils.loadSetDefinition("nonexistent.set");
    }

    /* ---------------------------------------------------------------------- */
    /* 13. loadResourceAsString / loadResourceAsBytes (missing resource)      */
    /* ---------------------------------------------------------------------- */
    @Test(expected = JsonIoException.class)
    public void testLoadResourceAsStringMissing() {
        MetaUtils.loadResourceAsString("no.such.resource");
    }

    @Test(expected = JsonIoException.class)
    public void testLoadResourceAsBytesMissing() {
        MetaUtils.loadResourceAsBytes("no.such.resource");
    }

    /* ---------------------------------------------------------------------- */
    /* 14. removeLeadingAndTrailingQuotes                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testRemoveLeadingAndTrailingQuotes() {
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("'''hello'''"));
        assertEquals("he\"llo", MetaUtils.removeLeadingAndTrailingQuotes("\"he\\\"llo\""));
        assertEquals("", MetaUtils.removeLeadingAndTrailingQuotes("\"\""));
        assertEquals("noquotes", MetaUtils.removeLeadingAndTrailingQuotes("noquotes"));
    }

    /* ---------------------------------------------------------------------- */
    /* 15. findClosest                                                          */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testFindClosest() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        map.put(Object.class, "Object");

        String result = MetaUtils.findClosest(Double.class, map, "default");
        // Double extends Number, so Number is the closest (Integer is not a supertype)
        assertEquals("Number", result);

        String direct = MetaUtils.findClosest(Integer.class, map, "default");
        assertEquals("Integer", direct);

        String fallback = MetaUtils.findClosest(String.class, map, "default");
        assertEquals("default", fallback);
    }

    /* ---------------------------------------------------------------------- */
    /* 16. matchArgumentsToParameters                                            */
    /* ---------------------------------------------------------------------- */
    static class MultiCtor {
        public String a;
        public int b;
        public List<String> list;

        public MultiCtor() { }

        public MultiCtor(String a) { this.a = a; }

        public MultiCtor(String a, int b) { this.a = a; this.b = b; }

        public MultiCtor(String a, int b, List<String> list) { this.a = a; this.b = b; this.list = list; }
    }

    @Test
    public void testMatchArgumentsToParametersExactMatch() throws Exception {
        Constructor<MultiCtor> ctor = MultiCtor.class.getConstructor(String.class, int.class, List.class);
        Parameter[] params = ctor.getParameters();

        Collection<Object> supplied = Arrays.asList("txt", 7, Arrays.asList("x", "y"));
        List<Object> matched = MetaUtils.matchArgumentsToParameters(converter, supplied, params, false);
        assertEquals(3, matched.size());
        assertEquals("txt", matched.get(0));
        assertEquals(7, matched.get(1));
        assertEquals(Arrays.asList("x", "y"), matched.get(2));
    }

    @Test
    public void testMatchArgumentsToParametersWithDefaults() throws Exception {
        Constructor<MultiCtor> ctor = MultiCtor.class.getConstructor(String.class, int.class);
        Parameter[] params = ctor.getParameters();

        // Only supply a String; int should be obtained via getArgForType (default 0)
        Collection<Object> supplied = Collections.singletonList("onlyString");
        List<Object> matched = MetaUtils.matchArgumentsToParameters(converter, supplied, params, false);
        assertEquals(2, matched.size());
        assertEquals("onlyString", matched.get(0));
        assertEquals(Integer.valueOf(0), matched.get(1));
    }

    /* ---------------------------------------------------------------------- */
    /* 17. newInstance happy path                                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testNewInstanceUsingNoArgConstructor() {
        Object o = MetaUtils.newInstance(converter, ArrayList.class, Collections.emptyList());
        assertTrue(o instanceof ArrayList);
    }

    @Test
    public void testNewInstanceWithArgumentMatching() {
        List<Object> args = Arrays.asList("val", 99);
        Object o = MetaUtils.newInstance(converter, MultiCtor.class, args);
        assertTrue(o instanceof MultiCtor);
        MultiCtor mc = (MultiCtor) o;
        assertEquals("val", mc.a);
        assertEquals(99, mc.b);
        // list should be default (null) because not supplied
        assertNull(mc.list);
    }
}
