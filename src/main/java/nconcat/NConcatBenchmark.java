package nconcat;

import com.google.common.collect.Streams;
import org.openjdk.jmh.annotations.*;
import org.openjdk.jmh.infra.Blackhole;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.OptionsBuilder;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@State(Scope.Benchmark)
@Warmup(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Measurement(iterations = 5, time = 1, timeUnit = TimeUnit.SECONDS)
@Fork(2)
public class NConcatBenchmark {

    @Param({"4", "8", "16", "32", "64"})
    private int streamCount;

    private Supplier<Stream<Integer>[]> streams;

    public static void main(String[] args) throws RunnerException {
        var opt = new OptionsBuilder()
            .include(NConcatBenchmark.class.getSimpleName())
            .build();

        new Runner(opt).run();
    }

    @Setup(Level.Trial)
    public void setup() {
        streams = createStreams(streamCount);
    }

    @SuppressWarnings("unchecked")
    private Supplier<Stream<Integer>[]> createStreams(int count) {
        var lists = new List[count];
        for (var i = 0; i < count; i++) {
            var start = i * 1000;
            var end = start + 1000;
            lists[i] = IntStream.range(start, end).boxed().toList();
        }
        return () -> {
            var result = new Stream[count];
            for (var i = 0; i < count; i++) {
                result[i] = lists[i].stream();
            }
            return result;
        };
    }

    @Benchmark
    public void nConcatMethod(Blackhole bh) {
        NConcat.concat(streams.get()).forEach(bh::consume);
    }

    @Benchmark
    public void standardStreamConcat(Blackhole bh) {
        var freshStreams = streams.get();
        var result = freshStreams[0];
        for (var i = 1; i < freshStreams.length; i++) {
            result = Stream.concat(result, freshStreams[i]);
        }
        result.forEach(bh::consume);
    }

    @Benchmark
    public void guavaConcat(Blackhole bh) {
        Streams.concat(streams.get()).forEach(bh::consume);
    }

    @Benchmark
    public void nconcatToList(Blackhole bh) {
        bh.consume(NConcat.concat(streams.get()).toList());
    }

    @Benchmark
    public void standardStreamConcatToList(Blackhole bh) {
        var freshStreams = streams.get();
        var result = freshStreams[0];
        for (var i = 1; i < freshStreams.length; i++) {
            result = Stream.concat(result, freshStreams[i]);
        }
        bh.consume(result.toList());
    }

    @Benchmark
    public void guavaConcatToList(Blackhole bh) {
        bh.consume(Streams.concat(streams.get()).toList());
    }

    @Benchmark
    public void nConcatFindFirst(Blackhole bh) {
        bh.consume(NConcat.concat(streams.get()).findFirst());
    }

    @Benchmark
    public void standardStreamConcatFindFirst(Blackhole bh) {
        var freshStreams = streams.get();
        var result = freshStreams[0];
        for (var i = 1; i < freshStreams.length; i++) {
            result = Stream.concat(result, freshStreams[i]);
        }
        bh.consume(result.findFirst());
    }

    @Benchmark
    public void guavaConcatFindFirst(Blackhole bh) {
        bh.consume(Streams.concat(streams.get()).findFirst());
    }

    @Benchmark
    public void nConcatToListWithFilter(Blackhole bh) {
        bh.consume(NConcat.concat(streams.get()).filter(x -> x % 2 == 0).toList());
    }

    @Benchmark
    public void standardStreamConcatToListWithFilter(Blackhole bh) {
        var freshStreams = streams.get();
        var result = freshStreams[0];
        for (var i = 1; i < freshStreams.length; i++) {
            result = Stream.concat(result, freshStreams[i]);
        }
        bh.consume(result.filter(x -> x % 2 == 0).toList());
    }

    @Benchmark
    public void guavaConcatToListWithFilter(Blackhole bh) {
        bh.consume(Streams.concat(streams.get()).filter(x -> x % 2 == 0).toList());
    }
}