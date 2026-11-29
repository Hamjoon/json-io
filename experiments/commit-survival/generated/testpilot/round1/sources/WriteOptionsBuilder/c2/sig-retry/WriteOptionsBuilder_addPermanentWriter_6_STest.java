package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class WriteOptionsBuilder_addPermanentWriter_6_STest {

    /** Simple POJO used for the test */
    public static class Dummy {
        public String value = "original";
    }

    @Test
    public void testAddPermanentWriter() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a JsonClassWriter that will be registered permanently
        JsonWriter.JsonClassWriter mockWriter = mock(JsonWriter.JsonClassWriter.class);

        // make the mock return a known JSON fragment when invoked
        when(mockWriter.write(
                any(Dummy.class),
                any(JsonWriter.class),
                any(WriteOptions.class),
                any(Accessor.class),
                any(AccessorFactory.class),
                any(FieldFilter.class),
                any(MethodFilter.class),
                anyInt()))
                .thenReturn("{\"@type\":\"Dummy\",\"value\":\"mocked\"}");

        // ----- act -----------------------------------------------------------
        // register the mock writer as a permanent writer
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, mockWriter);

        // serialize a Dummy instance – the permanent writer should be used
        Dummy instance = new Dummy();
        String json = JsonWriter.write(instance);   // static write(Object) picks up permanent writers

        // ----- assert --------------------------------------------------------
        // the mock writer should have been invoked exactly once
        verify(mockWriter, times(1)).write(
                eq(instance),
                any(JsonWriter.class),
                any(WriteOptions.class),
                any(Accessor.class),
                any(AccessorFactory.class),
                any(FieldFilter.class),
                any(MethodFilter.class),
                anyInt());

        // the resulting JSON should be exactly what the mock writer returned
        assertEquals("{\"@type\":\"Dummy\",\"value\":\"mocked\"}", json);
    }
}
