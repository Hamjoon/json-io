package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link MapFactory}.
 *
 * The tests are organised in the following steps as required by the task description:
 *
 * 1. **Public method extraction** – {@code MapFactory} implements {@link com.cedarsoftware.io.JsonReader.ClassFactory}
 *    and overrides only one public method:
 *
 *    <pre>
 *    public Object newInstance(Class<?> c, JsonObject jObj, Resolver resolver)
 *    </pre>
 *
 * 2. **Basic functionality tests** – Verify that the method returns the correct concrete
 *    {@link Map} implementation for the supported types {@link NavigableMap},
 *    {@link SortedMap} and {@link Map}.
 *
 * 3. **Edge‑case & exception identification** – The method does not use {@code jObj}
 *    or {@code resolver}, but it does rely on the {@code Class<?> c} argument.
 *    Potential problematic inputs are:
 *    <ul>
 *      <li>Passing {@code null} for {@code c} – results in {@link NullPointerException}
 *          because {@code Class.isAssignableFrom(null)} is illegal.</li>
 *      <li>Passing a class that is not a {@link Map} subtype – the method must throw
 *          {@link JsonIoException} with a clear message.</li>
 *    </ul>
 *
 * 4. **Edge‑case & exception tests** – Tests that trigger the identified error
 *    conditions and assert the correct exception type and message.
 *
 * 5. **Full test class** – All tests are merged into this single JUnit‑4 test file.
 */
public class MapFactoryTest {

    /** The factory under test – simple stateless object. */
    private final MapFactory factory = new MapFactory();

    /**
     * Helper that invokes {@code newInstance} with {@code null} for the
     * {@link JsonObject} and {@link Resolver} arguments because the implementation
     * does not depend on them.
     */
    private Object createInstance(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    // -----------------------------------------------------------------------
    // 1. Basic functionality tests
    // -----------------------------------------------------------------------

    /** When the requested type is {@link NavigableMap} (or a subclass) a {@link TreeMap} is returned. */
    @Test
    public void testNewInstance_NavigableMap_returnsTreeMap() {
        Object result = createInstance(NavigableMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        // The map must be initially empty
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    /** When the requested type is {@link SortedMap} (but not {@link NavigableMap}) a {@link TreeMap} is returned. */
    @Test
    public void testNewInstance_SortedMap_returnsTreeMap() {
        // SortedMap.class itself satisfies the second branch (NavigableMap check is false)
        Object result = createInstance(SortedMap.class);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    /** When the requested type is {@link Map} (or any subtype that is not Sorted/Navigable) a {@link LinkedHashMap} is returned. */
    @Test
    public void testNewInstance_Map_returnsLinkedHashMap() {
        Object result = createInstance(Map.class);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    /** Subclass of {@link Map} (e.g., {@link HashMap}) also yields a {@link LinkedHashMap}. */
    @Test
    public void testNewInstance_HashMapSubclass_returnsLinkedHashMap() {
        Object result = createInstance(HashMap.class);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    // -----------------------------------------------------------------------
    // 2. Edge‑case & exception tests
    // -----------------------------------------------------------------------

    /** Passing {@code null} as the class argument must cause a NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testNewInstance_nullClass_throwsNPE() {
        factory.newInstance(null, null, null);
    }

    /** Passing an unrelated class (e.g., {@link String}) must raise {@link JsonIoException}. */
    @Test
    public void testNewInstance_unexpectedClass_throwsJsonIoException() {
        try {
            factory.newInstance(String.class, null, null);
            fail("Expected JsonIoException to be thrown");
        } catch (JsonIoException ex) {
            // Verify that the message contains the unexpected class name
            assertTrue("Exception message should contain class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }

    /** Verify that a custom implementation of {@link Map} that does not extend SortedMap also returns a LinkedHashMap. */
    @Test
    public void testNewInstance_customMapImplementation_returnsLinkedHashMap() {
        class MyMap implements Map<String, Integer> {
            private final Map<String, Integer> delegate = new HashMap<>();
            public int size() { return delegate.size(); }
            public boolean isEmpty() { return delegate.isEmpty(); }
            public boolean containsKey(Object key) { return delegate.containsKey(key); }
            public boolean containsValue(Object value) { return delegate.containsValue(value); }
            public Integer get(Object key) { return delegate.get(key); }
            public Integer put(String key, Integer value) { return delegate.put(key, value); }
            public Integer remove(Object key) { return delegate.remove(key); }
            public void putAll(Map<? extends String, ? extends Integer> m) { delegate.putAll(m); }
            public void clear() { delegate.clear(); }
            public Set<String> keySet() { return delegate.keySet(); }
            public Collection<Integer> values() { return delegate.values(); }
            public Set<Entry<String, Integer>> entrySet() { return delegate.entrySet(); }
        }

        Object result = createInstance(MyMap.class);
        assertTrue("Result should be a LinkedHashMap for unknown Map implementations",
                result instanceof LinkedHashMap);
    }

    // -----------------------------------------------------------------------
    // 3. Additional sanity checks (optional but useful)
    // -----------------------------------------------------------------------

    /** Ensure that the returned map can be used normally (put & get). */
    @Test
    public void testReturnedMap_isMutable() {
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) createInstance(Map.class);
        map.put("key", "value");
        assertEquals("value", map.get("key"));
    }
}
