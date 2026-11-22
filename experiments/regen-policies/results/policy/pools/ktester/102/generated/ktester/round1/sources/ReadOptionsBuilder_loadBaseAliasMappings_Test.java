package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import static org.mockito.Mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.ClassUtilities;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadBaseAliasMappings_Test {

    /**
     * Verifies that for each entry returned by {@code MetaUtils.loadMapDefinition}
     * the {@code AliasApplier} is invoked for the class itself and for its 1‑, 2‑ and 3‑dimensional
     * array types, with the appropriate alias strings.
     */
    @Test
    void loadBaseAliasMappings_appliesAliasesForExistingClasses() {
        // --------------------------------------------------------------------
        // GIVEN – a map with a single, loadable class name
        // --------------------------------------------------------------------
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.String", "str");
        // Mock static methods
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            // MetaUtils.loadMapDefinition returns our controlled map
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
            // ClassUtilities.getClassLoader – not used by the logic under test, but we
            // provide a non‑null value to avoid NPEs in the real implementation.
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
            // ClassUtilities.forName returns String.class for the known entry
            classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", Thread.currentThread().getContextClassLoader())).thenReturn(String.class);
            // ----------------------------------------------------------------
            // AND – a mock AliasApplier to capture the apply calls
            // ----------------------------------------------------------------
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            // ----------------------------------------------------------------
            // WHEN – the method under test is executed
            // ----------------------------------------------------------------
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
            // ----------------------------------------------------------------
            // THEN – the applier must have been invoked four times with the
            //        correct class/alias combinations
            // ----------------------------------------------------------------
            // plain class
            verify(applier).apply(String.class, "str");
            // 1‑dimensional array
            verify(applier).apply(String[].class, "str[]");
            // 2‑dimensional array
            verify(applier).apply(String[][].class, "str[][]");
            // 3‑dimensional array
            verify(applier).apply(String[][][].class, "str[][][]");
            // No other interactions
            verifyNoMoreInteractions(applier);
        }
    }

    /**
     * Verifies that when a class cannot be resolved the {@code AliasApplier}
     * is **not** called for that entry and the method simply continues.
     */
    @Test
    void loadBaseAliasMappings_ignoresMissingClasses() {
        // --------------------------------------------------------------------
        // GIVEN – a map containing a class that cannot be loaded
        // --------------------------------------------------------------------
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("non.existent.Foo", "foo");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
            // Simulate class not found – return null
            classUtilMock.when(() -> ClassUtilities.forName("non.existent.Foo", Thread.currentThread().getContextClassLoader())).thenReturn(null);
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            // ----------------------------------------------------------------
            // WHEN – the method under test is executed
            // ----------------------------------------------------------------
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
            // ----------------------------------------------------------------
            // THEN – the applier must never be invoked because the class is missing
            // ----------------------------------------------------------------
            verifyNoInteractions(applier);
        }
    }

    /**
     * When a class cannot be loaded the method prints a diagnostic message.
     * This test captures {@code System.out} and asserts that the expected text appears.
     */
    @Test
    void loadBaseAliasMappings_printsMessageForMissingClass() {
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("com.example.MissingClass", "MissingAlias");
        // Capture the original System.out so we can restore it later
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            // Redirect System.out to our ByteArrayOutputStream
            System.setOut(new PrintStream(outContent));
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
            classUtilMock.when(() -> ClassUtilities.forName("com.example.MissingClass", Thread.currentThread().getContextClassLoader())).thenReturn(null);
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
            String console = outContent.toString();
            assertTrue(console.contains("Could not find class: com.example.MissingClass"), "Expected diagnostic message about missing class");
        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }

    /**
     * Passing a {@code null} {@code AliasApplier} should result in a
     * {@link NullPointerException} when the method attempts to invoke {@code apply}.
     */
    @Test
    void loadBaseAliasMappings_nullAliasApplier_throwsNPE() {
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.String", "Str");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
            classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", Thread.currentThread().getContextClassLoader())).thenReturn(String.class);
            // The applier is null – we expect a NPE to be thrown immediately
            assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadBaseAliasMappings(null));
        }
    }

    /**
     * If {@code MetaUtils.loadMapDefinition} returns {@code null} the method will
     * throw a {@link NullPointerException} when it tries to iterate over the map.
     */
    @Test
    void loadBaseAliasMappings_nullAliasMap_throwsNPE() {
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(// simulate missing resource
            null);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadBaseAliasMappings(applier));
        }
    }

    /**
     * A {@code null} key in the alias map causes {@code ClassUtilities.forName}
     * to throw a {@link NullPointerException}, which should propagate.
     */
    @Test
    void loadBaseAliasMappings_nullKeyInMap_throwsNPE() {
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put(null, "SomeAlias");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
            // The forName call will receive a null class name and throw NPE.
            // No need to stub it – the real method will throw.
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadBaseAliasMappings(applier));
        }
    }

    /**
     * When the alias value in the map is {@code null} the {@code AliasApplier}
     * receives a {@code null} alias argument. The mock is set up to throw a
     * {@link NullPointerException} in that situation, and the exception must
     * propagate out of the method.
     */
    @Test
    void loadBaseAliasMappings_nullAliasValue_throwsNPEFromApplier() {
        Map<String, String> aliasMap = new HashMap<>();
        // null alias
        aliasMap.put("java.lang.String", null);
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
            classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", Thread.currentThread().getContextClassLoader())).thenReturn(String.class);
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            // Throw NPE when the first apply (base class) receives a null alias
            doThrow(new NullPointerException("alias is null")).when(applier).apply(String.class, null);
            assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.loadBaseAliasMappings(applier));
            // Verify that the first call was attempted
            verify(applier).apply(String.class, null);
            verifyNoMoreInteractions(applier);
        }
    }

    /**
     * If the {@code AliasApplier} throws a runtime exception (e.g., {@link IllegalStateException}),
     * the method must not catch it – the exception should propagate to the caller.
     */
    @Test
    void loadBaseAliasMappings_applierThrowsRuntimeException_propagates() {
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.String", "Str");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
            classUtilMock.when(() -> ClassUtilities.getClassLoader(ReadOptionsBuilder.class)).thenReturn(Thread.currentThread().getContextClassLoader());
            classUtilMock.when(() -> ClassUtilities.forName("java.lang.String", Thread.currentThread().getContextClassLoader())).thenReturn(String.class);
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            // Simulate exception on the very first apply call
            doThrow(new IllegalStateException("boom")).when(applier).apply(String.class, "Str");
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ReadOptionsBuilder.loadBaseAliasMappings(applier));
            assertEquals("boom", ex.getMessage());
            // Verify that the first call happened; subsequent calls must not occur
            verify(applier).apply(String.class, "Str");
            verifyNoMoreInteractions(applier);
        }
    }
}
