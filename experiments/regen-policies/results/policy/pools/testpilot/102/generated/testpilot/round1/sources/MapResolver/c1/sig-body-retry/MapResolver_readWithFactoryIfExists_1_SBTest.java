package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class MapResolver_readWithFactoryIfExists_1_SBTest {

    /**
     * Subclass that exposes the protected {@code readWithFactoryIfExists} method for testing.
     * It supplies the required constructor arguments to {@link MapResolver}.
     */
    private static class TestableMapResolver extends MapResolver {
        public TestableMapResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        @Override
        public Object readWithFactoryIfExists(Object o, Type compType) {
            // Call the original protected implementation
            return super.readWithFactoryIfExists(o, compType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        TestableMapResolver resolver = new TestableMapResolver();

        // Prepare a non‑null map instance and a Type representing Map
        Map<String, Integer> sampleMap = new HashMap<>();
        sampleMap.put("one", 1);
        Type mapType = Map.class;

        // The current implementation always returns null (no custom reader support for maps)
        Object result = resolver.readWithFactoryIfExists(sampleMap, mapType);
        assertNull("readWithFactoryIfExists should return null for a regular map", result);

        // Also verify that passing null as the object still returns null and does not throw
        Object nullResult = resolver.readWithFactoryIfExists(null, mapType);
        assertNull("readWithFactoryIfExists should return null when the object argument is null", nullResult);
    }
}
