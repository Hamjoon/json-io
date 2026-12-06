package com.cedarsoftware.io;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ReadOptionsBuilder_addPermanentNonStandardSetter_Test {

    /**
     * Holds a reference to the private static {@code BASE_NONSTANDARD_SETTERS} field.
     */
    private static Map<Class<?>, Map<String, String>> baseNonStandardSetters;

    /**
     * Dummy class used as the target for the non‑standard setter registration.
     */
    static class DummyTarget {
    }

    class OtherClass {
    }

    static class Foo {
    }

    static class Bar {
    }

    static class Baz {
    }

    static class EmptyClass {
    }

    /**
     * Simple holder for parameterized test arguments.
     */
    private static class ArgumentsHolder {

        final Class<?> clazz;

        final String fieldName;

        final String alias;

        final String description;

        ArgumentsHolder(Class<?> clazz, String fieldName, String alias, String description) {
            this.clazz = clazz;
            this.fieldName = fieldName;
            this.alias = alias;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Locate the private static field once for the whole test class.
     */
    @BeforeAll
    static void setupBeforeAll() throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("BASE_NONSTANDARD_SETTERS");
        field.setAccessible(true);
        // The field is static, so the instance argument is {@code null}.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>) field.get(null);
        baseNonStandardSetters = map;
    }

    /**
     * Ensure a clean state before each test by clearing the map.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The map implementation is a ConcurrentHashMap, which supports clear().
        baseNonStandardSetters.clear();
    }

    private static Stream<ArgumentsHolder> nullArgumentProvider() {
        return Stream.of(new ArgumentsHolder(null, "any", "anyAlias", "clazz is null"), new ArgumentsHolder(Baz.class, null, "alias", "fieldName is null"), new ArgumentsHolder(Baz.class, "field", null, "alias is null"));
    }

    @Test
    void addsSingleNonStandardSetter() {
        // Act
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyTarget.class, "myField", "myAlias");
        // Assert
        assertTrue(baseNonStandardSetters.containsKey(DummyTarget.class), "The class key should be present after registration");
        Map<String, String> fieldMap = baseNonStandardSetters.get(DummyTarget.class);
        assertNotNull(fieldMap, "Field map must not be null");
        assertEquals(1, fieldMap.size(), "Exactly one field mapping should be stored");
        assertEquals("myAlias", fieldMap.get("myField"), "The alias stored for the field must match the supplied value");
    }

    @Test
    void addsMultipleFieldsForSameClass() {
        // Act
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyTarget.class, "fieldOne", "aliasOne");
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyTarget.class, "fieldTwo", "aliasTwo");
        // Assert
        Map<String, String> fieldMap = baseNonStandardSetters.get(DummyTarget.class);
        assertNotNull(fieldMap, "Field map must exist for the class");
        assertEquals(2, fieldMap.size(), "Two distinct field mappings should be stored");
        assertEquals("aliasOne", fieldMap.get("fieldOne"));
        assertEquals("aliasTwo", fieldMap.get("fieldTwo"));
    }

    @Test
    void overwritesExistingFieldAlias() {
        // Arrange – add an initial mapping
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyTarget.class, "dupField", "firstAlias");
        // Act – add the same field with a different alias
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyTarget.class, "dupField", "secondAlias");
        // Assert – the alias should be replaced, not duplicated
        Map<String, String> fieldMap = baseNonStandardSetters.get(DummyTarget.class);
        assertNotNull(fieldMap);
        assertEquals(1, fieldMap.size(), "Only one entry should exist for the duplicated field");
        assertEquals("secondAlias", fieldMap.get("dupField"), "The alias should be updated to the most recent value");
    }

    @Test
    void doesNotAffectOtherClasses() {
        // Arrange – register a mapping for DummyTarget
        ReadOptionsBuilder.addPermanentNonStandardSetter(DummyTarget.class, "field", "alias");
        // Act – register a mapping for a different class
        class OtherClass {
        }
        ReadOptionsBuilder.addPermanentNonStandardSetter(OtherClass.class, "otherField", "otherAlias");
        // Assert – both class entries should be present and independent
        assertTrue(baseNonStandardSetters.containsKey(DummyTarget.class));
        assertTrue(baseNonStandardSetters.containsKey(OtherClass.class));
        assertEquals("alias", baseNonStandardSetters.get(DummyTarget.class).get("field"));
        assertEquals("otherAlias", baseNonStandardSetters.get(OtherClass.class).get("otherField"));
    }

    @Test
    void newClassEntryCreatesInnerMap() {
        // This mirrors the JSON case “addPermanentNonStandardSetter - new class entry”
        ReadOptionsBuilder.addPermanentNonStandardSetter(Foo.class, "id", "identifier");
        assertTrue(baseNonStandardSetters.containsKey(Foo.class), "Foo class entry should be created");
        assertEquals("identifier", baseNonStandardSetters.get(Foo.class).get("id"), "Alias for field 'id' must be stored correctly");
    }

    @Test
    void existingClassMapUpdatesWithNewField() {
        // First add a mapping, then add another field to the same class
        ReadOptionsBuilder.addPermanentNonStandardSetter(Bar.class, "name", "fullName");
        ReadOptionsBuilder.addPermanentNonStandardSetter(Bar.class, "age", "years");
        Map<String, String> map = baseNonStandardSetters.get(Bar.class);
        assertNotNull(map);
        assertEquals(2, map.size(), "Bar should now have two field mappings");
        assertEquals("fullName", map.get("name"));
        assertEquals("years", map.get("age"));
    }

    @Test
    void emptyStringFieldNameIsAccepted() {
        // Empty string is a valid key for ConcurrentHashMap
        ReadOptionsBuilder.addPermanentNonStandardSetter(EmptyClass.class, "", "emptyAlias");
        Map<String, String> map = baseNonStandardSetters.get(EmptyClass.class);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals("emptyAlias", map.get(""), "Alias should be stored under the empty field name");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullArgumentProvider")
    void throwsNullPointerExceptionWhenArgumentsAreNull(ArgumentsHolder holder) {
        assertThrows(NullPointerException.class, () -> ReadOptionsBuilder.addPermanentNonStandardSetter(holder.clazz, holder.fieldName, holder.alias), "Expected NullPointerException when " + holder.description);
    }
}
