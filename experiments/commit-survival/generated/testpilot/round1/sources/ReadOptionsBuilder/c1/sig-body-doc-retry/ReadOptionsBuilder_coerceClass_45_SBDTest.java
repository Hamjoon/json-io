package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_coerceClass_45_SBDTest {

    @Test
    public void testCoerceClass() throws Exception {
        // ----- happy path: class name resolves -----
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.coerceClass("java.lang.String", Integer.class);

        // obtain the private 'options' field from the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // obtain the private 'coercedTypes' map from the options object
        Field coercedMapField = options.getClass().getDeclaredField("coercedTypes");
        coercedMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> coercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(options);

        // verify that the map contains the expected entry
        assertThat("Coerced map should contain a mapping for String.class",
                coercedMap, hasEntry(String.class, Integer.class));

        // ----- negative path: class name does NOT resolve -----
        ReadOptionsBuilder badBuilder = new ReadOptionsBuilder();
        badBuilder.coerceClass("non.existent.FooBarBaz", Integer.class);

        Object badOptions = optionsField.get(badBuilder);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> badCoercedMap = (Map<Class<?>, Class<?>>) coercedMapField.get(badOptions);

        // The map should not contain a mapping for String.class (or any other real class)
        // because the source class could not be loaded.
        assertThat("Coerced map should not contain a mapping for String.class when source class cannot be loaded",
                badCoercedMap.keySet(), not(hasItem(String.class)));

        // It is also acceptable for the map to be empty; we simply ensure no valid class keys are present.
        assertTrue("Coerced map should contain no valid class keys when source class cannot be loaded",
                badCoercedMap.keySet().stream().noneMatch(cls -> cls != null));
    }
}
