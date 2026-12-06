package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the {@code WriteOptionsBuilder#lruSize(int)} method.
 */
public class WriteOptionsBuilder_lruSize_25_SBDTest {

    /**
     * Retrieves the configured maximum size of an LRU cache instance.
     * The implementation of {@code LRUCache} in json‑io has historically
     * stored this value in a private field called {@code maxSize}, but
     * newer versions expose it via a {@code getMaxSize()} method.
     *
     * @param cache the cache instance
     * @return the configured maximum size
     * @throws Exception if neither a field nor a method can be found
     */
    private int getCacheMaxSize(Object cache) throws Exception {
        // Try the private field first (older implementations)
        try {
            Field maxSizeField = cache.getClass().getDeclaredField("maxSize");
            maxSizeField.setAccessible(true);
            return (int) maxSizeField.get(cache);
        } catch (NoSuchFieldException ignored) {
            // Fall back to a public getter (newer implementations)
            try {
                Method getMaxSize = cache.getClass().getMethod("getMaxSize");
                return (int) getMaxSize.invoke(cache);
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException(
                        "Unable to determine maxSize for cache class " + cache.getClass().getName(),
                        e);
            }
        }
    }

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
        int accessorMax = getCacheMaxSize(accessorCache);
        assertEquals("accessorsCache maxSize should match the configured lruSize",
                expectedSize, accessorMax);

        int classMetaMax = getCacheMaxSize(classMetaCache);
        assertEquals("classMetaCache maxSize should match the configured lruSize",
                expectedSize, classMetaMax);
    }
}
