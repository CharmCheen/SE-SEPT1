import React, { useEffect, useRef, useState } from 'react';
import './GamePage.scss';
import { useZuulGame } from '../../hooks/useZuulGame';
import { Modal } from 'antd';
import Game25D from '../../components/Game25D';


// 游戏关键尺寸参数
const PLAYER_SIZE = 40;

const GamePage: React.FC = () => {
  const { room, move, exits, roomItems } = useZuulGame();
  const Posref = useRef({ x: window.innerWidth / 2 - PLAYER_SIZE / 2, y: window.innerHeight / 2 - PLAYER_SIZE / 2 });
  const containerRef = useRef<HTMLDivElement>(null);
  const [itemPositions, setItemPositions] = useState<{ [name: string]: { x: number, y: number } }>({});
  const [showItem, setShowItem] = useState<{ name: string, description: string } | null>(null);
  
  // ESC菜单相关状态
  const [showEscMenu, setShowEscMenu] = useState(false);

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

  // 存档和读档
  const handleSave = async () => {
    // 关闭ESC菜单
    setShowEscMenu(false);
    const date = new Date().toISOString();
    // @ts-expect-error electron preload API for showSaveDialog
    const { filePath, canceled } = await window.electron.showSaveDialog({
      title: '保存游戏进度',
      defaultPath: `zuul_save_${date}.json`,
      filters: [{ name: 'JSON', extensions: ['json'] }],
    });
    if (canceled || !filePath) return;
    const saveData = JSON.stringify({ 
      Posref: Posref.current,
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
          Posref.current = data.Posref;
        }
      } catch {
        alert('存档文件格式错误');
      }
    } else {
      alert('读取失败：' + result.error);
    }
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
                <Game25D
                  width={containerSize.width}
                  height={containerSize.height}
                  playerPosition={Posref.current}
                  worldItems={worldItems}
                />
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
