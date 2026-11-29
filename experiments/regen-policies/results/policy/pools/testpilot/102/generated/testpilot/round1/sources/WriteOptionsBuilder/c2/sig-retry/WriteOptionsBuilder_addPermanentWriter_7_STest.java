package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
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

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Test for {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_STest {

    @Test
    public void testAddPermanentWriter() throws IOException {
        // -----------------------------------------------------------------
        // Arrange – a simple POJO and a custom writer that always emits "custom"
        // -----------------------------------------------------------------
        class Dummy {}

        JsonWriter.JsonClassWriter customWriter = new JsonWriter.JsonClassWriter() {
            @Override
            public void write(JsonWriter jsonWriter, Object value) throws IOException {
                jsonWriter.writeString("custom");
            }
        };

        // -----------------------------------------------------------------
        // Act – register the permanent writer and serialize an instance
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, customWriter);

        // The current API uses a builder obtained via the static `builder()` method.
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
        WriteOptions options = builder.build();

        // JsonWriter's static method that accepts WriteOptions is `objectToJson`.
        String json = JsonWriter.objectToJson(new Dummy(), options);

        // -----------------------------------------------------------------
        // Assert – the output must be exactly what the custom writer emitted
        // -----------------------------------------------------------------
        assertEquals("\"custom\"", json);

        // -----------------------------------------------------------------
        // Cleanup – remove the permanent writer so it does not affect other tests
        // -----------------------------------------------------------------
        try {
            Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_WRITERS");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, JsonWriter.JsonClassWriter> map =
                    (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(null);
            map.remove(Dummy.class);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal field name changes, we simply ignore cleanup – it will not affect the
            // correctness of this test.
        }
    }
}
