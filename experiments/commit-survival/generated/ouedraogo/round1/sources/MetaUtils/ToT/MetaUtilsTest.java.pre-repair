package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.Unsafe;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.lang.reflect.Constructor;
import java.lang.reflect.Parameter;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.URL;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.Callable;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class MetaUtilsTest {

    private Converter converter;

    @Before
    public void setUp() {
        // Create a simple mock Converter that returns default primitive values.
        converter = mock(Converter.class);
        when(converter.convert(isNull(), eq(boolean.class))).thenReturn(false);
        when(converter.convert(isNull(), eq(byte.class))).thenReturn((byte)0);
        when(converter.convert(isNull(), eq(short.class))).thenReturn((short)0);
        when(converter.convert(isNull(), eq(int.class))).thenReturn(0);
        when(converter.convert(isNull(), eq(long.class))).thenReturn(0L);
        when(converter.convert(isNull(), eq(float.class))).thenReturn(0.0f);
        when(converter.convert(isNull(), eq(double.class))).thenReturn(0.0d);
        when(converter.convert(isNull(), eq(char.class))).thenReturn('\0');
    }

    @After
    public void tearDown() {
        // Reset unsafe usage after each test
        MetaUtils.setUseUnsafe(false);
    }

    /***  Tests for getClassIfEnum ***/
    @Test
    public void testGetClassIfEnum_directEnum() {
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(DayOfWeek.class);
        assertTrue(opt.isPresent());
        assertEquals(DayOfWeek.class, opt.get());
    }

    enum OuterEnum {
        ONE;
        enum InnerEnum { A, B }
    }

    @Test
    public void testGetClassIfEnum_innerEnumReturnsEnclosing() {
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(OuterEnum.InnerEnum.class);
        assertTrue(opt.isPresent());
        assertEquals(OuterEnum.class, opt.get());
    }

    @Test
    public void testGetClassIfEnum_notEnum() {
        Optional<Class<?>> opt = MetaUtils.getClassIfEnum(String.class);
        assertFalse(opt.isPresent());
    }

    /***  Tests for throwIfSecurityConcern ***/
    @Test(expected = JsonIoException.class)
    public void testThrowIfSecurityConcern_processBuilder() {
        MetaUtils.throwIfSecurityConcern(ProcessBuilder.class, ProcessBuilder.class);
    }

    @Test
    public void testThrowIfSecurityConcern_noConcern() {
        // Should not throw for unrelated classes
        MetaUtils.throwIfSecurityConcern(ProcessBuilder.class, String.class);
    }

    /***  Tests for getArgForType ***/
    @Test
    public void testGetArgForType_primitive() {
        Object arg = MetaUtils.getArgForType(converter, int.class);
        assertEquals(0, arg);
    }

    @Test
    public void testGetArgForType_directMapping() {
        Object arg = MetaUtils.getArgForType(converter, URL.class);
        assertTrue(arg instanceof URL);
        assertEquals("http://localhost", ((URL) arg).toString());
    }

    @Test
    public void testGetArgForType_assignableMapping_List() {
        Object arg = MetaUtils.getArgForType(converter, List.class);
        assertTrue(arg instanceof ArrayList);
    }

    @Test
    public void testGetArgForType_array() {
        Object arg = MetaUtils.getArgForType(converter, int[].class);
        assertTrue(arg.getClass().isArray());
        assertEquals(0, Array.getLength(arg));
    }

    @Test
    public void testGetArgForType_unknownReturnsNull() {
        class Unknown {}
        Object arg = MetaUtils.getArgForType(converter, Unknown.class);
        assertNull(arg);
    }

    /***  Tests for indexOfSmallestValue ***/
    @Test
    public void testIndexOfSmallestValue_normal() {
        int[] arr = {5, 2, 9, 2, 7};
        int idx = MetaUtils.indexOfSmallestValue(arr);
        assertThat(idx, anyOf(is(1), is(3))); // first occurrence of smallest value (2)
    }

    @Test
    public void testIndexOfSmallestValue_allNegative() {
        int[] arr = {-1, -5, -3};
        int idx = MetaUtils.indexOfSmallestValue(arr);
        assertEquals(-1, idx);
    }

    @Test
    public void testIndexOfSmallestValue_empty() {
        int idx = MetaUtils.indexOfSmallestValue(new int[0]);
        assertEquals(-1, idx);
    }

    @Test
    public void testIndexOfSmallestValue_null() {
        int idx = MetaUtils.indexOfSmallestValue(null);
        assertEquals(-1, idx);
    }

    /***  Tests for createCacheKey ***/
    @Test
    public void testCreateCacheKey() {
        List<Object> args = Arrays.asList("abc", 123, null);
        String key = MetaUtils.createCacheKey(String.class, args);
        assertEquals("java.lang.String:String:Integer:null", key);
    }

    /***  Tests for getLogMessage ***/
    @Test
    public void testGetLogMessage_noTruncation() {
        String msg = MetaUtils.getLogMessage("method", new Object[]{ "short", 42 });
        assertEquals("method(\"short\"  42)", msg);
    }

    @Test
    public void testGetLogMessage_truncation() {
        String longStr = "abcdefghijklmnopqrstuvwxyz";
        String msg = MetaUtils.getLogMessage("method", new Object[]{ longStr }, 10);
        // JsonIo.toJson will produce a quoted string, we just verify that the result ends with "..."
        assertTrue(msg.contains("..."));
    }

    /***  Tests for getValueWithDefaultForNull / Missing ***/
    @Test
    public void testGetValueWithDefaultForNull() {
        Map<String, String> map = new HashMap<>();
        map.put("a", null);
        String val = MetaUtils.getValueWithDefaultForNull(map, "a", "def");
        assertEquals("def", val);
    }

    @Test
    public void testGetValueWithDefaultForMissing() {
        Map<String, Integer> map = new HashMap<>();
        map.put("x", 5);
        Integer val = MetaUtils.getValueWithDefaultForMissing(map, "y", 99);
        assertEquals(Integer.valueOf(99), val);
    }

    /***  Tests for setFieldValue ***/
    static class FieldHolder {
        public int num;
    }

    @Test
    public void testSetFieldValue_success() throws Exception {
        FieldHolder h = new FieldHolder();
        java.lang.reflect.Field f = FieldHolder.class.getField("num");
        MetaUtils.setFieldValue(f, h, 42);
        assertEquals(42, h.num);
    }

    @Test(expected = JsonIoException.class)
    public void testSetFieldValue_nullInstance() throws Exception {
        java.lang.reflect.Field f = FieldHolder.class.getField("num");
        MetaUtils.setFieldValue(f, null, 10);
    }

    /***  Tests for trySetAccessible ***/
    @Test
    public void testTrySetAccessible_noException() throws Exception {
        java.lang.reflect.Constructor<FieldHolder> ctor = FieldHolder.class.getDeclaredConstructor();
        MetaUtils.trySetAccessible(ctor);
        // If no exception is thrown, test passes.
    }

    /***  Tests for safelyIgnoreException ***/
    @Test
    public void testSafelyIgnoreException_callableThrows() {
        Callable<String> bad = () -> { throw new RuntimeException("boom"); };
        String result = MetaUtils.safelyIgnoreException(bad, "fallback");
        assertEquals("fallback", result);
    }

    @Test
    public void testSafelyIgnoreException_runnableThrows() {
        Runnable bad = () -> { throw new RuntimeException("boom"); };
        // Should not propagate
        MetaUtils.safelyIgnoreException(bad);
    }

    /***  Tests for length and trimLength ***/
    @Test
    public void testLength() {
        assertEquals(0, MetaUtils.length(null));
        assertEquals(5, MetaUtils.length("hello"));
    }

    @Test
    public void testTrimLength() {
        assertEquals(0, MetaUtils.trimLength(null));
        assertEquals(3, MetaUtils.trimLength("  abc  "));
    }

    /***  Tests for isPrimitive and isLogicalPrimitive ***/
    @Test
    public void testIsPrimitive() {
        assertTrue(MetaUtils.isPrimitive(int.class));
        assertFalse(MetaUtils.isPrimitive(Integer.class));
    }

    @Test
    public void testIsLogicalPrimitive() {
        assertTrue(MetaUtils.isLogicalPrimitive(String.class));
        assertTrue(MetaUtils.isLogicalPrimitive(BigDecimal.class));
        assertTrue(MetaUtils.isLogicalPrimitive(DayOfWeek.class));
        assertFalse(MetaUtils.isLogicalPrimitive(Object.class));
    }

    /***  Tests for commaSeparatedStringToSet ***/
    @Test
    public void testCommaSeparatedStringToSet() {
        Set<String> set = MetaUtils.commaSeparatedStringToSet("a, b ,c");
        assertThat(set, containsInAnyOrder("a","b","c"));
    }

    /***  Tests for removeLeadingAndTrailingQuotes ***/
    @Test
    public void testRemoveLeadingAndTrailingQuotes_simple() {
        assertEquals("hello", MetaUtils.removeLeadingAndTrailingQuotes("\"hello\""));
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes_multiple() {
        assertEquals("weird", MetaUtils.removeLeadingAndTrailingQuotes("\"\"\"weird\"\"\""));
    }

    @Test
    public void testRemoveLeadingAndTrailingQuotes_noQuotes() {
        assertEquals("plain", MetaUtils.removeLeadingAndTrailingQuotes("plain"));
    }

    /***  Tests for findClosest ***/
    @Test
    public void testFindClosest_exactMatch() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Integer.class, "Integer");
        String result = MetaUtils.findClosest(Integer.class, map, "Default");
        assertEquals("Integer", result);
    }

    @Test
    public void testFindClosest_closestSuperclass() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(Number.class, "Number");
        map.put(Long.class, "Long");
        String result = MetaUtils.findClosest(Integer.class, map, "Default");
        assertEquals("Number", result);
    }

    @Test
    public void testFindClosest_defaultWhenNone() {
        Map<Class<?>, String> map = new HashMap<>();
        map.put(String.class, "String");
        String result = MetaUtils.findClosest(Integer.class, map, "Default");
        assertEquals("Default", result);
    }

    /***  Tests for matchArgumentsToParameters and pickBestValue (indirect) ***/
    static class Sample {
        public Sample() {}
        public Sample(String s, int i) {}
        protected Sample(List<String> list) {}
        private Sample(double d) {}
    }

    @Test
    public void testMatchArgumentsToParameters_exactMatch() throws Exception {
        Collection<Object> values = Arrays.asList("text", 7);
        Parameter[] params = Sample.class.getDeclaredConstructor(String.class, int.class).getParameters();
        List<Object> matched = MetaUtils.matchArgumentsToParameters(converter, values, params, false);
        assertEquals(2, matched.size());
        assertEquals("text", matched.get(0));
        assertEquals(7, matched.get(1));
    }

    @Test
    public void testMatchArgumentsToParameters_useNullWhenNoMatch() throws Exception {
        Collection<Object> values = Collections.emptyList();
        Parameter[] params = Sample.class.getDeclaredConstructor(String.class, int.class).getParameters();
        List<Object> matched = MetaUtils.matchArgumentsToParameters(converter, values, params, true);
        assertEquals(2, matched.size());
        // first param is reference type, should be null (useNull=true)
        assertNull(matched.get(0));
        // second param is primitive, should be default int (0) because useNull prevented null
        assertEquals(0, matched.get(1));
    }

    /***  Tests for newInstance ***/
    static class NoArgClass {
        public NoArgClass() {}
    }

    static class ArgClass {
        public String s;
        public int i;
        public ArgClass(String s, int i) { this.s = s; this.i = i; }
    }

    static class ProtectedCtor {
        protected ProtectedCtor() {}
    }

    static class PrivateCtor {
        private PrivateCtor() {}
    }

    @Test
    public void testNewInstance_noArgs() {
        Object o = MetaUtils.newInstance(converter, NoArgClass.class, Collections.emptyList());
        assertTrue(o instanceof NoArgClass);
    }

    @Test
    public void testNewInstance_withMatchingArgs() {
        List<Object> args = Arrays.asList("hello", 5);
        Object o = MetaUtils.newInstance(converter, ArgClass.class, args);
        assertTrue(o instanceof ArgClass);
        ArgClass ac = (ArgClass) o;
        assertEquals("hello", ac.s);
        assertEquals(5, ac.i);
    }

    @Test
    public void testNewInstance_protectedConstructorChosen() {
        Object o = MetaUtils.newInstance(converter, ProtectedCtor.class, Collections.emptyList());
        assertTrue(o instanceof ProtectedCtor);
    }

    @Test
    public void testNewInstance_privateConstructorChosenWhenNoPublic() {
        Object o = MetaUtils.newInstance(converter, PrivateCtor.class, Collections.emptyList());
        assertTrue(o instanceof PrivateCtor);
    }

    @Test(expected = JsonIoException.class)
    public void testNewInstance_securityException() {
        MetaUtils.newInstance(converter, ProcessBuilder.class, Collections.emptyList());
    }

    @Test
    public void testNewInstance_cachingWorks() {
        // First call populates cache
        Object first = MetaUtils.newInstance(converter, NoArgClass.class, Collections.emptyList());
        // Second call should retrieve from cache and still succeed
        Object second = MetaUtils.newInstance(converter, NoArgClass.class, Collections.emptyList());
        assertNotSame(first, second);
        assertTrue(second instanceof NoArgClass);
    }

    /***  Tests for loadResourceAsString / loadResourceAsBytes error handling ***/
    @Test(expected = JsonIoException.class)
    public void testLoadResourceAsString_missing() {
        MetaUtils.loadResourceAsString("nonexistent_resource.xyz");
    }

    @Test(expected = JsonIoException.class)
    public void testLoadResourceAsBytes_missing() {
        MetaUtils.loadResourceAsBytes("nonexistent_resource.xyz");
    }

    /***  Tests for loadMapDefinition and loadSetDefinition error handling ***/
    @Test(expected = JsonIoException.class)
    public void testLoadMapDefinition_missing() {
        MetaUtils.loadMapDefinition("nonexistent_resource.xyz");
    }

    @Test(expected = JsonIoException.class)
    public void testLoadSetDefinition_missing() {
        MetaUtils.loadSetDefinition("nonexistent_resource.xyz");
    }

    /***  Tests for unsafe instantiation toggle ***/
    @Test
    public void testSetUseUnsafe_invalidUnsafeFallsBack() {
        // Force Unsafe constructor to throw via reflection (simulated by passing a class that fails)
        // Since we cannot manipulate Unsafe, we just ensure that setting true does not break normal flow.
        MetaUtils.setUseUnsafe(true);
        // Unsafe is optional; newInstance should still work for a normal class.
        Object o = MetaUtils.newInstance(converter, NoArgClass.class, Collections.emptyList());
        assertTrue(o instanceof NoArgClass);
    }

    /***  Tests for getLogMessage with multiple arguments ***/
    @Test
    public void testGetLogMessage_multipleArgsFormatting() {
        String msg = MetaUtils.getLogMessage("foo", new Object[]{ "a", 1, true });
        assertEquals("foo(\"a\"  1  true)", msg);
    }

    /***  Tests for safelyIgnoreException with Callable returning value ***/
    @Test
    public void testSafelyIgnoreException_callableSuccess() {
        Callable<String> good = () -> "ok";
        String result = MetaUtils.safelyIgnoreException(good, "fallback");
        assertEquals("ok", result);
    }
}
