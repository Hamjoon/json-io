import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.sql.Timestamp;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriteOptionsBuilder;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_isoDateFormat_Test {

    /**
     * Builder that always throws IllegalArgumentException when adding a writer.
     */
    class ThrowingBuilder extends WriteOptionsBuilder {

//         @Override
//         public WriteOptionsBuilder addCustomWriter(Class<?> clazz, JsonWriter.JsonClassWriter writer) {
//             throw new IllegalArgumentException("forced");
//         }
    }

    /**
     * Builder that throws a RuntimeException when trying to add a Date writer.
     */
    class RuntimeThrowingBuilder extends WriteOptionsBuilder {

//         @Override
//         public WriteOptionsBuilder addCustomWriter(Class<?> clazz, JsonWriter.JsonClassWriter writer) {
//             if (clazz == Date.class) {
//                 throw new RuntimeException("constructor failure");
//             }
//             return super.addCustomWriter(clazz, writer);
//         }
    }

    /**
     * Simple dummy writer that writes a constant JSON token.
     */
    private static class DummyWriter implements JsonWriter.JsonClassWriter {

        private final String token;

        DummyWriter(String token) {
            this.token = token;
        }

//         @Override
//         public void write(JsonWriter writer, Object obj) {
//             writer.write(token);
//         }
    }

    /**
     * Verify that {@code isoDateFormat()} returns the same builder instance (fluent API)
     * and that a {@link Date} serialized with the built {@link WriteOptions} yields an
     * ISO‑8601 string.
     */
//     @Test
//     void isoDateFormat_registersDateWriter_andProducesIsoString() {
//         // GIVEN
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // WHEN
//         // register ISO date writer
//         WriteOptionsBuilder returned = builder.isoDateFormat();
//         // materialise the options
//         WriteOptions options = builder.build();
//         // THEN – fluent return
//         assertSame(builder, returned, "isoDateFormat() should return the same builder instance");
//         // Serialize a known epoch date (1970‑01‑01T00:00:00Z)
//         Date epoch = new Date(0L);
//         String json = JsonWriter.objectToJson(epoch, options);
//         // The JSON string is quoted; we check the quoted representation against an ISO pattern
//         String isoPattern = "^\"\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d+)?Z\"$";
//         assertTrue(Pattern.matches(isoPattern, json), () -> "Serialized Date should be ISO‑8601 formatted, but was: " + json);
//     }

    /**
     * Retrieves the private {@code customWrittenClasses} map from a {@link WriteOptionsBuilder}
     * instance via reflection. The field name is inferred from the source code (it is the
     * map that stores {@code Class → JsonWriter.JsonClassWriter} registrations).
     */
    @SuppressWarnings("unchecked")
    private Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWriterMap(WriteOptionsBuilder builder) {
        try {
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Map<?, ?> map = (Map<?, ?>) f.get(builder);
                    if (map == null) {
                        return null;
                    }
                    // Heuristic: the map should have a Class key and a JsonClassWriter value.
                    if (!map.isEmpty()) {
                        Object key = map.keySet().iterator().next();
                        Object val = map.values().iterator().next();
                        if (key instanceof Class && val instanceof JsonWriter.JsonClassWriter) {
                            return (Map<Class<?>, JsonWriter.JsonClassWriter>) map;
                        }
                    } else {
                        // Empty map – assume it is the correct one.
                        return (Map<Class<?>, JsonWriter.JsonClassWriter>) map;
                    }
                }
            }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
        throw new IllegalStateException("Unable to locate custom writer map in WriteOptionsBuilder");
    }

    @Test
    void isoDateFormat_returnsSameBuilderInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.isoDateFormat();
        assertSame(builder, returned, "isoDateFormat() must return the same builder instance for fluent chaining");
    }

    @Test
    void isoDateFormat_isIdempotent_forDateWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // first registration
        builder.isoDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> mapAfterFirst = new HashMap<>(getCustomWriterMap(builder));
        // second registration – should be a no‑op
        builder.isoDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> mapAfterSecond = getCustomWriterMap(builder);
        assertEquals(1, mapAfterSecond.size(), "Custom writer map must contain exactly one entry for Date after repeated isoDateFormat() calls");
        assertSame(mapAfterFirst.get(Date.class), mapAfterSecond.get(Date.class), "The Date writer instance must be identical across repeated isoDateFormat() invocations");
    }

//     @Test
//     void isoDateFormat_overwritesPreviouslyAddedDateWriter() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Register a dummy writer for Date first
//         DummyWriter custom = new DummyWriter("\"CUSTOM\"");
//         builder.addCustomWriter(Date.class, custom);
//         assertSame(custom, getCustomWriterMap(builder).get(Date.class), "Pre‑condition: custom writer should be registered for Date");
//         // Now invoke isoDateFormat – it must replace the dummy writer
//         builder.isoDateFormat();
//         JsonWriter.JsonClassWriter after = getCustomWriterMap(builder).get(Date.class);
//         assertNotNull(after, "Date writer must be present after isoDateFormat()");
//         assertNotSame(custom, after, "isoDateFormat() must replace any previously registered writer for Date");
//         // Verify that serialization uses the ISO writer, not the dummy token
//         WriteOptions options = builder.build();
//         String json = JsonWriter.objectToJson(new Date(0L), options);
//         assertFalse(json.contains("CUSTOM"), "Serialization should not contain the dummy token after isoDateFormat()");
//     }

//     @Test
//     void isoDateFormat_doesNotAffectOtherCustomWriters() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         DummyWriter stringWriter = new DummyWriter("\"STRING_WRITER\"");
//         builder.addCustomWriter(String.class, stringWriter);
//         // only Date should be touched
//         builder.isoDateFormat();
//         // Verify String writer unchanged
//         JsonWriter.JsonClassWriter after = getCustomWriterMap(builder).get(String.class);
//         assertSame(stringWriter, after, "Writer for String must remain unchanged after isoDateFormat()");
//         // Serialize a String and ensure our dummy token appears
//         WriteOptions options = builder.build();
//         String json = JsonWriter.objectToJson("any", options);
//         assertEquals("\"STRING_WRITER\"", json, "Custom String writer should produce its token");
//     }

//     @Test
//     void isoDateFormat_overridesLongDateFormatWriter() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Register long date writer first
//         builder.longDateFormat();
//         JsonWriter.JsonClassWriter longWriter = getCustomWriterMap(builder).get(Date.class);
//         assertNotNull(longWriter, "Long date writer should be present after longDateFormat()");
//         // Now override with ISO writer
//         builder.isoDateFormat();
//         JsonWriter.JsonClassWriter isoWriter = getCustomWriterMap(builder).get(Date.class);
//         assertNotNull(isoWriter, "ISO writer must be present after isoDateFormat()");
//         assertNotSame(longWriter, isoWriter, "ISO writer must replace the long‑date writer");
//         // Verify JSON output is ISO, not a long number
//         WriteOptions options = builder.build();
//         String json = JsonWriter.objectToJson(new Date(0L), options);
//         assertTrue(json.matches("^\"\\d{4}-\\d{2}-\\d{2}T.*Z\"$"), "Serialized Date must be ISO‑8601, not a long timestamp");
//     }

//     @Test
//     void isoDateFormat_doesNotTouchSubclassWriters() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder();
//         // Register a writer for java.sql.Timestamp (subclass of Date)
//         DummyWriter tsWriter = new DummyWriter("\"TS_WRITER\"");
//         builder.addCustomWriter(Timestamp.class, tsWriter);
//         // Register ISO writer for Date
//         builder.isoDateFormat();
//         // Verify Timestamp writer unchanged
//         JsonWriter.JsonClassWriter after = getCustomWriterMap(builder).get(Timestamp.class);
//         assertSame(tsWriter, after, "Writer for Timestamp must remain unchanged after isoDateFormat()");
//     }

    @Test
    void isoDateFormat_leavesOtherOptionsUnchanged() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(true).skipNullFields(false).lruSize(42);
        // Capture option values before calling isoDateFormat()
        boolean prettyBefore = builder.build().isPrettyPrint();
        boolean skipNullBefore = builder.build().isSkipNullFields();
        int lruBefore = builder.build().getLruSize();
        builder.isoDateFormat();
        WriteOptions after = builder.build();
        assertEquals(prettyBefore, after.isPrettyPrint(), "prettyPrint flag must stay unchanged");
        assertEquals(skipNullBefore, after.isSkipNullFields(), "skipNullFields flag must stay unchanged");
        assertEquals(lruBefore, after.getLruSize(), "lruSize must stay unchanged");
    }

    @Test
    void isoDateFormat_initializesMapWhenInitiallyNull() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Force the internal map to null via reflection (simulating a fresh builder)
        try {
            Field mapField = null;
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    mapField = f;
                    break;
                }
            }
            assertNotNull(mapField, "Map field not found");
            mapField.setAccessible(true);
            mapField.set(builder, null);
        } catch (Exception e) {
            fail("Failed to nullify internal map: " + e);
        }
        // First call must create the map and register the writer
        builder.isoDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertEquals(1, map.size(), "Map should contain exactly one entry after first isoDateFormat()");
        assertNotNull(map.get(Date.class), "Date writer must be present after first isoDateFormat()");
        // Second call must be idempotent
        builder.isoDateFormat();
        assertEquals(1, map.size(), "Map size must remain one after second isoDateFormat()");
    }

    @Test
    void isoDateFormat_propagatesIllegalArgumentException_fromAddCustomWrittenClass() {
        ThrowingBuilder builder = new ThrowingBuilder();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, builder::isoDateFormat, "isoDateFormat() must propagate IllegalArgumentException from addCustomWrittenClass");
        assertEquals("forced", ex.getMessage());
    }

    @Test
    void isoDateFormat_propagatesIllegalStateException_whenBuilderAlreadyBuilt() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // finalize
        builder.build();
        IllegalStateException ex = assertThrows(IllegalStateException.class, builder::isoDateFormat, "isoDateFormat() must reject modifications after build()");
        assertNotNull(ex);
    }

    @Test
    void isoDateFormat_propagatesUnsupportedOperationException_whenCustomWriterMapIsImmutable() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Replace the internal map with an unmodifiable one
        try {
            Field mapField = null;
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    mapField = f;
                    break;
                }
            }
            assertNotNull(mapField, "Map field not found");
            mapField.setAccessible(true);
            Map<Class<?>, JsonWriter.JsonClassWriter> immutable = Collections.unmodifiableMap(new HashMap<>());
            mapField.set(builder, immutable);
        } catch (Exception e) {
            fail("Failed to replace internal map: " + e);
        }
        assertThrows(UnsupportedOperationException.class, builder::isoDateFormat, "isoDateFormat() should throw UnsupportedOperationException when the internal map is immutable");
    }

    @Test
    void isoDateFormat_propagatesRuntimeException_fromDateWriterConstruction() {
        RuntimeThrowingBuilder builder = new RuntimeThrowingBuilder();
        RuntimeException ex = assertThrows(RuntimeException.class, builder::isoDateFormat, "isoDateFormat() must propagate RuntimeException from DateWriter construction");
        assertEquals("constructor failure", ex.getMessage());
    }

    @Test
    void isoDateFormat_propagatesIllegalArgumentException_fromAddCustomWriter() {
        ThrowingBuilder builder = new ThrowingBuilder();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, builder::isoDateFormat, "isoDateFormat() must propagate IllegalArgumentException from addCustomWriter");
        assertEquals("forced", ex.getMessage());
    }
}