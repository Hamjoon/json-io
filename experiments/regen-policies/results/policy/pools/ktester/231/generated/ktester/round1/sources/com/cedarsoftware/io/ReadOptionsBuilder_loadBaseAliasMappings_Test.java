package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Array;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.logging.*;
import static org.junit.jupiter.api.Assertions.*;
import com.cedarsoftware.util.ClassUtilities;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_loadBaseAliasMappings_Test {

    /**
     * Mocked static of {@link MetaUtils} used to supply a controlled alias map.
     */
    private MockedStatic<MetaUtils> metaUtilsMock;

    /**
     * Mocked static of {@link ClassUtilities} used to control class loading.
     */
    private MockedStatic<ClassUtilities> classUtilsMock;

    /**
     * Captures fine‑level log messages emitted by the method under test.
     */
    private List<String> fineLogMessages;

    private Handler logHandler;

    private Logger logger;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        metaUtilsMock = Mockito.mockStatic(MetaUtils.class);
        classUtilsMock = Mockito.mockStatic(ClassUtilities.class);
        // Prepare logger capture
        Field logField = ReadOptionsBuilder.class.getDeclaredField("LOG");
        logField.setAccessible(true);
        logger = (Logger) logField.get(null);
        logger.setLevel(Level.FINE);
        fineLogMessages = new ArrayList<>();
        logHandler = new Handler() {

            @Override
            public void publish(LogRecord record) {
                if (record.getLevel().intValue() <= Level.FINE.intValue()) {
                    fineLogMessages.add(record.getMessage());
                }
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() throws SecurityException {
            }
        };
        logHandler.setLevel(Level.FINE);
        logger.addHandler(logHandler);
    }

    @AfterEach
    void teardownAfterEach() {
        metaUtilsMock.close();
        classUtilsMock.close();
        logger.removeHandler(logHandler);
    }

    /**
     * Helper to verify that the AliasApplier received the expected (class, alias) pairs.
     */
    private void verifyApplyCalls(ReadOptionsBuilder.AliasApplier applier, List<Class<?>> classes, List<String> aliases) {
        for (int i = 0; i < classes.size(); i++) {
            verify(applier, times(1)).apply(classes.get(i), aliases.get(i));
        }
        verifyNoMoreInteractions(applier);
    }

    @Test
    void testLoadBaseAliasMappings_success() {
        // GIVEN – a mapping file that contains one entry: java.lang.String -> "Str"
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.String", "Str");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        // ClassUtilities.forName must return the real String class for the key above.
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
        // AND – a mock AliasApplier that records the calls it receives.
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN – the method under test is executed.
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – the applier should be invoked four times:
        verify(applier, times(1)).apply(String.class, "Str");
        verify(applier, times(1)).apply(String[].class, "Str[]");
        verify(applier, times(1)).apply(String[][].class, "Str[][]");
        verify(applier, times(1)).apply(String[][][].class, "Str[][][]");
        verifyNoMoreInteractions(applier);
    }

    @Test
    void testLoadBaseAliasMappings_classNotFound() {
        // GIVEN – a mapping file that contains an unknown class name.
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("com.unknown.DoesNotExist", "Missing");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        // ClassUtilities.forName returns null to simulate a missing class.
        classUtilsMock.when(() -> ClassUtilities.forName(eq("com.unknown.DoesNotExist"), any())).thenReturn(null);
        // AND – a mock AliasApplier.
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN – the method under test is executed.
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – the applier must never be called because the class could not be loaded.
        verifyNoInteractions(applier);
    }

    @Test
    void testLoadBaseAliasMappings_mixedValidAndInvalid() {
        // GIVEN – two entries, one valid (java.util.Date) and one invalid.
        Map<String, String> aliasMap = new LinkedHashMap<>();
        aliasMap.put("java.util.Date", "Dt");
        aliasMap.put("com.fake.MissingClass", "Miss");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.util.Date"), any())).thenReturn(Date.class);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("com.fake.MissingClass"), any())).thenReturn(null);
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – only Date should be applied (four calls)
        verifyApplyCalls(applier, List.of(Date.class, Array.newInstance(Date.class, 0).getClass(), Array.newInstance(Array.newInstance(Date.class, 0).getClass(), 0).getClass(), Array.newInstance(Array.newInstance(Array.newInstance(Date.class, 0).getClass(), 0).getClass(), 0).getClass()), List.of("Dt", "Dt[]", "Dt[][]", "Dt[][][]"));
        // AND – a fine log for the missing class.
        assertEquals(1, fineLogMessages.size());
        assertTrue(fineLogMessages.get(0).contains("Could not find class: com.fake.MissingClass"));
    }

    @Test
    void testLoadBaseAliasMappings_emptyAliasFile() {
        // GIVEN – MetaUtils returns an empty map.
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(Collections.emptyMap());
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – no interactions and no log messages.
        verifyNoInteractions(applier);
        assertTrue(fineLogMessages.isEmpty());
    }

    @Test
    void testLoadBaseAliasMappings_emptyAliasString() {
        // GIVEN – mapping java.lang.Integer -> "" (empty alias)
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.Integer", "");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.lang.Integer"), any())).thenReturn(Integer.class);
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – four calls with empty base alias and appropriate suffixes.
        verifyApplyCalls(applier, List.of(Integer.class, Array.newInstance(Integer.class, 0).getClass(), Array.newInstance(Array.newInstance(Integer.class, 0).getClass(), 0).getClass(), Array.newInstance(Array.newInstance(Array.newInstance(Integer.class, 0).getClass(), 0).getClass(), 0).getClass()), List.of("", "[]", "[][]", "[][][]"));
        assertTrue(fineLogMessages.isEmpty());
    }

    @Test
    void testLoadBaseAliasMappings_aliasApplierThrows() {
        // GIVEN – a normal mapping for java.lang.String.
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.String", "Str");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.lang.String"), any())).thenReturn(String.class);
        // Mock that throws on first apply call.
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        doThrow(new RuntimeException("boom")).when(applier).apply(String.class, "Str");
        // WHEN / THEN – exception should propagate.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReadOptionsBuilder.loadBaseAliasMappings(applier));
        assertEquals("boom", ex.getMessage());
        // No further interactions after the exception.
        verify(applier, times(1)).apply(String.class, "Str");
        verifyNoMoreInteractions(applier);
    }

    @Test
    void testLoadBaseAliasMappings_duplicateClassEntries() {
        // GIVEN – two entries for the same class; the second should win.
        Map<String, String> aliasMap = new LinkedHashMap<>();
        aliasMap.put("java.lang.Boolean", "FirstAlias");
        // overwrites first
        aliasMap.put("java.lang.Boolean", "TrueAlias");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.lang.Boolean"), any())).thenReturn(Boolean.class);
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – only one set of four calls using the last alias.
        verifyApplyCalls(applier, List.of(Boolean.class, Array.newInstance(Boolean.class, 0).getClass(), Array.newInstance(Array.newInstance(Boolean.class, 0).getClass(), 0).getClass(), Array.newInstance(Array.newInstance(Array.newInstance(Boolean.class, 0).getClass(), 0).getClass(), 0).getClass()), List.of("TrueAlias", "TrueAlias[]", "TrueAlias[][]", "TrueAlias[][][]"));
        assertTrue(fineLogMessages.isEmpty());
    }

    @Test
    void testLoadBaseAliasMappings_whitespacePreserved() {
        // GIVEN – alias with leading/trailing spaces.
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.Long", "  LongAlias  ");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.lang.Long"), any())).thenReturn(Long.class);
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – spaces are retained.
        verifyApplyCalls(applier, List.of(Long.class, Array.newInstance(Long.class, 0).getClass(), Array.newInstance(Array.newInstance(Long.class, 0).getClass(), 0).getClass(), Array.newInstance(Array.newInstance(Array.newInstance(Long.class, 0).getClass(), 0).getClass(), 0).getClass()), List.of("  LongAlias  ", "  LongAlias  []", "  LongAlias  [][]", "  LongAlias  [][][]"));
        assertTrue(fineLogMessages.isEmpty());
    }

    @Test
    void testLoadBaseAliasMappings_interfaceMapping() {
        // GIVEN – mapping for java.util.List (an interface).
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.util.List", "Lst");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.util.List"), any())).thenReturn(List.class);
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – four calls for the interface and its array forms.
        verifyApplyCalls(applier, List.of(List.class, Array.newInstance(List.class, 0).getClass(), Array.newInstance(Array.newInstance(List.class, 0).getClass(), 0).getClass(), Array.newInstance(Array.newInstance(Array.newInstance(List.class, 0).getClass(), 0).getClass(), 0).getClass()), List.of("Lst", "Lst[]", "Lst[][]", "Lst[][][]"));
        assertTrue(fineLogMessages.isEmpty());
    }

    @Test
    void testLoadBaseAliasMappings_abstractClassMapping() {
        // GIVEN – mapping for java.util.AbstractList (abstract class).
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.util.AbstractList", "AbsLst");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.util.AbstractList"), any())).thenReturn(java.util.AbstractList.class);
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – four calls.
        verifyApplyCalls(applier, List.of(java.util.AbstractList.class, Array.newInstance(java.util.AbstractList.class, 0).getClass(), Array.newInstance(Array.newInstance(java.util.AbstractList.class, 0).getClass(), 0).getClass(), Array.newInstance(Array.newInstance(Array.newInstance(java.util.AbstractList.class, 0).getClass(), 0).getClass(), 0).getClass()), List.of("AbsLst", "AbsLst[]", "AbsLst[][]", "AbsLst[][][]"));
        assertTrue(fineLogMessages.isEmpty());
    }

    @Test
    void testLoadBaseAliasMappings_specialCharactersAlias() {
        // GIVEN – alias containing special characters.
        Map<String, String> aliasMap = new HashMap<>();
        aliasMap.put("java.lang.Character", "Char!@#");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.lang.Character"), any())).thenReturn(Character.class);
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – special characters are passed through unchanged.
        verifyApplyCalls(applier, List.of(Character.class, Array.newInstance(Character.class, 0).getClass(), Array.newInstance(Array.newInstance(Character.class, 0).getClass(), 0).getClass(), Array.newInstance(Array.newInstance(Array.newInstance(Character.class, 0).getClass(), 0).getClass(), 0).getClass()), List.of("Char!@#", "Char!@#[]", "Char!@#[][]", "Char!@#[][][]"));
        assertTrue(fineLogMessages.isEmpty());
    }

    @Test
    void testLoadBaseAliasMappings_multipleValidMappings() {
        // GIVEN – two valid mappings.
        Map<String, String> aliasMap = new LinkedHashMap<>();
        aliasMap.put("java.lang.Short", "Shrt");
        aliasMap.put("java.math.BigDecimal", "BD");
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenReturn(aliasMap);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.lang.Short"), any())).thenReturn(Short.class);
        classUtilsMock.when(() -> ClassUtilities.forName(eq("java.math.BigDecimal"), any())).thenReturn(java.math.BigDecimal.class);
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN
        ReadOptionsBuilder.loadBaseAliasMappings(applier);
        // THEN – eight calls total (four per class) in insertion order.
        verify(applier, times(1)).apply(Short.class, "Shrt");
        verify(applier, times(1)).apply(Array.newInstance(Short.class, 0).getClass(), "Shrt[]");
        verify(applier, times(1)).apply(Array.newInstance(Array.newInstance(Short.class, 0).getClass(), 0).getClass(), "Shrt[][]");
        verify(applier, times(1)).apply(Array.newInstance(Array.newInstance(Array.newInstance(Short.class, 0).getClass(), 0).getClass(), 0).getClass(), "Shrt[][][]");
        verify(applier, times(1)).apply(java.math.BigDecimal.class, "BD");
        verify(applier, times(1)).apply(Array.newInstance(java.math.BigDecimal.class, 0).getClass(), "BD[]");
        verify(applier, times(1)).apply(Array.newInstance(Array.newInstance(java.math.BigDecimal.class, 0).getClass(), 0).getClass(), "BD[][]");
        verify(applier, times(1)).apply(Array.newInstance(Array.newInstance(Array.newInstance(java.math.BigDecimal.class, 0).getClass(), 0).getClass(), 0).getClass(), "BD[][][]");
        verifyNoMoreInteractions(applier);
        assertTrue(fineLogMessages.isEmpty());
    }

    @Test
    void testLoadBaseAliasMappings_metaUtilsThrows() {
        // GIVEN – MetaUtils.loadMapDefinition throws a RuntimeException.
        metaUtilsMock.when(() -> MetaUtils.loadMapDefinition("config/aliases.txt")).thenThrow(new RuntimeException("I/O failure"));
        ReadOptionsBuilder.AliasApplier applier = mock(ReadOptionsBuilder.AliasApplier.class);
        // WHEN / THEN – exception propagates.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ReadOptionsBuilder.loadBaseAliasMappings(applier));
        assertEquals("I/O failure", ex.getMessage());
        // No interactions with the applier and no log messages (method never entered loop).
        verifyNoInteractions(applier);
        assertTrue(fineLogMessages.isEmpty());
    }
}
