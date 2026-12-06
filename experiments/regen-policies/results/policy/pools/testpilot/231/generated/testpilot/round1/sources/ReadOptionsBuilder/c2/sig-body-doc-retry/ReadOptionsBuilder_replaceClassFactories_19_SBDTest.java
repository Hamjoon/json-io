package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SBDTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Arrange – create a builder and seed it with an initial factory
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Simple ClassFactory implementation for String.class
        JsonReader.ClassFactory stringFactory = new JsonReader.ClassFactory() {
            @Override
            public Class<?> getClass(String className) {
                return String.class;
            }
        };
        Map<Class<?>, JsonReader.ClassFactory> initialMap = new HashMap<>();
        initialMap.put(String.class, stringFactory);
        builder.replaceClassFactories(initialMap);

        // Use reflection to obtain the internal classFactoryMap
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> internalMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Verify the initial state
        assertThat(internalMap.keySet(), contains(String.class));
        assertThat(internalMap.get(String.class), sameInstance(stringFactory));

        // Act – replace with a new factory map
        JsonReader.ClassFactory intFactory = new JsonReader.ClassFactory() {
            @Override
            public Class<?> getClass(String className) {
                return Integer.class;
            }
        };
        Map<Class<?>, JsonReader.ClassFactory> newMap = Collections.singletonMap(Integer.class, intFactory);
        builder.replaceClassFactories(newMap);

        // Assert – the internal map should contain only the new entry
        assertThat(internalMap.keySet(), contains(Integer.class));
        assertThat(internalMap.get(Integer.class), sameInstance(intFactory));
        assertFalse("Old entry should have been cleared", internalMap.containsKey(String.class));
    }
}
