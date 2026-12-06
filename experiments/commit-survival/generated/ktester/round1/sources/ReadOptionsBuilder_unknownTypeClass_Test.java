package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class ReadOptionsBuilder_unknownTypeClass_Test {

    /**
     * Simple class used as a dummy unknown‑type target.
     */
    private static final class Dummy {
    }

    @Test
    void unknownTypeClass_setsClassCorrectly() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptionsBuilder returned = builder.unknownTypeClass(Dummy.class);
        ReadOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Method should return the same builder for chaining");
        assertEquals(Dummy.class, options.getUnknownTypeClass(), "The unknown type class should be stored and returned via the built options");
    }

    @Test
    void unknownTypeClass_withNull_resetsToNull() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().unknownTypeClass(// set a non‑null value first
        Dummy.class);
        // WHEN
        builder.unknownTypeClass(null);
        ReadOptions options = builder.build();
        // THEN
        assertNull(options.getUnknownTypeClass(), "Passing null should clear the unknown type class");
    }

    @Test
    void unknownTypeClass_setsStringClass() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptionsBuilder returned = builder.unknownTypeClass(String.class);
        ReadOptions options = builder.build();
        // THEN
        assertSame(builder, returned, "Fluent API must return the same builder instance");
        assertEquals(String.class, options.getUnknownTypeClass(), "Builder must store the provided class (String)");
    }

    @Test
    void unknownTypeClass_nullKeepsNull() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        ReadOptionsBuilder returned = builder.unknownTypeClass(null);
        ReadOptions options = builder.build();
        // THEN
        assertSame(builder, returned);
        assertNull(options.getUnknownTypeClass(), "Null argument should result in a null unknown type class");
    }

    @Test
    void unknownTypeClass_secondCallOverridesFirst() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().unknownTypeClass(java.util.ArrayList.class);
        // WHEN
        builder.unknownTypeClass(java.util.HashMap.class);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(java.util.HashMap.class, options.getUnknownTypeClass(), "The second call must overwrite the first value");
    }

    @Test
    void unknownTypeClass_doesNotChangeFailOnUnknownType() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.unknownTypeClass(Integer.class);
        ReadOptions options = builder.build();
        // THEN
        assertTrue(options.isFailOnUnknownType(), "Setting unknownTypeClass must not alter the default failOnUnknownType flag (true)");
    }

    @Test
    void unknownTypeClass_acceptsPrimitiveInt() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.unknownTypeClass(int.class);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(int.class, options.getUnknownTypeClass(), "Primitive int class should be stored unchanged");
    }

    @Test
    void unknownTypeClass_acceptsArrayClass() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.unknownTypeClass(String[].class);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(String[].class, options.getUnknownTypeClass(), "Array class (String[]) must be stored unchanged");
    }

    @Test
    void unknownTypeClass_nullThenHashSet_usesSecondValue() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder().unknownTypeClass(null);
        // WHEN
        builder.unknownTypeClass(java.util.HashSet.class);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(java.util.HashSet.class, options.getUnknownTypeClass(), "Second non‑null call must overwrite the earlier null");
    }

    @Test
    void unknownTypeClass_withFailFlagDisabled() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.unknownTypeClass(java.util.HashMap.class).failOnUnknownType(false);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(java.util.HashMap.class, options.getUnknownTypeClass(), "Unknown type class should be HashMap");
        assertFalse(options.isFailOnUnknownType(), "failOnUnknownType flag must reflect the explicit false setting");
    }

    @Test
    void unknownTypeClass_chainedWithMaxDepth() {
        // GIVEN
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // WHEN
        builder.unknownTypeClass(java.util.ArrayList.class).maxDepth(5);
        ReadOptions options = builder.build();
        // THEN
        assertEquals(java.util.ArrayList.class, options.getUnknownTypeClass(), "Unknown type class must be ArrayList");
        assertEquals(5, options.getMaxDepth(), "maxDepth must be set to the supplied value (5) without affecting unknown type");
    }
}
