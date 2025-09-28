package nconcat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;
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
    void testFilter() {
        Stream<Integer>[] streams = new Stream[]{
            Stream.of(1, 2, 3),
            Stream.of(4, 5),
            Stream.of(6, 7, 8, 9),
            List.of(10, 11).stream()
        };

        var spliterator = new NConcatSpliterator<>(streams);
        var stream = StreamSupport.stream(spliterator, true);
        assertEquals(
            "6",
            stream.filter(x -> x % 2 == 0 && x > 5).map(Object::toString).findFirst().orElse("0")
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

    @Test
    void testManyElementsInParallel() {
        int streamCount = 32;
        Stream<Integer>[] streams = new Stream[streamCount];
        for (var i = 0; i < streamCount; i++) {
            var start = i * 1000;
            var end = start + 1000;
            streams[i] = IntStream.range(start, end).boxed();
        }

        var spliterator = new NConcatSpliterator<>(streams);
        var stream = StreamSupport.stream(spliterator, true);
        var expected = new ArrayList<Integer>(streamCount * 1000);
        for (var i = 0; i < streamCount * 1000; i++) {
            expected.add(i);
        }
        Collections.sort(expected);
        assertEquals(expected, stream.sorted().toList());
    }

}