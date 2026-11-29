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
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClasses(java.util.Map)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClasses_33_SBTest {

    @Test
    public void testAddCustomWrittenClasses() throws Exception {
        // Arrange – create a builder and two mock writers
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter writer1 = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter writer2 = Mockito.mock(JsonWriter.JsonClassWriter.class);

        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, writer1);

        // Act – add the first map
        builder.addCustomWrittenClasses(firstMap);

        // Assert – internal map contains the first entry (size may be >1 because defaults are pre‑populated)
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap = getInternalCustomWrittenClasses(builder);
        assertTrue("Map should contain the String.class entry after first addition", internalMap.containsKey(String.class));
        assertSame("Writer for String.class should be writer1", writer1, internalMap.get(String.class));

        // Arrange – second map
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, writer2);

        // Act – add the second map (should merge)
        builder.addCustomWrittenClasses(secondMap);

        // Assert – internal map now contains both entries
        internalMap = getInternalCustomWrittenClasses(builder);
        assertTrue("Map should still contain the String.class entry after second addition", internalMap.containsKey(String.class));
        assertTrue("Map should contain the Integer.class entry after second addition", internalMap.containsKey(Integer.class));
        assertSame("Writer for String.class should still be writer1", writer1, internalMap.get(String.class));
        assertSame("Writer for Integer.class should be writer2", writer2, internalMap.get(Integer.class));
    }

    /**
     * Uses reflection to retrieve the private {@code customWrittenClasses} map from the builder's
     * internal {@code WriteOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, JsonWriter.JsonClassWriter> getInternalCustomWrittenClasses(WriteOptionsBuilder builder)
            throws Exception {
        // WriteOptionsBuilder has a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object has a private field named "customWrittenClasses"
        Field customMapField = options.getClass().getDeclaredField("customWrittenClasses");
        customMapField.setAccessible(true);
        return (Map<Class<?>, JsonWriter.JsonClassWriter>) customMapField.get(options);
    }
}
