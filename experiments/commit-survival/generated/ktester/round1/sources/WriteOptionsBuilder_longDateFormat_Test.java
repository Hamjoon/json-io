package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.math.BigInteger;
import java.util.Map;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_longDateFormat_Test {

    /**
     * Verify that after invoking {@code longDateFormat()} the resulting
     * {@link WriteOptions} cause a {@link Date} to be serialized as its
     * long millisecond value.
     */
//     @Test
//     void longDateFormat_causesDateToBeWrittenAsLong() {
//         // GIVEN: a fresh builder with the long‑date format enabled
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().longDateFormat();
//         // WHEN: we build the options and serialize a known Date instance
//         WriteOptions options = builder.build();
//         // a deterministic timestamp
//         Date date = new Date(123_456_789L);
//         String json = JsonWriter.objectToJson(date, options);
//         // THEN: the JSON output is the plain numeric epoch value (no quotes)
//         assertEquals(String.valueOf(date.getTime()), json, "Date should be serialized as its long epoch value when longDateFormat() is used");
//     }

    /* --------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWriterMap(WriteOptionsBuilder builder) {
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                try {
                    Object value = f.get(builder);
                    if (value instanceof Map) {
                        // crude check – the map should hold Class keys and JsonClassWriter values
                        return (Map<Class<?>, JsonWriter.JsonClassWriter>) value;
                    }
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        throw new IllegalStateException("Could not locate custom writer map in WriteOptionsBuilder");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void longDateFormat_registersDateAsLongWriter_andReturnsSameBuilder() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.longDateFormat();
        // the method must return the same instance for fluent chaining
        assertSame(builder, returned, "longDateFormat() should return the same builder instance");
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertEquals(1, map.size(), "Exactly one custom writer should be registered");
        assertTrue(map.containsKey(Date.class), "Date.class must be a key in the custom writer map");
        assertEquals(Writers.DateAsLongWriter.class, map.get(Date.class).getClass(), "The writer registered for Date must be Writers.DateAsLongWriter");
    }

//     @Test
//     void longDateFormat_serializesDateAsLong() {
//         WriteOptionsBuilder builder = new WriteOptionsBuilder().longDateFormat();
//         WriteOptions options = builder.build();
//         Date date = new Date(123_456_789L);
//         String json = JsonWriter.objectToJson(date, options);
//         assertEquals(String.valueOf(date.getTime()), json, "Date should be serialized as its long epoch value when longDateFormat() is used");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void longDateFormat_idempotentWhenCalledMultipleTimes() {
        WriteOptionsBuilder builder = // second call
        new WriteOptionsBuilder().longDateFormat().longDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertEquals(1, map.size(), "Calling longDateFormat() twice must not create duplicate entries");
        assertEquals(Writers.DateAsLongWriter.class, map.get(Date.class).getClass(), "The writer must still be Writers.DateAsLongWriter after the second call");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void isoDateFormat_overwritesLongWriter_whenCalledAfterLongDateFormat() {
//         WriteOptionsBuilder builder = // should replace the writer
//         new WriteOptionsBuilder().longDateFormat().isoDateFormat();
//         WriteOptions options = builder.build();
//         Date date = new Date(0L);
//         String json = JsonWriter.objectToJson(date, options);
//         // ISO format is "yyyy-MM-dd", epoch 0 is 1970-01-01
//         assertEquals("\"1970-01-01\"", json, "isoDateFormat() should replace the long writer with an ISO writer");
//     }

//     @Test
//     void longDateFormat_overwritesIsoWriter_whenCalledAfterIsoDateFormat() {
//         WriteOptionsBuilder builder = // should replace the ISO writer
//         new WriteOptionsBuilder().isoDateFormat().longDateFormat();
//         WriteOptions options = builder.build();
//         Date date = new Date(9_999L);
//         String json = JsonWriter.objectToJson(date, options);
//         assertEquals(String.valueOf(date.getTime()), json, "longDateFormat() should replace the ISO writer and serialize as a long");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void dateTimeFormat_overwritesLongWriter_whenCalledAfterLongDateFormat() {
//         WriteOptionsBuilder builder = // custom pattern
//         new WriteOptionsBuilder().longDateFormat().// custom pattern
//         dateTimeFormat("yyyy/MM/dd HH:mm:ss");
//         WriteOptions options = builder.build();
//         Date date = new Date(0L);
//         String json = JsonWriter.objectToJson(date, options);
//         assertEquals("\"1970/01/01 00:00:00\"", json, "dateTimeFormat() should replace the long writer with the supplied pattern");
//     }

//     @Test
//     void longDateFormat_restoresLongWriter_whenCalledAfterDateTimeFormat() {
//         WriteOptionsBuilder builder = // restore long writer
//         new WriteOptionsBuilder().dateTimeFormat("yyyy/MM/dd").longDateFormat();
//         WriteOptions options = builder.build();
//         Date date = new Date(1_234_567L);
//         String json = JsonWriter.objectToJson(date, options);
//         assertEquals(String.valueOf(date.getTime()), json, "longDateFormat() after dateTimeFormat() must restore long serialization");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void longDateFormat_overwritesPreviouslyAddedCustomWriter(@Mock JsonWriter.JsonClassWriter customWriter) {
        // Register a dummy writer that would output the literal "CUSTOM"
        WriteOptionsBuilder builder = // should replace the custom writer
        new WriteOptionsBuilder().addCustomWrittenClass(Date.class, customWriter).longDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertEquals(1, map.size(), "Map should still contain a single entry for Date");
        assertEquals(Writers.DateAsLongWriter.class, map.get(Date.class).getClass(), "longDateFormat() must replace the previously added custom writer");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     void builders_are_isolated_from_one_another() {
//         WriteOptionsBuilder builderA = new WriteOptionsBuilder().longDateFormat();
//         // default, no long format
//         WriteOptionsBuilder builderB = new WriteOptionsBuilder();
//         WriteOptions optionsA = builderA.build();
//         WriteOptions optionsB = builderB.build();
//         Date date = new Date(42L);
//         String jsonA = JsonWriter.objectToJson(date, optionsA);
//         String jsonB = JsonWriter.objectToJson(date, optionsB);
//         assertEquals(String.valueOf(date.getTime()), jsonA, "Builder A should serialize Date as a long");
//         assertEquals("\"1970-01-01\"", jsonB, "Builder B (default) should serialize Date as ISO string");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    void longDateFormat_doesNotAffectOtherCustomWriters(@Mock JsonWriter.JsonClassWriter bigIntWriter) {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().addCustomWrittenClass(BigInteger.class, bigIntWriter).longDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertEquals(2, map.size(), "Both Date and BigInteger writers should be present");
        assertEquals(Writers.DateAsLongWriter.class, map.get(Date.class).getClass(), "Date writer must be the long writer");
        assertSame(bigIntWriter, map.get(BigInteger.class), "BigInteger writer must remain unchanged");
    }
}