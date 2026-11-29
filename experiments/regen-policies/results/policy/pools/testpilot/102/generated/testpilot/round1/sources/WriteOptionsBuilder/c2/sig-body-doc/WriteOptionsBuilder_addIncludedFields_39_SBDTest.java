package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.*;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class WriteOptionsBuilder_addIncludedFields_39_SBDTest {

    @Test
    public void testAddIncludedFields() {
        // Create a real builder and spy on it so we can verify internal calls
        WriteOptionsBuilder realBuilder = new WriteOptionsBuilder();
        WriteOptionsBuilder builder = spy(realBuilder);

        // Prepare test data
        List<String> stringFields = new ArrayList<>(Arrays.asList("fieldA", "fieldB"));
        List<String> intFields = Collections.singletonList("value");

        Map<Class<?>, Collection<String>> includedMap = new HashMap<>();
        includedMap.put(String.class, stringFields);
        includedMap.put(Integer.class, intFields);

        // Invoke the method under test
        WriteOptionsBuilder result = builder.addIncludedFields(includedMap);

        // The method should return the same builder instance (fluent API)
        assertSame("addIncludedFields should return the same builder instance", builder, result);

        // Verify that the overloaded addIncludedFields(Class, Collection) was called for each entry
        verify(builder, times(1)).addIncludedFields(String.class, stringFields);
        verify(builder, times(1)).addIncludedFields(Integer.class, intFields);
    }
}
