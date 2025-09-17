package nconcat;

import java.util.Arrays;
import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class NConcatSpliterator<T> implements Spliterator<T> {

    private final Spliterator<T>[] spliterators;
    private final int endIdx;
    private int curIdx;

    public NConcatSpliterator(Stream<T>[] streams) {
        this(
            getSpliterators(streams),
            0,
            streams.length
        );
    }

    private NConcatSpliterator(
        Spliterator<T>[] spliterators,
        int startIdx,
        int endIdx
    ) {
        this.spliterators = spliterators;
        this.curIdx = startIdx;
        this.endIdx = endIdx;
    }

    @SuppressWarnings("unchecked")
    private static <T> Spliterator<T>[] getSpliterators(Stream<T>[] streams) {
        return Arrays.stream(streams).map(Stream::spliterator).toArray(Spliterator[]::new);
    }

    @Override
    public boolean tryAdvance(Consumer<? super T> action) {
        while (curIdx < endIdx) {
            if (spliterators[curIdx].tryAdvance(action)) {
                return true;
            }
            curIdx++;
        }
        return false;
    }

    @Override
    public Spliterator<T> trySplit() {
        if (curIdx >= endIdx - 1) {
            return null;
        }
        var mid = (curIdx + endIdx) >>> 1;
        var prefix = new NConcatSpliterator<>(spliterators, curIdx, mid);
        curIdx = mid;
        return prefix;
    }

    @Override
    public long estimateSize() {
        if (curIdx > endIdx) {
            return 0;
        }
        long s = 0;
        for (var i = curIdx; i < endIdx; i++) {
            var est = spliterators[i].estimateSize();
            if (est == Long.MAX_VALUE) {
                return Long.MAX_VALUE;
            }
            s += est;
        }
        return s;
    }

    private int computeCharacteristics() {
        int characteristics = 0b11111111111111111111111111111111; // all bits set
        for (var i = curIdx; i < endIdx && characteristics != 0; i++) {
            characteristics &= spliterators[i].characteristics();
        }
        return characteristics & ~Spliterator.SORTED;
    }

    @SuppressWarnings("MagicConstant")
    @Override
    public int characteristics() {
        return computeCharacteristics();
    }

    @Override
    public void forEachRemaining(Consumer<? super T> action) {
        while (curIdx < endIdx) {
            spliterators[curIdx].forEachRemaining(action);
            curIdx++;
        }
    }
}
