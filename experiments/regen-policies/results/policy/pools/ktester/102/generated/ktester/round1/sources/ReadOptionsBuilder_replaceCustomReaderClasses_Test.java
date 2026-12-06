package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_replaceCustomReaderClasses_Test {

    private ReadOptionsBuilder builder;

    /* -------------------------------------------------------
     * Helper classes used only in the tests
     * ------------------------------------------------------- */
    private static class SampleClass {
    }

    private static class MutableClass {
    }

    private static class A {
    }

    private static class B {
    }

    private static class C {
    }

    @BeforeEach
    void setupBeforeEach() {
        // uses the default constructor
        builder = new ReadOptionsBuilder();
    }

    /**
     * Verify that {@code replaceCustomReaderClasses} clears any previously
     * registered custom readers and installs the new map supplied.
     */
    @Test
    void replaceCustomReaderClasses_clearsPreviousAndAddsNew(@Mock JsonReader.JsonClassReader dummyReader1, @Mock JsonReader.JsonClassReader dummyReader2) {
        // --- Given ---
        // Add an initial custom reader so we have something to clear later.
        builder.addCustomReaderClass(Integer.class, dummyReader1);
        assertTrue(builder.build().isCustomReaderClass(Integer.class), "Initial custom reader should be registered");
        // Prepare a new map with a different entry.
        Map<Class<?>, JsonReader.JsonClassReader> newReaders = new HashMap<>();
        newReaders.put(String.class, dummyReader2);
        // --- When ---
        builder.replaceCustomReaderClasses(newReaders);
        // --- Then ---
        ReadOptions options = builder.build();
        // The previously added Integer reader must have been removed.
        assertFalse(options.isCustomReaderClass(Integer.class), "Previous custom reader should be cleared after replaceCustomReaderClasses");
        // The new String reader must be present.
        assertTrue(options.isCustomReaderClass(String.class), "New custom reader should be present after replaceCustomReaderClasses");
        // The actual reader instance returned should be the one we supplied.
        assertSame(dummyReader2, options.getCustomReader(String.class), "Returned custom reader should match the one supplied in the map");
    }

    /* -------------------------------------------------------
     * 2. Empty map clears all previously registered readers
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_withEmptyMap_clearsAll(@Mock JsonReader.JsonClassReader dummyReader) {
        // given: a builder with a pre‑registered reader
        builder.addCustomReaderClass(SampleClass.class, dummyReader);
        assertTrue(builder.build().isCustomReaderClass(SampleClass.class));
        // when: we replace with an empty map
        builder.replaceCustomReaderClasses(Collections.emptyMap());
        // then: the internal map is empty
        ReadOptions options = builder.build();
        assertFalse(options.isCustomReaderClass(SampleClass.class), "All custom readers should be cleared when an empty map is supplied");
    }

    /* -------------------------------------------------------
     * 3. Null argument results in NullPointerException
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.replaceCustomReaderClasses(null), "Calling replaceCustomReaderClasses with null should throw NPE");
    }

    /* -------------------------------------------------------
     * 4. Method returns the same builder instance (fluent API)
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_returnsSameBuilderInstance() {
        ReadOptionsBuilder returned = builder.replaceCustomReaderClasses(Collections.emptyMap());
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
    }

    /* -------------------------------------------------------
     * 5. Mutations to the supplied map after the call do NOT affect the builder
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_sourceMapIsCopied(@Mock JsonReader.JsonClassReader mutableReader) {
        Map<Class<?>, JsonReader.JsonClassReader> source = new HashMap<>();
        source.put(MutableClass.class, mutableReader);
        builder.replaceCustomReaderClasses(source);
        // mutate source after the call
        source.put(String.class, mutableReader);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(MutableClass.class), "Original entry must be present");
        assertFalse(options.isCustomReaderClass(String.class), "Modification of source map after replacement must not be reflected");
    }

    /* -------------------------------------------------------
     * 6. Immutable source map is accepted (no UnsupportedOperationException)
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_immutableSourceMap_isAccepted(@Mock JsonReader.JsonClassReader sampleReader) {
        Map<Class<?>, JsonReader.JsonClassReader> immutable = Collections.singletonMap(SampleClass.class, sampleReader);
        // should not throw
        builder.replaceCustomReaderClasses(immutable);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(SampleClass.class), "Reader from immutable source map should be stored");
        assertSame(sampleReader, options.getCustomReader(SampleClass.class));
    }

    /* -------------------------------------------------------
     * 7. Map containing a null key propagates NullPointerException
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_mapWithNullKey_throwsNPE(@Mock JsonReader.JsonClassReader sampleReader) {
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        // null key
        map.put(null, sampleReader);
        assertThrows(NullPointerException.class, () -> builder.replaceCustomReaderClasses(map), "Map with null key should cause NPE");
    }

    /* -------------------------------------------------------
     * 8. Map containing a null value propagates NullPointerException
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_mapWithNullValue_throwsNPE() {
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        // null value
        map.put(SampleClass.class, null);
        assertThrows(NullPointerException.class, () -> builder.replaceCustomReaderClasses(map), "Map with null value should cause NPE");
    }

    /* -------------------------------------------------------
     * 9. Successive replacements clear previous entries
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_successiveCalls_clearPrevious(@Mock JsonReader.JsonClassReader readerA, @Mock JsonReader.JsonClassReader readerB, @Mock JsonReader.JsonClassReader readerC) {
        Map<Class<?>, JsonReader.JsonClassReader> first = new HashMap<>();
        first.put(A.class, readerA);
        first.put(B.class, readerB);
        Map<Class<?>, JsonReader.JsonClassReader> second = new HashMap<>();
        second.put(C.class, readerC);
        // first replacement
        builder.replaceCustomReaderClasses(first);
        ReadOptions afterFirst = builder.build();
        assertTrue(afterFirst.isCustomReaderClass(A.class));
        assertTrue(afterFirst.isCustomReaderClass(B.class));
        assertFalse(afterFirst.isCustomReaderClass(C.class));
        // second replacement – should clear A and B
        builder.replaceCustomReaderClasses(second);
        ReadOptions afterSecond = builder.build();
        assertFalse(afterSecond.isCustomReaderClass(A.class), "A should be cleared after second call");
        assertFalse(afterSecond.isCustomReaderClass(B.class), "B should be cleared after second call");
        assertTrue(afterSecond.isCustomReaderClass(C.class), "C should be present after second call");
    }

    /* -------------------------------------------------------
     * 10. Accepts any Class keys, including hierarchy types
     * ------------------------------------------------------- */
    @Test
    void replaceCustomReaderClasses_acceptsClassHierarchyKeys(@Mock JsonReader.JsonClassReader objReader, @Mock JsonReader.JsonClassReader strReader) {
        Map<Class<?>, JsonReader.JsonClassReader> map = new HashMap<>();
        map.put(Object.class, objReader);
        map.put(String.class, strReader);
        builder.replaceCustomReaderClasses(map);
        ReadOptions options = builder.build();
        assertTrue(options.isCustomReaderClass(Object.class));
        assertTrue(options.isCustomReaderClass(String.class));
        assertSame(objReader, options.getCustomReader(Object.class));
        assertSame(strReader, options.getCustomReader(String.class));
    }
}
