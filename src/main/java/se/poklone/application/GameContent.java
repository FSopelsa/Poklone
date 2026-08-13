package se.poklone.application;

import se.poklone.domain.Battle;
import se.poklone.domain.Creature;
import se.poklone.domain.ElementType;
import se.poklone.domain.Move;
import se.poklone.domain.Position;
import se.poklone.domain.Stats;
import se.poklone.domain.Trainer;
import se.poklone.domain.WorldMap;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public final class GameContent {

    public static final String SINGULARITY_NAME = "Singularity";

    private GameContent() {
    }

    public static Battle createBattle(RandomGenerator random) {
        return createBattle(createPlayer(), random);
    }

    public static Battle createBattle(Trainer player, RandomGenerator random) {
        return new Battle(
                Objects.requireNonNull(player, "Player must not be null"),
                createOpponent(),
                Objects.requireNonNull(random, "Random generator must not be null")
        );
    }

    public static Trainer createPlayer() {
        Creature mossling = new Creature(
                "Mossling",
                ElementType.GRASS,
                48,
                new Stats(12, 10, 14),
                List.of(
                        new Move("Nudge", ElementType.NORMAL, 7),
                        new Move("Vine Snap", ElementType.GRASS, 11),
                        new Move("Leaf Burst", ElementType.GRASS, 15)
                )
        );
        Creature embercub = new Creature(
                "Embercub",
                ElementType.FIRE,
                44,
                new Stats(14, 9, 12),
                List.of(
                        new Move("Nudge", ElementType.NORMAL, 7),
                        new Move("Coal Spark", ElementType.FIRE, 11),
                        new Move("Flame Pounce", ElementType.FIRE, 15)
                )
        );
        return new Trainer("You", List.of(mossling, embercub));
    }

    public static Trainer createOpponent() {
        Creature singularity = new Creature(
                SINGULARITY_NAME,
                ElementType.NORMAL,
                50,
                new Stats(11, 10, 9),
                List.of(
                        new Move("Gravity Tap", ElementType.NORMAL, 7),
                        new Move("Event Horizon", ElementType.NORMAL, 10)
                )
        );
        return new Trainer("Wandering Singularity", singularity);
    }

    public static WorldMap createPracticeRoom() {
        return new WorldMap(List.of(
                "#############",
                "#...........#",
                "#.###.###...#",
                "#.....#.....#",
                "#.###.#.###.#",
                "#.....#...E.#",
                "#.#####.....#",
                "#...........#",
                "#############"
        ));
    }

    public static Position practiceRoomStart() {
        return new Position(1, 1);
    }
}
