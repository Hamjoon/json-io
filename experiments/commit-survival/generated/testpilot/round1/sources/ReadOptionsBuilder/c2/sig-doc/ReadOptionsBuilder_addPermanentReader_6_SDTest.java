package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonReader.JsonClassReader;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilder_addPermanentReader_6_SDTest {

    /** Simple POJO used only for the purpose of this test. */
    public static class Dummy {
        public String hello = "world";
    }

    @Test
    public void testAddPermanentReader() {
        // Arrange – create a mock JsonClassReader that will be returned when the Dummy class is read
        @SuppressWarnings("unchecked")
        JsonClassReader<Dummy> mockReader = (JsonClassReader<Dummy>) Mockito.mock(JsonClassReader.class);
        Dummy expectedInstance = new Dummy();
        Mockito.when(mockReader.read(
                ArgumentMatchers.any(JsonReader.class),
                ArgumentMatchers.any(),
                ArgumentMatchers.any()))
                .thenReturn(expectedInstance);

        // Act – register the mock as a permanent reader for Dummy
        ReadOptionsBuilder.addPermanentReader(Dummy.class, mockReader);

        // Build a minimal JSON that references Dummy via the @type marker
        String json = "{\"@type\":\"" + Dummy.class.getName() + "\"}";

        // Use the default JsonReader entry point (which consults permanent readers)
        Object result = JsonReader.jsonToJava(json);

        // Assert – the mock reader should have been invoked and its return value used
        Mockito.verify(mockReader, Mockito.times(1))
                .read(ArgumentMatchers.any(JsonReader.class),
                      ArgumentMatchers.any(),
                      ArgumentMatchers.eq(Dummy.class));

        assertThat(result, sameInstance(expectedInstance));
    }
}
