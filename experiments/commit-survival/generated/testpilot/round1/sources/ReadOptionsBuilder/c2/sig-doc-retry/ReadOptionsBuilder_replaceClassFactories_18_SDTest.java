package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ConvertableFactory;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_18_SDTest {

    @Test
    public void testReplaceClassFactories() {
        // Arrange – create a builder and a map of factories
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Map<Class<?>, JsonReader.ClassFactory> originalMap = new HashMap<>();
        originalMap.put(String.class, new ConvertableFactory<>(String.class));
        originalMap.put(Integer.class, new ConvertableFactory<>(Integer.class));

        // Act – replace the factories map
        builder.replaceClassFactories(originalMap);
        // The builder should now expose the factories we supplied
        Map<Class<?>, JsonReader.ClassFactory> builtMap = builder.getClassFactories();

        // Assert – the builder contains exactly the factories we supplied
        assertEquals("The factories map should match the one supplied to replaceClassFactories",
                originalMap, builtMap);

        // Verify that the builder made a defensive copy: mutating the original map
        // after the call must not affect the builder's internal state.
        originalMap.put(Long.class, new ConvertableFactory<>(Long.class));
        assertFalse("Builder's factories map should not contain the newly added entry",
                builtMap.containsKey(Long.class));
        assertEquals("Builder's factories map size should remain unchanged after external mutation",
                2, builtMap.size());
    }
}
