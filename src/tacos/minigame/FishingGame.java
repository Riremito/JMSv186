/*
 * Copyright (C) 2026 Riremito
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 *
 */
package tacos.minigame;

import java.util.ArrayList;
import lombok.Getter;
import odin.server.Randomizer;
import tacos.config.Config;
import tacos.config.Region;
import tacos.wz.WzDataStorage;

/**
 *
 * @author Riremito
 */
public class FishingGame {

    @Getter
    public static class FishingReward {

        private int item_id;
        private int item_quantity = 1;

        private FishingReward(int item_id) {
            this.item_id = item_id;
        }
    }

    private static ArrayList<FishingReward> FISHING_REWARDS = null;

    public static FishingReward getReward() {
        if (FISHING_REWARDS == null) {
            FISHING_REWARDS = new ArrayList<>();
            if (Config.GreaterOrEqual(Region.JMS, 186)) {
                FISHING_REWARDS.add(new FishingReward(4000517));
                FISHING_REWARDS.add(new FishingReward(4000518));
            }
            FISHING_REWARDS.add(new FishingReward(4031627));
            FISHING_REWARDS.add(new FishingReward(4031628));
            FISHING_REWARDS.add(new FishingReward(4031629));
            FISHING_REWARDS.add(new FishingReward(4031630));
            FISHING_REWARDS.add(new FishingReward(4031631));
            FISHING_REWARDS.add(new FishingReward(4031632));
            FISHING_REWARDS.add(new FishingReward(4031633));
            FISHING_REWARDS.add(new FishingReward(4031634));
            FISHING_REWARDS.add(new FishingReward(4031635));
            FISHING_REWARDS.add(new FishingReward(4031636));
            FISHING_REWARDS.add(new FishingReward(4031638));
            FISHING_REWARDS.add(new FishingReward(4031639));
            FISHING_REWARDS.add(new FishingReward(4031640));
            FISHING_REWARDS.add(new FishingReward(4031641));
            FISHING_REWARDS.add(new FishingReward(4031642));
            FISHING_REWARDS.add(new FishingReward(4031643));
            FISHING_REWARDS.add(new FishingReward(4031644));
            FISHING_REWARDS.add(new FishingReward(4031645));
            FISHING_REWARDS.add(new FishingReward(4031646));
            FISHING_REWARDS.add(new FishingReward(4031647));
        }
        FishingReward reward = FISHING_REWARDS.get(Randomizer.nextInt(FISHING_REWARDS.size()));
        if (!WzDataStorage.ITEM.check(reward.item_id)) {
            return null;
        }
        return reward;
    }
}
