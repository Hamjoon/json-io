import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class WriteOptionsBuilder_addPermanentAlias_Test {

    /**
     * Holds a reference to the private static {@code BASE_ALIAS_MAPPINGS} map.
     */
    private static Map<String, String> baseAliasMappings;

    /**
     * Simple outer class containing a static inner class to emulate an inner‑class scenario.
     */
    static class TestClass {

        static class Inner {
        }
    }

    static class Inner {
    }

//     static class Inner {
    }

    /**
     * Retrieve the private static map via reflection once for the whole test suite.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
//         Field field = WriteOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        field.setAccessible(true);
        // The field is static, so the instance argument is null.
        @SuppressWarnings("unchecked")
        Map<String, String> map = (Map<String, String>) field.get(null);
        baseAliasMappings = map;
        assertNotNull(baseAliasMappings, "BASE_ALIAS_MAPPINGS should be obtainable via reflection");
    }

    /**
     * Ensure a clean state before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        baseAliasMappings.clear();
    }

    private static Stream<Arguments> normalOperationProvider() {
        // regular class
        // inner class (static nested class used as a stand‑in for the example)
        // empty string alias
        // first insertion for Integer
        return Stream.of(Arguments.of(String.class, "Str", "java.lang.String", "Str", "Adds a regular alias for java.lang.String and verifies it is stored."), Arguments.of(WriteOptionsBuilder_addPermanentAlias_Test.TestClass.Inner.class, "InnerAlias", "com.cedarsoftware.io.WriteOptionsBuilder_addPermanentAlias_Test$TestClass$Inner", "InnerAlias", "Ensures inner class name (including '$') is used as the map key."), Arguments.of(Date.class, "", "java.util.Date", "", "Allows an empty string as an alias."), Arguments.of(Integer.class, "Int", "java.lang.Integer", "Int", "First insertion for java.lang.Integer."));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(Arguments.of(null, "NullClass", "Passing null for clazz should throw NullPointerException"), Arguments.of(String.class, null, "Passing null for alias should throw NullPointerException"));
    }

    private static Stream<Arguments> specialClassNamesProvider() {
        // primitive type
        // one‑dimensional object array
        // multi‑dimensional primitive array
        // static nested interface (Map.Entry)
        return Stream.of(Arguments.of(int.class, "intAlias", "int", "intAlias", "Adds an alias for a primitive type class (int) and verifies the primitive name is used as the key."), Arguments.of(String[].class, "StringArray", "[Ljava.lang.String;", "StringArray", "Adds an alias for a one‑dimensional object array and checks that the JVM internal array name is stored as the key."), Arguments.of(int[][].class, "Int2DArray", "[[I", "Int2DArray", "Adds an alias for a multi‑dimensional primitive array and verifies the correct internal name ('[[I') is used."), Arguments.of(Map.Entry.class, "MapEntry", "java.util.Map$Entry", "MapEntry", "Adds an alias for a static nested interface (Map.Entry) and ensures the '$' separator is present in the key."));
    }

//     @Test
//     void addPermanentAlias_ShouldStoreMapping() {
//         // given
//         Class<?> clazz = String.class;
//         String alias = "MyString";
//         // when
//         WriteOptionsBuilder.addPermanentAlias(clazz, alias);
//         // then
//         assertEquals(1, baseAliasMappings.size(), "Exactly one alias should be stored");
//         assertTrue(baseAliasMappings.containsKey(clazz.getName()), "Map should contain the class name as key");
//         assertEquals(alias, baseAliasMappings.get(clazz.getName()), "Alias stored should match the supplied alias");
//     }

//     @Test
//     void addPermanentAlias_ShouldOverrideExistingAliasForSameClass() {
//         // given
//         Class<?> clazz = Integer.class;
//         String firstAlias = "Int";
//         String secondAlias = "IntegerAlias";
//         // first addition
//         WriteOptionsBuilder.addPermanentAlias(clazz, firstAlias);
//         assertEquals(firstAlias, baseAliasMappings.get(clazz.getName()));
//         // when – add a second alias for the same class
//         WriteOptionsBuilder.addPermanentAlias(clazz, secondAlias);
//         // then – the map should still have a single entry, but with the new alias
//         assertEquals(1, baseAliasMappings.size(), "Map should still contain only one entry");
//         assertEquals(secondAlias, baseAliasMappings.get(clazz.getName()), "Alias should be replaced with the new value");
//     }

//     @Test
//     void addPermanentAlias_NullClass_ShouldThrowNullPointerException() {
//         // given
//         Class<?> nullClass = null;
//         String alias = "Whatever";
//         // when / then
//         assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAlias(nullClass, alias), "Calling with a null class should throw NPE");
//     }

//     @Test
//     void addPermanentAlias_NullAlias_ShouldStoreNullValue() {
//         // given
//         Class<?> clazz = Double.class;
//         String nullAlias = null;
//         // when
//         WriteOptionsBuilder.addPermanentAlias(clazz, nullAlias);
//         // then – the map should contain the class name with a null value
//         assertTrue(baseAliasMappings.containsKey(clazz.getName()));
//         assertNull(baseAliasMappings.get(clazz.getName()), "Alias value should be null when a null alias is supplied");
//     }

    /* -------------------------------------------------------------
    Normal operation – simple insertions (no overwrite)
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("normalOperationProvider")
//     void addPermanentAlias_NormalOperation(Class<?> clazz, String alias, String expectedKey, String expectedValue, String description) {
//         // when
//         WriteOptionsBuilder.addPermanentAlias(clazz, alias);
//         // then
//         assertEquals(1, baseAliasMappings.size(), "Exactly one entry should be stored");
//         assertTrue(baseAliasMappings.containsKey(expectedKey), "Map should contain the expected key");
//         assertEquals(expectedValue, baseAliasMappings.get(expectedKey), "Stored alias should match the supplied value");
//     }

    /* -------------------------------------------------------------
    Over‑write scenario – same class, second alias replaces first
    -------------------------------------------------------------
     */
//     @Test
//     void addPermanentAlias_OverwriteExistingAlias() {
//         // given
//         Class<?> clazz = Integer.class;
//         String firstAlias = "Int";
//         String secondAlias = "IntegerAlias";
//         // first insertion
//         WriteOptionsBuilder.addPermanentAlias(clazz, firstAlias);
//         assertEquals(firstAlias, baseAliasMappings.get(clazz.getName()));
//         // when – add a second alias for the same class
//         WriteOptionsBuilder.addPermanentAlias(clazz, secondAlias);
//         // then – map still contains a single entry with the new alias
//         assertEquals(1, baseAliasMappings.size(), "Map should still contain only one entry after overwrite");
//         assertEquals(secondAlias, baseAliasMappings.get(clazz.getName()), "Alias should be replaced with the new value");
//     }

    /* -------------------------------------------------------------
    Error handling – null parameters
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("errorHandlingProvider")
//     void addPermanentAlias_ErrorHandling(Class<?> clazz, String alias, String description) {
//         // when / then
//         assertThrows(NullPointerException.class, () -> WriteOptionsBuilder.addPermanentAlias(clazz, alias), description);
//     }

    /* -------------------------------------------------------------
    Special class names – primitives and arrays
    -------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {4}")
//     @MethodSource("specialClassNamesProvider")
//     void addPermanentAlias_SpecialClassNames(Class<?> clazz, String alias, String expectedKey, String expectedValue, String description) {
//         // when
//         WriteOptionsBuilder.addPermanentAlias(clazz, alias);
//         // then
//         assertEquals(1, baseAliasMappings.size(), "Exactly one entry should be stored");
//         assertTrue(baseAliasMappings.containsKey(expectedKey), "Map should contain the expected special class name as key");
//         assertEquals(expectedValue, baseAliasMappings.get(expectedKey), "Alias should match the supplied value");
//     }
}