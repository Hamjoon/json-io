package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceClassFactories_Test {

    /**
     * Builder instance used in each test.
     */
    private ReadOptionsBuilder builder;

    /**
     * Simple placeholder class used as a key in the factories map.
     */
    private static final class Dummy {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for every test to avoid cross‑test contamination.
        builder = new ReadOptionsBuilder();
    }

    /**
     * Verifies that {@code replaceClassFactories} clears the existing map and
     * stores the supplied factories.  After building the {@link ReadOptions},
     * the factory associated with the supplied class must be the same instance
     * that was put into the map.
     */
    @Test
    void replaceClassFactories_replacesExistingFactories() {
        // Arrange – a mock factory for the Dummy class.
        JsonReader.ClassFactory dummyFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> factories = new HashMap<>();
        factories.put(Dummy.class, dummyFactory);
        // Act – replace the internal map and build the options.
        builder.replaceClassFactories(factories);
        ReadOptions readOptions = builder.build();
        // Assert – the factory returned for Dummy.class is the one we supplied.
        assertSame(dummyFactory, readOptions.getClassFactory(Dummy.class), "The factory for Dummy should be the one supplied via replaceClassFactories");
    }

    /**
     * Ensures that a second call to {@code replaceClassFactories} clears any
     * previously stored factories.  After replacing with an empty map, the
     * previously registered factory must no longer be available.
     */
    @Test
    void replaceClassFactories_clearsPreviousEntriesWhenCalledAgain() {
        // Arrange – first map with a factory.
        JsonReader.ClassFactory firstFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> firstMap = new HashMap<>();
        firstMap.put(Dummy.class, firstFactory);
        builder.replaceClassFactories(firstMap);
        // Act – replace with an empty map.
        builder.replaceClassFactories(new HashMap<>());
        ReadOptions readOptions = builder.build();
        // Assert – the factory for Dummy should now be null (no custom factory).
        assertNull(readOptions.getClassFactory(Dummy.class), "After replacing with an empty map, no factory should be associated with Dummy");
    }

    /* --------------------------------------------------------------
     *  Basic replacement – map is stored and previous entries cleared
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_basicReplacement_storesSuppliedFactories() {
        JsonReader.ClassFactory stringFactory = mock(JsonReader.ClassFactory.class);
        JsonReader.ClassFactory intFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> factories = Map.of(String.class, stringFactory, Integer.class, intFactory);
        // method chaining check – the same builder instance must be returned
        ReadOptionsBuilder returned = builder.replaceClassFactories(factories);
        assertSame(builder, returned, "replaceClassFactories should return the same builder for chaining");
        ReadOptions readOptions = builder.build();
        assertSame(stringFactory, readOptions.getClassFactory(String.class), "Factory for String should be the one supplied");
        assertSame(intFactory, readOptions.getClassFactory(Integer.class), "Factory for Integer should be the one supplied");
        assertNull(readOptions.getClassFactory(Double.class), "No factory was registered for Double, so null must be returned");
    }

    /* --------------------------------------------------------------
     *  Empty map clears previously registered factories
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_emptyMapClearsPreviousFactories() {
        JsonReader.ClassFactory dummyFactory = mock(JsonReader.ClassFactory.class);
        builder.replaceClassFactories(Map.of(Dummy.class, dummyFactory));
        // replace with an empty map
        builder.replaceClassFactories(Collections.emptyMap());
        ReadOptions readOptions = builder.build();
        assertNull(readOptions.getClassFactory(Dummy.class), "After replacing with an empty map, no factory should be associated with Dummy");
    }

    /* --------------------------------------------------------------
     *  Null argument – expect NPE
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.replaceClassFactories(null), "Passing null should result in NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Map containing null key or null value – expect NPE
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_mapWithNullKeyOrValue_throwsNPE() {
        JsonReader.ClassFactory stringFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> badMap = new HashMap<>();
        // null key
        badMap.put(null, stringFactory);
        // null value
        badMap.put(Integer.class, null);
        assertThrows(NullPointerException.class, () -> builder.replaceClassFactories(badMap), "Map with null key or value should cause NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Override default Throwable and Enum factories
     * -------------------------------------------------------------- */
//     @Test
//     void replaceClassFactories_overridesDefaultThrowableAndEnumFactories() {
//         JsonReader.ClassFactory customThrowableFactory = mock(JsonReader.ClassFactory.class);
//         JsonReader.ClassFactory customEnumFactory = mock(JsonReader.ClassFactory.class);
//         Map<Class<?>, JsonReader.ClassFactory> factories = Map.of(Throwable.class, customThrowableFactory, MyEnum.class, customEnumFactory);
//         builder.replaceClassFactories(factories);
//         ReadOptions readOptions = builder.build();
//         // Exact matches – should return the custom factories
//         assertSame(customThrowableFactory, readOptions.getClassFactory(Throwable.class), "Custom Throwable factory must be returned for Throwable.class");
//         assertSame(customEnumFactory, readOptions.getClassFactory(MyEnum.class), "Custom Enum factory must be returned for MyEnum.class");
//         // Sub‑classes use the default fallback, not the custom one
//         JsonReader.ClassFactory resultForSubclass = readOptions.getClassFactory(IllegalArgumentException.class);
//         assertNotSame(customThrowableFactory, resultForSubclass, "Subclass of Throwable should not receive the custom factory (fallback to default)");
//         JsonReader.ClassFactory resultForOtherEnum = readOptions.getClassFactory(java.time.DayOfWeek.class);
//         assertNotSame(customEnumFactory, resultForOtherEnum, "Other enum types should use the default enum factory, not the custom one");
//     }

    /* --------------------------------------------------------------
     *  Previously added factories are cleared before new ones are added
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_clearsPreviouslyAddedFactories() {
        JsonReader.ClassFactory intFactory = mock(JsonReader.ClassFactory.class);
        JsonReader.ClassFactory stringFactory = mock(JsonReader.ClassFactory.class);
        // register via addClassFactory first
        builder.addClassFactory(Integer.class, intFactory);
        // now replace with a map that only contains String
        builder.replaceClassFactories(Map.of(String.class, stringFactory));
        ReadOptions readOptions = builder.build();
        assertNull(readOptions.getClassFactory(Integer.class), "Factory for Integer should have been cleared by replaceClassFactories");
        assertSame(stringFactory, readOptions.getClassFactory(String.class), "Factory for String should be present after replacement");
    }

    /* --------------------------------------------------------------
     *  Method chaining after replacement works
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_methodChainingAllowsFurtherConfiguration() {
        JsonReader.ClassFactory doubleFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> factories = Map.of(Double.class, doubleFactory);
        // chain another builder call after replacement
        ReadOptions readOptions = builder.replaceClassFactories(factories).allowNanAndInfinity(true).build();
        assertTrue(readOptions.isAllowNanAndInfinity(), "allowNanAndInfinity flag must be true after chained call");
        assertSame(doubleFactory, readOptions.getClassFactory(Double.class), "Factory for Double must be the custom one supplied");
    }

    /* --------------------------------------------------------------
     *  Map with a non‑Class key – expect IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_mapWithNonClassKey_throwsIllegalArgumentException() {
        JsonReader.ClassFactory stringFactory = mock(JsonReader.ClassFactory.class);
        Map rawMap = new HashMap();
        // key is a String, not a Class
        rawMap.put("NotAClass", stringFactory);
        assertThrows(IllegalArgumentException.class, () -> builder.replaceClassFactories(rawMap), "Map with a key that is not a Class should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Map with a value that does not implement ClassFactory – expect IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_mapWithInvalidValue_throwsIllegalArgumentException() {
        Map<Class<?>, Object> rawMap = new HashMap<>();
        // value is not a ClassFactory
        rawMap.put(String.class, new Object());
        assertThrows(IllegalArgumentException.class, () -> builder.replaceClassFactories((Map) rawMap), "Map with a value that is not a JsonReader.ClassFactory should cause IllegalArgumentException");
    }

    /* --------------------------------------------------------------
     *  Map implementation that throws during iteration – exception propagates
     * -------------------------------------------------------------- */
    @Test
    void replaceClassFactories_mapThatThrowsDuringIteration_propagatesException() {
        JsonReader.ClassFactory dummyFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> badMap = new AbstractMap<>() {

            @Override
            public Set<Entry<Class<?>, JsonReader.ClassFactory>> entrySet() {
                throw new RuntimeException("iteration failure");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.replaceClassFactories(badMap), "Exception thrown while iterating the map should propagate");
        assertEquals("iteration failure", ex.getMessage(), "Exception message must match the one thrown by the map");
    }
}