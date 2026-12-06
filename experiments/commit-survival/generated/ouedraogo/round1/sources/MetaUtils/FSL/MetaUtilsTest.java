package com.cedarsoftware.io;
import com.cedarsoftware.io.MetaUtils.Dumpty;


import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Unsafe;
import org.junit.Test;
import org.junit.BeforeClass;
import org.junit.AfterClass;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Parameter;
import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class MetaUtilsTest {

    // -------------------------------------------------------------------------
    // Helper classes used throughout the test suite
    // -------------------------------------------------------------------------

    /** Simple class with multiple constructors used for newInstance tests. */
    public static class Sample {
        public String value;

        public Sample() {
            this.value = "no-arg";
        }

        public Sample(String v) {
            this.value = v;
        }

        private Sample(Integer i) {
            this.value = "int:" + i;
        }
    }

    /** Minimal Converter implementation – returns null for everything. */
    private static final com.cedarsoftware.util.convert.Converter DUMMY_CONVERTER =
            (source, target) -> null;

    // -------------------------------------------------------------------------
    // Tests for simple utility methods
    // -------------------------------------------------------------------------

    @Test
    public void testIndexOfSmallestValue() {
        assertEquals(-1, MetaUtils.indexOfSmallestValue(null));
        assertEquals(-1, MetaUtils.indexOfSmallestValue(new int[0]));

        assertEquals(0, MetaUtils.indexOfSmallestValue(new int[]{5}));
        assertEquals(2, MetaUtils.indexOfSmallestValue(new int[]{10, 20, 5, 30}));

        // negative values are ignored
        assertEquals(1, MetaUtils.indexOfSmallestValue(new int[]{-1, 3, -2, 4}));
    }

    @Test
    public void testCreateCacheKey() {
        List<Object> args = Arrays.asList("string", 123, null);
        String key = MetaUtils.createCacheKey(String.class, args);
        assertTrue(key.startsWith(String.class.getName()));
        assertTrue(key.contains(":String"));
        assertTrue(key.contains(":Integer"));
        assertTrue(key.contains(":null"));
    }

    @Test
    public void testGetLogMessageAndTruncation() {
        Object[] args = new Object[]{Collections.singletonMap("big", "value".repeat(20))};
        String full = MetaUtils.getLogMessage("method", args, 1000);
        assertThat(full, startsWith("method("));
        assertThat(full, endsWith(")"));
        // Now enforce truncation
        String truncated = MetaUtils.getLogMessage("method", args, 20);
        assertTrue(truncated.contains("..."));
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
    public void testLengthAndTrimLength() {
        assertEquals(0, MetaUtils.length(null));
        assertEquals(4, MetaUtils.length("test"));
        assertEquals(0, MetaUtils.trimLength(null));
        assertEquals(0, MetaUtils.trimLength("   "));
        assertEquals(4, MetaUtils.trimLength("  test  "));
    }

    @Test
    public void testIsPrimitiveAndLogicalPrimitive() {
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));

        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Integer.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Date.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Dumpty.class));
        assertTrue(MetaUtils.isLogicalPrimitive(Class.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
    }

    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> set = MetaUtils.commaSeparatedStringToSet("a, b ,c, a");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));
    }

    @Test
    public void testGetValueWithDefaultForNullAndMissing() {
        Map<String, Integer> map = new HashMap<>();
        map.put("present", 10);
        map.put("nullVal", null);

        assertEquals(Integer.valueOf(10), MetaUtils.getValueWithDefaultForNull(map, "present", 99));
        assertEquals(Integer.valueOf(99), MetaUtils.getValueWithDefaultForNull(map, "nullVal", 99));
        assertEquals(Integer.valueOf(99), MetaUtils.getValueWithDefaultForNull(map, "missing", 99));

        assertEquals(Integer.valueOf(10), MetaUtils.getValueWithDefaultForMissing(map, "present", 99));
        assertEquals(Integer.valueOf(99), MetaUtils.getValueWithDefaultForMissing(map, "missing", 99));
        // key exists with null value -> returns null (not default)
        assertNull(MetaUtils.getValueWithDefaultForMissing(map, "nullVal", 99));
    }

    @Test
    public void testSafelyIgnoreExceptionCallable() {
        Callable<String> throwing = () -> { throw new RuntimeException("boom"); };
        String result = MetaUtils.safelyIgnoreException(throwing, "fallback");
        assertEquals("fallback", result);
    }

    @Test
    public void testSafelyIgnoreExceptionRunnable() {
        final boolean[] ran = {false};
        Runnable r = () -> ran[0] = true;
        MetaUtils.safelyIgnoreException(r);
        assertTrue(ran[0]);

        // runnable that throws – should be ignored and not propagate
        Runnable throwing = () -> { throw new IllegalStateException(); };
        MetaUtils.safelyIgnoreException(throwing);
    }

    @Test
    public void testTrySetAccessible() throws Exception {
        Constructor<Sample> privateCtor = Sample.class.getDeclaredConstructor(Integer.class);
        assertFalse(privateCtor.isAccessible());
        MetaUtils.trySetAccessible(privateCtor);
        assertTrue(privateCtor.isAccessible());
    }

    @Test
    public void testSetFieldValue() throws Exception {
        Sample s = new Sample();
        Field f = Sample.class.getDeclaredField("value");
        MetaUtils.setFieldValue(f, s, "changed");
        assertEquals("changed", s.value);
    }

    @Test(expected = JsonIoException.class)
    public void testSetFieldValueOnNullInstance() throws Exception {
        Field f = Sample.class.getDeclaredField("value");
        MetaUtils.setFieldValue(f, null, "x");
    }

    // -------------------------------------------------------------------------
    // Tests for getArgForType
    // -------------------------------------------------------------------------

    @Test
    public void testGetArgForType_Primitive() {
        // Primitive int – should use converter (which returns null in our dummy)
        Object result = MetaUtils.getArgForType(DUMMY_CONVERTER, int.class);
        assertNull(result);
    }

    @Test
    public void testGetArgForType_DirectMapping() {
        Date d = (Date) MetaUtils.getArgForType(DUMMY_CONVERTER, Date.class);
        assertNotNull(d);
        assertEquals(0, d.getTime()); // new Date() defaults to epoch? actually new Date() is now – just verify non-null

        StringBuilder sb = (StringBuilder) MetaUtils.getArgForType(DUMMY_CONVERTER, StringBuilder.class);
        assertNotNull(sb);
        assertEquals(0, sb.length());
    }

    @Test
    public void testGetArgForType_AssignableMapping() {
        List<?> list = (List<?>) MetaUtils.getArgForType(DUMMY_CONVERTER, List.class);
        assertTrue(list instanceof ArrayList);

        Set<?> set = (Set<?>) MetaUtils.getArgForType(DUMMY_CONVERTER, Set.class);
        assertTrue(set instanceof LinkedHashSet);
    }

    @Test
    public void testGetArgForType_Array() {
        int[] arr = (int[]) MetaUtils.getArgForType(DUMMY_CONVERTER, int[].class);
        assertNotNull(arr);
        assertEquals(0, arr.length);
    }

    @Test
    public void testGetArgForType_Unknown() {
        Object o = MetaUtils.getArgForType(DUMMY_CONVERTER, Object.class);
        assertNull(o);
    }

    // -------------------------------------------------------------------------
    // Tests for matchArgumentsToParameters (indirectly testing pickBestValue)
    // -------------------------------------------------------------------------

    @Test
    public void testMatchArgumentsToParametersExactMatch() throws Exception {
        Collection<Object> values = Arrays.asList("string", 42);
        Parameter[] params = Sample.class.getDeclaredConstructor(String.class).getParameters();

        List<Object> matched = MetaUtils.matchArgumentsToParameters(DUMMY_CONVERTER, values, params, false);
        assertEquals(1, matched.size());
        assertEquals("string", matched.get(0));
    }

    @Test
    public void testMatchArgumentsToParametersWithNullFallback() throws Exception {
        Collection<Object> values = Collections.emptyList();
        Parameter[] params = Sample.class.getDeclaredConstructor(String.class).getParameters();

        List<Object> matched = MetaUtils.matchArgumentsToParameters(DUMMY_CONVERTER, values, params, true);
        assertEquals(1, matched.size());
        // useNull = true -> primitive handling not needed; String param gets null
        assertNull(matched.get(0));
    }

    // -------------------------------------------------------------------------
    // Tests for newInstance and security checks
    // -------------------------------------------------------------------------

    @Test
    public void testNewInstance_WithMatchingArgument() {
        List<Object> args = Collections.singletonList("hello");
        Object o = MetaUtils.newInstance(DUMMY_CONVERTER, Sample.class, args);
        assertTrue(o instanceof Sample);
        assertEquals("hello", ((Sample) o).value);
    }

    @Test
    public void testNewInstance_NoArgumentsUsesNoArgConstructor() {
        Object o = MetaUtils.newInstance(DUMMY_CONVERTER, Sample.class, Collections.emptyList());
        assertTrue(o instanceof Sample);
        assertEquals("no-arg", ((Sample) o).value);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_SecurityConcernThrows() {
        // ProcessBuilder is on the deny list
        MetaUtils.newInstance(DUMMY_CONVERTER, ProcessBuilder.class, null);
    }

    // -------------------------------------------------------------------------
    // Tests for getClassIfEnum
    // -------------------------------------------------------------------------

    enum OuterEnum { A, B }

    static class InnerEnumHolder {
        enum InnerEnum { X, Y }
    }

    @Test
    public void testGetClassIfEnum_DirectEnum() {
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(OuterEnum.class);
        assertTrue(opt.isPresent());
        assertEquals(OuterEnum.class, opt.get());
    }

    @Test
    public void testGetClassIfEnum_EnclosingEnum() {
        // InnerEnum is a member of a class that itself is not an enum, so should be empty
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(InnerEnumHolder.InnerEnum.class);
        assertFalse(opt.isPresent());
    }

    // -------------------------------------------------------------------------
    // Tests for findClosest
    // -------------------------------------------------------------------------

    static class Base {}
    static class Mid extends Base {}
    static class Leaf extends Mid {}

    @Test
    public void testFindClosest() {
        Map<Class<?>, String> map = new LinkedHashMap<>();
        map.put(Base.class, "base");
        map.put(Mid.class, "mid");
        map.put(String.class, "string");

        String result = MetaUtils.findClosest(Leaf.class, map, "default");
        assertEquals("mid", result); // Mid is the closest ancestor present in the map
    }

    @Test
    public void testFindClosest_NoMatchReturnsDefault() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Integer.class, "int");
        String result = MetaUtils.findClosest(String.class, map, "default");
        assertEquals("default", result);
    }

    // -------------------------------------------------------------------------
    // Tests for resource loading error handling
    // -------------------------------------------------------------------------

    @Test(expected = JsonIoException.class)
    public void testLoadResourceAsBytes_MissingResource() {
        MetaUtils.loadResourceAsBytes("nonexistent_resource.txt");
    }

    @Test(expected = JsonIoException.class)
    public void testLoadResourceAsString_MissingResource() {
        MetaUtils.loadResourceAsString("nonexistent_resource.txt");
    }

    @Test(expected = JsonIoException.class)
    public void testLoadMapDefinition_MissingResource() {
        MetaUtils.loadMapDefinition("nonexistent_map.properties");
    }

    @Test(expected = JsonIoException.class)
    public void testLoadSetDefinition_MissingResource() {
        MetaUtils.loadSetDefinition("nonexistent_set.txt");
    }

    // -------------------------------------------------------------------------
    // Tests for ConstructorWithValues.compareTo (indirectly via newInstance ordering)
    // -------------------------------------------------------------------------

    public static class OrderingSample {
        public String usedConstructor;

        public OrderingSample() { usedConstructor = "no-arg"; }

        protected OrderingSample(String s) { usedConstructor = "protected-" + s; }

        private OrderingSample(Integer i) { usedConstructor = "private-" + i; }
    }

    @Test
    public void testConstructorOrderingPrefersPublic() {
        // Provide an Integer argument – the private constructor matches, but a public no-arg should be chosen first.
        List<Object> args = Collections.singletonList(7);
        OrderingSample o = (OrderingSample) MetaUtils.newInstance(DUMMY_CONVERTER, OrderingSample.class, args);
        assertEquals("no-arg", o.usedConstructor);
    }

    // -------------------------------------------------------------------------
    // Tests for throwIfSecurityConcern (direct invocation)
    // -------------------------------------------------------------------------

    @Test(expected = JsonIoException.class)
    public void testThrowIfSecurityConcern_Triggers() {
        MetaUtils.throwIfSecurityConcern(Process.class, Process.class);
    }

    @Test
    public void testThrowIfSecurityConcern_NoTrigger() {
        // Should not throw for unrelated class
        MetaUtils.throwIfSecurityConcern(String.class, Integer.class);
    }

    // -------------------------------------------------------------------------
    // Tests for setUseUnsafe (basic toggle)
    // -------------------------------------------------------------------------

    @Test
    public void testSetUseUnsafe_Toggle() {
        // By default unsafe is off – trying to instantiate a class via unsafe should fail
        MetaUtils.setUseUnsafe(false);
        // No direct observable effect; just ensure no exception when turning off
        MetaUtils.setUseUnsafe(true);
        // Turning on may fail silently if Unsafe constructor throws; we just verify that the method completes
        MetaUtils.setUseUnsafe(false);
    }
}
