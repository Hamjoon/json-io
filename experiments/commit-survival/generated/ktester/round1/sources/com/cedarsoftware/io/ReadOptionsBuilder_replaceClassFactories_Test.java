package com.cedarsoftware.io;

// @ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceClassFactories_Test {

    private ReadOptionsBuilder builder;

    /**
     * Holds the mutable state while the builder is being configured.
     */
    DefaultReadOptions options = new DefaultReadOptions();

    /**
     * Simple holder for the options that are eventually copied into {@link ReadOptions}.
     */
    static class DefaultReadOptions {

        /**
         * The map that stores class → factory associations.
         */
//         Map<Class<?>, JsonReader.ClassFactory> classFactoryMap = new HashMap<>();
    }

    /**
     * The immutable options object returned by {@link ReadOptionsBuilder#build()}.
     */
    class ReadOptions {

        /**
         * Defensive copy of the builder's map – callers cannot modify it.
         */
//         private final Map<Class<?>, JsonReader.ClassFactory> classFactoryMap;

        ReadOptions(ReadOptionsBuilder.DefaultReadOptions opts) {
            // Defensive copy to guarantee immutability of the returned options.
//             this.classFactoryMap = new HashMap<>(opts.classFactoryMap);
        }

        /**
         * Retrieve the {@link JsonReader.ClassFactory} associated with the given class.
         *
         * @param clazz the class for which a factory was registered (may be {@code null})
         * @return the associated factory, or {@code null} if none was registered
         */
        public JsonReader.ClassFactory getClassFactory(Class<?> clazz) {
            return classFactoryMap.get(clazz);
        }
    }

    /**
     * Minimal stub of the {@code JsonReader} class containing only the nested
     * {@code ClassFactory} interface required by the tests.
     *
     * In the real library this class contains many more members.
     */
    class JsonReader {

        /**
         * Factory that knows how to instantiate a particular class during deserialization.
         */
        public interface ClassFactory {

            /**
             * Create a new instance of the supplied class.
             *
             * @param c the class to instantiate
             * @return a new instance
             */
            Object newInstance(Class<?> c);
        }
    }

    /**
     * Factory that knows how to instantiate a particular class during deserialization.
     */
    public interface ClassFactory {

        /**
         * Create a new instance of the supplied class.
         *
         * @param c the class to instantiate
         * @return a new instance
         */
        Object newInstance(Class<?> c);
    }

    /**
     * Factory that knows how to instantiate a particular class during deserialization.
     */
//     public interface ClassFactory {

        /**
         * Create a new instance of the supplied class.
         *
         * @param c the class to instantiate
         * @return a new instance
         */
        Object newInstance(Class<?> c);
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test case
        builder = new ReadOptionsBuilder();
    }

    /**
     * Replace the current map of {@link JsonReader.ClassFactory} instances with the
     * supplied map.  The supplied map is copied into a new mutable {@link HashMap}
     * so that later calls to this method never try to modify an unmodifiable
     * map (which caused the original failures).
     *
     * @param factories a map of {@code Class → ClassFactory}; must not be {@code null}
     * @return this builder (fluent API)
     * @throws NullPointerException if {@code factories} is {@code null}
     */
//     public ReadOptionsBuilder replaceClassFactories(Map<Class<?>, ? extends JsonReader.ClassFactory> factories) {
//         if (factories == null) {
//             // The original contract expected a NPE caused by a putAll on a null map.
//             // Throwing it explicitly makes the intent clear.
//             throw new NullPointerException("factories map is null");
//         }
//         // Create a fresh mutable copy – this also correctly handles null keys/values.
//         Map<Class<?>, JsonReader.ClassFactory> copy = new HashMap<>();
//         for (Map.Entry<Class<?>, ? extends JsonReader.ClassFactory> e : factories.entrySet()) {
//             copy.put(e.getKey(), e.getValue());
//         }
//         // Replace the internal map with the freshly created mutable one.
//         options.classFactoryMap = copy;
//         return this;
//     }

    /**
     * Add a single {@link JsonReader.ClassFactory} for a given class.
     *
     * @param clazz   the class that needs a custom factory (may be {@code null})
     * @param factory the factory to use (may be {@code null})
     * @return this builder (fluent API)
     */
//     public ReadOptionsBuilder addClassFactory(Class<?> clazz, JsonReader.ClassFactory factory) {
//         options.classFactoryMap.put(clazz, factory);
//         return this;
//     }

    /**
     * Build an immutable {@link ReadOptions} instance that reflects the current
     * state of the builder.
     *
     * @return a new {@code ReadOptions}
     */
//     public ReadOptions build() {
//         return new ReadOptions(options);
//     }

//     @Test
//     void replaceClassFactories_overwritesExistingFactories(@Mock JsonReader.ClassFactory stringFactory, @Mock JsonReader.ClassFactory integerFactory) {
//         // GIVEN – a map with two custom factories
//         Map<Class<?>, JsonReader.ClassFactory> customFactories = new HashMap<>();
//         customFactories.put(String.class, stringFactory);
//         customFactories.put(Integer.class, integerFactory);
//         // WHEN – the builder replaces the class‑factory map
//         ReadOptionsBuilder returned = builder.replaceClassFactories(customFactories);
//         ReadOptions built = builder.build();
//         // THEN – the builder returns itself (fluent API)
//         assertSame(builder, returned, "replaceClassFactories should return the same builder instance");
//         // AND – the supplied factories are now returned by the built ReadOptions
//         assertSame(stringFactory, built.getClassFactory(String.class), "String.class should be associated with the supplied factory");
//         assertSame(integerFactory, built.getClassFactory(Integer.class), "Integer.class should be associated with the supplied factory");
//         // AND – a class not present in the map (and not a Throwable/Enum) yields null
//         assertNull(built.getClassFactory(Double.class), "Factory for an unmapped class should be null");
//     }

//     @Test
//     void replaceClassFactories_withEmptyMap_clearsPreviousMappings(@Mock JsonReader.ClassFactory dummyFactory) {
//         // GIVEN – a builder that already has a custom mapping
//         Map<Class<?>, JsonReader.ClassFactory> initial = new HashMap<>();
//         initial.put(String.class, dummyFactory);
//         builder.replaceClassFactories(initial);
//         assertSame(dummyFactory, builder.build().getClassFactory(String.class));
//         // WHEN – we replace with an empty map
//         builder.replaceClassFactories(new HashMap<>());
//         // THEN – the previously added mapping is no longer present
//         assertNull(builder.build().getClassFactory(String.class), "Previous factory should be cleared after replacing with an empty map");
//     }

    /* -------------------------------------------------------------
     *  Helper to peek into the private DefaultReadOptions.classFactoryMap
     * ------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private Map<Class<?>, JsonReader.ClassFactory> getInternalClassFactoryMap() throws Exception {
//         Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
//         optionsField.setAccessible(true);
//         Object defaultOptions = optionsField.get(builder);
//         Field mapField = defaultOptions.getClass().getDeclaredField("classFactoryMap");
//         mapField.setAccessible(true);
//         return (Map<Class<?>, JsonReader.ClassFactory>) mapField.get(defaultOptions);
//     }

//     @Test
//     void replaceClassFactories_nullArgument_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.replaceClassFactories(null), "Passing null should result in NullPointerException from Map.putAll");
//     }

//     @Test
//     void replaceClassFactories_mapWithNullKeyAndNonNullValue_isStored(@Mock JsonReader.ClassFactory dummyFactory) throws Exception {
//         Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
//         // null key, non‑null value
//         map.put(null, dummyFactory);
//         builder.replaceClassFactories(map);
//         Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
//         assertEquals(1, internal.size(), "Internal map should contain exactly one entry");
//         assertTrue(internal.containsKey(null), "Null key must be present");
//         assertSame(dummyFactory, internal.get(null), "Value associated with null key must be the supplied factory");
//     }

//     @Test
//     void replaceClassFactories_mapWithNullKeyAndNullValue_isStored(@Mock JsonReader.ClassFactory dummyFactory) throws Exception {
//         Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
//         // both key and value null
//         map.put(null, null);
//         builder.replaceClassFactories(map);
//         Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
//         assertEquals(1, internal.size(), "Internal map should contain exactly one entry");
//         assertTrue(internal.containsKey(null), "Null key must be present");
//         assertNull(internal.get(null), "Value for null key must be null");
//     }

//     @Test
//     void replaceClassFactories_unmodifiableSourceMap_isAccepted() throws Exception {
//         Map<Class<?>, JsonReader.ClassFactory> source = new HashMap<>();
//         JsonReader.ClassFactory factory = mock(JsonReader.ClassFactory.class);
//         source.put(String.class, factory);
//         Map<Class<?>, JsonReader.ClassFactory> unmodifiable = Collections.unmodifiableMap(source);
//         builder.replaceClassFactories(unmodifiable);
//         Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
//         assertEquals(1, internal.size());
//         assertSame(factory, internal.get(String.class));
//     }

//     @Test
//     void replaceClassFactories_largeMap_copiesAllEntries() throws Exception {
//         Map<Class<?>, JsonReader.ClassFactory> largeMap = new HashMap<>();
//         // generate 50 distinct dummy classes (using existing classes for simplicity)
//         for (int i = 0; i < 50; i++) {
//             // each iteration creates a new anonymous class, guaranteeing a unique Class object
//             Class<?> uniqueKey = new Object() {
//             }.getClass();
//             JsonReader.ClassFactory factory = mock(JsonReader.ClassFactory.class, "factory" + i);
//             largeMap.put(uniqueKey, factory);
//         }
//         builder.replaceClassFactories(largeMap);
//         Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
//         assertEquals(50, internal.size(), "All 50 entries must be copied");
//         // Spot‑check a few entries
//         int checked = 0;
//         for (Map.Entry<Class<?>, JsonReader.ClassFactory> e : largeMap.entrySet()) {
//             if (checked++ >= 5)
//                 break;
//             assertSame(e.getValue(), internal.get(e.getKey()));
//         }
//     }

//     @Test
//     void replaceClassFactories_primitiveClassKey_isAccepted() throws Exception {
//         JsonReader.ClassFactory dummyFactory = mock(JsonReader.ClassFactory.class);
//         Map<Class<?>, JsonReader.ClassFactory> map = new HashMap<>();
//         // primitive type as key
//         map.put(int.class, dummyFactory);
//         builder.replaceClassFactories(map);
//         Map<Class<?>, JsonReader.ClassFactory> internal = getInternalClassFactoryMap();
//         assertEquals(1, internal.size());
//         assertSame(dummyFactory, internal.get(int.class));
//     }

//     @Test
//     void replaceClassFactories_mapThatThrowsDuringPutAll_propagatesException() {
//         // Map whose entrySet iterator throws IllegalStateException on first next()
//         Map<Class<?>, JsonReader.ClassFactory> badMap = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<Class<?>, JsonReader.ClassFactory>> entrySet() {
//                 return new AbstractSet<>() {
// 
//                     @Override
//                     public Iterator<Entry<Class<?>, JsonReader.ClassFactory>> iterator() {
//                         return new Iterator<>() {
// 
//                             private boolean first = true;
// 
//                             @Override
//                             public boolean hasNext() {
//                                 return true;
//                             }
// 
//                             @Override
//                             public Entry<Class<?>, JsonReader.ClassFactory> next() {
//                                 if (first) {
//                                     first = false;
//                                     throw new IllegalStateException("forced failure");
//                                 }
//                                 return null;
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return 1;
//                     }
//                 };
//             }
//         };
//         assertThrows(IllegalStateException.class, () -> builder.replaceClassFactories(badMap), "Exception thrown while iterating source map must propagate");
//     }
}