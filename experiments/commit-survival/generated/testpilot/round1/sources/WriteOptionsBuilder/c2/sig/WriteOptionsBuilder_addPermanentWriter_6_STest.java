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
import static org.mockito.Mockito.*;

public class WriteOptionsBuilder_addPermanentWriter_6_STest {

    // a simple POJO used for the test
    public static class Dummy {
        public String value = "original";
    }

    @Test
    public void testAddPermanentWriter() throws Exception {
        // arrange – create a mock JsonClassWriter that will be registered permanently
        JsonWriter.JsonClassWriter<Dummy> mockWriter = mock(JsonWriter.JsonClassWriter.class);
        // make the mock return a known JSON fragment when invoked
        when(mockWriter.write(any(Dummy.class), any(JsonWriter.class), any(WriteOptions.class), any(Accessor.class), any(AccessorFactory.class), any(FieldFilter.class), any(MethodFilter.class), anyInt()))
                .thenReturn("{\"@type\":\"Dummy\",\"value\":\"mocked\"}");

        // act – register the mock writer as a permanent writer
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, mockWriter);

        // build a WriteOptions instance (the builder can be used with its default constructor)
        WriteOptions options = new WriteOptionsBuilder().build();

        // serialize a Dummy instance using JsonWriter with the options that should pick up the permanent writer
        Dummy instance = new Dummy();
        String json = JsonWriter.write(instance, options);

        // assert – the mock writer should have been invoked exactly once
        verify(mockWriter, times(1)).write(eq(instance), any(JsonWriter.class), eq(options), any(Accessor.class), any(AccessorFactory.class), any(FieldFilter.class), any(MethodFilter.class), anyInt());

        // the resulting JSON should be exactly what the mock writer returned
        assertEquals("{\"@type\":\"Dummy\",\"value\":\"mocked\"}", json);
    }
}
