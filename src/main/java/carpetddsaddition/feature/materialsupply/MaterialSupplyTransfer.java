/*
 * This file is part of the Carpet DDS Addition project, licensed under the
 * GNU Lesser General Public License v3.0
 * Copyright (C) 2026 DDS and contributors
 */
package carpetddsaddition.feature.materialsupply;

/**
 * Single-source transfer arithmetic. No world access, inventory mutation or packet authority.
 * 单来源物品数量规划，拒绝异常数量；不接触世界、网络或实际库存。
 */
public final class MaterialSupplyTransfer {
    public static final int MAX_TRANSFER=64;
    private MaterialSupplyTransfer(){}

    public static final class Plan {
        public final int sourceBefore,targetBefore,sourceAfter,targetAfter,moved;
        private Plan(int sourceBefore,int targetBefore,int moved){
            this.sourceBefore=sourceBefore;this.targetBefore=targetBefore;this.moved=moved;
            sourceAfter=sourceBefore-moved;targetAfter=targetBefore+moved;
        }
    }

    /**
     * A request can draw from one valid source stack only, and may partially fill its target.
     * 每次只从一个有效来源堆转移；容量不足时允许部分填充，禁止越界数量。
     */
    public static Plan plan(int sourceCount,int targetCount,int maxStackSize,int requested){
        if(maxStackSize<=0||maxStackSize>MAX_TRANSFER
                ||sourceCount<=0||sourceCount>maxStackSize
                ||targetCount<0||targetCount>=maxStackSize
                ||requested<=0||requested>MAX_TRANSFER)return null;
        int moved=Math.min(requested,Math.min(sourceCount,maxStackSize-targetCount));
        return moved<=0?null:new Plan(sourceCount,targetCount,moved);
    }
}
