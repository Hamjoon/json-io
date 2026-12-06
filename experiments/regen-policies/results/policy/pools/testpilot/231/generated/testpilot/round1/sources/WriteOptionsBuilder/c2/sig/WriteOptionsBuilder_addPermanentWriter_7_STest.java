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

/**
 * Tests the static {@code addPermanentWriter} method of {@link WriteOptionsBuilder}.
 * The test registers a mock {@link JsonWriter.JsonClassWriter} for a test class and
 * verifies that the writer is invoked when the class is serialized via {@link JsonWriter#objectToJson(Object)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_STest {

    /** Simple POJO used for the test. */
    public static class TestBean {
        public String value = "original";
    }

    @Test
    public void testAddPermanentWriter() {
        // Arrange – create a mock writer that will be registered permanently
        @SuppressWarnings("unchecked")
        JsonWriter.JsonClassWriter<TestBean> mockWriter =
                (JsonWriter.JsonClassWriter<TestBean>) Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act – register the mock writer for TestBean
        WriteOptionsBuilder.addPermanentWriter(TestBean.class, mockWriter);

        // Serialize an instance of TestBean; the registered writer should be called
        TestBean bean = new TestBean();
        JsonWriter.objectToJson(bean); // default options are sufficient

        // Assert – verify that the mock writer's write method was invoked exactly once
        Mockito.verify(mockWriter, Mockito.times(1))
                .write(Mockito.any(JsonWriter.class), Mockito.eq(bean), Mockito.any(WriteOptions.class));

        // Clean‑up – remove the permanent writer to avoid side‑effects on other tests
        // (the library does not provide a direct removal API, so we replace it with a no‑op writer)
        JsonWriter.JsonClassWriter<TestBean> noopWriter =
                (writer, value, options) -> { /* no‑op */ };
        WriteOptionsBuilder.addPermanentWriter(TestBean.class, noopWriter);
    }
}
