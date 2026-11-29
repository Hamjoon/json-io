package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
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
        // Arrange – create a mock JsonClassReader and a map containing it
        @SuppressWarnings("unchecked")
        JsonReader.JsonClassReader mockReader = Mockito.mock(JsonReader.JsonClassReader.class);
        Map<Class<?>, JsonReader.JsonClassReader> customMap = new HashMap<>();
        customMap.put(String.class, mockReader);

        // Act – replace the internal custom‑reader map and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceCustomReaderClasses(customMap);
        ReadOptions options = builder.build();

        // Assert – obtain the map from the built ReadOptions via reflection
        Field field = ReadOptions.class.getDeclaredField("customReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, JsonReader.JsonClassReader> resultMap =
                (Map<Class<?>, JsonReader.JsonClassReader>) field.get(options);

        // The map instance should be the same (builder does not copy it)
        assertSame(
                "The custom reader map should be the same instance supplied to replaceCustomReaderClasses",
                customMap, resultMap);

        // The map must contain the expected entry
        assertThat(resultMap.entrySet(), hasSize(1));
        assertThat(resultMap, hasEntry(equalTo(String.class), sameInstance(mockReader)));
    }
}
