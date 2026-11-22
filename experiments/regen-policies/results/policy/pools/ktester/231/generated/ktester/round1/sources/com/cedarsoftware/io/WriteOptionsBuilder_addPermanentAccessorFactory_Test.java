package com.cedarsoftware.io;

import java.io.IOException;
import java.io.Writer;
import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentAccessorFactory_Test {

    /**
     * a factory that records whether its buildAccessor method was invoked
     */
    static class TestAccessorFactory implements AccessorFactory {

        boolean called = false;

        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            called = true;
            // returning null is fine for the purpose of the test
            return null;
        }
    }

    /**
     * Simple POJO used by the accessor factory in the first two tests.
     */
    public static class Example {

        public int value;

        public int getValue() {
            return value;
        }
    }

    /**
     * Minimal {@link AccessorFactory} implementation that records whether it was invoked.
     */
    static class RecordingAccessorFactory implements AccessorFactory {

        boolean called = false;

        @Override
        public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
            called = true;
            // returning null is sufficient for the test
            return null;
        }
    }

    /**
     * Ensure a clean static map before each test to avoid cross‑test contamination.
     */
    @BeforeEach
    void clearStaticMap() throws Exception {
        Map<String, AccessorFactory> map = getBaseAccessorFactoriesMap();
        map.clear();
    }

    /**
     * clean‑up any permanent factories that might have been left behind by a test
     */
    @AfterEach
    void teardownAfterEach() {
        // the names we use in the tests are known; remove them if they exist
        WriteOptionsBuilder.removePermanentAccessorFactory("tempFactory");
        WriteOptionsBuilder.removePermanentAccessorFactory("tempFactory2");
    }

    @Test
    void testAddPermanentAccessorFactory_isSeenByFutureBuilders() {
        TestAccessorFactory factory = new TestAccessorFactory();
        // register the factory permanently
        WriteOptionsBuilder.addPermanentAccessorFactory("tempFactory", factory);
        // a brand‑new builder should pick up the permanent factory
        WriteOptions opts = new WriteOptionsBuilder().build();
        // trigger accessor creation for Example – this will invoke the factory if it is registered
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        // we only care that the factory was called; the returned list may be empty because the factory returns null
        assertTrue(factory.called, "Permanent accessor factory should have been invoked");
    }

    @Test
    void testRemovePermanentAccessorFactory_preventsFutureBuildersFromUsingIt() {
        RecordingAccessorFactory factory = new RecordingAccessorFactory();
        // first add it permanently
        WriteOptionsBuilder.addPermanentAccessorFactory("tempFactory2", factory);
        // now remove it
        WriteOptionsBuilder.removePermanentAccessorFactory("tempFactory2");
        // a new builder should *not* see the factory
        WriteOptions opts = new WriteOptionsBuilder().build();
        // calling getAccessorsForClass must not trigger the factory
        List<Accessor> accessors = opts.getAccessorsForClass(Example.class);
        assertFalse(factory.called, "Factory should not be invoked after removal");
    }

    /**
     * Helper to obtain the private static {@code BASE_ACCESSOR_FACTORIES} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, AccessorFactory> getBaseAccessorFactoriesMap() throws Exception {
        Field f = WriteOptionsBuilder.class.getDeclaredField("BASE_ACCESSOR_FACTORIES");
        f.setAccessible(true);
        return (Map<String, AccessorFactory>) f.get(null);
    }

    @Test
    void testAddPermanentAccessorFactory_storesFactoryInStaticMap() throws Exception {
        AccessorFactory dummyFactory = new AccessorFactory() {

            @Override
            public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
                return null;
            }
        };
        WriteOptionsBuilder.addPermanentAccessorFactory("customFactory", dummyFactory);
        Map<String, AccessorFactory> map = getBaseAccessorFactoriesMap();
        assertTrue(map.containsKey("customFactory"), "BASE_ACCESSOR_FACTORIES should contain the key \"customFactory\"");
        assertSame(dummyFactory, map.get("customFactory"), "The stored factory instance should be the one that was added");
    }

    @Test
    void testAddPermanentAccessorFactory_overwritesExistingFactory() throws Exception {
        AccessorFactory firstFactory = new AccessorFactory() {

            @Override
            public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
                return null;
            }
        };
        AccessorFactory secondFactory = new AccessorFactory() {

            @Override
            public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
                return null;
            }
        };
        // first registration
        WriteOptionsBuilder.addPermanentAccessorFactory("customFactory", firstFactory);
        // second registration with same name – should overwrite
        WriteOptionsBuilder.addPermanentAccessorFactory("customFactory", secondFactory);
        Map<String, AccessorFactory> map = getBaseAccessorFactoriesMap();
        assertSame(secondFactory, map.get("customFactory"), "Second factory should overwrite the first one for the same name");
    }

    @Test
    void testAddPermanentAccessorFactory_nullName_throwsNPE() {
        AccessorFactory dummyFactory = (field, nonStandardGetters, uniqueFieldName) -> null;
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAccessorFactory(null, dummyFactory), "Passing a null name should result in NullPointerException");
    }

    @Test
    void testAddPermanentAccessorFactory_nullFactory_throwsNPE() {
        assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAccessorFactory("nullFactory", null), "Passing a null factory should result in NullPointerException");
    }
}
