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
 *
 * The test verifies that:
 * <ul>
 *   <li>The internal map of custom class writers is cleared before the new entries are added.</li>
 *   <li>The new entries are correctly stored and can be retrieved via reflection.</li>
 * </ul>
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_32_SBTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – first map with a single entry (String.class)
        // --------------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        JsonWriter.JsonClassWriter stringWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, stringWriter);

        // --------------------------------------------------------------------
        // Act – set the first custom map
        // --------------------------------------------------------------------
        builder.setCustomWrittenClasses(firstMap);

        // --------------------------------------------------------------------
        // Assert – internal map contains exactly the first entry
        // --------------------------------------------------------------------
        Map<?, ?> internalMap = getInternalCustomWrittenClasses(builder);
        assertEquals("After first setCustomWrittenClasses the internal map should contain 1 entry",
                1, internalMap.size());
        assertTrue("The internal map should contain String.class as key",
                internalMap.containsKey(String.class));
        assertSame("The stored writer should be the same mock instance",
                stringWriter, internalMap.get(String.class));

        // --------------------------------------------------------------------
        // Arrange – second map with a different entry (Integer.class)
        // --------------------------------------------------------------------
        JsonWriter.JsonClassWriter integerWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = new HashMap<>();
        secondMap.put(Integer.class, integerWriter);

        // --------------------------------------------------------------------
        // Act – set the second custom map (should clear the first)
        // --------------------------------------------------------------------
        builder.setCustomWrittenClasses(secondMap);

        // --------------------------------------------------------------------
        // Assert – internal map now contains only the second entry
        // --------------------------------------------------------------------
        internalMap = getInternalCustomWrittenClasses(builder);
        assertEquals("After second setCustomWrittenClasses the internal map should contain 1 entry",
                1, internalMap.size());
        assertFalse("The internal map should no longer contain String.class",
                internalMap.containsKey(String.class));
        assertTrue("The internal map should contain Integer.class as key",
                internalMap.containsKey(Integer.class));
        assertSame("The stored writer should be the second mock instance",
                integerWriter, internalMap.get(Integer.class));
    }

    /**
     * Uses reflection to obtain the private {@code customWrittenClasses} map from the
     * {@code WriteOptionsBuilder} instance.
     *
     * @param builder the builder whose internal map is required
     * @return the internal {@code Map<Class<?>, JsonWriter.JsonClassWriter>}
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> getInternalCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder holds a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object (WriteOptions) holds a private field named "customWrittenClasses"
        Field customField = options.getClass().getDeclaredField("customWrittenClasses");
        customField.setAccessible(true);
        return (Map<?, ?>) customField.get(options);
    }
}
