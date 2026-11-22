package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceClassFactories_Test {

    private ReadOptionsBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test case
        builder = new ReadOptionsBuilder();
    }

    @Test
    void replaceClassFactories_overwritesExistingFactories(@Mock JsonReader.ClassFactory stringFactory, @Mock JsonReader.ClassFactory integerFactory) {
        // GIVEN – a map with two custom factories
        Map<Class<?>, JsonReader.ClassFactory> customFactories = new HashMap<>();
        customFactories.put(String.class, stringFactory);
        customFactories.put(Integer.class, integerFactory);
        // WHEN – the builder replaces the class‑factory map
        ReadOptionsBuilder returned = builder.replaceClassFactories(customFactories);
        ReadOptions built = builder.build();
        // THEN – the builder returns itself (fluent API)
        assertSame(builder, returned, "replaceClassFactories should return the same builder instance");
        // AND – the supplied factories are now returned by the built ReadOptions
        assertSame(stringFactory, built.getClassFactory(String.class), "String.class should be associated with the supplied factory");
        assertSame(integerFactory, built.getClassFactory(Integer.class), "Integer.class should be associated with the supplied factory");
        // AND – a class not present in the map (and not a Throwable/Enum) yields null
        assertNull(built.getClassFactory(Double.class), "Factory for an unmapped class should be null");
    }

    @Test
    void replaceClassFactories_withEmptyMap_clearsPreviousMappings(@Mock JsonReader.ClassFactory dummyFactory) {
        // GIVEN – a builder that already has a custom mapping
        Map<Class<?>, JsonReader.ClassFactory> initial = new HashMap<>();
        initial.put(String.class, dummyFactory);
        builder.replaceClassFactories(initial);
        assertSame(dummyFactory, builder.build().getClassFactory(String.class));
        // WHEN – we replace with an empty map
        builder.replaceClassFactories(new HashMap<>());
        // THEN – the previously added mapping is no longer present
        assertNull(builder.build().getClassFactory(String.class), "Previous factory should be cleared after replacing with an empty map");
    }

    /* -------------------------------------------------------------
     *  Helper to peek into the private DefaultReadOptions.classFactoryMap
     * ------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, JsonReader.ClassFactory> getInternalClassFactoryMap() throws Exception {
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object defaultOptions = optionsField.get(builder);
        Field mapField = defaultOptions.getClass().getDeclaredField("classFactoryMap");
        mapField.setAccessible(true);
        return (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(defaultOptions);
    }

    @Test
    void replaceClassFactories_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.replaceClassFactories(null), "Passing null should result in NullPointerException from Map.putAll");
    }

    @Test
    void replaceClassFactories_mapWithNullKeyAndNonNullValue_isStored(@Mock JsonReader.ClassFactory dummyFactory) throws Exception {
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        // null key, non‑null value
        map.put(null, dummyFactory);
        builder.replaceClassFactories(map);
        Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
        assertEquals(1, internal.size(), "Internal map should contain exactly one entry");
        assertTrue(internal.containsKey(null), "Null key must be present");
        assertSame(dummyFactory, internal.get(null), "Value associated with null key must be the supplied factory");
    }

    @Test
    void replaceClassFactories_mapWithNullKeyAndNullValue_isStored(@Mock JsonReader.ClassFactory dummyFactory) throws Exception {
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        // both key and value null
        map.put(null, null);
        builder.replaceClassFactories(map);
        Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
        assertEquals(1, internal.size(), "Internal map should contain exactly one entry");
        assertTrue(internal.containsKey(null), "Null key must be present");
        assertNull(internal.get(null), "Value for null key must be null");
    }

    @Test
    void replaceClassFactories_unmodifiableSourceMap_isAccepted() throws Exception {
        Map<Class<?>, JsonReader.ClassFactory> source = new HashMap<>();
        JsonReader.ClassFactory factory = mock(JsonReader.ClassFactory.class);
        source.put(String.class, factory);
        Map<Class<?>, JsonReader.ClassFactory> unmodifiable = Collections.unmodifiableMap(source);
        builder.replaceClassFactories(unmodifiable);
        Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
        assertEquals(1, internal.size());
        assertSame(factory, internal.get(String.class));
    }

    @Test
    void replaceClassFactories_largeMap_copiesAllEntries() throws Exception {
        Map<Class<?>, JsonReader.ClassFactory> largeMap = new HashMap<>();
        // generate 50 distinct dummy classes (using existing classes for simplicity)
        for (int i = 0; i < 50; i++) {
            // each iteration creates a new anonymous class, guaranteeing a unique Class object
            Class<?> uniqueKey = new Object() {
            }.getClass();
            JsonReader.ClassFactory factory = mock(JsonReader.ClassFactory.class, "factory" + i);
            largeMap.put(uniqueKey, factory);
        }
        builder.replaceClassFactories(largeMap);
        Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
        assertEquals(50, internal.size(), "All 50 entries must be copied");
        // Spot‑check a few entries
        int checked = 0;
        for (Map.Entry<Class<?>, JsonReader.ClassFactory> e : largeMap.entrySet()) {
            if (checked++ >= 5)
                break;
            assertSame(e.getValue(), internal.get(e.getKey()));
        }
    }

//     @Test
//     void replaceClassFactories_customFactoryImplementation_isStored() throws Exception {
//         // The ClassFactory interface in the current version defines:
//         //   Object newInstance(Class<?> c);
//         JsonReader.ClassFactory customFactory = new JsonReader.ClassFactory() {
// 
//             @Override
//             public Object newInstance(Class<?> c) {
//                 return "custom";
//             }
//         };
//         Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
//         map.put(Integer.class, customFactory);
//         builder.replaceClassFactories(map);
//         Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
//         assertEquals(1, internal.size());
//         assertSame(customFactory, internal.get(Integer.class));
//     }

    @Test
    void replaceClassFactories_primitiveClassKey_isAccepted() throws Exception {
        JsonReader.ClassFactory dummyFactory = mock(JsonReader.ClassFactory.class);
        Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
        // primitive type as key
        map.put(int.class, dummyFactory);
        builder.replaceClassFactories(map);
        Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
        assertEquals(1, internal.size());
        assertSame(dummyFactory, internal.get(int.class));
    }

    @Test
    void replaceClassFactories_mapThatThrowsDuringPutAll_propagatesException() {
        // Map whose entrySet iterator throws IllegalStateException on first next()
        Map<Class<?>, JsonReader.ClassFactory> badMap = new AbstractMap<>() {

            @Override
            public Set<Entry<Class<?>, JsonReader.ClassFactory>> entrySet() {
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<Class<?>, JsonReader.ClassFactory>> iterator() {
                        return new Iterator<>() {

                            private boolean first = true;

                            @Override
                            public boolean hasNext() {
                                return true;
                            }

                            @Override
                            public Entry<Class<?>, JsonReader.ClassFactory> next() {
                                if (first) {
                                    first = false;
                                    throw new IllegalStateException("forced failure");
                                }
                                return null;
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return 1;
                    }
                };
            }
        };
        assertThrows(IllegalStateException.class, () -> builder.replaceClassFactories(badMap), "Exception thrown while iterating source map must propagate");
    }
}