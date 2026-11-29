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
 * Tests the {@link WriteOptionsBuilder#addCustomWrittenClass(Class, JsonWriter.JsonClassWriter)} method.
 */
public class WriteOptionsBuilder_addCustomWrittenClass_32_SBDTest {

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange: create a builder and a mock custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = String.class; // any class will do
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act: add the custom writer
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(targetClass, mockWriter);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The WriteOptions class holds a map called 'customWrittenClasses'
        Field mapField = options.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(options);

        // Verify that the map now contains the entry we added
        assertTrue("customWrittenClasses map should contain the target class",
                customMap.containsKey(targetClass));
        assertSame("The stored writer should be the same mock that was added",
                mockWriter, customMap.get(targetClass));
    }
}
