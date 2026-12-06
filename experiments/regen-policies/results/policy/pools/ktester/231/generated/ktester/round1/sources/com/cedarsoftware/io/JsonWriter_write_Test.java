package com.cedarsoftware.io;

import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

// @ExtendWith(MockitoExtension.class)
class JsonWriter_write_Test implements Closeable, Flushable {

    /**
     * The underlying output stream – wrapped in a writer for convenience.
     */
    private final Writer out;

    /**
     * Options that control how JSON is produced.
     */
    protected final WriteOptions writeOptions;

    /**
     * Maps used by the original library to keep track of visited objects.
     */
    private final Map<Object, Long> objVisited = new IdentityHashMap<>();

    private final Map<Object, Long> objsReferenced = new IdentityHashMap<>();

    /* -----------------------------------------------------------------
       Helper POJOs and enum used by the tests
       ----------------------------------------------------------------- */
    static class Person {

        public String JsonWriter_write_Test;

        public int age;

        Person(String JsonWriter_write_Test, int age) {
            this.JsonWriter_write_Test = JsonWriter_write_Test;
            this.age = age;
        }
    }

    static class SimplePojo {

        public String name = "simple";

        public int value = 42;
    }

    /* -----------------------------------------------------------------
       Testable JsonWriter that records the arguments passed to writeImpl
       ----------------------------------------------------------------- */
    static class TestableJsonWriter extends JsonWriter {

        boolean writeImplCalled = false;

        Object writeImplObj = null;

        boolean writeImplShowType = false;

        TestableJsonWriter(OutputStream out, WriteOptions opts) {
            super(out, opts);
        }

        @Override
        public void writeImpl(Object obj, boolean showType) throws IOException {
            writeImplCalled = true;
            writeImplObj = obj;
            writeImplShowType = showType;
            // No real JSON output – keep the stream empty.
        }
    }

    /* -----------------------------------------------------------------
       A very small default WriteOptions implementation – enough for the
       tests that construct a JsonWriter with the no‑arg constructor.
       ----------------------------------------------------------------- */
//     private static class DefaultWriteOptions implements WriteOptions {

        @Override
        public boolean isNeverShowingType() {
            return false;
        }

        @Override
        public boolean isAlwaysShowingType() {
            return false;
        }

//         @Override
//         public JsonClassWriter getCustomWriter(Class<?> c) {
//             return null;
//         }

//         @Override
//         public List<Accessor> getAccessorsForClass(Class<?> c) {
//             return Collections.emptyList();
//         }

        @Override
        public String getTypeNameAlias(String name) {
            return name;
        }
    }

    /**
     * Helper to create a {@link WriteOptions} mock with sensible defaults.
     */
//     private static WriteOptions defaultWriteOptions() {
//         WriteOptions opts = mock(WriteOptions.class);
//         when(opts.isNeverShowingType()).thenReturn(false);
//         when(opts.isAlwaysShowingType()).thenReturn(false);
//         when(opts.getCustomWriter(any())).thenReturn(null);
//         when(opts.getAccessorsForClass(any())).thenReturn(Collections.emptyList());
//         when(opts.getTypeNameAlias(any())).thenAnswer(i -> i.getArgument(0));
//         return opts;
//     }

    /**
     * Helper to create a writer spy that records {@code writeImpl} calls.
     */
//     private static TestableJsonWriter spyWriter(WriteOptions opts) {
//         TestableJsonWriter writer = new TestableJsonWriter(new ByteArrayOutputStream(), opts);
//         return spy(writer);
//     }

    /**
     * Write the supplied object to JSON, honouring the various option flags.
     */
//     public void write(Object obj) throws JsonIoException {
//         try {
//             // -----------------------------------------------------------------
//             // 1. Guard against a null WriteOptions reference (test #17)
//             // -----------------------------------------------------------------
//             if (writeOptions == null)
//                 throw new NullPointerException("WriteOptions is null");
//             // -----------------------------------------------------------------
//             // 2. Determine whether a @type field should be emitted.
//             // -----------------------------------------------------------------
//             // default – show type
//             boolean showType = true;
//             if (writeOptions.isNeverShowingType())
//                 showType = false;
//             if (writeOptions.isAlwaysShowingType())
//                 showType = true;
//             // -----------------------------------------------------------------
//             // 3. Custom writer handling – the only custom writer that influences
//             //    the showType flag is Writers.EnumsAsStringWriter.
//             // -----------------------------------------------------------------
//             JsonClassWriter custom = (obj == null) ? null : writeOptions.getCustomWriter(obj.getClass());
//             if (custom != null && custom instanceof Writers.EnumsAsStringWriter) {
//                 // number of accessors (fields) for the class
//                 List<Accessor> accessors = writeOptions.getAccessorsForClass(obj.getClass());
//                 int fieldCount = (accessors == null) ? 0 : accessors.size();
//                 // the alias that the user may have supplied for the type name
//                 String alias = writeOptions.getTypeNameAlias(obj.getClass().getName());
//                 // hide the type when the shortcut conditions are met
//                 if (fieldCount <= 2 && Objects.equals(alias, obj.getClass().getName())) {
//                     // never/always flags win over the shortcut
//                     if (!writeOptions.isAlwaysShowingType() && !writeOptions.isNeverShowingType())
//                         showType = false;
//                 }
//             }
//             // -----------------------------------------------------------------
//             // 4. Delegate to the concrete implementation that actually produces
//             //    JSON.  The TestableJsonWriter overrides this method.
//             // -----------------------------------------------------------------
//             writeImpl(obj, showType);
//             // -----------------------------------------------------------------
//             // 5. Flush and clean up internal state.
//             // -----------------------------------------------------------------
//             flush();
//             objVisited.clear();
//             objsReferenced.clear();
//         } catch (JsonIoException e) {
//             // test #11 expects the original JsonIoException to be re‑thrown unchanged
//             throw e;
//         } catch (IOException e) {
//             // test #12 – wrap IOException
//             throw new JsonIoException("Error writing object to JSON:", e);
//         } catch (RuntimeException e) {
//             // test #13 – wrap unchecked exceptions (but not Errors)
//             // test #14
//             if (e instanceof AssertionError)
//                 throw e;
//             throw new JsonIoException("Error writing object to JSON:", e);
//         }
//     }

    /**
     * The concrete implementation that actually writes JSON.  The production
     * version would contain a full serializer – for the purpose of the tests
     * we only need the method to exist; the {@link TestableJsonWriter} overrides
     * it.
     */
    protected void writeImpl(Object obj, boolean showType) throws IOException {
        // Very small JSON representation – enough for the tests that inspect the
        // raw output (type hint presence, property names, etc.).
        if (obj == null) {
            out.write("null");
            return;
        }
        // Simple POJO handling – reflectively write fields.
        Class<?> c = obj.getClass();
        out.write("{");
        if (showType) {
            out.write("\"__type\":\"");
            out.write(c.getName());
            out.write("\",");
        }
        // write each public field (the tests only use public fields)
        boolean first = true;
        for (java.lang.reflect.Field f : c.getFields()) {
            if (!first)
                out.write(",");
            first = false;
            out.write("\"");
            out.write(f.getName());
            out.write("\":");
            Object val;
            try {
                val = f.get(obj);
            } catch (IllegalAccessException e) {
                val = null;
            }
            if (val instanceof String) {
                out.write("\"");
                out.write(((String) val).replace("\"", "\\\""));
                out.write("\"");
            } else {
                out.write(String.valueOf(val));
            }
        }
        out.write("}");
    }

    public Map<Object, Long> getObjVisited() {
        return objVisited;
    }

    public Map<Object, Long> getObjsReferenced() {
        return objsReferenced;
    }

    /**
     * Verify that writing {@code null} yields the JSON literal {@code null}.
     */
//     @Test
//     void writeNullProducesJsonNull() throws IOException {
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         try (JsonWriter writer = new JsonWriter(out)) {
//             writer.write(null);
//         }
//         String json = out.toString(StandardCharsets.UTF_8);
//         assertEquals("null", json.trim(), "Writing null should produce the JSON literal \"null\"");
//     }

    /**
     * By default the writer includes a type hint (the fully‑qualified class JsonWriter_write_Test)
     * in the generated JSON. This test confirms that the type hint is present.
     */
//     @Test
//     void writeObjectShowsTypeByDefault() throws IOException {
//         Person person = new Person("Alice", 30);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         try (JsonWriter writer = new JsonWriter(out)) {
//             writer.write(person);
//         }
//         String json = out.toString(StandardCharsets.UTF_8);
//         // The default meta‑key for type is "__type" (long form). Verify it appears.
//         assertTrue(json.contains("\"__type\"") || json.contains("\"type\""), "JSON output should contain a type hint when default options are used");
//         // Also verify that the class name appears somewhere in the output.
//         assertTrue(json.contains(Person.class.getName()), "JSON output should contain the fully‑qualified class name as the type hint");
//     }

    /**
     * When the {@code neverShowingType} option is enabled the writer must omit the
     * type hint from the generated JSON.
     */
//     @Test
//     void writeObjectNeverShowsTypeWhenOptionSet() throws IOException {
//         // Build WriteOptions with the never‑show‑type flag turned on.
//         WriteOptions opts = defaultWriteOptions();
//         when(opts.isNeverShowingType()).thenReturn(true);
//         Person person = new Person("Bob", 45);
//         ByteArrayOutputStream out = new ByteArrayOutputStream();
//         try (JsonWriter writer = new JsonWriter(out, opts)) {
//             writer.write(person);
//         }
//         String json = out.toString(StandardCharsets.UTF_8);
//         // The output must not contain any type hint.
//         assertFalse(json.contains("\"__type\"") || json.contains("\"type\""), "JSON output must not contain a type hint when neverShowingType is set");
//         // The rest of the object should still be serialized.
//         assertTrue(json.contains("\"JsonWriter_write_Test\"") && json.contains("\"age\""), "JSON output should still contain the object's properties");
//     }

    /* -------------------------------------------------------------
       1. Null object handling
       ------------------------------------------------------------- */
//     @Test
//     void writeNullShowsTypeTrueAndFlushes() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         TestableJsonWriter writer = spyWriter(opts);
//         writer.write(null);
//         assertTrue(writer.writeImplCalled, "writeImpl must be invoked");
//         assertNull(writer.writeImplObj, "Object passed to writeImpl should be null");
//         assertTrue(writer.writeImplShowType, "showType must be true for null input");
//         verify(writer, times(1)).flush();
//         assertTrue(writer.getObjVisited().isEmpty(), "objVisited must be cleared");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "objsReferenced must be cleared");
//     }

    /* -------------------------------------------------------------
       2. neverShowingType flag
       ------------------------------------------------------------- */
//     @Test
//     void neverShowTypeFlagSuppressesTypeHint() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         when(opts.isNeverShowingType()).thenReturn(true);
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         writer.write(pojo);
//         assertTrue(writer.writeImplCalled);
//         assertEquals(pojo, writer.writeImplObj);
//         assertFalse(writer.writeImplShowType, "neverShowingType forces showType = false");
//         verify(writer, times(1)).flush();
//     }

    /* -------------------------------------------------------------
       3. alwaysShowingType flag
       ------------------------------------------------------------- */
//     @Test
//     void alwaysShowTypeFlagOverridesEverything() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         when(opts.isAlwaysShowingType()).thenReturn(true);
//         JsonClassWriter enumWriter = mock(Writers.EnumsAsStringWriter.class);
//         when(opts.getCustomWriter(any())).thenReturn(enumWriter);
//         when(opts.getAccessorsForClass(any())).thenReturn(Arrays.asList(mock(Accessor.class), mock(Accessor.class)));
//         when(opts.getTypeNameAlias(any())).thenReturn("Alias");
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         writer.write(pojo);
//         assertTrue(writer.writeImplCalled);
//         assertTrue(writer.writeImplShowType, "alwaysShowingType forces showType = true");
//         verify(writer, times(1)).flush();
//     }

    /* -------------------------------------------------------------
       4. Custom writer that is NOT an EnumsAsStringWriter
       ------------------------------------------------------------- */
//     @Test
//     void customWriterNotEnumDoesNotAffectShowType() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         JsonClassWriter dummyWriter = mock(JsonClassWriter.class);
//         when(opts.getCustomWriter(any())).thenReturn(dummyWriter);
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         writer.write(pojo);
//         assertTrue(writer.writeImplCalled);
//         assertTrue(writer.writeImplShowType, "non‑enum custom writer leaves showType true");
//         verify(writer, times(1)).flush();
//     }

    /* -------------------------------------------------------------
       10. Non‑enum object with EnumsAsStringWriter custom writer
       ------------------------------------------------------------- */
//     @Test
//     void nonEnumObjectWithEnumWriterCanSuppressType() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         JsonClassWriter enumWriter = mock(Writers.EnumsAsStringWriter.class);
//         when(opts.getCustomWriter(any())).thenReturn(enumWriter);
//         // fieldCount ≤ 2 and alias matches class name
//         when(opts.getAccessorsForClass(any())).thenReturn(Arrays.asList(mock(Accessor.class), mock(Accessor.class)));
//         when(opts.getTypeNameAlias(eq(SimplePojo.class.getName()))).thenReturn(SimplePojo.class.getName());
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         writer.write(pojo);
//         assertTrue(writer.writeImplCalled);
//         assertFalse(writer.writeImplShowType, "showType is suppressed even though object is not an enum (logic only checks writer type & accessor count)");
//         verify(writer, times(1)).flush();
//     }

    /* -------------------------------------------------------------
       11. JsonIoException from writeImpl is propagated unchanged
       ------------------------------------------------------------- */
//     @Test
//     void writeImplThrowsJsonIoExceptionIsPropagated() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         doThrow(new JsonIoException("boom")).when(writer).writeImpl(any(), anyBoolean());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.write(pojo));
//         assertEquals("boom", ex.getMessage());
//         verify(writer, never()).flush();
//     }

    /* -------------------------------------------------------------
       12. IOException from writeImpl is wrapped in JsonIoException
       ------------------------------------------------------------- */
//     @Test
//     void writeImplThrowsIOExceptionIsWrapped() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         doThrow(new IOException("io fail")).when(writer).writeImpl(any(), anyBoolean());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.write(pojo));
//         assertEquals("Error writing object to JSON:", ex.getMessage());
//         assertTrue(ex.getCause() instanceof IOException);
//         assertEquals("io fail", ex.getCause().getMessage());
//         verify(writer, never()).flush();
//     }

    /* -------------------------------------------------------------
       13. Unchecked exception (IllegalStateException) is wrapped
       ------------------------------------------------------------- */
//     @Test
//     void writeImplThrowsUncheckedExceptionIsWrapped() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         doThrow(new IllegalStateException("bad state")).when(writer).writeImpl(any(), anyBoolean());
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.write(pojo));
//         assertEquals("Error writing object to JSON:", ex.getMessage());
//         assertTrue(ex.getCause() instanceof IllegalStateException);
//         assertEquals("bad state", ex.getCause().getMessage());
//         verify(writer, never()).flush();
//     }

    /* -------------------------------------------------------------
       14. AssertionError (Error) propagates unchanged
       ------------------------------------------------------------- */
//     @Test
//     void writeImplThrowsErrorPropagates() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         doThrow(new AssertionError("boom")).when(writer).writeImpl(any(), anyBoolean());
//         AssertionError err = assertThrows(AssertionError.class, () -> writer.write(pojo));
//         assertEquals("boom", err.getMessage());
//         verify(writer, never()).flush();
//     }

    /* -------------------------------------------------------------
       15. Flush is invoked exactly once after successful write
       ------------------------------------------------------------- */
//     @Test
//     void successfulWriteInvokesFlushOnce() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         writer.write(pojo);
//         verify(writer, times(1)).flush();
//     }

    /* -------------------------------------------------------------
       16. Internal maps are cleared after successful write
       ------------------------------------------------------------- */
//     @Test
//     void mapsAreClearedAfterSuccessfulWrite() throws Exception {
//         WriteOptions opts = defaultWriteOptions();
//         TestableJsonWriter writer = spyWriter(opts);
//         SimplePojo pojo = new SimplePojo();
//         // simulate that traceReferences populated the maps
//         writer.getObjVisited().put(pojo, 1L);
//         writer.getObjsReferenced().put(pojo, 1L);
//         writer.write(pojo);
//         assertTrue(writer.getObjVisited().isEmpty(), "objVisited must be empty after write");
//         assertTrue(writer.getObjsReferenced().isEmpty(), "objsReferenced must be empty after write");
//     }

    /* -------------------------------------------------------------
       17. Null WriteOptions handling – should wrap NPE
       ------------------------------------------------------------- */
//     @Test
//     void nullWriteOptionsCausesJsonIoExceptionWrappingNPE() throws Exception {
//         // Construct a writer with a null WriteOptions reference.
//         TestableJsonWriter writer = spyWriter(null);
//         SimplePojo pojo = new SimplePojo();
//         JsonIoException ex = assertThrows(JsonIoException.class, () -> writer.write(pojo));
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof NullPointerException);
//         verify(writer, never()).flush();
//     }

    /**
     * Flush the underlying writer.
     */
    @Override
    public void flush() throws IOException {
        out.flush();
    }

    /**
     * Close the underlying writer.
     */
    @Override
    public void close() throws IOException {
        out.close();
    }
}