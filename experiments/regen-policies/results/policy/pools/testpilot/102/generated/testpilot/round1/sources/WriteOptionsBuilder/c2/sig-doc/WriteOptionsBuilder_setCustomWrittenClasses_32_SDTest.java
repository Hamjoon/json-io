package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#setCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_32_SDTest {

    /** Simple class used as a key in the custom‑writer map. */
    private static class Dummy {}

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – first map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        JsonWriter.JsonClassWriter firstWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        firstMap.put(Dummy.class, firstWriter);

        // Act – set the first map
        builder.setCustomWrittenClasses(firstMap);

        // Assert – internal state reflects the first map
        Map<?, ?> internalMap = (Map<?, ?>) getPrivateField(builder, "customWrittenClasses");
        assertThat(internalMap, Matchers.hasEntry(Dummy.class, firstWriter));

        // Arrange – second map (different entry)
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        JsonWriter.JsonClassWriter secondWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        secondMap.put(String.class, secondWriter);

        // Act – set the second map, which should replace the first
        builder.setCustomWrittenClasses(secondMap);

        // Assert – internal state now reflects only the second map
        internalMap = (Map<?, ?>) getPrivateField(builder, "customWrittenClasses");
        assertThat(internalMap, Matchers.aMapWithSize(1));
        assertThat(internalMap, Matchers.hasEntry(String.class, secondWriter));
        assertFalse("First entry should have been removed", internalMap.containsKey(Dummy.class));
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
