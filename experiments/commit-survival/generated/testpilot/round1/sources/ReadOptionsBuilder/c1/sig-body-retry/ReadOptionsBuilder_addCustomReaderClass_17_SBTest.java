package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addCustomReaderClass_17_SBTest {

    // a simple dummy class to use as a key in the custom reader map
    private static class DummyClass {}

    @Test
    public void testAddCustomReaderClass() throws Exception {
        // arrange – create a mock JsonClassReader (raw type, JsonClassReader is not generic)
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader mockReader = (JsonReader.JsonClassReader) Mockito.mock(JsonReader.JsonClassReader.class);

        // act – add the custom reader via the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomReaderClass(DummyClass.class, mockReader);

        // reflectively obtain the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object readOptions = optionsField.get(builder);

        // reflectively obtain the customReaderClasses map from the ReadOptions instance
        Field mapField = readOptions.getClass().getDeclaredField("customReaderClasses");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> customReaderMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) mapField.get(readOptions);

        // assert – the map contains the entry we added
        assertNotNull("customReaderClasses map should not be null", customReaderMap);
        assertTrue("customReaderClasses should contain the DummyClass key", customReaderMap.containsKey(DummyClass.class));
        assertSame("The stored reader should be the same instance that was added", mockReader, customReaderMap.get(DummyClass.class));
    }
}
