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

import java.io.Writer;

/**
 * Test for {@link WriteOptionsBuilder#addPermanentWriter(Class, JsonWriter.JsonClassWriter)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_STest {

    @Test
    public void testAddPermanentWriter() {
        // ----- arrange -------------------------------------------------------
        // a simple POJO that we will register a permanent writer for
        class Dummy {
            public int value = 42;
        }

        // mock the JsonClassWriter – we only care that its write method is invoked
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);

        // register the mock as a permanent writer for Dummy.class
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, mockWriter);

        Dummy dummyInstance = new Dummy();

        // ----- act -----------------------------------------------------------
        // serialize the dummy instance – the library should pick up the permanent writer
        String json = JsonWriter.objectToJson(dummyInstance, WriteOptionsBuilder.options().build());

        // ----- assert ---------------------------------------------------------
        // ensure that the writer's write method was called with the expected arguments
        Mockito.verify(mockWriter).write(
                Mockito.eq(dummyInstance),
                Mockito.anyBoolean(),
                Mockito.any(Writer.class),
                Mockito.any(WriterContext.class));

        // sanity‑check that something was produced
        assertNotNull("JSON output should not be null", json);
    }
}
