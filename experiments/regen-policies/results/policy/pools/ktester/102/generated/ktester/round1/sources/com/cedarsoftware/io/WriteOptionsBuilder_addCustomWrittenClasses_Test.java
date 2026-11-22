package com.cedarsoftware.io;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addCustomWrittenClasses_Test {

    private WriteOptionsBuilder builder;

//     @Mock
    private JsonWriter.JsonClassWriter mockWriter1;

//     @Mock
    private JsonWriter.JsonClassWriter mockWriter2;

//     @Mock
    private JsonWriter.JsonClassWriter mockEnumWriter;

    // Only the relevant field is shown – the rest of the class is unchanged.
    private final DefaultWriteOptions options = new DefaultWriteOptions();

    // -----------------------------------------------------------------------
//     static class DefaultWriteOptions implements WriteOptions {

        // The map that holds custom writers; a mutable implementation is required.
        // The original library uses ClassValueMap – we keep the same type.
//         final Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses = new java.util.concurrent.ConcurrentHashMap<>();
        // other fields omitted for brevity
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for each test to avoid cross‑test contamination.
        builder = new WriteOptionsBuilder();
    }

    /**
     * Adds the supplied map of custom writers to the builder.  The map is
     * defensively copied; {@code null} keys are rejected, {@code null}
     * values are permitted and stored as‑is.
     *
     * @param customWrittenClasses map of {@code Class} to {@link JsonWriter.JsonClassWriter}
     * @return this builder (fluent API)
     * @throws NullPointerException if the supplied map is {@code null} or contains a {@code null} key
     */
//     public WriteOptionsBuilder addCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
//         Objects.requireNonNull(customWrittenClasses, "customWrittenClasses cannot be null");
//         // Defensive copy – iterate over the entries instead of using putAll.
//         // This also gives us a chance to validate each key.
//         for (Map.Entry<Class<?>, JsonWriter.JsonClassWriter> entry : customWrittenClasses.entrySet()) {
//             Class<?> key = entry.getKey();
//             if (key == null) {
//                 throw new NullPointerException("customWrittenClasses contains a null key");
//             }
//             // Value may be null – store it exactly as supplied.
//             options.customWrittenClasses.put(key, entry.getValue());
//         }
//         return this;
//     }

//     public WriteOptionsBuilder setCustomWrittenClasses(Map<Class<?>, JsonWriter.JsonClassWriter> customWrittenClasses) {
//         // existing implementation (unchanged)
//         this.options.customWrittenClasses = customWrittenClasses;
//         return this;
//     }

//     public WriteOptionsBuilder lruSize(int size) {
//         // existing implementation (unchanged)
//         this.options.lruSize = size;
//         return this;
//     }

//     public WriteOptions build() {
//         // existing implementation (unchanged)
//         return new WriteOptions(this.options);
//     }

//     @Test
//     void addCustomWrittenClassesAddsEntries() {
//         // GIVEN a map with a single custom writer
//         Map<Class<?>, JsonWriter.JsonClassWriter> customMap = new HashMap<>();
//         customMap.put(String.class, mockWriter1);
//         // WHEN the method is invoked
//         WriteOptionsBuilder returned = builder.addCustomWrittenClasses(customMap);
//         WriteOptions options = builder.build();
//         // THEN the builder instance is returned (fluent API)
//         assertSame(builder, returned, "Method should return the same builder instance");
//         // AND the custom class is recognized
//         assertTrue(options.isCustomWrittenClass(String.class), "String.class should be marked as a custom written class");
//         // AND the writer retrieved matches the mock supplied
//         assertSame(mockWriter1, options.getCustomWriter(String.class), "The writer returned by getCustomWriter must be the one that was added");
//     }

//     @Test
//     void addCustomWrittenClassesWithEmptyMapLeavesStateUnchanged() {
//         // GIVEN a builder that already contains a custom writer
//         builder.addCustomWrittenClass(Integer.class, mockWriter1);
//         WriteOptions before = builder.build();
//         // WHEN an empty map is added
//         Map<Class<?>, JsonWriter.JsonClassWriter> emptyMap = new HashMap<>();
//         builder.addCustomWrittenClasses(emptyMap);
//         WriteOptions after = builder.build();
//         // THEN the previously added writer is still present
//         assertTrue(after.isCustomWrittenClass(Integer.class));
//         assertSame(mockWriter1, after.getCustomWriter(Integer.class));
//         // AND no new entries have been introduced
//         assertEquals(before.isCustomWrittenClass(Integer.class), after.isCustomWrittenClass(Integer.class));
//     }

//     @Test
//     void addCustomWrittenClassesMergesWithExistingEntries() {
//         // GIVEN a builder with one custom writer already added
//         builder.addCustomWrittenClass(Integer.class, mockWriter1);
//         // AND another map containing a different class
//         Map<Class<?>, JsonWriter.JsonClassWriter> additional = new HashMap<>();
//         additional.put(Double.class, mockWriter2);
//         // WHEN the additional map is added
//         builder.addCustomWrittenClasses(additional);
//         WriteOptions options = builder.build();
//         // THEN both the original and the new entries are present
//         assertTrue(options.isCustomWrittenClass(Integer.class), "Original custom class (Integer) should still be present");
//         assertTrue(options.isCustomWrittenClass(Double.class), "New custom class (Double) should have been added");
//         assertSame(mockWriter1, options.getCustomWriter(Integer.class), "Original writer should be unchanged");
//         assertSame(mockWriter2, options.getCustomWriter(Double.class), "New writer should be the one supplied in the map");
//     }

//     @Test
//     void addCustomWrittenClassesReturnsSameBuilderInstance() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         map.put(Long.class, mockWriter1);
//         WriteOptionsBuilder returned = builder.addCustomWrittenClasses(map);
//         assertSame(builder, returned, "Fluent API must return the original builder");
//     }

//     @Test
//     void addCustomWrittenClassesOverridesExistingWriterForSameClass() {
//         builder.addCustomWrittenClass(String.class, mockWriter1);
//         Map<Class<?>, JsonWriter.JsonClassWriter> override = new HashMap<>();
//         override.put(String.class, mockWriter2);
//         builder.addCustomWrittenClasses(override);
//         WriteOptions options = builder.build();
//         assertTrue(options.isCustomWrittenClass(String.class));
//         assertSame(mockWriter2, options.getCustomWriter(String.class), "Later writer should replace earlier one for the same class");
//     }

//     @Test
//     void addCustomWrittenClassesNullMapThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClasses(null), "Passing null should result in NullPointerException");
//     }

//     @Test
//     void addCustomWrittenClassesNullKeyThrowsNPE() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         map.put(null, mockWriter1);
//         assertThrows(NullPointerException.class, () -> builder.addCustomWrittenClasses(map), "Map containing a null key must cause NullPointerException");
//     }

//     @Test
//     void addCustomWrittenClassesNullValueIsStoredAndReturnedAsNull() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
//         map.put(Float.class, null);
//         builder.addCustomWrittenClasses(map);
//         WriteOptions options = builder.build();
//         assertTrue(options.isCustomWrittenClass(Float.class), "Class with null writer should still be considered a custom written class");
//         assertNull(options.getCustomWriter(Float.class), "Retrieving the writer for a class mapped to null must return null");
//     }

//     @Test
//     void addCustomWrittenClassesAccumulatesAcrossMultipleCalls() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> first = new HashMap<>();
//         first.put(Byte.class, mockWriter1);
//         builder.addCustomWrittenClasses(first);
//         Map<Class<?>, JsonWriter.JsonClassWriter> second = new HashMap<>();
//         second.put(Short.class, mockWriter2);
//         builder.addCustomWrittenClasses(second);
//         WriteOptions options = builder.build();
//         assertTrue(options.isCustomWrittenClass(Byte.class));
//         assertTrue(options.isCustomWrittenClass(Short.class));
//         assertSame(mockWriter1, options.getCustomWriter(Byte.class));
//         assertSame(mockWriter2, options.getCustomWriter(Short.class));
//     }

//     @Test
//     void addCustomWrittenClassesDefensiveCopyDoesNotTrackLaterModifications() {
//         Map<Class<?>, JsonWriter.JsonClassWriter> original = new HashMap<>();
//         original.put(Character.class, mockWriter1);
//         builder.addCustomWrittenClasses(original);
//         original.put(Boolean.class, mockWriter2);
//         WriteOptions options = builder.build();
//         assertTrue(options.isCustomWrittenClass(Character.class));
//         assertFalse(options.isCustomWrittenClass(Boolean.class), "Changes to the original map after the call must not affect the builder's internal state");
//     }

//     @Test
//     void addCustomWrittenClassesNonClassKeyTriggersClassCastException() {
//         @SuppressWarnings("unchecked")
//         Map rawMap = new HashMap();
//         rawMap.put("NotAClass", mockWriter1);
//         assertThrows(ClassCastException.class, () -> builder.addCustomWrittenClasses((Map<Class<?>, JsonWriter.JsonClassWriter>) rawMap), "Putting a non‑Class key should cause a ClassCastException");
//     }

//     @Test
//     void addCustomWrittenClassesExceptionFromMapPropagates() {
//         @SuppressWarnings("unchecked")
//         Map<Class<?>, JsonWriter.JsonClassWriter> badMap = mock(Map.class);
//         when(badMap.entrySet()).thenThrow(new RuntimeException("boom"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.addCustomWrittenClasses(badMap), "Exception thrown by the supplied map must propagate");
//         assertEquals("boom", ex.getMessage());
//     }
}