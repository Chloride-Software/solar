package top.solar.anticheat.movement.collision.shape;

import top.solar.anticheat.movement.collision.Box;
import top.solar.anticheat.movement.collision.shape.impl.ConnectedShape;
import top.solar.anticheat.movement.collision.shape.impl.FixedShape;
import top.solar.anticheat.movement.collision.shape.impl.PairedShape;
import top.solar.anticheat.movement.collision.shape.impl.StairShape;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

public final class BlockShapes {
    private static final String RESOURCE = "/collisions-1.8.txt";

    private final Map<Integer, BlockShape> shapes = new HashMap<>();
    private final Set<Integer> stairs = new HashSet<>();

    public static BlockShapes load() {
        final BlockShapes shapes = new BlockShapes();

        try (final InputStream stream = Objects.requireNonNull(BlockShapes.class.getResourceAsStream(RESOURCE), RESOURCE);
             final BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            reader.lines().forEach(shapes::read);
        } catch (final IOException exception) {
            throw new UncheckedIOException(exception);
        }

        return shapes;
    }

    public boolean contains(final int id) {
        return this.shapes.containsKey(id);
    }

    public List<Box> resolve(final BlockView view, final int x, final int y, final int z) {
        final BlockShape shape = this.shapes.get(view.id(x, y, z));

        return shape == null ? List.of() : shape.resolve(view, x, y, z);
    }

    private void read(final String line) {
        final String[] sections = line.split(" \\| ");
        final String[] header = sections[0].split(" ");
        final int id = Integer.parseInt(header[1]);
        final List<Box> boxes = this.boxes(sections);

        switch (header[0]) {
            case "fixed" -> {
                final FixedShape shape = (FixedShape) this.shapes.computeIfAbsent(id, key -> new FixedShape());
                this.numbers(header[2]).forEach(data -> shape.add(data, boxes));
            }
            case "connects" -> this.shapes.put(id, new ConnectedShape(this.numbers(header[2])));
            case "connected" -> {
                final ConnectedShape shape = (ConnectedShape) this.shapes.get(id);
                this.numbers(header[2]).forEach(mask -> shape.add(mask, boxes));
            }
            case "paired" -> {
                final PairedShape shape = (PairedShape) this.shapes.computeIfAbsent(id, key -> new PairedShape());
                final int data = Integer.parseInt(header[2]);
                this.numbers(header[3]).forEach(pair -> shape.add(data, pair, boxes));
            }
            case "stairs" -> {
                this.stairs.add(id);
                this.shapes.put(id, new StairShape(this.stairs));
            }
            default -> throw new IllegalArgumentException("Unknown collision line: " + line);
        }
    }

    private Set<Integer> numbers(final String values) {
        return Arrays.stream(values.split(",")).map(Integer::valueOf).collect(Collectors.toSet());
    }

    private List<Box> boxes(final String[] sections) {
        final List<Box> boxes = new ArrayList<>();

        for (int i = 1; i < sections.length; i++) {
            final double[] sides = Arrays.stream(sections[i].split(" ")).mapToDouble(Double::parseDouble).toArray();
            boxes.add(new Box(sides[0], sides[1], sides[2], sides[3], sides[4], sides[5]));
        }

        return List.copyOf(boxes);
    }
}
