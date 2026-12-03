package com.ashgrove.escape.content;

import com.ashgrove.escape.model.Clue;
import com.ashgrove.escape.model.Difficulty;
import com.ashgrove.escape.puzzle.Puzzle;

import java.util.List;
import java.util.Optional;

/** The full game: ordered rooms built for a difficulty and seed. */
public final class GameContent {
    private final List<RoomDefinition> rooms;

    public GameContent(List<RoomDefinition> rooms) {
        if (rooms.isEmpty()) throw new IllegalArgumentException("no rooms");
        this.rooms = List.copyOf(rooms);
    }

    public static GameContent create(Difficulty difficulty, long seed) {
        return new GameContent(List.of(
                StudyRoom.create(difficulty, seed),
                LaboratoryRoom.create(difficulty, seed),
                TombRoom.create(difficulty, seed)));
    }

    public List<RoomDefinition> rooms() { return rooms; }
    public RoomDefinition room(int index) { return rooms.get(index); }
    public int roomCount() { return rooms.size(); }

    public int totalPuzzles() {
        return rooms.stream().mapToInt(r -> r.puzzles().size()).sum();
    }

    public Optional<Puzzle> puzzle(String id) {
        return rooms.stream().flatMap(r -> r.puzzle(id).stream()).findFirst();
    }

    public Optional<Clue> clue(String id) {
        return rooms.stream().map(r -> r.clues().get(id)).filter(c -> c != null).findFirst();
    }

    public Optional<RoomDefinition> roomOfPuzzle(String puzzleId) {
        return rooms.stream().filter(r -> r.puzzle(puzzleId).isPresent()).findFirst();
    }
}
