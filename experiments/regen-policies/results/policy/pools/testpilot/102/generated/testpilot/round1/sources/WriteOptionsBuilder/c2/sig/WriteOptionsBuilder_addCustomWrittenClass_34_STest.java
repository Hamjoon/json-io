package com.cedarsoftware.io;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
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

public class WriteOptionsBuilder_addCustomWrittenClass_34_STest {

    /** Simple POJO used for the custom‑writer test. */
    public static class MyClass {
        public int value = 42;
    }

    @Test
    public void testAddCustomWrittenClass() {
        // Arrange – create a builder and a mock custom writer
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter customWriter = mock(JsonWriter.JsonClassWriter.class);

        // Register the custom writer for MyClass
        builder.addCustomWrittenClass(MyClass.class, customWriter);
        WriteOptions options = builder.build();

        // Instance to be serialized
        MyClass instance = new MyClass();

        // Act – serialize the instance using the built options
        JsonWriter.objectToJson(instance, options);

        // Assert – the custom writer should have been invoked exactly once
        verify(customWriter, times(1))
                .write(eq(instance), any(JsonWriter.class), eq(options));
    }
}
