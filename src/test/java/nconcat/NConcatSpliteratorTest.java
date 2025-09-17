package nconcat;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NConcatSpliteratorTest {

    @Test
    void test() {
        Stream<Integer>[] streams = new Stream[]{
            Stream.of(1, 2, 3),
            Stream.of(4, 5),
            Stream.of(6, 7, 8, 9),
            List.of(10, 11).stream()
        };

        var spliterator = new NConcatSpliterator<>(streams);
        var stream = StreamSupport.stream(spliterator, false);
        assertEquals(
            "1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11",
            stream.map(Object::toString).reduce((a, b) -> a + ", " + b).orElse("")
        );
    }

    @Test
    void test2() {
        Stream<Integer>[] streams = new Stream[]{
            Stream.of(1, 2, 3),
            Stream.of(4, 5),
            Stream.of(6, 7, 8, 9),
            List.of(10, 11).stream()
        };

        var spliterator = new NConcatSpliterator<>(streams);
        var stream = StreamSupport.stream(spliterator, true);
        assertEquals(
            "1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11",
            stream.map(Object::toString).reduce((a, b) -> a + ", " + b).orElse("")
        );
    }

    @Test
    void testToList() {
        Stream<Integer>[] streams = new Stream[]{
            Stream.of(1, 2, 3),
            Stream.of(4, 5),
            Stream.of(6, 7, 8, 9),
            List.of(10, 11).stream()
        };

        var spliterator = new NConcatSpliterator<>(streams);
        var stream = StreamSupport.stream(spliterator, false);
        assertEquals(
            List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11),
            stream.toList()
        );
    }

}