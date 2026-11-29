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
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for the static {@code addPermanentWriter} method on {@link WriteOptionsBuilder}.
 */
public class WriteOptionsBuilder_addPermanentWriter_6_STest {

    /** Simple bean used for the test. */
    public static class TestBean {
        public int value = 42;
    }

    @Test
    public void testAddPermanentWriter() throws Exception {
        // Arrange – create a mock writer that we can verify was invoked
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        TestBean bean = new TestBean();

        // Act – register the mock writer permanently and serialize an instance
        WriteOptionsBuilder.addPermanentWriter(TestBean.class, mockWriter);
        // JsonIo is the public façade for serialization in json‑io.
        // The current API requires a WriteOptions instance.
        WriteOptions options = WriteOptionsBuilder.defaultWriteOptions();
        JsonIo.toJson(bean, options);

        // Assert – the writer should have been called exactly once with the bean instance
        Mockito.verify(mockWriter, Mockito.times(1))
                .write(Mockito.eq(bean),
                       Mockito.anyBoolean(),
                       Mockito.any(Writer.class),
                       Mockito.any(WriterContext.class));

        // Clean‑up – remove the permanent writer so other tests are not affected.
        // The permanent writers are stored in a private static map inside WriteOptionsBuilder.
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentWriters");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonWriter.JsonClassWriter> map =
                (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(null);
        map.remove(TestBean.class);
    }
}
