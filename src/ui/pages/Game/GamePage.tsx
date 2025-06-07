import React, { useEffect, useRef, useState } from 'react';
import './GamePage.scss';
import { useZuulGame } from '../../hooks/useZuulGame';
import { Modal, Switch } from 'antd';
import Room3D from '../../components/Game3D';
import Game25D from '../../components/Game25D';
import Game2D from '../../components/Game2D';

const directionMap: Record<string, string> = {
  north: '北',
  south: '南',
  east: '东',
  west: '西',
};

// 游戏关键尺寸参数
const PLAYER_SIZE = 40;
const MOVE_STEP = 20;
const MAP_SIZE = 8; // 地图大小 8x8

const GamePage: React.FC = () => {
  const { room, move, message, exits, roomItems, bagItems, bagWeight, bagMax, pickItem, dropItem, useItem } = useZuulGame();
  const [pos, setPos] = useState({ x: window.innerWidth / 2 - PLAYER_SIZE / 2, y: window.innerHeight / 2 - PLAYER_SIZE / 2 });
  const [roomKey, setRoomKey] = useState(room.name); // 用于重置位置
  const containerRef = useRef<HTMLDivElement>(null);
  const [itemPositions, setItemPositions] = useState<{ [name: string]: { x: number, y: number } }>({});
  const [showItem, setShowItem] = useState<{ name: string, description: string } | null>(null);
  const [is3DMode, setIs3DMode] = useState(true); // State to toggle between 2D and 3D mode
  const [use25DMode, setUse25DMode] = useState(true); // State to toggle between 3D and 2.5D mode
  
  // ESC菜单相关状态
  const [showEscMenu, setShowEscMenu] = useState(false);
  
  // 地图相关状态
  const [visitedRooms, setVisitedRooms] = useState<Map<string, {x: number, y: number}>>(
    new Map([[room.name, {x: Math.floor(MAP_SIZE/2), y: Math.floor(MAP_SIZE/2)}]])
  );
  const [currentMapPos, setCurrentMapPos] = useState({x: Math.floor(MAP_SIZE/2), y: Math.floor(MAP_SIZE/2)});

  // 获取当前容器尺寸
  const [containerSize, setContainerSize] = useState({ width: window.innerWidth, height: window.innerHeight });
  
  // 监听容器尺寸变化
  useEffect(() => {
    const updateSize = () => {
      if (containerRef.current) {
        setContainerSize({
          width: containerRef.current.clientWidth,
          height: containerRef.current.clientHeight
        });
      }
    };
    
    window.addEventListener('resize', updateSize);
    updateSize();
    
    return () => window.removeEventListener('resize', updateSize);
  }, []);

  // ESC键监听
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        setShowEscMenu(prev => !prev);
      }
    };
    
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, []);

  // 房间切换时重置人物位置并更新地图
  useEffect(() => {
    // 居中玩家
    if (containerRef.current) {
      setPos({
        x: containerRef.current.clientWidth / 2 - PLAYER_SIZE / 2,
        y: containerRef.current.clientHeight / 2 - PLAYER_SIZE / 2
      });
    }
    
    setRoomKey(room.name);
    
    // 更新地图
    if (!visitedRooms.has(room.name)) {
      // 根据移动方向计算新房间在地图上的位置
      const lastMove = localStorage.getItem('lastMove');
      if (lastMove) {
        const currentPos = currentMapPos;
        let newPos = {...currentPos};
        
        if (lastMove === 'north') newPos = {x: currentPos.x, y: currentPos.y - 1};
        if (lastMove === 'south') newPos = {x: currentPos.x, y: currentPos.y + 1};
        if (lastMove === 'west') newPos = {x: currentPos.x - 1, y: currentPos.y};
        if (lastMove === 'east') newPos = {x: currentPos.x + 1, y: currentPos.y};
        
        setCurrentMapPos(newPos);
        setVisitedRooms(prev => new Map(prev).set(room.name, newPos));
      }
    } else {
      // 如果已经访问过这个房间，更新当前地图位置
      const pos = visitedRooms.get(room.name);
      if (pos) {
        setCurrentMapPos(pos);
      }
    }
  }, [room.name]);

  // 房间切换时分配物品坐标（随机分布）
  useEffect(() => {
    const positions: { [name: string]: { x: number, y: number } } = {};
    const used: { x: number, y: number }[] = [];
    const margin = 30;
    const size = 40;
    const roomWidth = containerSize.width;
    const roomHeight = containerSize.height;
    
    function isOverlap(x: number, y: number) {
      return used.some(p => Math.abs(p.x - x) < size && Math.abs(p.y - y) < size);
    }
    
    roomItems.forEach((item) => {
      let x, y, tries = 0;
      do {
        x = margin + Math.random() * (roomWidth - 2 * margin - size);
        y = margin + Math.random() * (roomHeight - 2 * margin - size);
        tries++;
      } while (isOverlap(x, y) && tries < 50);
      positions[item.name] = { x, y };
      used.push({ x, y });
    });
    setItemPositions(positions);
  }, [roomKey, roomItems, containerSize]);

  // 玩家移动后检测碰撞
  useEffect(() => {
    for (const item of roomItems) {
      const posItem = itemPositions[item.name];
      if (!posItem) continue;
      const dx = pos.x + PLAYER_SIZE / 2 - (posItem.x + 20);
      const dy = pos.y + PLAYER_SIZE / 2 - (posItem.y + 20);
      if (Math.abs(dx) < 30 && Math.abs(dy) < 30) {
        // 自动捡起
        pickItem(item.name);
        setShowItem({ name: item.name, description: item.description });
        break;
      }
    }
    // eslint-disable-next-line
  }, [pos, roomKey, itemPositions, roomItems]);

  // 按键控制移动
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      // 如果ESC菜单打开，不处理移动
      if (showEscMenu) return;
      
      // 如果是2.5D模式，移动由Game25D组件处理
      if (is3DMode && use25DMode) return;
      
      if (!['w', 'a', 's', 'd'].includes(e.key)) return;
      setPos((prev) => {
        const { x, y } = prev;
        let nextX = x, nextY = y;
        if (e.key === 'w') nextY -= MOVE_STEP;
        if (e.key === 's') nextY += MOVE_STEP;
        if (e.key === 'a') nextX -= MOVE_STEP;
        if (e.key === 'd') nextX += MOVE_STEP;
        
        const roomWidth = containerSize.width;
        const roomHeight = containerSize.height;
        
        // 检查是否到达边缘
        if (nextX < 0 && exits.includes('west')) {
          localStorage.setItem('lastMove', 'west');
          move('west');
          return { x: roomWidth - PLAYER_SIZE, y };
        }
        if (nextX > roomWidth - PLAYER_SIZE && exits.includes('east')) {
          localStorage.setItem('lastMove', 'east');
          move('east');
          return { x: 0, y };
        }
        if (nextY < 0 && exits.includes('north')) {
          localStorage.setItem('lastMove', 'north');
          move('north');
          return { x: nextX, y: roomHeight - PLAYER_SIZE };
        }
        if (nextY > roomHeight - PLAYER_SIZE && exits.includes('south')) {
          localStorage.setItem('lastMove', 'south');
          move('south');
          return { x: nextX, y: 0 };
        }
        // 边界限制
        nextX = Math.max(0, Math.min(roomWidth - PLAYER_SIZE, nextX));
        nextY = Math.max(0, Math.min(roomHeight - PLAYER_SIZE, nextY));
        return { x: nextX, y: nextY };
      });
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [exits, move, containerSize, showEscMenu, is3DMode, use25DMode]);

  // 存档和读档
  const handleSave = async () => {
    // 关闭ESC菜单
    setShowEscMenu(false);
    
    // @ts-expect-error electron preload API for showSaveDialog
    const { filePath, canceled } = await window.electron.showSaveDialog({
      title: '保存游戏进度',
      defaultPath: 'zuul_save.json',
      filters: [{ name: 'JSON', extensions: ['json'] }],
    });
    if (canceled || !filePath) return;
    const saveData = JSON.stringify({ 
      room: room.name, 
      pos,
      visitedRooms: Array.from(visitedRooms.entries()),
      currentMapPos
    });
    // @ts-expect-error electron preload API for saveGame
    const result = await window.electron.saveGame(saveData, filePath);
    if (result.success) {
      alert('存档成功！');
    } else {
      alert('存档失败：' + result.error);
    }
  };
  
  const handleLoad = async () => {
    // 关闭ESC菜单
    setShowEscMenu(false);
    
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
          
          // 恢复地图数据
          if (data.visitedRooms) {
            const loadedRooms = new Map<string, {x: number, y: number}>(data.visitedRooms);
            setVisitedRooms(loadedRooms);
          }
          if (data.currentMapPos) {
            setCurrentMapPos(data.currentMapPos);
          }
        }
      } catch {
        alert('存档文件格式错误');
      }
    } else {
      alert('读取失败：' + result.error);
    }
  };

  // 渲染地图的函数
  const renderMinimap = () => {
    const mapCells = [];
    for (let y = 0; y < MAP_SIZE; y++) {
      for (let x = 0; x < MAP_SIZE; x++) {
        let isRoom = false;
        let isCurrent = false;
        
        // 检查当前位置
        if (x === currentMapPos.x && y === currentMapPos.y) {
          isRoom = true;
          isCurrent = true;
        } else {
          // 检查是否为其他已访问房间
          for (const [roomName, pos] of visitedRooms.entries()) {
            if (roomName !== room.name && pos.x === x && pos.y === y) {
              isRoom = true;
              break;
            }
          }
        }
        
        const cellClass = isCurrent ? 'map-cell current' : 
                        isRoom ? 'map-cell visited' : 'map-cell';
        
        mapCells.push(
          <div key={`${x}-${y}`} className={cellClass}>
            {isCurrent && (
              <div className="minimap-player">
                <img src="/player_0.png" alt="Player" className="minimap-player-avatar" />
              </div>
            )}
          </div>
        );
      }
    }
    return mapCells;
  };

  // ESC菜单渲染函数
  const renderEscMenu = () => {
    if (!showEscMenu) return null;
    
    return (
      <div className="esc-menu">
        <div className="esc-menu-content">
          <h2>游戏菜单</h2>
          <div className="menu-options">
            <button className="menu-btn" onClick={handleSave}>保存游戏</button>
            <button className="menu-btn" onClick={handleLoad}>读取游戏</button>
            <div className="menu-option">
              <span>游戏视图：</span>
              <div className="view-toggle">
                <span>2D</span>
                <Switch checked={is3DMode} onChange={setIs3DMode} />
                <span>3D</span>
              </div>
            </div>
            {is3DMode && (
              <div className="menu-option">
                <span>3D风格：</span>
                <div className="view-toggle">
                  <span>传统3D</span>
                  <Switch checked={use25DMode} onChange={setUse25DMode} />
                  <span>2.5D</span>
                </div>
              </div>
            )}
            <button className="menu-btn" onClick={() => setShowEscMenu(false)}>返回游戏</button>
          </div>
        </div>
      </div>
    );
  };

  // 转换物品数据格式，以适应Game25D组件要求
  const worldItems = roomItems.map((item, index) => ({
    id: `item-${index}`,
    name: item.name,
    position: itemPositions[item.name] || { x: 0, y: 0 }
  }));

  return (
    <div className="GamePage">
      <div className="game-layout">
        <div className="game-main">
          <div className="room-canvas" ref={containerRef}>
            {is3DMode ? (
              use25DMode ? (
                <Game25D
                  width={containerSize.width}
                  height={containerSize.height}
                  playerPosition={pos}
                  worldItems={worldItems}
                />
              ) : (
                <Room3D
                  width={containerSize.width}
                  height={containerSize.height}
                  playerPosition={pos}
                  roomItems={roomItems}
                  itemPositions={itemPositions}
                />
              )
            ) : (
              <Game2D
                roomItems={roomItems}
                itemPositions={itemPositions}
                pos={pos}
                PLAYER_SIZE={PLAYER_SIZE}
              />
            )}
          </div>

          {/* 左侧：房间信息 */}
          <div className="game-sidebar left-sidebar">
            <div className="room-info">
              <div className="room-name">当前位置：{room.name}</div>
              <div className="room-desc">{room.description}</div>
            </div>
            <div className="room-items">
              <div style={{fontWeight: 'bold'}}>房间里的物品：</div>
              {roomItems.length === 0 ? <div>无</div> : (
                <ul>
                  {roomItems.map(item => (
                    <li key={item.name}>
                      {item.name}（{item.description}，重量{item.weight}）
                      <button className="action-btn" style={{marginLeft: 8}} onClick={() => pickItem(item.name)}>捡起</button>
                    </li>
                  ))}
                </ul>
              )}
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
          </div>
          
          {/* 右侧：分为两部分 */}
          <div className="game-sidebar right-sidebar">
            {/* 上半部分：迷你地图 */}
            <div className="minimap-container">
              <div className="section-title">探索地图</div>
              <div className="compass-north">
                <div className="north-arrow">↑</div>
                <div className="north-label">北</div>
              </div>
              <div className="minimap-grid">
                {renderMinimap()}
              </div>
            </div>
            
            {/* 下半部分：背包信息 */}
            <div className="bag-items">
              <div className="section-title">背包（{bagWeight}/{bagMax}）</div>
              {bagItems.length === 0 ? <div>无</div> : (
                <ul>
                  {bagItems.map(item => (
                    <li key={item.name}>
                      {item.name}（{item.description}，重量{item.weight}）
                      <button className="action-btn" style={{marginLeft: 8}} onClick={() => useItem(item.name)}>使用</button>
                      <button className="action-btn" style={{marginLeft: 8}} onClick={() => dropItem(item.name)}>丢弃</button>
                    </li>
                  ))}
                </ul>
              )}
            </div>
          </div>
          
          {/* 底部提示信息 */}
          <div className="game-hint">
            {is3DMode ? 
              (use25DMode ? 
                '在2.5D视角中使用WASD移动和探索，按ESC键打开菜单' : 
                '在3D视图中移动鼠标可控制视角，按ESC键打开菜单')
              : '使用 W A S D 键控制人物移动，移动到边缘可切换房间，按ESC键打开菜单'}
          </div>
          
          {/* ESC菜单 */}
          {renderEscMenu()}
        </div>
      </div>

      <Modal
        open={!!showItem}
        onOk={() => setShowItem(null)}
        onCancel={() => setShowItem(null)}
        title={showItem?.name}
        okText="知道了"
        cancelButtonProps={{ style: { display: 'none' } }}
      >
        <div>{showItem?.description}</div>
      </Modal>
    </div>
  );
};

export default GamePage;
