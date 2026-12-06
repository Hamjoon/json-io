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
import java.util.Map;

/**
 * Tests for {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_36_SBDTest {

    // a simple dummy class to use as a key
    private static class Dummy {}

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter customWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act
        builder.addCustomWrittenClass(Dummy.class, customWriter);

        // Assert – use reflection to reach the private map inside WriteOptionsBuilder
        // 1. Get the private field 'options' from WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object optionsObj = optionsField.get(builder);
        assertNotNull("options field should not be null", optionsObj);

        // 2. From the options object, get the 'customWrittenClasses' map
        Field mapField = optionsObj.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> map =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(optionsObj);

        // 3. Verify that the map contains the entry we added
        assertThat("customWrittenClasses map should contain the Dummy class",
                map, Matchers.hasKey(Dummy.class));
        assertSame("The stored writer should be the same instance we supplied",
                customWriter, map.get(Dummy.class));
    }
}
