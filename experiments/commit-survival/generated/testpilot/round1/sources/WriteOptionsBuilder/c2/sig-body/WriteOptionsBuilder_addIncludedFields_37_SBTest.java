package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_addIncludedFields_37_SBTest {

    // Simple POJO used only for its Class object in the test
    public static class Dummy {
        public String a;
        public int b;
    }

    @Test
    public void testAddIncludedFields() throws Exception {
        // Arrange – create a builder and a map with two classes and field collections
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        Map<Class<?>, Collection<String>> input = new HashMap<>();
        input.put(Dummy.class, Arrays.asList("a", "b"));
        input.put(String.class, Collections.singletonList("value")); // String is just a placeholder

        // Act – invoke the method under test
        builder.addIncludedFields(input);

        // Assert – use reflection to read the private field that stores the data
        Field field = WriteOptionsBuilder.class.getDeclaredField("includedFieldNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Collection<String>> internalMap = (Map<Class<?>, Collection<String>>) field.get(builder);

        assertNotNull("Internal map must not be null", internalMap);
        assertThat("Map should contain exactly the two classes we added",
                internalMap.keySet(), containsInAnyOrder(Dummy.class, String.class));

        // Verify the collections for each class
        Collection<String> dummyFields = internalMap.get(Dummy.class);
        assertNotNull("Dummy entry must have a collection", dummyFields);
        assertThat(dummyFields, containsInAnyOrder("a", "b"));

        Collection<String> stringFields = internalMap.get(String.class);
        assertNotNull("String entry must have a collection", stringFields);
        assertThat(stringFields, contains("value"));
    }
}
