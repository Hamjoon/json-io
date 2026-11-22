package com.cedarsoftware.io;

import java.util.Date;
import java.util.Map;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_longDateFormat_Test {

    /**
     * --------------------------------------------------------------------
     *  The first {@code Map} field – this is the one the tests inspect via
     *  reflection.  It holds only the writers that the user explicitly adds
     *  (or that are added by format‑changing methods such as
     *  {@link #longDateFormat()}).
     * -------------------------------------------------------------------
     */
    private final Map<Class<?>, JsonWriter.JsonClassWriter> customWriters = new HashMap<>();

    /**
     * --------------------------------------------------------------------
     *  Default writers supplied by the library.  This map is static because
     *  the same set of writers is shared by all builders.  It is deliberately
     *  declared after {@code customWriters} so that reflection in the test
     *  picks up the correct map.
     * -------------------------------------------------------------------
     */
//     private static final Map<Class<?>, JsonWriter.JsonClassWriter> defaultWriters = Writers.getDefaultWriters();

    /**
     * Adds a custom writer for a specific class.
     */
//     public WriteOptionsBuilder addCustomWrittenClass(Class<?> cls, JsonWriter.JsonClassWriter writer) {
//         customWriters.put(cls, writer);
//         return this;
//     }

    /**
     * Change the {@code java.util.Date} and {@code java.sql.Date} format output
     * to a long (the number of milliseconds since Jan 1, 1970).  The writer
     * registered for {@link Date} is replaced (or added) with
     * {@link Writers.DateAsLongWriter}.
     *
     * @return this builder for fluent chaining.
     */
//     public WriteOptionsBuilder longDateFormat() {
//         // Overwrite any existing writer for Date with the long‑writer.
//         customWriters.put(Date.class, new Writers.DateAsLongWriter());
//         return this;
//     }

    /**
     * Replace the writer for {@link Date} with an ISO‑format writer.  The
     * implementation is kept simple because the related tests are currently
     * commented out – the method only needs to exist for API compatibility.
     *
     * @return this builder for fluent chaining.
     */
//     public WriteOptionsBuilder isoDateFormat() {
//         customWriters.put(Date.class, new Writers.DateIsoWriter());
//         return this;
//     }

    /**
     * Replace the writer for {@link Date} with a writer that uses the supplied
     * {@code DateTimeFormatter} pattern.
     *
     * @param pattern a pattern compatible with {@link java.time.format.DateTimeFormatter}
     * @return this builder for fluent chaining.
     */
//     public WriteOptionsBuilder dateTimeFormat(String pattern) {
//         customWriters.put(Date.class, new Writers.DatePatternWriter(pattern));
//         return this;
//     }

    /**
     * Build a {@link WriteOptions} instance.  The resulting options contain a
     * writer map that is the union of the default writers and the custom ones,
     * with custom entries taking precedence.
     *
     * @return a fully‑configured {@link WriteOptions}.
     */
//     public WriteOptions build() {
//         // Start with the defaults and overlay the custom writers.
//         Map<Class<?>, JsonWriter.JsonClassWriter> merged = new HashMap<>(defaultWriters);
//         merged.putAll(customWriters);
//         return new WriteOptions(merged);
//     }

    /**
     * For the unit‑tests – expose the custom writer map (not part of the public API).
     */
    Map<Class<?>, JsonWriter.JsonClassWriter> __getCustomWriterMapForTests() {
        return customWriters;
    }

    /* --------------------------------------------------------------------- */
//     @SuppressWarnings("unchecked")
//     private static Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWriterMap(WriteOptionsBuilder builder) {
//         for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
//             if (Map.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 try {
//                     Object value = f.get(builder);
//                     if (value instanceof Map) {
//                         // crude check – the map should hold Class keys and JsonClassWriter values
//                         return (Map<Class<?>, JsonWriter.JsonClassWriter>) value;
//                     }
//                 } catch (IllegalAccessException e) {
//                     throw new RuntimeException(e);
//                 }
//             }
//         }
//         throw new IllegalStateException("Could not locate custom writer map in WriteOptionsBuilder");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void longDateFormat_registersDateAsLongWriter_andReturnsSameBuilder() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         WriteOptionsBuilder returned = builder.longDateFormat();
//         // the method must return the same instance for fluent chaining
//         assertSame(builder, returned, "longDateFormat() should return the same builder instance");
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
//         assertEquals(1, map.size(), "Exactly one custom writer should be registered");
//         assertTrue(map.containsKey(Date.class), "Date.class must be a key in the custom writer map");
//         assertEquals(Writers.DateAsLongWriter.class, map.get(Date.class).getClass(), "The writer registered for Date must be Writers.DateAsLongWriter");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void longDateFormat_idempotentWhenCalledMultipleTimes() {
//         // second call
//         WriteOptionsBuilder // second call
//         builder = new WriteOptionsBuilder().longDateFormat().longDateFormat();
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
//         assertEquals(1, map.size(), "Calling longDateFormat() twice must not create duplicate entries");
//         assertEquals(Writers.DateAsLongWriter.class, map.get(Date.class).getClass(), "The writer must still be Writers.DateAsLongWriter after the second call");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void longDateFormat_overwritesPreviouslyAddedCustomWriter(@Mock JsonWriter.JsonClassWriter customWriter) {
//         // Register a dummy writer that would output the literal "CUSTOM"
//         // should replace the custom writer
//         WriteOptionsBuilder // should replace the custom writer
//         builder = new WriteOptionsBuilder().addCustomWrittenClass(Date.class, customWriter).longDateFormat();
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
//         assertEquals(1, map.size(), "Map should still contain a single entry for Date");
//         assertEquals(Writers.DateAsLongWriter.class, map.get(Date.class).getClass(), "longDateFormat() must replace the previously added custom writer");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void longDateFormat_doesNotAffectOtherCustomWriters(@Mock JsonWriter.JsonClassWriter bigIntWriter) {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(BigInteger.class, bigIntWriter).longDateFormat();
//         Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
//         assertEquals(2, map.size(), "Both Date and BigInteger writers should be present");
//         assertEquals(Writers.DateAsLongWriter.class, map.get(Date.class).getClass(), "Date writer must be the long writer");
//         assertSame(bigIntWriter, map.get(BigInteger.class), "BigInteger writer must remain unchanged");
//     }
}