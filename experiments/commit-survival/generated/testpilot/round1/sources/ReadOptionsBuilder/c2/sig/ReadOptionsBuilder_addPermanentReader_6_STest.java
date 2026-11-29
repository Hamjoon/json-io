package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_STest {

    // a simple dummy class to use as a key
    private static class Dummy {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // arrange – create a builder and a mock JsonClassReader
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<Dummy> mockReader = (JsonReader.JsonClassReader<Dummy>) org.mockito.Mockito.mock(JsonReader.JsonClassReader.class);

        // act – add the permanent reader
        builder.addPermanentReader(Dummy.class, mockReader);

        // assert – the internal map of permanent readers contains the entry we added
        Field field = ReadOptionsBuilder.class.getDeclaredField("permanentReaders");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader<?>> map = (Map<Class<?>, JsonReader.JsonClassReader<?>>) field.get(builder);

        assertTrue("permanentReaders map should contain the Dummy class", map.containsKey(Dummy.class));
        assertSame("The stored reader should be the mock we added", mockReader, map.get(Dummy.class));
    }
}
