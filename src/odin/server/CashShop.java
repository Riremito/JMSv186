/*
This file is part of the ZeroFusion MapleStory Server
Copyright (C) 2008 Patrick Huy <patrick.huy@frz.cc> 
Matthias Butz <matze@odinms.de>
Jan Christian Meyer <vimes@odinms.de>
ZeroFusion organized by "RMZero213" <RMZero213@hotmail.com>

This program is free software: you can redistribute it and/or modify
it under the terms of the GNU Affero General Public License version 3
as published by the Free Software Foundation. You may not use, modify
or distribute this program under any other version of the
GNU Affero General Public License.

This program is distributed in the hope that it will be useful,
but WITHOUT ANY WARRANTY; without even the implied warranty of
MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
GNU Affero General Public License for more details.

You should have received a copy of the GNU Affero General Public License
along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */
package odin.server;

import odin.client.inventory.Equip;
import tacos.server.map.object.TacosPet;
import java.util.ArrayList;
import java.util.List;
import odin.client.inventory.Item;
import odin.constants.GameConstants;
import odin.client.inventory.ItemLoader;
import odin.client.inventory.MapleRing;
import odin.client.inventory.MapleInventoryType;
import java.util.AbstractMap.SimpleImmutableEntry;
import tacos.server.TacosWorld;
import tacos.wz.EtcWz.CashItemInfo;

public class CashShop {

    private int accountId;
    private int characterId;
    private ItemLoader factory;
    private List<Item> inventory = new ArrayList<>();
    private List<Integer> uniqueids = new ArrayList<>();

    public CashShop(int accountId, int characterId, int jobType) {
        this.accountId = accountId;
        this.characterId = characterId;

        if (jobType / 1000 == 1) {
            factory = ItemLoader.CASHSHOP_CYGNUS;
        } else if ((jobType / 100 == 21 || jobType / 100 == 20) && jobType != 2001) {
            factory = ItemLoader.CASHSHOP_ARAN;
        } else if (jobType == 2001 || jobType / 100 == 22) {
            factory = ItemLoader.CASHSHOP_EVAN;
        } else if (jobType >= 3000) {
            factory = ItemLoader.CASHSHOP_RESIST;
        } else if (jobType / 10 == 43) {
            factory = ItemLoader.CASHSHOP_DB;
        } else {
            factory = ItemLoader.CASHSHOP_EXPLORER;
        }

        for (SimpleImmutableEntry<Item, MapleInventoryType> item : factory.loadItems(false, accountId).values()) {
            inventory.add(item.getKey());
        }
    }

    public int getItemsSize() {
        return inventory.size();
    }

    public List<Item> getInventory() {
        return inventory;
    }

    public Item findByCashId(long cashId) {
        for (Item item : inventory) {
            if (item.getUniqueId() == cashId) {
                return item;
            }
        }

        return null;
    }

    public Item findItem(int item_id) {
        for (Item item : inventory) {
            if (item.getItemId() == item_id) {
                return item;
            }
        }
        return null;
    }

    public Item toItem(CashItemInfo cItem) {
        return toItem(cItem, MapleInventoryManipulator.getUniqueId(cItem.getItemId(), null), "");
    }

    public Item toItem(CashItemInfo cItem, int uniqueid, String gift) {
        if (uniqueid <= 0) {
            uniqueid = TacosWorld.getNextItemUniqueId();
        }
        long period = cItem.getPeriod();
        if (period <= 0 || GameConstants.isPet(cItem.getItemId())) {
            period = 45;
        }
        Item ret = null;
        if (GameConstants.getInventoryType(cItem.getItemId()) == MapleInventoryType.EQUIP) {
            Equip eq = MapleItemInformationProvider.getInstance().getDefaultEquipById(cItem.getItemId());
            eq.setUniqueId(uniqueid);
            eq.setExpiration(System.currentTimeMillis() + period * 24 * 60 * 60 * 1000);
            eq.setGiftFrom(gift);
            if (GameConstants.isEffectRing(cItem.getItemId()) && uniqueid > 0) {
                MapleRing ring = MapleRing.loadFromDb(uniqueid);
                if (ring != null) {
                    eq.setRing(ring);
                }
            }
            ret = eq;
        } else {
            Item item = new Item(cItem.getItemId(), (byte) 0, (short) cItem.getCount(), (byte) 0, uniqueid);
            item.setExpiration(System.currentTimeMillis() + period * 24 * 60 * 60 * 1000);
            item.setGiftFrom(gift);
            if (GameConstants.isPet(cItem.getItemId())) {
                TacosPet pet = TacosPet.createPet(cItem.getItemId(), uniqueid);
                if (pet != null) {
                    item.setPet(pet);
                }
            }
            ret = item;
        }
        return ret;
    }

    public void addToInventory(Item item) {
        inventory.add(item);
    }

    public void removeFromInventory(Item item) {
        inventory.remove(item);
    }

    public boolean canSendNote(int uniqueid) {
        return uniqueids.contains(uniqueid);
    }

    public void sendedNote(int uniqueid) {
        for (int i = 0; i < uniqueids.size(); i++) {
            if (uniqueids.get(i) == uniqueid) {
                uniqueids.remove(i);
            }
        }
    }

    public boolean save() {
        List<SimpleImmutableEntry<Item, MapleInventoryType>> itemsWithType = new ArrayList<>();

        for (Item item : inventory) {
            itemsWithType.add(new SimpleImmutableEntry<>(item, GameConstants.getInventoryType(item.getItemId())));
        }

        return factory.saveItems(itemsWithType, accountId);
    }
}
