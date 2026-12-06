package com.cedarsoftware.io;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_longDateFormat_Test {

    /**
     * Helper that extracts the private {@code customWrittenClasses} map from a builder.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWrittenClassesMap(WriteOptionsBuilder builder) throws Exception {
        try {
            Field field = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
            field.setAccessible(true);
            return (Map<Class<?>, JsonWriter.JsonClassWriter>) field.get(builder);
        } catch (NoSuchFieldException e) {
            // Fallback: locate any Map‑typed field.
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Object value = f.get(builder);
                    if (value instanceof Map) {
                        return (Map<Class<?>, JsonWriter.JsonClassWriter>) value;
                    }
                }
            }
            throw new AssertionError("Unable to locate the customWrittenClasses map via reflection", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Failed to access customWrittenClasses map", e);
        }
    }

    @Test
    void testLongDateFormatWritesDateAsLong() {
        Date epoch = new Date(0L);
        WriteOptions options = new WriteOptionsBuilder().longDateFormat().build();
        String json = JsonIo.toJson(epoch, options);
        assertEquals("0", json, "Date should be serialized as its long epoch value");
    }

    @Test
    void testDefaultDateFormatIsIsoString() {
        Date epoch = new Date(0L);
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        String json = JsonIo.toJson(epoch, defaultOptions);
        assertTrue(json.startsWith("\"") && json.endsWith("\""), "Default date serialization should be a quoted string");
        assertTrue(json.contains("1970-01-01"), "Default ISO string should contain the epoch date");
    }

    @Test
    @DisplayName("Fluent return and Date writer registration")
    void testFluentReturnAndWriterRegistration() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.longDateFormat();
        // fluent API – should be the same instance
        assertSame(builder, returned, "longDateFormat() must return the same builder instance");
        // verify that a writer for java.util.Date is present and of the correct type
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWrittenClassesMap(builder);
        assertTrue(map.containsKey(Date.class), "Map must contain an entry for java.util.Date");
        assertTrue(map.get(Date.class) instanceof Writers.DateAsLongWriter, "The writer for Date must be an instance of Writers.DateAsLongWriter");
    }

    @Test
    @DisplayName("Idempotent call – no duplicate Date entry")
    void testIdempotentCallDoesNotDuplicate() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.longDateFormat();
        builder.longDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWrittenClassesMap(builder);
        long dateKeyCount = map.keySet().stream().filter(c -> c.equals(Date.class)).count();
        assertEquals(1, dateKeyCount, "Date entry should appear only once after multiple calls");
        assertTrue(map.get(Date.class) instanceof Writers.DateAsLongWriter, "Writer must still be DateAsLongWriter after repeated calls");
    }

    @Test
    @DisplayName("longDateFormat overrides a previously registered Date writer")
    void testOverridesExistingDateWriter() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Register a dummy writer for Date before calling longDateFormat()
        JsonWriter.JsonClassWriter dummyWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        builder.addCustomWrittenClass(Date.class, dummyWriter);
        // Ensure the dummy is really stored
        Map<Class<?>, JsonWriter.JsonClassWriter> before = getCustomWrittenClassesMap(builder);
        assertSame(dummyWriter, before.get(Date.class), "Pre‑condition: dummy writer must be registered");
        // Now invoke the method under test
        builder.longDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> after = getCustomWrittenClassesMap(builder);
        assertTrue(after.get(Date.class) instanceof Writers.DateAsLongWriter, "longDateFormat() must replace any existing writer with DateAsLongWriter");
    }

    @Test
    @DisplayName("Other custom writers remain unchanged after longDateFormat")
    void testOtherWritersUnaffected() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter bdWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter biWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        builder.addCustomWrittenClass(BigDecimal.class, bdWriter);
        builder.addCustomWrittenClass(BigInteger.class, biWriter);
        Map<Class<?>, JsonWriter.JsonClassWriter> before = new HashMap<>(getCustomWrittenClassesMap(builder));
        builder.longDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> after = getCustomWrittenClassesMap(builder);
        assertTrue(after.containsKey(Date.class), "Date entry should be added");
        assertSame(bdWriter, after.get(BigDecimal.class), "BigDecimal writer must be unchanged");
        assertSame(biWriter, after.get(BigInteger.class), "BigInteger writer must be unchanged");
        assertEquals(3, after.size(), "Map size should be 3 after adding Date while preserving the two existing writers");
    }

    @Test
    @DisplayName("Preserves other custom writers when multiple are present")
    void testPreservesOtherCustomWriters() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        JsonWriter.JsonClassWriter bdWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter biWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        JsonWriter.JsonClassWriter otherWriter = Mockito.mock(JsonWriter.JsonClassWriter.class);
        builder.addCustomWrittenClass(BigDecimal.class, bdWriter);
        builder.addCustomWrittenClass(BigInteger.class, biWriter);
        builder.addCustomWrittenClass(String.class, otherWriter);
        builder.longDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWrittenClassesMap(builder);
        assertSame(bdWriter, map.get(BigDecimal.class));
        assertSame(biWriter, map.get(BigInteger.class));
        assertSame(otherWriter, map.get(String.class));
        assertTrue(map.get(Date.class) instanceof Writers.DateAsLongWriter);
        assertEquals(4, map.size(), "Map should contain the original three writers plus the DateAsLongWriter");
    }
}
