package com.nangorblast.map;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

import com.nangorblast.core.Position;

/**
 * An immutable width x height grid addressed by {@link Position}. Because it never changes after
 * it is built, the logic thread and the render thread can share one without taking a lock.
 *
 * @param <T> what each cell holds, for example {@link TileType} for the terrain
 */
public final class Grid<T> {

    private final int width;
    private final int height;
    private final List<T> cells;

    private Grid(int width, int height, List<T> cells) {
        this.width = width;
        this.height = height;
        this.cells = cells;
    }

    /** Builds a grid by asking {@code cellAt} for every position, row by row. Cells may not be null. */
    public static <T> Grid<T> of(int width, int height, Function<Position, ? extends T> cellAt) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Grid size must be positive, got " + width + " x " + height);
        }
        List<T> cells = new ArrayList<>(width * height);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position position = new Position(x, y);
                cells.add(Objects.requireNonNull(cellAt.apply(position), () -> "No cell value for " + position));
            }
        }
        return new Grid<>(width, height, Collections.unmodifiableList(cells));
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public boolean isInside(Position position) {
        return position.x() >= 0 && position.x() < width && position.y() >= 0 && position.y() < height;
    }

    public T get(Position position) {
        if (!isInside(position)) {
            throw new IllegalArgumentException(position + " is outside the " + width + " x " + height + " grid");
        }
        return cells.get(position.y() * width + position.x());
    }

    /** Every position, row by row from the top-left corner. */
    public List<Position> positions() {
        return positionsWhere(cell -> true);
    }

    public List<Position> positionsWhere(Predicate<? super T> test) {
        List<Position> matches = new ArrayList<>();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Position position = new Position(x, y);
                if (test.test(get(position))) {
                    matches.add(position);
                }
            }
        }
        return Collections.unmodifiableList(matches);
    }

    /** A new grid of the same size whose cells are {@code mapper} applied to this grid's cells. */
    public <R> Grid<R> map(Function<? super T, ? extends R> mapper) {
        return Grid.of(width, height, position -> mapper.apply(get(position)));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Grid<?> grid)) {
            return false;
        }
        return width == grid.width && height == grid.height && cells.equals(grid.cells);
    }

    @Override
    public int hashCode() {
        return Objects.hash(width, height, cells);
    }

    @Override
    public String toString() {
        return "Grid[" + width + " x " + height + "]";
    }
}
