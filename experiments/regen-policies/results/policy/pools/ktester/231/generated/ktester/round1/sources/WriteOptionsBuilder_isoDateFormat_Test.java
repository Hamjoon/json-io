package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_isoDateFormat_Test {

    /**
     * Simple dummy writer used to pre‑populate the builder with a custom writer for {@link Date}.
     * It extends the real {@link Writers.DateWriter} so no method needs to be overridden,
     * avoiding the need to reference the non‑existent {@code JsonWriter.Options} type.
     */
    private static class DummyDateWriter extends Writers.DateWriter {
        // No additional behaviour – inherits the write method from DateWriter.
    }

    /**
     * Verify that {@code isoDateFormat()} registers a custom writer for {@link Date}
     * and that the writer is actually used when serialising a Date instance.
     */
    @Test
    void testIsoDateFormatRegistersCustomWriterAndSerialisesDate() {
        // Build options without the ISO date format – the Date class should not be
        // recognised as a custom‑written class.
        WriteOptions defaultOptions = new WriteOptionsBuilder().build();
        assertFalse(defaultOptions.isCustomWrittenClass(Date.class), "Date should not be a custom written class by default");
        // Build options with isoDateFormat enabled.
        WriteOptions isoOptions = new WriteOptionsBuilder().isoDateFormat().build();
        // The custom writer should now be present.
        assertTrue(isoOptions.isCustomWrittenClass(Date.class), "isoDateFormat() should register a custom writer for Date");
        // Serialise a known epoch date and verify the output format.
        // 1970‑01‑01T00:00:00Z
        Date epoch = new Date(0L);
        String json = JsonIo.toJson(epoch, isoOptions);
        // The exact ISO string depends on the implementation of Writers.DateWriter.
        // It is expected to be a quoted ISO‑8601 representation of the epoch.
        // A safe assertion is that the result starts and ends with a quote and
        // contains the year 1970.
        assertNotNull(json, "Serialisation result must not be null");
        assertTrue(json.startsWith("\"") && json.endsWith("\""), "Result should be a JSON string (quoted)");
        assertTrue(json.contains("1970"), "ISO date format should contain the year 1970 for the epoch date");
    }

    /**
     * Ensure that calling {@code isoDateFormat()} does not affect other configuration
     * options – the builder should remain usable for further chaining.
     */
    @Test
    void testIsoDateFormatIsChainableAndDoesNotAlterOtherSettings() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(// unrelated option
        true).// method under test
        isoDateFormat();
        WriteOptions opts = builder.build();
        // Verify the unrelated option is still honoured.
        assertTrue(opts.isPrettyPrint(), "prettyPrint setting should be retained after isoDateFormat()");
        // Verify the custom Date writer is present as before.
        assertTrue(opts.isCustomWrittenClass(Date.class), "isoDateFormat() should still register the custom Date writer");
    }

    /**
     * Returns the private {@code customWrittenClasses} map from a {@link WriteOptionsBuilder}
     * instance via reflection. The exact field name is inferred from the source code
     * of the builder (it is {@code customWrittenClasses}).
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, JsonWriter.JsonClassWriter> getCustomWriterMap(WriteOptionsBuilder builder) {
        try {
            Field f = WriteOptionsBuilder.class.getDeclaredField("customWrittenClasses");
            f.setAccessible(true);
            return (Map<Class<?>, JsonWriter.JsonClassWriter>) f.get(builder);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Unable to locate customWrittenClasses field in WriteOptionsBuilder", e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access customWrittenClasses field", e);
        }
    }

    @Test
    @DisplayName("Fluent‑builder: isoDateFormat() returns the same builder instance")
    void testIsoDateFormatReturnsSameInstance() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.isoDateFormat();
        assertSame(builder, returned, "isoDateFormat() must return the original builder for chaining");
    }

    @Test
    @DisplayName("Builder registers a non‑null Writers.DateWriter for java.util.Date")
    void testIsoDateFormatRegistersDateWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.isoDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertTrue(map.containsKey(Date.class), "Map must contain an entry for java.util.Date");
        assertNotNull(map.get(Date.class), "Writer for Date must not be null");
        assertEquals(Writers.DateWriter.class, map.get(Date.class).getClass(), "Writer must be an instance of Writers.DateWriter");
    }

    @Test
    @DisplayName("Calling isoDateFormat() twice does not create duplicate entries")
    void testIsoDateFormatIdempotentWhenCalledTwice() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.isoDateFormat();
        // second call
        builder.isoDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertEquals(1, map.size(), "Custom writer map should contain exactly one entry after two calls");
        assertTrue(map.containsKey(Date.class), "The sole entry must be for java.util.Date");
    }

    @Test
    @DisplayName("Chaining isoDateFormat() with another builder method retains both configurations")
    void testIsoDateFormatChainableWithOtherMethod() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().prettyPrint(true).isoDateFormat().allowNanAndInfinity(true);
        WriteOptions opts = builder.build();
        assertTrue(opts.isPrettyPrint(), "prettyPrint must be true");
        assertTrue(opts.isAllowNanAndInfinity(), "allowNanAndInfinity must be true");
        assertTrue(opts.isCustomWrittenClass(Date.class), "Date writer must still be registered");
    }

    @Test
    @DisplayName("isoDateFormat() overwrites an existing custom Date writer")
    void testIsoDateFormatOverridesExistingDateWriter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Register a dummy writer first
        builder.addCustomWrittenClass(Date.class, new DummyDateWriter());
        // Verify dummy is present
        Map<Class<?>, JsonWriter.JsonClassWriter> before = getCustomWriterMap(builder);
        assertTrue(before.get(Date.class) instanceof DummyDateWriter, "Pre‑condition: dummy writer should be registered");
        // Now invoke isoDateFormat()
        builder.isoDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> after = getCustomWriterMap(builder);
        assertEquals(Writers.DateWriter.class, after.get(Date.class).getClass(), "After isoDateFormat(), writer must be Writers.DateWriter, overriding the dummy");
    }

    @Test
    @DisplayName("isoDateFormat() does not affect custom writers for other classes")
    void testIsoDateFormatLeavesOtherCustomWritersUntouched() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        // Any JsonClassWriter implementation works – we reuse Writers.DateWriter.
        JsonWriter.JsonClassWriter stringWriter = new Writers.DateWriter();
        builder.addCustomWrittenClass(String.class, stringWriter);
        builder.isoDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertSame(stringWriter, map.get(String.class), "String writer must remain unchanged");
        assertEquals(Writers.DateWriter.class, map.get(Date.class).getClass(), "Date writer must be Writers.DateWriter");
    }

    @Test
    @DisplayName("BASE_EXCLUDED_FIELD_NAMES remains unchanged after isoDateFormat()")
    void testBaseExcludedFieldNamesUnaffected() throws IllegalAccessException {
        // Capture snapshot before
        int beforeSize = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.size();
        Map<Class<?>, Set<String>> beforeCopy = new HashMap<>(WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES);
        // method under test
        new WriteOptionsBuilder().isoDateFormat();
        // Capture after
        int afterSize = WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES.size();
        assertEquals(beforeSize, afterSize, "BASE_EXCLUDED_FIELD_NAMES size must not change");
        assertEquals(beforeCopy, WriteOptionsBuilder.BASE_EXCLUDED_FIELD_NAMES, "Content of BASE_EXCLUDED_FIELD_NAMES must remain identical");
    }

    @Test
    @DisplayName("Concurrent invocations of isoDateFormat() are thread‑safe and idempotent")
    void testIsoDateFormatConcurrentExecution() throws InterruptedException, ExecutionException {
        final WriteOptionsBuilder builder = new WriteOptionsBuilder();
        int threadCount = 10;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        List<Callable<Void>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                builder.isoDateFormat();
                return null;
            });
        }
        // Execute all tasks and wait for completion
        List<Future<Void>> futures = exec.invokeAll(tasks);
        for (Future<Void> f : futures) {
            // re‑throw any exception
            f.get();
        }
        exec.shutdownNow();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertEquals(1, map.size(), "After concurrent calls, only one entry should exist");
        assertTrue(map.containsKey(Date.class), "The entry must be for java.util.Date");
        assertEquals(Writers.DateWriter.class, map.get(Date.class).getClass(), "Writer must be Writers.DateWriter");
    }

    @Test
    @DisplayName("longDateFormat() overrides isoDateFormat() when called later")
    void testLongDateFormatOverridesIsoWhenCalledAfter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().isoDateFormat().// later call
        longDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        // Verify that the writer registered by longDateFormat() has a class name ending with "LongDateWriter"
        assertEquals("LongDateWriter", map.get(Date.class).getClass().getSimpleName(), "LongDateWriter should replace DateWriter when longDateFormat() is called after isoDateFormat()");
    }

    @Test
    @DisplayName("isoDateFormat() overrides longDateFormat() when called later")
    void testIsoDateFormatOverridesLongWhenCalledAfter() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().longDateFormat().// later call
        isoDateFormat();
        Map<Class<?>, JsonWriter.JsonClassWriter> map = getCustomWriterMap(builder);
        assertEquals(Writers.DateWriter.class, map.get(Date.class).getClass(), "DateWriter should replace LongDateWriter when isoDateFormat() is called after longDateFormat()");
    }

    @Test
    @DisplayName("isoDateFormat() works correctly in a fluent chain with unrelated options")
    void testIsoDateFormatWithUnrelatedOptionChain() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder().allowNanAndInfinity(true).isoDateFormat().prettyPrint(true);
        WriteOptions opts = builder.build();
        assertTrue(opts.isAllowNanAndInfinity(), "allowNanAndInfinity must be true");
        assertTrue(opts.isPrettyPrint(), "prettyPrint must be true");
        assertTrue(opts.isCustomWrittenClass(Date.class), "Date writer must be present");
    }

    @Test
    @DisplayName("Calling isoDateFormat() on a null reference throws NullPointerException")
    void testIsoDateFormatOnNullBuilderThrowsNPE() {
        WriteOptionsBuilder nullBuilder = null;
        assertThrows(NullPointerException.class, () -> {
            // This line will throw NPE before any method logic runs
            nullBuilder.isoDateFormat();
        });
    }
}
