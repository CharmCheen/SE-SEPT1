import React from "react";
import { Avatar } from "antd";
import head from '@/ui/assets/textures/character_head.png';
import key from '@/ui/assets/items/key.png';

interface Game2DProps {
  roomItems: Array<{ name: string; description: string; weight: number; }>;
  itemPositions: { [name: string]: { x: number, y: number } };
  pos: {x: number, y: number};
  PLAYER_SIZE: number;
}

const Game2D: React.FC<Game2DProps> = ({ roomItems, itemPositions, pos, PLAYER_SIZE }) => {
    
  return (
    <>
      {/* 渲染物品 */}
      {roomItems.map(item => {
        const p = itemPositions[item.name];
        if (!p) return null;
        return (
        <img
            key={item.name}
            src={key}
            alt={item.name}
            title={item.name}
            style={{
            position: 'absolute',
            left: p.x,
            top: p.y,
            width: 40,
            height: 40,
            zIndex: 1,
            pointerEvents: 'none',
            filter: 'drop-shadow(0 2px 6px #90caf9)'
            }}
        />
        );
      })}
    <Avatar
        className="player-avatar"
        style={{
        position: 'absolute',
        left: pos.x,
        top: pos.y,
        width: PLAYER_SIZE,
        height: PLAYER_SIZE,
        padding: -1,
        background: 'none',
        border: 'none',
        boxShadow: '0 2px 8px #90caf9',
        transition: 'left 0.08s, top 0.08s',
        zIndex: 2,
        }}
        src={head}
        shape='square'
    >
    </Avatar>
    </>
  )
}

export default Game2D;