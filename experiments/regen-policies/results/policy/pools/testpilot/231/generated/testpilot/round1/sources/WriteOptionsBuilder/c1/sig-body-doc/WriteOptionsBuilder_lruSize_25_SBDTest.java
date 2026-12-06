package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code WriteOptionsBuilder#lruSize(int)} method.
 */
public class WriteOptionsBuilder_lruSize_25_SBDTest {

    @Test
    public void testLruSize() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        int expectedSize = 7;

        // Act – set the LRU size
        builder.lruSize(expectedSize);

        // -----------------------------------------------------------------
        // Use reflection to inspect the private state that the builder mutates
        // -----------------------------------------------------------------

        // 1. Retrieve the internal WriteOptions instance
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        assertNotNull("The internal options object should not be null", options);

        // 2. Verify that the lruSize field inside WriteOptions was updated
        Field lruSizeField = options.getClass().getDeclaredField("lruSize");
        lruSizeField.setAccessible(true);
        assertEquals("The lruSize field should reflect the value passed to lruSize()",
                expectedSize, lruSizeField.getInt(options));

        // 3. Verify that the accessor cache was replaced with an LRUCache
        Field accessorCacheField = options.getClass().getDeclaredField("accessorsCache");
        accessorCacheField.setAccessible(true);
        Object accessorCache = accessorCacheField.get(options);
        assertNotNull("accessorsCache should not be null", accessorCache);
        assertEquals("accessorsCache should be an LRUCache",
                "LRUCache", accessorCache.getClass().getSimpleName());

        // 4. Verify that the class‑meta cache was replaced with an LRUCache
        Field classMetaCacheField = options.getClass().getDeclaredField("classMetaCache");
        classMetaCacheField.setAccessible(true);
        Object classMetaCache = classMetaCacheField.get(options);
        assertNotNull("classMetaCache should not be null", classMetaCache);
        assertEquals("classMetaCache should be an LRUCache",
                "LRUCache", classMetaCache.getClass().getSimpleName());

        // 5. Both caches should have a max size equal to the value we set
        Field maxSizeField = accessorCache.getClass().getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        int accessorMax = (int) maxSizeField.get(accessorCache);
        assertEquals("accessorsCache maxSize should match the configured lruSize",
                expectedSize, accessorMax);

        Field maxSizeField2 = classMetaCache.getClass().getDeclaredField("maxSize");
        maxSizeField2.setAccessible(true);
        int classMetaMax = (int) maxSizeField2.get(classMetaCache);
        assertEquals("classMetaCache maxSize should match the configured lruSize",
                expectedSize, classMetaMax);
    }
}
