package com.cedarsoftware.io.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SingletonList_isEmpty_Test {

    @Test
    void isEmpty_returnsTrue_whenCreatedWithDefaultConstructor() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "List created with default constructor should be empty");
    }

    @Test
    void isEmpty_returnsTrue_whenCreatedWithNullElement() {
        // given
        SingletonList<String> list = new SingletonList<>(null);
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "List created with a null element should be considered empty");
    }

    @Test
    void isEmpty_returnsFalse_whenCreatedWithNonNullElement() {
        // given
        SingletonList<String> list = new SingletonList<>("value");
        // when
        boolean empty = list.isEmpty();
        // then
        assertFalse(empty, "List created with a non‑null element should not be empty");
    }

    @Test
    void isEmpty_returnsFalse_afterAddNonNullElement() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("alpha");
        // when
        boolean empty = list.isEmpty();
        // then
        assertFalse(empty, "After adding a non‑null element via add(T), isEmpty() must return false.");
    }

    @Test
    void isEmpty_returnsTrue_afterClear() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("beta");
        list.clear();
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "Calling clear() resets the internal element; isEmpty() should be true.");
    }

    @Test
    void isEmpty_returnsFalse_whenElementSetToNullViaAdd() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // stores a legitimate null value
        list.add(null);
        // when
        boolean empty = list.isEmpty();
        // then
        assertFalse(empty, "Storing a null value replaces the sentinel; isEmpty() must be false.");
    }

    @Test
    void isEmpty_returnsTrue_afterAddAllEmptyCollection() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.addAll(0, Collections.emptyList());
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "addAll with an empty collection should leave the list empty.");
    }

    @Test
    void isEmpty_returnsFalse_afterAddAllNonEmptyCollection() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // first element "a" is stored
        list.addAll(0, Arrays.asList("a", "b"));
        // when
        boolean empty = list.isEmpty();
        // then
        assertFalse(empty, "addAll with a non‑empty collection stores the first element; isEmpty() must be false.");
    }

    @Test
    void isEmpty_returnsTrue_afterRemoveByIndex() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("x");
        // should reset to sentinel
        list.remove(0);
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "Removing the stored element by index should make the list empty.");
    }

    @Test
    void isEmpty_returnsTrue_afterRemoveByObject() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("y");
        // should clear the element
        boolean removed = list.remove("y");
        assertTrue(removed, "remove(Object) should return true for existing element");
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "After successful remove(Object), the list must be empty.");
    }

    @Test
    void isEmpty_returnsTrue_whenRemoveObjectOnEmptyList() {
        // given
        SingletonList<String> list = new SingletonList<>();
        boolean removed = list.remove("does-not-exist");
        // then
        assertFalse(removed, "remove(Object) on empty list should return false");
        // when
        boolean empty = list.isEmpty();
        // then
        assertTrue(empty, "List remains empty after failed remove(Object).");
    }

    @Test
    void isEmpty_returnsFalse_afterAddAtIndexZero() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add(0, "z");
        // when
        boolean empty = list.isEmpty();
        // then
        assertFalse(empty, "add(0, ...) stores the element; list must be non‑empty.");
    }

    @Test
    void isEmpty_returnsTrue_afterAddAtInvalidIndex() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(1, "oops"));
        assertTrue(list.isEmpty(), "Sentinel must remain after failed add at out‑of‑range index.");
    }

    @Test
    void isEmpty_returnsFalse_afterSetOnNonEmptyList() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("original");
        list.set(0, "replaced");
        // when
        boolean empty = list.isEmpty();
        // then
        assertFalse(empty, "set on a non‑empty list keeps it non‑empty.");
    }

    @Test
    void isEmpty_returnsTrue_afterSetOnEmptyList() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(0, "z"));
        assertTrue(list.isEmpty(), "Sentinel must stay unchanged after failed set on empty list.");
    }

    @Test
    void isEmpty_returnsTrue_afterGetOnEmptyList() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
        assertTrue(list.isEmpty(), "List stays empty after get on empty list.");
    }

    @Test
    void isEmpty_returnsFalse_afterGetOutOfRangeOnNonEmptyList() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("only");
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));
        assertFalse(list.isEmpty(), "Stored element remains after out‑of‑range get; list stays non‑empty.");
    }

    @Test
    void isEmpty_returnsTrue_afterRemoveByIndexOnEmptyList() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
        assertTrue(list.isEmpty(), "List remains empty after failed remove(int).");
    }

    @Test
    void isEmpty_returnsTrue_afterIteratorNextOnEmptyList() {
        // given
        SingletonList<String> list = new SingletonList<>();
        Iterator<String> it = list.iterator();
        // when / then
        assertThrows(NoSuchElementException.class, it::next);
        assertTrue(list.isEmpty(), "List stays empty after iterator.next() throws.");
    }

    @Test
    void isEmpty_returnsTrue_afterListIteratorWithInvalidIndex() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.listIterator(1));
        assertTrue(list.isEmpty(), "Sentinel unchanged after invalid listIterator index.");
    }

    @Test
    void isEmpty_returnsTrue_afterListIteratorNextOnEmptyList() {
        // given
        SingletonList<String> list = new SingletonList<>();
        ListIterator<String> lit = list.listIterator();
        // when / then
        assertThrows(NoSuchElementException.class, lit::next);
        assertTrue(list.isEmpty(), "List stays empty after ListIterator.next() throws.");
    }

    @Test
    void isEmpty_returnsTrue_afterSubListWithInvalidRange() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> list.subList(1, 0));
        assertTrue(list.isEmpty(), "List unchanged after subList with invalid range.");
    }

    @Test
    void isEmpty_returnsTrue_afterAddAllWithNullCollection() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        assertThrows(NullPointerException.class, () -> list.addAll(0, null));
        assertTrue(list.isEmpty(), "Sentinel remains after addAll(null).");
    }

    @Test
    void isEmpty_returnsTrue_afterAddAllWithOutOfRangeIndex() {
        // given
        SingletonList<String> list = new SingletonList<>();
        // when / then
        assertThrows(IndexOutOfBoundsException.class,
                () -> list.addAll(1, Collections.singletonList("x")));
        assertTrue(list.isEmpty(), "List stays empty after addAll at invalid index.");
    }

    @Test
    void isEmpty_returnsFalse_afterToArrayIncompatibleTypeThrows() {
        // given
        SingletonList<String> list = new SingletonList<>();
        list.add("string");
        // when / then
        assertThrows(ArrayStoreException.class, () -> list.toArray(new Integer[0]));
        assertFalse(list.isEmpty(), "Stored element is unchanged after toArray type mismatch.");
    }
}