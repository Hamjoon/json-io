package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.SortedMap;
import java.util.TreeMap;

import static org.junit.Assert.*;

public class MapFactoryTest {

    private final MapFactory factory = new MapFactory();

    /**
     * Helper that calls newInstance with dummy JsonObject and Resolver (both null – they are not used
     * by the implementation).
     */
    private Object createInstance(Class<?> clazz) {
        return factory.newInstance(clazz, (JsonObject) null, (Resolver) null);
    }

    @Test
    public void testNewInstance_NavigableMap_returnsTreeMap() {
        Object result = createInstance(NavigableMap.class);
        assertTrue("Result should be a NavigableMap", result instanceof NavigableMap);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        // Verify the map is initially empty
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_SortedMap_returnsTreeMap() {
        Object result = createInstance(SortedMap.class);
        assertTrue("Result should be a SortedMap", result instanceof SortedMap);
        assertTrue("Result should be a TreeMap", result instanceof TreeMap);
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_Map_returnsLinkedHashMap() {
        Object result = createInstance(Map.class);
        assertTrue("Result should be a Map", result instanceof Map);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_ConcreteMapImplementation_returnsLinkedHashMap() {
        // HashMap implements Map but not SortedMap/NavigableMap
        Object result = createInstance(HashMap.class);
        assertTrue("Result should be a Map", result instanceof Map);
        assertTrue("Result should be a LinkedHashMap", result instanceof LinkedHashMap);
        assertTrue(((Map<?, ?>) result).isEmpty());
    }

    @Test
    public void testNewInstance_UnrelatedClass_throwsJsonIoException() {
        try {
            createInstance(String.class);
            fail("Expected JsonIoException to be thrown for non‑map class");
        } catch (JsonIoException e) {
            assertTrue("Exception message should contain the class name",
                    e.getMessage().contains(String.class.getName()));
        }
    }

    @Test(expected = NullPointerException.class)
    public void testNewInstance_NullClass_throwsNullPointerException() {
        // The implementation does not guard against null, so a NPE is expected
        createInstance(null);
    }
}
