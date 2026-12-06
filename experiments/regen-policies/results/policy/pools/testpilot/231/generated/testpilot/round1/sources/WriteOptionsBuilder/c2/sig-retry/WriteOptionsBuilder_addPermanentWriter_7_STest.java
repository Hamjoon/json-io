package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests the static {@code addPermanentWriter} method of {@link WriteOptionsBuilder}.
 * The test registers a mock {@link JsonWriter.JsonClassWriter} for a test class and
 * verifies that the writer is invoked when the class is serialized via {@link JsonWriter#objectToJson(Object, WriteOptions)}.
 */
public class WriteOptionsBuilder_addPermanentWriter_7_STest {

    /** Simple POJO used for the test. */
    public static class TestBean {
        public String value = "original";
    }

    @Test
    public void testAddPermanentWriter() {
        // Arrange – create a mock writer that will be registered permanently
        JsonWriter.JsonClassWriter mockWriter =
                Mockito.mock(JsonWriter.JsonClassWriter.class);

        // Act – register the mock writer for TestBean
        WriteOptionsBuilder.addPermanentWriter(TestBean.class, mockWriter);

        // Serialize an instance of TestBean; the registered writer should be called
        TestBean bean = new TestBean();
        // Use default WriteOptions (empty) – the library provides a builder for this
        WriteOptions options = WriteOptionsBuilder.build();
        JsonWriter.objectToJson(bean, options); // serialization triggers the writer

        // Assert – verify that the mock writer's write method was invoked exactly once
        Mockito.verify(mockWriter, Mockito.times(1))
                .write(Mockito.any(JsonWriter.class), Mockito.eq(bean), Mockito.any(WriteOptions.class));

        // Clean‑up – replace the permanent writer with a no‑op writer to avoid side‑effects on other tests
        JsonWriter.JsonClassWriter noopWriter = (writer, value, opts) -> { /* no‑op */ };
        WriteOptionsBuilder.addPermanentWriter(TestBean.class, noopWriter);
    }
}
