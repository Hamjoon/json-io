package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#addPermanentReader(Class, JsonReader.JsonClassReader)}.
 */
public class ReadOptionsBuilder_addPermanentReader_6_SBTest {

    /** Simple POJO used for the test. */
    public static class Dummy {
        public String value;
    }

    @Test
    public void testAddPermanentReader() throws Exception {
        // Arrange – create a mock JsonClassReader that will be invoked for Dummy.class
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<Dummy> mockReader = (JsonReader.JsonClassReader<Dummy>) Mockito.mock(JsonReader.JsonClassReader.class);

        // Act – register the mock reader permanently
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // Build default read options (no special configuration needed)
        ReadOptions options = ReadOptionsBuilder.builder().build();

        // JSON that represents a Dummy instance
        String json = "{\"@type\":\"com.cedarsoftware.io.ReadOptionsBuilder_addPermanentReader_6_SBTest$Dummy\",\"value\":\"test\"}";

        // Act – read the JSON; the mock reader should be called
        Object result = JsonReader.read(json, options);

        // Assert – verify that the mock reader's read method was invoked exactly once
        Mockito.verify(mockReader, Mockito.times(1))
                .read(Mockito.any(JsonReader.class), Mockito.any(), Mockito.any());

        // The returned object should be whatever the mock returns (null by default)
        assertNull(result);
    }
}
