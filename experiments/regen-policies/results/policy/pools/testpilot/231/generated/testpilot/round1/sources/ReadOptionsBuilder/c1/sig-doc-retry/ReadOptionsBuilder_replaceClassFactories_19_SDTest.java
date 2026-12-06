package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SDTest {

    @Test
    public void testReplaceClassFactories() {
        // ------------------------------------------------------------
        // 1. Create a builder and register an initial class factory
        // ------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        JsonReader.ClassFactory stringFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(JsonReader reader, Object[] args) {
                return "initialStringFactory";
            }
        };
        builder.addClassFactory(String.class, stringFactory);

        // Verify the initial factory is present
        ReadOptions beforeReplace = builder.build();
        assertTrue("Initial factory for String should be present",
                beforeReplace.getClassFactoryMap().containsKey(String.class));

        // ------------------------------------------------------------
        // 2. Prepare a new map of factories that will replace the old one
        // ------------------------------------------------------------
        JsonReader.ClassFactory integerFactory = new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(JsonReader reader, Object[] args) {
                return 123;
            }
        };
        Map<Class<?>, JsonReader.ClassFactory> replacementMap = new HashMap<>();
        replacementMap.put(Integer.class, integerFactory);

        // ------------------------------------------------------------
        // 3. Invoke replaceClassFactories(...)
        // ------------------------------------------------------------
        builder.replaceClassFactories(replacementMap);

        // ------------------------------------------------------------
        // 4. Build the final ReadOptions and assert the replacement took effect
        // ------------------------------------------------------------
        ReadOptions afterReplace = builder.build();
        Map<Class<?>, JsonReader.ClassFactory> factories = afterReplace.getClassFactoryMap();

        // The map should contain exactly the entry we supplied
        assertEquals("Factory map should contain exactly one entry after replacement",
                1, factories.size());
        assertSame("Integer factory should be the one we supplied",
                integerFactory, factories.get(Integer.class));

        // The previously registered String factory must no longer be present
        assertFalse("String factory must have been removed by replaceClassFactories",
                factories.containsKey(String.class));
    }
}
