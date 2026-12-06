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
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@link WriteOptionsBuilder#setCustomWrittenClasses(java.util.Map)} method.
 * The test verifies that:
 * <ul>
 *   <li>The supplied map is stored inside the builder's internal options.</li>
 *   <li>A second call replaces the previously stored map (i.e., the old entries are cleared).</li>
 * </ul>
 */
public class WriteOptionsBuilder_setCustomWrittenClasses_32_SBDTest {

    @Test
    public void testSetCustomWrittenClasses() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – first map with a custom writer for String
        // -----------------------------------------------------------------
        JsonWriter.JsonClassWriter stringWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> firstMap = new HashMap<>();
        firstMap.put(String.class, stringWriter);

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // Act – set the first map
        // -----------------------------------------------------------------
        builder.setCustomWrittenClasses(firstMap);

        // -----------------------------------------------------------------
        // Assert – internal map contains the String entry
        // -----------------------------------------------------------------
        Map<Class<?>, JsonWriter.JsonClassWriter> internalMap = getInternalCustomWrittenClasses(builder);
        assertEquals("Internal map should contain exactly one entry after first set", 1, internalMap.size());
        assertSame("The stored writer for String should be the mock we supplied", stringWriter, internalMap.get(String.class));

        // -----------------------------------------------------------------
        // Arrange – second map with a custom writer for Integer
        // -----------------------------------------------------------------
        JsonWriter.JsonClassWriter integerWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> secondMap = Collections.singletonMap(Integer.class, integerWriter);

        // -----------------------------------------------------------------
        // Act – set the second map (should replace the first)
        // -----------------------------------------------------------------
        builder.setCustomWrittenClasses(secondMap);

        // -----------------------------------------------------------------
        // Assert – internal map now contains only the Integer entry
        // -----------------------------------------------------------------
        internalMap = getInternalCustomWrittenClasses(builder);
        assertEquals("Internal map should contain exactly one entry after second set", 1, internalMap.size());
        assertNull("String entry should have been cleared after second set", internalMap.get(String.class));
        assertSame("The stored writer for Integer should be the second mock", integerWriter, internalMap.get(Integer.class));
    }

    /**
     * Uses reflection to obtain the {@code customWrittenClasses} map from the
     * {@code WriteOptionsBuilder}'s internal {@code WriteOptions} instance.
     *
     * @param builder the builder whose internal map is required
     * @return the mutable map that holds custom class writers
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, JsonWriter.JsonClassWriter> getInternalCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder has a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object (likely WriteOptions) has a private field named "customWrittenClasses"
        Field mapField = options.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        return (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(options);
    }
}
