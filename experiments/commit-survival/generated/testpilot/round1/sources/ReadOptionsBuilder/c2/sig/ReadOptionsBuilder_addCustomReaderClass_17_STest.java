package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addCustomReaderClass(Class, JsonReader.JsonClassReader)}.
 */
public class ReadOptionsBuilder_addCustomReaderClass_17_STest {

    @Test
    public void testAddCustomReaderClass() {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<String> mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Class<String> targetClass = String.class;

        // Act
        ReadOptionsBuilder returnedBuilder = builder.addCustomReaderClass(targetClass, mockReader);
        ReadOptions options = builder.build();

        // Assert
        // The builder should return itself for fluent usage
        assertSame("addCustomReaderClass should return the same builder instance", builder, returnedBuilder);

        // The built ReadOptions must contain the custom reader mapping
        assertNotNull("ReadOptions should not be null", options);
        assertNotNull("Custom reader map should not be null", options.getCustomReaderClasses());
        assertEquals("Custom reader map should contain exactly one entry", 1, options.getCustomReaderClasses().size());
        assertTrue("Custom reader map should contain the target class as key",
                options.getCustomReaderClasses().containsKey(targetClass));
        assertSame("The stored custom reader should be the mock we supplied",
                mockReader, options.getCustomReaderClasses().get(targetClass));
    }
}
