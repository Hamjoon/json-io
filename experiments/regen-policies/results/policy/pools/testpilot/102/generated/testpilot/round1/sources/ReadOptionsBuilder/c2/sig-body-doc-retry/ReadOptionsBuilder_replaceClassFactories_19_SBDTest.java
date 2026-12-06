package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceClassFactories_19_SBDTest {

    // a simple enum used for the EnumClassFactory test
    private enum SampleEnum { A, B }

    @Test
    public void testReplaceClassFactories() throws Exception {
        // -----------------------------------------------------------------
        // 1. Build an initial map with a single factory and set it on the builder
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.ClassFactory> initialMap = new HashMap<>();
        // ArrayFactory requires the component type of the array (String.class for String[])
        initialMap.put(String[].class, new ArrayFactory(String.class));

        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceClassFactories(initialMap);

        // -----------------------------------------------------------------
        // 2. Verify that the internal classFactoryMap now contains exactly the
        //    entry we supplied.
        // -----------------------------------------------------------------
        Map<?, ?> internalMap = getInternalClassFactoryMap(builder);
        assertEquals("Initial map size should be 1", 1, internalMap.size());
        assertSame("Factory instance should be the same as supplied",
                initialMap.get(String[].class), internalMap.get(String[].class));

        // -----------------------------------------------------------------
        // 3. Build a new map with different factories (including an enum and a throwable)
        // -----------------------------------------------------------------
        Map<Class<?>, JsonReader.ClassFactory> newMap = new HashMap<>();
        newMap.put(SampleEnum.class, new EnumClassFactory());
        newMap.put(Throwable.class, new ThrowableFactory());

        // -----------------------------------------------------------------
        // 4. Replace the factories on the same builder
        // -----------------------------------------------------------------
        builder.replaceClassFactories(newMap);

        // -----------------------------------------------------------------
        // 5. Verify that the old entry has been cleared and the new map is present
        // -----------------------------------------------------------------
        internalMap = getInternalClassFactoryMap(builder);
        assertEquals("New map size should be 2", 2, internalMap.size());
        assertFalse("Old key should have been removed", internalMap.containsKey(String[].class));
        assertSame("Enum factory should be the same instance",
                newMap.get(SampleEnum.class), internalMap.get(SampleEnum.class));
        assertSame("Throwable factory should be the same instance",
                newMap.get(Throwable.class), internalMap.get(Throwable.class));
    }

    /**
     * Uses reflection to obtain the private {@code classFactoryMap} field from the
     * {@code ReadOptionsBuilder}'s internal {@code options} object.
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> getInternalClassFactoryMap(ReadOptionsBuilder builder) throws Exception {
        // ReadOptionsBuilder has a private field named "options"
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object (ReadOptions) has a private field named "classFactoryMap"
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        return (Map<?, ?>) mapField.get(options);
    }
}
