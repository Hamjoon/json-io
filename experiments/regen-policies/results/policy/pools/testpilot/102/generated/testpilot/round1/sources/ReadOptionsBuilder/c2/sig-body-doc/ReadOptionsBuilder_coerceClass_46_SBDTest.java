package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_coerceClass_46_SBDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // ----- happy path: class name resolves and mapping is stored -----
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.coerceClass("java.util.ArrayList", java.util.LinkedHashSet.class);

        // Obtain the internal ReadOptions instance (public getter exists in the library)
        ReadOptions options = builder.getOptions();

        // Access the private 'coercedTypes' map via reflection
        Field coercedTypesField = options.getClass().getDeclaredField("coercedTypes");
        coercedTypesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedTypes = (Map<Class<?>, Class<?>>) coercedTypesField.get(options);

        // Verify that the source class (ArrayList) is mapped to the destination class (LinkedHashSet)
        assertTrue("coercedTypes should contain the source class", coercedTypes.containsKey(java.util.ArrayList.class));
        assertEquals("Destination class should be LinkedHashSet", java.util.LinkedHashSet.class,
                coercedTypes.get(java.util.ArrayList.class));

        // ----- negative path: class name does NOT resolve, map stays unchanged -----
        ReadOptionsBuilder builderBad = new ReadOptionsBuilder();
        builderBad.coerceClass("non.existent.ClassName", String.class);
        ReadOptions badOptions = builderBad.getOptions();

        Field badCoercedTypesField = badOptions.getClass().getDeclaredField("coercedTypes");
        badCoercedTypesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> badCoercedTypes = (Map<Class<?>, Class<?>>) badCoercedTypesField.get(badOptions);

        // The map should be empty because the source class could not be loaded
        assertTrue("coercedTypes should be empty when source class cannot be resolved", badCoercedTypes.isEmpty());
    }
}
