package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ReadOptionsBuilder#replaceClassFactories(Map)}.
 */
public class ReadOptionsBuilder_replaceClassFactories_18_STest {

    @Test
    public void testReplaceClassFactories() {
        // Arrange – create two mock factories
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory<String> stringFactory = Mockito.mock(JsonReader.ClassFactory.class);
        @SuppressWarnings("unchecked")
        JsonReader.ClassFactory<Integer> integerFactory = Mockito.mock(JsonReader.ClassFactory.class);

        Map<Class<?>, JsonReader.ClassFactory> newFactories = new HashMap<>();
        newFactories.put(String.class, stringFactory);
        newFactories.put(Integer.class, integerFactory);

        // Act – replace the factories in a fresh builder and build the options
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceClassFactories(newFactories);
        ReadOptions options = builder.build();

        // Assert – the resulting map should be exactly the one we supplied
        Map<Class<?>, JsonReader.ClassFactory> result = options.getClassFactories();

        assertEquals("Factory map size should match the supplied map", newFactories.size(), result.size());
        assertSame("String factory should be the one supplied", stringFactory, result.get(String.class));
        assertSame("Integer factory should be the one supplied", integerFactory, result.get(Integer.class));

        // The key set should contain exactly the two classes we added, no more, no less
        assertThat("Resulting key set should contain only the supplied classes",
                result.keySet(),
                Matchers.containsInAnyOrder(String.class, Integer.class));
    }
}
