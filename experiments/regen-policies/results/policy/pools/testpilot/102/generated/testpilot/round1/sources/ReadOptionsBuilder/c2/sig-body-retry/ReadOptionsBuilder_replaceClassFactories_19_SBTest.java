package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.factory.ArrayFactory;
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
        // Create a builder and set an initial factory map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Map<Class<?>, JsonReader.ClassFactory> firstMap = new HashMap<>();
        firstMap.put(Throwable.class, new ThrowableFactory());
        builder.replaceClassFactories(firstMap);

        // Verify that the internal map contains exactly the first entry
        Map<?, ?> internalMap = getClassFactoryMap(builder);
        assertEquals("Should contain exactly one entry after first replace", 1, internalMap.size());
        assertTrue("Should contain Throwable.class entry", internalMap.containsKey(Throwable.class));
        assertTrue("Value should be a ThrowableFactory", internalMap.get(Throwable.class) instanceof ThrowableFactory);

        // Replace with a different map
        Map<Class<?>, JsonReader.ClassFactory> secondMap = new HashMap<>();
        // ArrayFactory requires the component type of the array in its constructor
        secondMap.put(int[].class, new ArrayFactory(int.class));
        builder.replaceClassFactories(secondMap);

        // Verify that the internal map now contains only the second entry
        internalMap = getClassFactoryMap(builder);
        assertEquals("Should contain exactly one entry after second replace", 1, internalMap.size());
        assertTrue("Should contain int[].class entry", internalMap.containsKey(int[].class));
        assertTrue("Value should be an ArrayFactory", internalMap.get(int[].class) instanceof ArrayFactory);
    }

    /**
     * Uses reflection to obtain the private classFactoryMap from the builder's options.
     */
    @SuppressWarnings("unchecked")
    private Map<?, ?> getClassFactoryMap(ReadOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside ReadOptionsBuilder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'classFactoryMap' field inside the options object
        Field mapField = options.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        return (Map<?, ?>) mapField.get(options);
    }
}
