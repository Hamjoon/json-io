package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import java.util.HashMap;
import java.util.Map;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ReadOptionsBuilder#replaceCustomReaderClasses(Map)}.
 */
public class ReadOptionsBuilder_replaceCustomReaderClasses_16_STest {

    @Test
    public void testReplaceCustomReaderClasses() throws Exception {
        // Arrange – create a builder and a map with a single custom reader entry
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader<String> mockReader = (JsonReader.JsonClassReader<String>) Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> originalMap = new HashMap<>();
        originalMap.put(String.class, mockReader);

        // Act – replace the internal custom‑reader map
        builder.replaceCustomReaderClasses(originalMap);

        // Use reflection to obtain the private field that stores the map
        Field field = ReadOptionsBuilder.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> internalMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(builder);

        // Assert – the internal map contains the same entry as the original map
        assertNotNull("Internal map should not be null", internalMap);
        assertThat(internalMap, aMapWithSize(1));
        assertTrue("Internal map should contain String.class key", internalMap.containsKey(String.class));
        assertSame("The stored reader should be the same mock instance", mockReader, internalMap.get(String.class));

        // Assert – the internal map is a different instance from the original map
        assertNotSame("Builder should copy the supplied map, not keep the same reference", originalMap, internalMap);

        // Modify the original map after replacement and verify the builder's map is unaffected
        originalMap.put(Integer.class, Mockito.mock(JsonReader.JsonClassReader.class));
        assertThat("Builder's map should remain unchanged after original map mutation",
                internalMap, aMapWithSize(1));
        assertFalse("Builder's map should not contain Integer.class after original map mutation",
                internalMap.containsKey(Integer.class));
    }
}
