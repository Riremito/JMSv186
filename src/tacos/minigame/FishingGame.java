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
import odin.client.inventory.MapleInventoryType;
import odin.server.MapleInventoryManipulator;
import odin.server.Randomizer;
import tacos.client.TacosCharacter;
import tacos.config.Config;
import tacos.config.Region;
import tacos.packet.response.ResCUser;
import tacos.packet.response.ResCWvsContext;
import tacos.shared.TacosSharedExpTable;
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

    public static final int FISHING_CHAIR = 3011000;
    public static final int FISHING_ROD_1 = 5340000;
    public static final int FISHING_ROD_2 = 5340001;

    public static int getInterval(TacosCharacter chr) {
        if (chr.haveItem(FISHING_ROD_1)) {
            return 30000;
        }
        if (chr.haveItem(FISHING_ROD_2)) {
            return 10000;
        }
        return 0;
    }

    public static boolean hit(TacosCharacter chr) {
        int bait_level = 0;
        // 高級餌を消費
        if (bait_level < 2 && chr.haveItem(2300001, 1, false, true)) {
            bait_level = 2;
            MapleInventoryManipulator.removeById(chr, MapleInventoryType.USE, 2300001, 1, false, false);
        }
        // 餌を消費
        if (bait_level < 2 && chr.haveItem(2300000, 1, false, true)) {
            bait_level = 1;
            MapleInventoryManipulator.removeById(chr, MapleInventoryType.USE, 2300000, 1, false, false);
        }
        // 釣り終了
        if (bait_level <= 0) {
            return false;
        }
        FishingReward reward = FishingGame.getReward();
        if (reward == null) {
            return false;
        }
        int reward_item_id = reward.getItem_id();
        switch (reward_item_id) {
            case 0 -> // Meso
            {
                int caught_meso = Randomizer.rand(bait_level * 10000, bait_level * 100000);
                chr.gainMeso(caught_meso, true);
                chr.SendPacket(ResCWvsContext.Fishing_BoardUpdate((byte) 1, caught_meso));
            }
            case 1 -> // EXP
            {
                int required_exp = TacosSharedExpTable.getExpNeededForLevel(chr.getLevel());
                int caught_exp = Randomizer.rand(required_exp / ((3 - bait_level) * 100), required_exp / ((3 - bait_level) * 10));
                if (caught_exp == 0) {
                    caught_exp += 1;
                }
                chr.gainExp(caught_exp, true, false, true);
                chr.SendPacket(ResCWvsContext.Fishing_BoardUpdate((byte) 2, caught_exp));
            }
            default -> {
                if (!WzDataStorage.ITEM.check(reward_item_id)) {
                    chr.DebugMsg("Fishing : invalid reward, " + reward);
                    return false;
                }
                MapleInventoryManipulator.addById(chr, reward_item_id, (short) 1);
                chr.SendPacket(ResCWvsContext.Fishing_BoardUpdate((byte) 0, reward_item_id));
            }

        }

        chr.getMap().splitSendPacket(chr, ResCUser.Fishing_Caught(chr));
        return true;
    }
}
