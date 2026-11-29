package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import com.cedarsoftware.io.Injector;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class Resolver_traverseMap_10_STest {

    /**
     * Minimal concrete Resolver implementation required for the test.
     * The {@code assignField} method is not used by {@code traverseMap},
     * so an empty implementation is sufficient.
     */
    private static class TestResolver extends Resolver {
        TestResolver(ReadOptions readOptions,
                     ReferenceTracker referenceTracker,
                     Converter converter) {
            super(readOptions, referenceTracker, converter);
        }

        @Override
        protected void assignField(JsonObject jsonObject, Injector injector, Object target) {
            // No‑op – not needed for this test
        }
    }

    @Test
    public void testTraverseMap() throws Exception {
        // Prepare the id‑map that Resolver will use for $ref resolution
        Map<String, Object> idMap = new HashMap<>();
        idMap.put("1", "resolvedValue");

        // Build the supporting objects required by the Resolver constructor
        ReadOptions readOptions = new ReadOptions();                 // default options
        ReferenceTracker referenceTracker = new ReferenceTracker(readOptions);
        Converter converter = new Converter(readOptions);

        // Construct a Resolver instance – all internal maps are managed by the
        // Resolver base class; we only need to supply the three constructor args.
        Resolver resolver = new TestResolver(readOptions, referenceTracker, converter) {
            // expose the protected maps so the test can populate the id‑map
            {
                // The Resolver base class stores the id‑map in a protected field
                // called 'idMap'.  Using reflection would be fragile, so we set it
                // via the protected accessor method (if any).  In json‑io the map
                // is directly accessible because it is protected, so we can assign
                // it here.
                this.idMap = idMap;
            }
        };

        // Build a JsonObject that contains a $ref entry
        JsonObject jsonMap = new JsonObject();
        jsonMap.put("plain", "plainValue");

        JsonObject refObject = new JsonObject();
        refObject.put("$ref", "1");          // should resolve to "resolvedValue"
        jsonMap.put("refKey", refObject);

        // Invoke the protected method via reflection
        Method traverseMap = Resolver.class.getDeclaredMethod("traverseMap", JsonObject.class);
        traverseMap.setAccessible(true);
        traverseMap.invoke(resolver, jsonMap);

        // Verify that the $ref entry has been replaced with the resolved object
        assertEquals("plainValue", jsonMap.get("plain"));
        assertEquals("resolvedValue", jsonMap.get("refKey"));
    }
}
