package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Type;

/**
 * Tests that {@link ReadOptionsBuilder#addPermanentReader(Class, JsonReader.JsonClassReader)}
 * correctly registers a permanent reader that is then used by {@link JsonReader}.
 */
public class ReadOptionsBuilder_addPermanentReader_6_STest {

    /** Simple POJO used only for the purpose of this test. */
    public static class Dummy {
        public String foo;
    }

    @Test
    public void testAddPermanentReader() throws Exception {
        // Arrange – create a mock JsonClassReader that will be invoked for Dummy.class
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Dummy expectedInstance = new Dummy();
        expectedInstance.foo = "mocked";

        // The JsonClassReader interface has a single method:
        // Object read(JsonReader reader, JsonObject jsonObject, Type type);
        // We don't care about the arguments – just return our expected instance.
        Mockito.when(mockReader.read(Mockito.any(JsonReader.class),
                                    Mockito.any(),
                                    Mockito.any(Type.class)))
               .thenReturn(expectedInstance);

        // Register the mock as a permanent reader for Dummy.class
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // Build a default ReadOptions instance (no further configuration needed)
        ReadOptions options = new ReadOptionsBuilder().build();

        // JSON that refers to Dummy via the @type hint
        String json = "{\"@type\":\"" + Dummy.class.getName() + "\",\"foo\":\"original\"}";

        // Act – read the JSON using the options that contain the permanent reader
        Object result = JsonReader.read(json, Object.class, options);

        // Assert – the result should be the exact instance returned by the mock reader
        assertSame("The object returned should be the one produced by the permanent reader",
                   expectedInstance, result);

        // Verify that the mock reader's read method was invoked exactly once
        Mockito.verify(mockReader, Mockito.times(1))
               .read(Mockito.any(JsonReader.class), Mockito.any(), Mockito.any(Type.class));
    }
}
