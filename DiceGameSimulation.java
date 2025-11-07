package DiceGameSimulation0388;
import java.util.*;


public class DiceGameSimulation {

    public static void main(String[] args) {
        int numberOfDice = 5;
        int numberOfSimulations = 10_000;

        DiceGame game = new DiceGame(numberOfDice);
        GameSimulator simulator = new GameSimulator(game, numberOfSimulations);

        simulator.run();
        simulator.printResults();
    }
}


class DiceGame {
    private final int initialDiceCount;
    private final Random random = new Random();

    public DiceGame(int diceCount) {
        this.initialDiceCount = diceCount;
    }

  
    public int play() {
        int totalScore = 0;
        int remainingDice = initialDiceCount;

        while (remainingDice > 0) {
            List<Integer> dice = rollDice(remainingDice);

            if (dice.contains(3)) {
                dice.removeIf(d -> d == 3); 
                remainingDice = dice.size(); 
            } else {
                int min = Collections.min(dice);
                totalScore += min;
                dice.remove((Integer) min);
                remainingDice = dice.size();
            }
        }

        return totalScore;
    }

    private List<Integer> rollDice(int numDice) {
        List<Integer> dice = new ArrayList<>();
        for (int i = 0; i < numDice; i++) {
            dice.add(random.nextInt(6) + 1);
        }
        return dice;
    }
}

class GameSimulator {
    private final DiceGame game;
    private final int numSimulations;
    private final Map<Integer, Integer> scoreFrequency = new TreeMap<>();
    private long totalTimeMs;

    public GameSimulator(DiceGame game, int numSimulations) {
        this.game = game;
        this.numSimulations = numSimulations;
    }
    public void run() {
        long start = System.currentTimeMillis();

        for (int i = 0; i < numSimulations; i++) {
            int score = game.play();
            scoreFrequency.put(score, scoreFrequency.getOrDefault(score, 0) + 1);
        }

        long end = System.currentTimeMillis();
        totalTimeMs = end - start;
    }
    public void printResults() {
        System.out.printf("Number of simulations was %d using %d dice.%n",
                numSimulations, gameDiceCount());

        for (Map.Entry<Integer, Integer> entry : scoreFrequency.entrySet()) {
            double percentage = (entry.getValue() * 100.0) / numSimulations;
            System.out.printf("Total %d occurs %.2f%% occurred %d times.%n",
                    entry.getKey(), percentage, entry.getValue());
        }

        System.out.printf("Total simulation took %.2f seconds.%n", totalTimeMs / 1000.0);
    }

    private int gameDiceCount() {
        try {
            var field = DiceGame.class.getDeclaredField("initialDiceCount");
            field.setAccessible(true);
            return (int) field.get(game);
        } catch (Exception e) {
            return -1;
        }
    }
}
