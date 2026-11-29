package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.options.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_readWithFactoryIfExists_1_STest {

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange – create a MapResolver instance with the required constructor arguments
        ReadOptions readOptions = new ReadOptions();          // default options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // default tracker
        Converter converter = new Converter();                // default converter

        MapResolver resolver = new MapResolver(readOptions, referenceTracker, converter);

        Map<String, Object> payload = new HashMap<>();
        payload.put("key", "value");

        // Use reflection to access the protected method
        Method readWithFactoryIfExists = MapResolver.class
                .getDeclaredMethod("readWithFactoryIfExists", Object.class, Type.class);
        readWithFactoryIfExists.setAccessible(true);

        // Act – invoke the method with a type that has **no** factory method (String.class)
        Object resultNoFactory = readWithFactoryIfExists.invoke(resolver, payload, String.class);

        // Assert – the method should return null when it cannot locate a factory
        assertNull("Expected null when no factory method exists for the target type", resultNoFactory);

        // Act – invoke the method with a non‑Map object; the method should also return null
        Object resultNotMap = readWithFactoryIfExists.invoke(resolver, "not a map", Integer.class);

        // Assert – non‑Map inputs are ignored and result is null
        assertNull("Expected null when the supplied object is not a Map", resultNotMap);
    }
}
