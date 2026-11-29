package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_readWithFactoryIfExists_1_SBTest {

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange – create a MapResolver with mocked dependencies required by its constructor
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);
        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        // Use reflection to make the protected method accessible
        Method readWithFactoryIfExists = MapResolver.class
                .getDeclaredMethod("readWithFactoryIfExists", Object.class, Type.class);
        readWithFactoryIfExists.setAccessible(true);

        // Act – invoke the method with a non‑null map
        Map<String, Integer> sampleMap = Collections.singletonMap("key", 42);
        Object resultNonNull = readWithFactoryIfExists.invoke(resolver, sampleMap, Map.class);

        // Assert – the implementation always returns null (no custom reader support for maps)
        assertNull("Expected null when a map is supplied", resultNonNull);

        // Act – invoke the method with a null object
        Object resultNull = readWithFactoryIfExists.invoke(resolver, null, Map.class);

        // Assert – still null
        assertNull("Expected null when null is supplied", resultNull);
    }
}
