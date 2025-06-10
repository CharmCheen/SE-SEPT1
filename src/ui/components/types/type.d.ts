import * as THREE from 'three';
import React from 'react';

// 全局缓存 - 存储洞穴装饰物，确保每次进入同一洞穴时装饰物保持一致
  interface CaveDecorations {
    stalagmites: React.ReactNode[];
    mushrooms: React.ReactNode[];
  }

  interface Game25DProps {
    width: number;
    height: number;
    playerPosition: { x: number, y: number };
    worldItems: Array<{ id: string; name: string; position: { x: number, y: number }; type?: string; imagePath?: string }>;
  }
  
  interface CaveData {
    id: string;
    entrancePosition: [number, number, number]; // Surface entrance position
    exitPosition: [number, number, number]; // Position inside cave where exit appears
    size: number; // Cave size multiplier
    caveItems?: Array<{ id: string; name: string; position: [number, number, number]; type?: string; imagePath?: string }>;
  }
  
  // 物品属性接口
  interface ItemAttributes {
    id: string;
    name: string;
    description: string;
    type: string;
    effects: {
      health?: number;      // 生命值影响
      attack?: number;      // 攻击力影响
      defense?: number;     // 防御力影响
      speed?: number;       // 速度影响
      special?: string;     // 特殊效果描述
    };
    rarity: 'common' | 'uncommon' | 'rare' | 'epic' | 'legendary';
    stackable: boolean;     // 是否可堆叠
    maxStack: number;       // 最大堆叠数量
    imagePath: string;      // 图片路径
    model?: string;         // 3D模型路径（可选）
  }
  
  // 玩家库存接口
  interface InventoryItem {
    itemId: string;
    quantity: number;
  }
  
  // 玩家状态接口
  interface PlayerStats {
    health: number;
    maxHealth: number;
    attack: number;
    defense: number;
    speed: number;
  }
  
  // 游戏状态上下文接口
  interface GameContextType {
    playerPosition: THREE.Vector3;
    caveData: CaveData[];
    caveDecorations: Map<string, CaveDecorations>;
    inventory: InventoryItem[];
    playerStats: PlayerStats;
    addToInventory: (itemId: string) => boolean;
    removeFromInventory: (itemId: string, quantity?: number) => boolean;
    showItemPickupMessage: (itemName: string) => void;
  }

  export { GameContextType, Game25DProps, CaveData, ItemAttributes, InventoryItem, PlayerStats, CaveDecorations, caveDecorationsCache };