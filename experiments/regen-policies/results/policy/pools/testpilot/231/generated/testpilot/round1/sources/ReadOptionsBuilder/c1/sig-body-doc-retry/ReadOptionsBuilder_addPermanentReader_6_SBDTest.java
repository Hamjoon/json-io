package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentReader_6_SBDTest {

    // Simple class used only for this test
    private static class TestClass {}

    @Test
    public void testAddPermanentReader() throws Exception {
        // Obtain the private static BASE_READERS map via reflection
        Field baseReadersField = ReadOptionsBuilder.class.getDeclaredField("BASE_READERS");
        baseReadersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> baseReaders =
                (Map<Class<?>, JsonReader.JsonClassReader>) baseReadersField.get(null);

        // Ensure the map does not already contain our test class
        assertFalse("BASE_READERS should not contain TestClass before the test",
                baseReaders.containsKey(TestClass.class));

        // Create a dummy JsonClassReader implementation using an anonymous class
        JsonReader.JsonClassReader dummyReader = new JsonReader.JsonClassReader() {
            @Override
            public Object read(JsonReader jsonReader,
                               Map<String, Object> jsonObject,
                               Class<?> targetClass,
                               ReadOptions options) {
                // For the purpose of this test we simply return null
                return null;
            }
        };

        // Add the permanent reader
        ReadOptionsBuilder.addPermanentReader(TestClass.class, dummyReader);

        try {
            // Verify that the map now contains the entry and the value is the same instance we added
            assertTrue("BASE_READERS should contain TestClass after addPermanentReader",
                    baseReaders.containsKey(TestClass.class));
            assertSame("The stored reader should be the same instance that was added",
                    dummyReader, baseReaders.get(TestClass.class));
        } finally {
            // Clean up: remove the entry so other tests are not affected
            baseReaders.remove(TestClass.class);
        }
    }
}
