package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_setCustomWrittenClasses_Test {

    private WriteOptionsBuilder builder;

    @Mock
    private JsonWriter.JsonClassWriter // injected by Mockito
    firstWriter;

    @Mock
    private JsonWriter.JsonClassWriter // injected by Mockito
    secondWriter;

    /**
     * Simple classes used as keys in the custom‑writer map.
     */
    private static final class FirstClass {
    }

    private static final class SecondClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh builder for every test ensures isolation.
        builder = new WriteOptionsBuilder();
        builder = new WriteOptionsBuilder();
    }

    @Test
    void setCustomWrittenClasses_ReplacesExistingWriters() {
        // Arrange – add an initial custom writer via the builder API.
        builder.addCustomWrittenClass(FirstClass.class, firstWriter);
        WriteOptions before = builder.build();
        assertTrue(before.isCustomWrittenClass(FirstClass.class), "FirstClass should be registered before replacement");
        // Act – replace the map with a different entry.
        Map<Class<?>, JsonWriter.JsonClassWriter> newMap = new HashMap<>();
        newMap.put(SecondClass.class, secondWriter);
        builder.setCustomWrittenClasses(newMap);
        WriteOptions after = builder.build();
        // Assert – the old class is no longer present, the new one is.
        assertFalse(after.isCustomWrittenClass(FirstClass.class), "FirstClass should have been cleared by setCustomWrittenClasses");
        assertTrue(after.isCustomWrittenClass(SecondClass.class), "SecondClass should be present after setCustomWrittenClasses");
        assertSame(secondWriter, after.getCustomWriter(SecondClass.class), "The writer associated with SecondClass should be the one supplied");
    }

    @Test
    void setCustomWrittenClasses_WithEmptyMapClearsAllWriters() {
        // Arrange – populate the builder with a couple of writers.
        builder.addCustomWrittenClass(FirstClass.class, firstWriter);
        builder.addCustomWrittenClass(SecondClass.class, secondWriter);
        WriteOptions populated = builder.build();
        assertTrue(populated.isCustomWrittenClass(FirstClass.class));
        assertTrue(populated.isCustomWrittenClass(SecondClass.class));
        // Act – invoke the method with an empty map.
        builder.setCustomWrittenClasses(new HashMap<>());
        WriteOptions cleared = builder.build();
        // Assert – no custom writers should remain.
        assertFalse(cleared.isCustomWrittenClass(FirstClass.class), "FirstClass should be removed after setting an empty map");
        assertFalse(cleared.isCustomWrittenClass(SecondClass.class), "SecondClass should be removed after setting an empty map");
    }

    @Test
    void setCustomWrittenClasses_NullArgument_throwsNPE() {
        // Act & Assert – passing null should result in a NullPointerException.
        assertThrows(NullPointerException.class, () -> builder.setCustomWrittenClasses(null), "setCustomWrittenClasses(null) must throw NullPointerException");
    }

    @Test
    void setCustomWrittenClasses_MapWithNullKey_throwsNPE() {
        // Arrange – map contains a null key.
        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(null, firstWriter);
        // Act & Assert – NPE expected because keys must be non‑null.
        assertThrows(NullPointerException.class, () -> builder.setCustomWrittenClasses(map), "Map containing a null key should cause NullPointerException");
    }

    @Test
    void setCustomWrittenClasses_MapWithNullWriter_throwsNPE() {
        // Arrange – map contains a null writer value.
        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(Integer.class, null);
        // Act & Assert – NPE expected because writer values must be non‑null.
        assertThrows(NullPointerException.class, () -> builder.setCustomWrittenClasses(map), "Map containing a null writer should cause NullPointerException");
    }
}
