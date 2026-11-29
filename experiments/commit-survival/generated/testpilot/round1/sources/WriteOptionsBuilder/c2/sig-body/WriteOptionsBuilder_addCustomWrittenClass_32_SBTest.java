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
public class WriteOptionsBuilder_addCustomWrittenClass_32_SBTest {

    @Test
    public void testAddCustomWrittenClass() throws Exception {
        // Arrange: create a builder and a dummy class + mock writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        class Dummy {}

        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act: add the custom writer
        WriteOptionsBuilder returned = builder.addCustomWrittenClass(Dummy.class, mockWriter);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal options map
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object should have a field named "customWrittenClasses"
        Field mapField = options.getClass().getDeclaredField("customWrittenClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(options);

        // Verify that the map contains the entry we added
        assertTrue("customWrittenClasses map should contain the Dummy class",
                customMap.containsKey(Dummy.class));
        assertSame("The stored writer should be the same mock instance",
                mockWriter, customMap.get(Dummy.class));
    }
}
