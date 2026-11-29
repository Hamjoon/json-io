package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_45_SBDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the map that holds the coerced types is called 'coercedTypes'
        Field coercedMapField = options.getClass().getDeclaredField("coercedTypes");
        coercedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(options);

        // Record the size before any coercion – the builder may already contain default entries
        int initialSize = coercedMap.size();

        // Act – coerce a known class name to a different destination class
        builder.coerceClass("java.util.ArrayList", LinkedHashSet.class);

        // Assert – the map now contains the expected entry and its size grew by exactly one
        assertTrue("Coerced map should contain the source class as a key", coercedMap.containsKey(ArrayList.class));
        assertEquals("Destination class should be LinkedHashSet", LinkedHashSet.class, coercedMap.get(ArrayList.class));
        assertEquals("Map size should increase by one after a successful coercion",
                initialSize + 1, coercedMap.size());

        // Also verify that an unknown class name does NOT add an entry
        builder.coerceClass("non.existent.FooBar", LinkedHashSet.class);
        // The map size should remain unchanged
        assertEquals("Map size should stay the same after attempting to coerce an unknown class",
                initialSize + 1, coercedMap.size());
    }
}
