package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SBTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Prepare a map with a few custom class factories
        Map<Class<?>, JsonReader.ClassFactory> factories = new HashMap<>();
        factories.put(Throwable.class, new ThrowableFactory());
        factories.put(Enum.class, new EnumClassFactory());
        // ArrayFactory works for any array type; we use Object[] as a representative
        factories.put(Object[].class, new ArrayFactory(Object[].class));

        // Build the options using the builder and replace the class‑factory map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceClassFactories(factories);
        // The builder creates a ReadOptions instance via build()
        ReadOptions options = builder.build();

        // Use reflection to obtain the private classFactoryMap field from ReadOptions
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> actualMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Verify that the map inside ReadOptions exactly matches the one we supplied
        assertEquals("The classFactoryMap should contain exactly the factories we supplied",
                factories, actualMap);
        // Also verify that the map is the same instance (replaceClassFactories copies the map)
        assertNotSame("The internal map should be a different instance from the supplied map",
                factories, actualMap);
        // Ensure the size matches
        assertEquals("Map size should be equal to the number of supplied factories",
                factories.size(), actualMap.size());
    }
}
