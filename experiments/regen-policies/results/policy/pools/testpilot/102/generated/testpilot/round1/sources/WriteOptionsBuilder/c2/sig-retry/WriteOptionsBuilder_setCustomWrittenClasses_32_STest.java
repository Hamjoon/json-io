package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.Map;
import java.util.HashMap;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setCustomWrittenClasses_32_STest {

    @Test
    public void testSetCustomWrittenClasses() {
        // Arrange – create a mock JsonClassWriter and a map containing it
        JsonWriter.JsonClassWriter mockWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
        customMap.put(String.class, mockWriter);

        // Act – set the custom map on a new builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.setCustomWrittenClasses(customMap);

        // Assert – the builder should be returned for chaining
        assertSame("setCustomWrittenClasses should return the same builder instance", builder, returned);

        // Build the WriteOptions and verify the internal map was stored correctly
        WriteOptions options = builder.build();

        // Use the public accessor (if available) – otherwise fall back to reflection
        Map<Class<?>, JsonWriter.JsonClassWriter> storedMap = retrieveCustomWrittenClasses(options);

        assertNotNull("customWrittenClasses should not be null after setting a map", storedMap);
        assertThat(storedMap, hasEntry(String.class, mockWriter));

        // Also verify that passing null clears the custom map
        builder.setCustomWrittenClasses(null);
        WriteOptions optionsAfterNull = builder.build();
        Map<Class<?>, JsonWriter.JsonClassWriter> storedAfterNull = retrieveCustomWrittenClasses(optionsAfterNull);
        assertNull("customWrittenClasses should be null after setting null", storedAfterNull);
    }

    /**
     * Helper that tries to obtain the customWrittenClasses map from WriteOptions.
     * First attempts to call a public getter; if that fails, falls back to reflection.
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, JsonWriter.JsonClassWriter> retrieveCustomWrittenClasses(WriteOptions options) {
        try {
            // Preferred: public getter
            return (Map<Class<?>, JsonWriter.JsonClassWriter>) options.getClass()
                    .getMethod("getCustomWrittenClasses")
                    .invoke(options);
        } catch (Exception ignored) {
            // Fallback: reflection on a field named "customWrittenClasses"
            try {
                java.lang.reflect.Field field = options.getClass().getDeclaredField("customWrittenClasses");
                field.setAccessible(true);
                return (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(options);
            } catch (Exception e) {
                // If both approaches fail, rethrow as a runtime exception to surface the problem
                throw new RuntimeException("Unable to retrieve customWrittenClasses from WriteOptions", e);
            }
        }
    }
}
