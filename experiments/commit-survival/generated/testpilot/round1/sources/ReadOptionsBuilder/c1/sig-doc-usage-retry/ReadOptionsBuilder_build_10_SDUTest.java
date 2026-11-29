package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SDUTest {

    @Test
    public void testBuild() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Verify that two successive calls to build() produce the *same*
        //    ReadOptions instance (the builder caches the built object).
        // -----------------------------------------------------------------
        ReadOptions first = builder.build();
        ReadOptions second = builder.build();

        assertNotNull("First built ReadOptions must not be null", first);
        assertNotNull("Second built ReadOptions must not be null", second);
        // The current implementation returns a cached instance, so we expect them to be identical.
        assertSame("Two builds must produce the same ReadOptions object (cached)", first, second);

        // -----------------------------------------------------------------
        // 2) Inject a custom factories map into the builder via reflection,
        //    then build a ReadOptions and verify that the map is copied (the
        //    built object is immutable with respect to later changes to the
        //    builder's internal map).
        // -----------------------------------------------------------------
        // Locate the first Map field in the builder (conventionally the
        // factories map). If the internal implementation changes, the test
        // will fail, which is acceptable for a structural test of build().
        Field builderMapField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                builderMapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate a Map field inside ReadOptionsBuilder", builderMapField);
        builderMapField.setAccessible(true);

        // Prepare a map with a mocked factory and assign it to the builder.
        Map<Class<?>, Object> customFactories = new HashMap<>();
        Object mockFactory = Mockito.mock(Object.class);
        customFactories.put(String.class, mockFactory);
        builderMapField.set(builder, customFactories);

        // Build a new ReadOptions instance after the custom map is set.
        ReadOptions built = builder.build();
        assertNotNull("ReadOptions built after setting custom factories must not be null", built);

        // Locate the corresponding Map field inside the built ReadOptions.
        Field readOptionsMapField = null;
        for (Field f : built.getClass().getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                readOptionsMapField = f;
                break;
            }
        }
        assertNotNull("Unable to locate a Map field inside ReadOptions", readOptionsMapField);
        readOptionsMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<Class<?>, Object> builtFactories = (Map<Class<?>, Object>) readOptionsMapField.get(built);
        assertNotNull("Factories map inside built ReadOptions must not be null", builtFactories);
        assertEquals("Built factories map should contain exactly one entry", 1, builtFactories.size());
        assertSame("The factory instance for String.class must be the mock we supplied",
                mockFactory, builtFactories.get(String.class));

        // Mutate the original map and verify that the built object's map does NOT change.
        customFactories.put(Integer.class, Mockito.mock(Object.class));
        assertEquals("Built factories map must remain unchanged after the original map is mutated",
                1, builtFactories.size());
    }
}
