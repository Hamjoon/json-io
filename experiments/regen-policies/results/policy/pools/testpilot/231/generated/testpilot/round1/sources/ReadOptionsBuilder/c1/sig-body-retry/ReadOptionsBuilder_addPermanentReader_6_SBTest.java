package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Map;

import static org.junit.Assert.assertSame;

public class ReadOptionsBuilder_addPermanentReader_6_SBTest {

    @Test
    public void testAddPermanentReader() throws Exception {
        // Arrange – pick a class to use as the key and create a dummy reader
        Class<?> key = String.class;
        JsonReader.JsonClassReader dummyReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader, JsonObject jsonObject, Type type) {
                // dummy implementation – does nothing and returns null
                return null;
            }
        };

        // Access the private static BASE_READERS map via reflection
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // Preserve any existing entry for the key so the test does not pollute global state
        JsonReader.JsonClassReader original = baseReaders.get(key);

        try {
            // Act – add the permanent reader
            ReadOptionsBuilder.addPermanentReader(key, dummyReader);

            // Assert – the map now contains the exact reader we added
            assertSame("BASE_READERS should contain the reader that was added",
                    dummyReader, baseReaders.get(key));
        } finally {
            // Cleanup – restore the original state of BASE_READERS
            if (original != null) {
                baseReaders.put(key, original);
            } else {
                baseReaders.remove(key);
            }
        }
    }
}
