package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import com.cedarsoftware.util.ClassUtilities;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadBaseAliasMappings_Test {

    /**
     * Captures System.out for the “class not found” scenario.
     */
    private final ByteArrayOutputStream outContent = new ByteArrayOutputStream();

    private PrintStream originalOut;

    @BeforeEach
    void setupBeforeEach() {
        // Redirect System.out so we can assert on warning messages.
        originalOut = System.out;
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore original System.out.
        System.setOut(originalOut);
        outContent.reset();
    }

    /**
     * Verifies that when a class name can be resolved, the {@code AliasApplier}
     * receives four calls: the class itself and its 1‑D, 2‑D and 3‑D array forms,
     * each with the appropriate alias suffix.
     */
    @Test
    void loadBaseAliasMappings_appliesAliasesForExistingClass() {
        // --------------------------------------------------------------------
        // GIVEN
        // --------------------------------------------------------------------
        // Mock the static helper that reads the alias file.
        Map<String, String> fakeMap = new HashMap<>();
        // known class
        fakeMap.put("java.lang.String", "Str");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(fakeMap);
            // ClassUtilities.forName should return String.class for the key we supplied.
            classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
            // ----------------------------------------------------------------
            // WHEN
            // ----------------------------------------------------------------
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
            // ----------------------------------------------------------------
            // THEN
            // ----------------------------------------------------------------
            // Verify the four expected invocations.
            verify(applier, times(1)).apply(eq(String.class), eq("Str"));
            verify(applier, times(1)).apply(eq(String[].class), eq("Str[]"));
            verify(applier, times(1)).apply(eq(String[][].class), eq("Str[][]"));
            verify(applier, times(1)).apply(eq(String[][][].class), eq("Str[][][]"));
            verifyNoMoreInteractions(applier);
        }
    }

    /**
     * Verifies that when a class name cannot be resolved, a diagnostic message
     * is printed and the {@code AliasApplier} is never invoked.
     */
    @Test
    void loadBaseAliasMappings_ignoresMissingClassAndPrintsMessage() {
        // --------------------------------------------------------------------
        // GIVEN
        // --------------------------------------------------------------------
        Map<String, String> fakeMap = new HashMap<>();
        fakeMap.put("com.unknown.DoesNotExist", "MissingAlias");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(fakeMap);
            // Simulate class not found.
            classUtilMock.when(() -> ClassUtilities.forName(eq("com.unknown.DoesNotExist"), any())).thenReturn(null);
            // ----------------------------------------------------------------
            // WHEN
            // ----------------------------------------------------------------
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
            // ----------------------------------------------------------------
            // THEN
            // ----------------------------------------------------------------
            // No calls to the applier.
            verifyNoInteractions(applier);
            // The expected warning should contain the class name and alias.
            String output = outContent.toString().trim();
            assertTrue(output.contains("Could not find class: com.unknown.DoesNotExist"));
            assertTrue(output.contains("which has associated alias value: MissingAlias"));
            assertTrue(output.contains("config/aliases.txt"));
        }
    }

    @Test
    void loadBaseAliasMappings_multipleMissingClassesPrintWarningForEach() {
        Map<String, String> fakeMap = new HashMap<>();
        fakeMap.put("com.example.MissingOne", "aliasOne");
        fakeMap.put("com.example.MissingTwo", "aliasTwo");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(fakeMap);
            // Both classes resolve to null.
            classUtilMock.when(() -> ClassUtilities.forName(eq("com.example.MissingOne"), any())).thenReturn(null);
            classUtilMock.when(() -> ClassUtilities.forName(eq("com.example.MissingTwo"), any())).thenReturn(null);
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
            verifyNoInteractions(applier);
            String output = outContent.toString();
            assertTrue(output.contains("Could not find class: com.example.MissingOne"));
            assertTrue(output.contains("aliasOne"));
            assertTrue(output.contains("Could not find class: com.example.MissingTwo"));
            assertTrue(output.contains("aliasTwo"));
        }
    }

    @Test
    void loadBaseAliasMappings_multipleValidClassesApplyAllAliases() {
        Map<String, String> fakeMap = new HashMap<>();
        fakeMap.put("java.lang.String", "Str");
        fakeMap.put("java.lang.Integer", "Int");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(fakeMap);
            classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
            classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.Integer"), any())).thenReturn(Integer.class);
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
            // Expect 4 calls per class = 8 total.
            verify(applier, times(1)).apply(eq(String.class), eq("Str"));
            verify(applier, times(1)).apply(eq(String[].class), eq("Str[]"));
            verify(applier, times(1)).apply(eq(String[][].class), eq("Str[][]"));
            verify(applier, times(1)).apply(eq(String[][][].class), eq("Str[][][]"));
            verify(applier, times(1)).apply(eq(Integer.class), eq("Int"));
            verify(applier, times(1)).apply(eq(Integer[].class), eq("Int[]"));
            verify(applier, times(1)).apply(eq(Integer[][].class), eq("Int[][]"));
            verify(applier, times(1)).apply(eq(Integer[][][].class), eq("Int[][][]"));
            verifyNoMoreInteractions(applier);
            // No warning output expected.
            assertEquals("", outContent.toString().trim());
        }
    }

    @Test
    void loadBaseAliasMappings_aliasApplierThrowsRuntimeException_propagates() {
        Map<String, String> fakeMap = new HashMap<>();
        fakeMap.put("java.lang.String", "Str");
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class);
            MockedStatic<ClassUtilities> classUtilMock = Mockito.mockStatic(ClassUtilities.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(fakeMap);
            classUtilMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
            // Configure the mock to throw on the second apply call.
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            doNothing().when(applier).apply(eq(String.class), eq("Str"));
            doThrow(new RuntimeException("boom")).when(applier).apply(eq(String[].class), eq("Str[]"));
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> ReadOptionsBuilder.loadBaseAliasMappings(applier));
            assertEquals("boom", thrown.getMessage());
            // Verify that only the first two calls were attempted.
            verify(applier, times(1)).apply(eq(String.class), eq("Str"));
            verify(applier, times(1)).apply(eq(String[].class), eq("Str[]"));
            verifyNoMoreInteractions(applier);
        }
    }

    @Test
    void loadBaseAliasMappings_emptyAliasFileDoesNothing() {
        Map<String, String> emptyMap = new HashMap<>();
        try (MockedStatic<MetaUtils> metaMock = Mockito.mockStatic(MetaUtils.class)) {
            metaMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(emptyMap);
            ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
            ReadOptionsBuilder.loadBaseAliasMappings(applier);
            verifyNoInteractions(applier);
            assertEquals("", outContent.toString().trim());
        }
    }
}