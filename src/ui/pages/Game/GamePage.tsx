import React, { useEffect, useRef, useState } from 'react';
import './GamePage.scss';
import { useZuulGame } from '../../hooks/useZuulGame';
import { Avatar } from 'antd';

const directionMap: Record<string, string> = {
  north: '北',
  south: '南',
  east: '东',
  west: '西',
};

const ROOM_WIDTH = 500;
const ROOM_HEIGHT = 300;
const PLAYER_SIZE = 40;
const MOVE_STEP = 20;

const GamePage: React.FC = () => {
  const { room, move, message, exits, roomItems, bagItems, bagWeight, bagMax, pickItem, dropItem, useItem } = useZuulGame();
  // 任务坐标（以房间为单位，左上角为0,0）
  const [pos, setPos] = useState({ x: ROOM_WIDTH / 2 - PLAYER_SIZE / 2, y: ROOM_HEIGHT / 2 - PLAYER_SIZE / 2 });
  const [roomKey, setRoomKey] = useState(room.name); // 用于重置位置
  const containerRef = useRef<HTMLDivElement>(null);

  // 房间切换时重置人物位置
  useEffect(() => {
    setPos({ x: ROOM_WIDTH / 2 - PLAYER_SIZE / 2, y: ROOM_HEIGHT / 2 - PLAYER_SIZE / 2 });
    setRoomKey(room.name);
  }, [room.name]);

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (!['w', 'a', 's', 'd'].includes(e.key)) return;
      setPos((prev) => {
        const { x, y } = prev;
        let nextX = x, nextY = y;
        if (e.key === 'w') nextY -= MOVE_STEP;
        if (e.key === 's') nextY += MOVE_STEP;
        if (e.key === 'a') nextX -= MOVE_STEP;
        if (e.key === 'd') nextX += MOVE_STEP;
        // 检查是否到达边缘
        if (nextX < 0 && exits.includes('west')) {
          move('west');
          return { x: ROOM_WIDTH - PLAYER_SIZE, y };
        }
        if (nextX > ROOM_WIDTH - PLAYER_SIZE && exits.includes('east')) {
          move('east');
          return { x: 0, y };
        }
        if (nextY < 0 && exits.includes('north')) {
          move('north');
          return { x, y: ROOM_HEIGHT - PLAYER_SIZE };
        }
        if (nextY > ROOM_HEIGHT - PLAYER_SIZE && exits.includes('south')) {
          move('south');
          return { x, y: 0 };
        }
        // 边界限制
        nextX = Math.max(0, Math.min(ROOM_WIDTH - PLAYER_SIZE, nextX));
        nextY = Math.max(0, Math.min(ROOM_HEIGHT - PLAYER_SIZE, nextY));
        return { x: nextX, y: nextY };
      });
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [exits, move, roomKey]);

  // 存档和读档
  const handleSave = async () => {
    // @ts-expect-error electron preload API for showSaveDialog
    const { filePath, canceled } = await window.electron.showSaveDialog({
      title: '保存游戏进度',
      defaultPath: 'zuul_save.json',
      filters: [{ name: 'JSON', extensions: ['json'] }],
    });
    if (canceled || !filePath) return;
    const saveData = JSON.stringify({ room: room.name, pos });
    // @ts-expect-error electron preload API for saveGame
    const result = await window.electron.saveGame(saveData, filePath);
    if (result.success) {
      alert('存档成功！');
    } else {
      alert('存档失败：' + result.error);
    }
  };
  const handleLoad = async () => {
    // @ts-expect-error electron preload API for showOpenDialog
    const { filePaths, canceled } = await window.electron.showOpenDialog({
      title: '读取游戏进度',
      filters: [{ name: 'JSON', extensions: ['json'] }],
      properties: ['openFile'],
    });
    if (canceled || !filePaths || !filePaths[0]) return;
    // @ts-expect-error electron preload API for loadGame
    const result = await window.electron.loadGame(filePaths[0]);
    if (result.success) {
      try {
        const data = JSON.parse(result.data);
        if (data.room && data.pos) {
          // 这里只能重置位置，房间切换需触发move
          if (data.room !== room.name) {
            // 简单实现：循环move直到到达目标房间
            let found = false;
            for (const dir of exits) {
              if (room.getExit(dir)?.name === data.room) {
                move(dir);
                found = true;
                break;
              }
            }
            if (!found) alert('无法跳转到存档房间！');
          }
          setPos(data.pos);
        }
      } catch {
        alert('存档文件格式错误');
      }
    } else {
      alert('读取失败：' + result.error);
    }
  };

  return (
    <div className="GamePage">
      <h2>冒险游戏</h2>
      <div style={{marginBottom: 12}}>
        <button onClick={handleSave} style={{marginRight: 8}}>保存进度</button>
        <button onClick={handleLoad}>读取进度</button>
      </div>
      <div className="room-info">
        <div className="room-name">当前位置：{room.name}</div>
        <div className="room-desc">{room.description}</div>
      </div>
      <div className="room-items" style={{margin: '16px 0'}}>
        <div style={{fontWeight: 'bold'}}>房间里的物品：</div>
        {roomItems.length === 0 ? <div>无</div> : (
          <ul>
            {roomItems.map(item => (
              <li key={item.name}>
                {item.name}（{item.description}，重量{item.weight}）
                <button style={{marginLeft: 8}} onClick={() => pickItem(item.name)}>捡起</button>
              </li>
            ))}
          </ul>
        )}
      </div>
      <div className="bag-items" style={{margin: '16px 0'}}>
        <div style={{fontWeight: 'bold'}}>背包（{bagWeight}/{bagMax}）</div>
        {bagItems.length === 0 ? <div>无</div> : (
          <ul>
            {bagItems.map(item => (
              <li key={item.name}>
                {item.name}（{item.description}，重量{item.weight}）
                <button style={{marginLeft: 8}} onClick={() => useItem(item.name)}>使用</button>
                <button style={{marginLeft: 8}} onClick={() => dropItem(item.name)}>丢弃</button>
              </li>
            ))}
          </ul>
        )}
      </div>
      <div
        className="room-canvas"
        ref={containerRef}
        style={{ width: ROOM_WIDTH, height: ROOM_HEIGHT, position: 'relative', background: '#e3eafc', borderRadius: 12, margin: '0 auto', boxShadow: '0 2px 12px #b0b8d1' }}
      >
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
          src='/player_0.png'
          shape='square'
        >
        </Avatar>
      </div>
      <div className="exits">
        <span>可前往方向：</span>
        {exits.map((dir) => (
          <button key={dir} onClick={() => move(dir)} className="exit-btn">
            {directionMap[dir] || dir}
          </button>
        ))}
      </div>
      {message && <div className="game-message">{message}</div>}
      <div style={{marginTop: 16, color: '#888'}}>使用 W A S D 键控制人物移动，移动到边缘可切换房间</div>
    </div>
  );
};

export default GamePage;
