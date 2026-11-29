package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_18_SBDTest {

    // Dummy classes used only as keys in the factory map
    private static class DummyA {}
    private static class DummyB {}

    @Test
    public void testReplaceClassFactories() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build a ReadOptionsBuilder and set an initial factory map
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // ClassFactory is a marker interface (no abstract methods), so we use an
        // anonymous implementation instead of a lambda.
        JsonReader.ClassFactory factoryA = new JsonReader.ClassFactory() {};
        Map<Class<?>, JsonReader.ClassFactory> initialMap = new HashMap<>();
        initialMap.put(DummyA.class, factoryA);

        builder.replaceClassFactories(initialMap);

        // -----------------------------------------------------------------
        // 2. Verify that the internal classFactoryMap contains exactly the entry we added
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.ClassFactory> internalMap = getInternalClassFactoryMap(builder);
        assertEquals("Initial map should contain exactly one entry", 1, internalMap.size());
        assertTrue("Initial map should contain DummyA", internalMap.containsKey(DummyA.class));
        assertSame("Factory instance should be the one we supplied", factoryA, internalMap.get(DummyA.class));

        // -----------------------------------------------------------------
        // 3. Replace the map with a different one and verify the old entry is gone
        // -----------------------------------------------------------------
        JsonReader.ClassFactory factoryB = new JsonReader.ClassFactory() {};
        Map<Class<?>, JsonReader.ClassFactory> replacementMap = Collections.singletonMap(DummyB.class, factoryB);

        builder.replaceClassFactories(replacementMap);

        internalMap = getInternalClassFactoryMap(builder);
        assertEquals("After replacement map should contain exactly one entry", 1, internalMap.size());
        assertFalse("Old key DummyA should have been removed", internalMap.containsKey(DummyA.class));
        assertTrue("New key DummyB should be present", internalMap.containsKey(DummyB.class));
        assertSame("Factory instance should be the new one we supplied", factoryB, internalMap.get(DummyB.class));

        // -----------------------------------------------------------------
        // 4. Replace with an empty map and verify the map is cleared
        // -----------------------------------------------------------------
        builder.replaceClassFactories(Collections.emptyMap());

        internalMap = getInternalClassFactoryMap(builder);
        assertTrue("Map should be empty after replacing with an empty map", internalMap.isEmpty());
    }

    /**
     * Uses reflection to obtain the private {@code classFactoryMap} from the
     * {@code ReadOptionsBuilder}'s internal {@code ReadOptions} instance.
     *
     * @param builder the builder whose internal map we want to inspect
     * @return the map stored inside the builder
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonReader.ClassFactory> getInternalClassFactoryMap(ReadOptionsBuilder builder) throws Exception {
        // ReadOptionsBuilder has a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // ReadOptions (the type of the field) has a private field named "classFactoryMap"
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        return (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);
    }
}
