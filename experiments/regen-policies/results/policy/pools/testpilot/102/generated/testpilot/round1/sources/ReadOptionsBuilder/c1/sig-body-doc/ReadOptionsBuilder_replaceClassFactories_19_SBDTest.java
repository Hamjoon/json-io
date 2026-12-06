package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.reflect.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SBDTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Prepare a custom factory map
        Map<Class<?>, JsonReader.ClassFactory> customMap = new HashMap<>();
        ThrowableFactory throwableFactory = new ThrowableFactory();
        customMap.put(Throwable.class, throwableFactory);

        // Build options using the builder and replace the factories
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceClassFactories(customMap);
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal classFactoryMap from ReadOptions
        Field mapField = ReadOptions.class.getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> internalMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Verify that the internal map exactly matches the custom map
        assertNotNull("Internal classFactoryMap should not be null", internalMap);
        assertEquals("Internal map should contain exactly one entry", 1, internalMap.size());
        assertTrue("Internal map should contain the Throwable key", internalMap.containsKey(Throwable.class));
        assertSame("Factory instance should be the one we supplied",
                throwableFactory, internalMap.get(Throwable.class));

        // Ensure that calling replaceClassFactories again clears previous entries
        Map<Class<?>, JsonReader.ClassFactory> secondMap = Collections.singletonMap(String.class, new JsonReader.ClassFactory() {
            @Override
            public Object newInstance(Class<?> cls) {
                return null;
            }
        });
        builder.replaceClassFactories(secondMap);
        ReadOptions secondOptions = builder.build();
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> secondInternalMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(secondOptions);

        assertEquals("After second replace, map size should be 1", 1, secondInternalMap.size());
        assertTrue("Map should now contain String key", secondInternalMap.containsKey(String.class));
        assertFalse("Map should no longer contain Throwable key", secondInternalMap.containsKey(Throwable.class));
    }
}
