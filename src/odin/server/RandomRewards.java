package odin.server;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import odin.constants.GameConstants;

public class RandomRewards {

    private final static RandomRewards instance = new RandomRewards();
    private List<Integer> compiledFishing = null;

    public static RandomRewards getInstance() {
        return instance;
    }

    private RandomRewards() {
        // Fishing Rewards
        List<Integer> returnArray = new ArrayList<>();
        processRewards(returnArray, GameConstants.fishingReward);
        compiledFishing = returnArray;
    }

    private void processRewards(List<Integer> returnArray, int[] list) {
        int lastitem = 0;
        for (int i = 0; i < list.length; i++) {
            if (i % 2 == 0) { // Even
                lastitem = list[i];
            } else { // Odd
                for (int j = 0; j < list[i]; j++) {
                    returnArray.add(lastitem);
                }
            }
        }
        Collections.shuffle(returnArray);
    }

    public int getFishingReward() {
        return compiledFishing.get(Randomizer.nextInt(compiledFishing.size()));
    }
}
