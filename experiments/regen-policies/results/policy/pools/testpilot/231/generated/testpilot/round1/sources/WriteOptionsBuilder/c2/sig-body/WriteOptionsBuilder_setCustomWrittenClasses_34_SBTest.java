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
public class WriteOptionsBuilder_setCustomWrittenClasses_34_SBTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and two distinct custom writer maps
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter writerA = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writerB = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writerA);

        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writerB);

        // Act – set the first map, then replace it with the second map
        builder.setCustomWrittenClasses(firstMap);
        // Verify that the internal map contains the first entry
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap = getInternalCustomWrittenClasses(builder);
        assertEquals("Map should contain exactly one entry after first set", 1, internalMap.size());
        assertSame("String.class should be associated with writerA", writerA, internalMap.get(String.class));

        // Now set the second map, which should clear the previous entry
        builder.setCustomWrittenClasses(secondMap);
        internalMap = getInternalCustomWrittenClasses(builder);
        assertEquals("Map should contain exactly one entry after second set", 1, internalMap.size());
        assertNull("String.class entry should have been cleared", internalMap.get(String.class));
        assertSame("Integer.class should be associated with writerB", writerB, internalMap.get(Integer.class));
    }

    /**
     * Uses reflection to obtain the {@code customWrittenClasses} map from the builder's
     * internal {@code WriteOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, JsonWriter.JsonClassWriter> getInternalCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder has a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // WriteOptions has a field named "customWrittenClasses"
        Field mapField = options.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        return (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(options);
    }
}
