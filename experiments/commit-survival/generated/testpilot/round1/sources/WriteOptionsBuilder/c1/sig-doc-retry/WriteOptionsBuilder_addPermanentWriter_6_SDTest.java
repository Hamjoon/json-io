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
 * Tests for {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_6_SDTest {

    /** Simple POJO used only for this test. */
    public static class TestClass {
        public int value = 42;
    }

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Arrange – create a mock JsonClassWriter that we can verify was invoked
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act – register the mock as a permanent writer for TestClass
        WriteOptionsBuilder.addPermanentWriter(TestClass.class, mockWriter);

        // Serialize an instance of TestClass; the custom writer should be called
        // Use the overload that accepts JsonWriterOptions to ensure the method exists.
        JsonWriter.objectToJson(new TestClass(), new JsonWriterOptions());

        // Assert – verify that the mock writer's writeObject method was invoked
        Mockito.verify(mockWriter, Mockito.atLeastOnce())
                .writeObject(Mockito.any(),
                             Mockito.any(JsonWriter.class),
                             Mockito.any(JsonWriterOptions.class));

        // Clean‑up – remove the permanent writer entry so other tests are not affected
        // (the map is private static; use reflection to clear the entry)
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("PERMANENT_WRITERS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> permanentMap =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) mapField.get(null);
        permanentMap.remove(TestClass.class);
    }
}
