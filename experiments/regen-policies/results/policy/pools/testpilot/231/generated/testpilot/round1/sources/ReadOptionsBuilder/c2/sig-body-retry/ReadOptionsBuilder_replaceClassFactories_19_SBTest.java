package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.RecordFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SBTest {

    @Test
    public void testReplaceClassFactories() throws Exception {
        // Prepare a map with a few class factories
        Map<Class<?>, JsonReader.ClassFactory> newFactories = new HashMap<>();
        // ArrayFactory expects the component type of the array (String.class for String[])
        newFactories.put(String[].class, new ArrayFactory<>(String.class));
        // EnumClassFactory expects the enum class itself
        newFactories.put(MyEnum.class, new EnumClassFactory<>(MyEnum.class));
        // RecordFactory expects the record class itself
        newFactories.put(MyRecord.class, new RecordFactory<>(MyRecord.class));
        // ThrowableFactory expects the throwable class itself
        newFactories.put(RuntimeException.class, new ThrowableFactory<>(RuntimeException.class));

        // Create a builder and seed its internal map with a dummy entry via reflection
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'classFactoryMap' field inside the options object
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.ClassFactory> internalMap =
                (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(options);

        // Verify the map is initially empty (or at least does not contain our test keys)
        internalMap.clear();
        internalMap.put(Integer.class, new ThrowableFactory<>(RuntimeException.class)); // seed with a different entry

        // Call the method under test
        builder.replaceClassFactories(newFactories);

        // After replacement, the internal map should contain exactly the entries we supplied
        assertEquals("Internal map size should match the supplied factories size",
                newFactories.size(), internalMap.size());

        for (Map.Entry<Class<?>, JsonReader.ClassFactory> entry : newFactories.entrySet()) {
            assertTrue("Internal map should contain key: " + entry.getKey(),
                    internalMap.containsKey(entry.getKey()));
            assertSame("Factory instance for key " + entry.getKey() + " should be the same as supplied",
                    entry.getValue(), internalMap.get(entry.getKey()));
        }

        // Ensure the previously seeded entry has been removed
        assertFalse("Old entry should have been cleared", internalMap.containsKey(Integer.class));
    }

    // Simple enum for testing EnumClassFactory
    private enum MyEnum { A, B, C }

    // Simple record for testing RecordFactory (requires Java 16+)
    private record MyRecord(String name, int id) {}
}
