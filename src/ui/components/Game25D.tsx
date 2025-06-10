import React, { useRef, useEffect, useState, useMemo, useCallback, Suspense } from 'react';
import * as THREE from 'three';
import { Canvas, useFrame, useThree } from '@react-three/fiber';
import { 
  OrthographicCamera, 
  Billboard, 
  useTexture, 
  useGLTF, 
  useAnimations, 
  useFBX, 
  useProgress,
  Text  
} from '@react-three/drei';
import { TGALoader } from 'three-stdlib';
import { AxesHelper } from 'three';
import ground_stone from '@/ui/assets/textures/ground_stone.png';
import ground_grass from '@/ui/assets/textures/ground_grass.png';
import weapon from '@/ui/assets/items/W_Throw001.png';
import food from '@/ui/assets/items/food.png';
import shield from '@/ui/assets/items/shield.png';
import treasure from '@/ui/assets/items/treasure.png';

// 全局缓存 - 存储洞穴装饰物，确保每次进入同一洞穴时装饰物保持一致
interface CaveDecorations {
  stalagmites: React.ReactNode[];
  mushrooms: React.ReactNode[];
}
const caveDecorationsCache = new Map<string, CaveDecorations>();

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
  inventory: InventoryItem[];
  playerStats: PlayerStats;
  addToInventory: (itemId: string) => boolean;
  removeFromInventory: (itemId: string, quantity?: number) => boolean;
  showItemPickupMessage: (itemName: string) => void;
}

// List of caves for the game world
const CAVES_DATA: CaveData[] = [
  {
    id: 'cave1',
    entrancePosition: [15, 0, -15],
    exitPosition: [0, 0, 5], // Adjusted z-position to better align with floor
    size: 1.0,
    caveItems: [
      { id: 'cave1-mushroom1', name: 'Glowing Mushroom', position: [5, 0, 10], type: 'resource' },
      { id: 'cave1-gem1', name: 'Gem', position: [-5, 0, 8], type: 'treasure' }
    ]
  },
  {
    id: 'cave2', 
    entrancePosition: [-20, 0, 10],
    exitPosition: [0, 0, 5], // Adjusted z-position to better align with floor
    size: 0.8,
    caveItems: [
      { id: 'cave2-treasure', name: 'Hidden Treasure', position: [3, 0, 10], type: 'treasure' }
    ]
  },
  {
    id: 'cave3',
    entrancePosition: [25, 0, 22],
    exitPosition: [0, 0, 5], // Adjusted z-position to better align with floor
    size: 1.2,
    caveItems: [
      { id: 'cave3-weapon', name: 'Ancient Weapon', position: [-2, 0, 10], type: 'weapon' }
    ]
  },
];

// 定义游戏中的物品属性
const ITEMS_DATA: Record<string, ItemAttributes> = {
  // 武器类
  'sword-01': {
    id: 'sword-01',
    name: '锋利的剑',
    description: '一把锋利的剑，可以提高攻击力',
    type: 'weapon',
    effects: {
      attack: 5
    },
    rarity: 'common',
    stackable: false,
    maxStack: 1,
    imagePath: weapon
  },
  'cave3-weapon': {
    id: 'cave3-weapon',
    name: '远古之刃',
    description: '一把古老的武器，拥有神秘的力量',
    type: 'weapon',
    effects: {
      attack: 10,
      special: '有几率造成额外伤害'
    },
    rarity: 'epic',
    stackable: false,
    maxStack: 1,
    imagePath: weapon
  },
  
  // 食物类
  'apple-01': {
    id: 'apple-01',
    name: '新鲜苹果',
    description: '恢复少量生命值',
    type: 'food',
    effects: {
      health: 10
    },
    rarity: 'common',
    stackable: true,
    maxStack: 10,
    imagePath: food
  },
  
  // 资源类
  'shield-01': {
    id: 'shield-01',
    name: '木盾',
    description: '提供基础防御力',
    type: 'shield',
    effects: {
      defense: 3
    },
    rarity: 'common',
    stackable: false,
    maxStack: 1,
    imagePath: shield
  },
  
  // 宝藏类
  'chest-01': {
    id: 'chest-01',
    name: '宝箱',
    description: '里面可能有珍贵的物品',
    type: 'treasure',
    effects: {
      special: '打开后获得随机物品'
    },
    rarity: 'uncommon',
    stackable: false,
    maxStack: 1,
    imagePath: treasure
  },
  'cave1-gem1': {
    id: 'cave1-gem1',
    name: '闪亮宝石',
    description: '一颗闪闪发光的宝石，非常珍贵',
    type: 'treasure',
    effects: {
      special: '可以用来升级装备'
    },
    rarity: 'rare',
    stackable: true,
    maxStack: 5,
    imagePath: treasure
  },
  'cave1-mushroom1': {
    id: 'cave1-mushroom1',
    name: '发光蘑菇',
    description: '一种罕见的发光蘑菇，具有神奇的效果',
    type: 'resource',
    effects: {
      health: 5,
      speed: 1,
      special: '暂时提高移动速度'
    },
    rarity: 'uncommon',
    stackable: true,
    maxStack: 5,
    imagePath: food
  },
  'cave2-treasure': {
    id: 'cave2-treasure',
    name: '神秘宝藏',
    description: '隐藏在洞穴深处的宝藏',
    type: 'treasure',
    effects: {
      special: '包含稀有物品和资源'
    },
    rarity: 'legendary',
    stackable: false,
    maxStack: 1,
    imagePath: treasure
  }
};

// 创建游戏上下文
const GameContext = React.createContext<GameContextType>({
  inventory: [],
  playerStats: {
    health: 100,
    maxHealth: 100,
    attack: 1,
    defense: 1,
    speed: 1
  },
  addToInventory: () => false,
  removeFromInventory: () => false,
  showItemPickupMessage: () => {}
});

// 游戏对象默认高度
const GROUND_LEVEL = 0.01;
const ITEM_HEIGHT = 0.1;

// 精灵方向枚举
const Direction = {
  DOWN: 'DOWN',
  DOWN_RIGHT: 'DOWN_RIGHT',
  RIGHT: 'RIGHT',
  UP_RIGHT: 'UP_RIGHT',
  UP: 'UP',
  UP_LEFT: 'UP_LEFT',
  LEFT: 'LEFT',
  DOWN_LEFT: 'DOWN_LEFT'
} as const;

type DirectionType = typeof Direction[keyof typeof Direction];

// 预加载资源列表
const PRELOAD_ASSETS = {
  models: {
    pikachu: 'src/ui/assets/models/pikachu/pikachu.gltf',
    tree: 'src/ui/assets/models/items/lowpoly_tree/lowpoly_tree.gltf',
    stone: 'src/ui/assets/models/items/stone/stone.gltf',
    flower: 'src/ui/assets/models/items/flower/flower.gltf',
  },
  fbx: {
    bush: 'src/ui/assets/models/items/bush/bush.FBX',
    bamboo: 'src/ui/assets/models/items/bamboo/bamboo.FBX',
    hemp: 'src/ui/assets/models/items/hemp/hemp.FBX',
  },
  textures: {
    ground_stone: ground_stone,
    ground_grass: ground_grass,
    weapon: weapon,
    food: food,
    shield: shield, 
    treasure: treasure,
  },
  tga: {
    bamboo_diffuse: 'src/ui/assets/models/items/bamboo/diffuse.tga',
    bush_diffuse: 'src/ui/assets/models/items/bush/diffuse.tga',
    hemp_diffuse: 'src/ui/assets/models/items/hemp/diffuse.tga',
  }
};

// 全局资源缓存
type AssetCache = {
  models: Record<string, THREE.Group>;
  textures: Record<string, THREE.Texture>;
  fbx: Record<string, THREE.Group>;
  tga: Record<string, THREE.Texture>;
  loaded: boolean;
};

// 创建全局缓存
const assetCache: AssetCache = {
  models: {},
  textures: {},
  fbx: {},
  tga: {},
  loaded: false
};

// 更新LoadingScreen组件以支持立即开始游戏选项
const LoadingScreen = ({onStartGame, onStartImmediately}: {
  onStartGame: () => void;
  onStartImmediately: () => void;
}) => {
  const { progress, item } = useProgress();
  const [isReady, setIsReady] = useState(false);
  const [currentItem, setCurrentItem] = useState('');
  
  useEffect(() => {
    if (item) {
      const modelName = item.split('/').pop() || '';
      setCurrentItem(modelName);
    }
    
    if (progress === 100) {
      // 添加小延迟确保一切已完成渲染
      const timer = setTimeout(() => {
        setIsReady(true);
      }, 500);
      return () => clearTimeout(timer);
    }
  }, [progress, item]);
  
  return (
    <div style={{
      position: 'fixed',
      top: 0,
      left: 0,
      width: '100%',
      height: '100%',
      background: 'rgba(0, 0, 0, 0.9)',
      color: 'white',
      display: 'flex',
      flexDirection: 'column',
      alignItems: 'center',
      justifyContent: 'center',
      zIndex: 1000,
    }}>
      <h1 style={{fontSize: '32px', marginBottom: '10px'}}>2.5D RPG Game</h1>
      <div style={{fontSize: '24px', marginBottom: '20px'}}>加载游戏资源...</div>
      <div style={{
        width: '300px',
        height: '20px',
        background: '#333',
        borderRadius: '10px',
        overflow: 'hidden',
        marginBottom: '10px'
      }}>
        <div style={{
          width: `${progress}%`,
          height: '100%',
          background: 'linear-gradient(90deg, #4CAF50, #8BC34A)',
          borderRadius: '10px',
          transition: 'width 0.3s ease'
        }} />
      </div>
      <div style={{fontSize: '18px', marginBottom: '30px'}}>{Math.round(progress)}% - {currentItem}</div>
      
      <div style={{
        display: 'flex',
        gap: '20px'
      }}>
        <button 
          onClick={onStartImmediately}
          style={{
            padding: '12px 24px',
            fontSize: '16px',
            background: '#607D8B',
            color: 'white',
            border: 'none',
            borderRadius: '4px',
            cursor: 'pointer',
            transition: 'background 0.3s ease'
          }}
          onMouseOver={(e) => (e.currentTarget.style.background = '#546E7A')}
          onMouseOut={(e) => (e.currentTarget.style.background = '#607D8B')}
        >
          立即开始 ({Math.round(progress)}%)
        </button>
        
        {isReady && (
          <button 
            onClick={onStartGame}
            style={{
              padding: '12px 24px',
              fontSize: '18px',
              background: '#4CAF50',
              color: 'white',
              border: 'none',
              borderRadius: '4px',
              cursor: 'pointer',
              transition: 'background 0.3s ease'
            }}
            onMouseOver={(e) => (e.currentTarget.style.background = '#45a049')}
            onMouseOut={(e) => (e.currentTarget.style.background = '#4CAF50')}
          >
            开始游戏 (已完全加载)
          </button>
        )}
      </div>
    </div>
  );
};

// 资源预加载组件
const AssetPreloader = ({ onLoaded }: { onLoaded: () => void }) => {
  const [loadingProgress, setLoadingProgress] = useState(0);
  const totalAssets = useMemo(() => 
    Object.values(PRELOAD_ASSETS).reduce(
      (acc, val) => acc + Object.keys(val).length, 
      0
    ), []
  );
  const loadedAssets = useRef(0);

  // 更新加载进度
  const updateProgress = useCallback(() => {
    loadedAssets.current++;
    const progress = Math.floor((loadedAssets.current / totalAssets) * 100);
    setLoadingProgress(progress);
    
    // 所有资源加载完毕
    if (loadedAssets.current === totalAssets) {
      assetCache.loaded = true;
      onLoaded();
    }
  }, [totalAssets, onLoaded]);

  // 预加载所有资源
  useEffect(() => {
    // 如果已经加载过，直接返回
    if (assetCache.loaded) {
      onLoaded();
      return;
    }

    // 预加载GLTF模型
    Object.entries(PRELOAD_ASSETS.models).forEach(([key, path]) => {
      useGLTF.preload(path);
      try {
        // 正确处理GLTF类型
        const gltf = useGLTF(path);
        assetCache.models[key] = gltf.scene.clone();
        updateProgress();
      } catch (error) {
        console.error(`Error loading GLTF model ${key}:`, error);
        updateProgress(); // 即使失败也计数，以免卡住加载进度
      }
    });
    
    // 预加载FBX模型
    Object.entries(PRELOAD_ASSETS.fbx).forEach(([key, path]) => {
      try {
        const fbxLoader = new Promise<THREE.Group>((resolve) => {
          const model = useFBX(path);
          resolve(model);
        });
        
        fbxLoader.then((fbx) => {
          assetCache.fbx[key] = fbx.clone();
          updateProgress();
        }).catch((error) => {
          console.error(`Error loading FBX model ${key}:`, error);
          updateProgress();
        });
      } catch (error) {
        console.error(`Error setting up FBX loader for ${key}:`, error);
        updateProgress();
      }
    });
    
    // 预加载普通纹理
    const textureLoader = new THREE.TextureLoader();
    Object.entries(PRELOAD_ASSETS.textures).forEach(([key, path]) => {
      textureLoader.load(
        path, 
        texture => {
          texture.wrapS = THREE.RepeatWrapping;
          texture.wrapT = THREE.RepeatWrapping;
          assetCache.textures[key] = texture;
          updateProgress();
        },
        undefined, // onProgress 回调
        error => {
          console.error(`Error loading texture ${key}:`, error);
          updateProgress();
        }
      );
    });
    
    // 预加载TGA纹理
    const tgaLoader = new TGALoader();
    Object.entries(PRELOAD_ASSETS.tga).forEach(([key, path]) => {
      tgaLoader.load(
        path, 
        texture => {
          assetCache.tga[key] = texture;
          updateProgress();
        },
        undefined, // onProgress 回调
        error => {
          console.error(`Error loading TGA texture ${key}:`, error);
          updateProgress();
        }
      );
    });
  }, [updateProgress, onLoaded]);
  
  // 设置THREE.DefaultLoadingManager以反馈加载进度
  useEffect(() => {
    if (THREE.DefaultLoadingManager) {
      const originalOnProgress = THREE.DefaultLoadingManager.onProgress;
      const originalOnLoad = THREE.DefaultLoadingManager.onLoad;
      
      THREE.DefaultLoadingManager.onProgress = (url, loaded, total) => {
        if (originalOnProgress) originalOnProgress(url, loaded, total);
        // drei的useProgress会捕获这里的进度
      };
      
      THREE.DefaultLoadingManager.onLoad = () => {
        if (originalOnLoad) originalOnLoad();
        // 确保报告加载完成
        if (!assetCache.loaded && loadedAssets.current > 0) {
          assetCache.loaded = true;
          onLoaded();
        }
      };
      
      return () => {
        THREE.DefaultLoadingManager.onProgress = originalOnProgress;
        THREE.DefaultLoadingManager.onLoad = originalOnLoad;
      };
    }
  }, [onLoaded]);
  
  return null;
};

const Player = ({ playerPosRef, bounds, isCave }: { 
  playerPosRef: React.RefObject<THREE.Vector3>; 
  bounds: {minX: number; maxX: number; minZ: number; maxZ: number} 
  isCave: boolean;
}) => {
  const { scene:pikachu, animations } = useGLTF('src/ui/assets/models/pikachu/pikachu.gltf');
  const actions = useAnimations(animations, pikachu);
  const [direction, setDirection] = useState<DirectionType>(Direction.DOWN);
  const [isMoving, setIsMoving] = useState(false);
  const groupRef = useRef<THREE.Group>(null!);
  let rotation = 0;
  
  // 移动速度
  const moveSpeed = useRef(0.1);

  // 键盘状态
  const keysRef = useRef({
    w: false,
    a: false,
    s: false,
    d: false
  });
  
  // 更新移动方向和角色朝向
  const updateDirection = useCallback(() => {
    const keys = keysRef.current;
    let xDir = 0;
    let zDir = 0;
    
    if (keys.w) zDir -= 1;
    if (keys.s) zDir += 1;
    if (keys.a) xDir -= 1;
    if (keys.d) xDir += 1;
    
    // 斜向移动时保持一致速度
    if (xDir !== 0 && zDir !== 0) {
      xDir *= 0.707;
      zDir *= 0.707;
    }
    
    // 设置移动目标
    if (xDir !== 0 || zDir !== 0) {
      // 更新基于按键的方向
      if (xDir > 0 && zDir < 0) setDirection(Direction.UP_RIGHT);
      else if (xDir > 0 && zDir === 0) setDirection(Direction.RIGHT);
      else if (xDir > 0 && zDir > 0) setDirection(Direction.DOWN_RIGHT);
      else if (xDir === 0 && zDir > 0) setDirection(Direction.DOWN);
      else if (xDir < 0 && zDir > 0) setDirection(Direction.DOWN_LEFT);
      else if (xDir < 0 && zDir === 0) setDirection(Direction.LEFT);
      else if (xDir < 0 && zDir < 0) setDirection(Direction.UP_LEFT);
      else if (xDir === 0 && zDir < 0) setDirection(Direction.UP);
      
      setIsMoving(true);
    } else {
      setIsMoving(false);
    }
  }, []);
  
  // 监听键盘输入
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      const key = e.key.toLowerCase();
      if (key in keysRef.current) {
        keysRef.current[key as keyof typeof keysRef.current] = true;
        updateDirection();
      }
      else if (key === 'shift') {
        moveSpeed.current = 0.5;
      }
    };
    
    const handleKeyUp = (e: KeyboardEvent) => {
      const key = e.key.toLowerCase();
      if (key in keysRef.current) {
        keysRef.current[key as keyof typeof keysRef.current] = false;
        updateDirection();
      }
      else if (key === 'shift') {
        moveSpeed.current = 0.1;
      }
    };
    
    window.addEventListener('keydown', handleKeyDown);
    window.addEventListener('keyup', handleKeyUp);
    
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
      window.removeEventListener('keyup', handleKeyUp);
    };
  }, [updateDirection]);

  // 移动和动画逻辑
  useFrame(() => {
    // 处理移动
    if (isMoving) {
      actions.actions['Walking']?.play();
      actions.actions['Idle']?.stop();
      
      // 根据当前方向更新目标位置
      const moveVector = new THREE.Vector3(0, 0, 0);
      
      switch (direction) {
        case Direction.UP:
          moveVector.set(0, 0, -moveSpeed.current);
          rotation = Math.PI;
          break;
        case Direction.UP_RIGHT:
          moveVector.set(moveSpeed.current * 0.707, 0, -moveSpeed.current * 0.707);
          rotation = 3*Math.PI/4;
          break;
        case Direction.RIGHT:
          moveVector.set(moveSpeed.current, 0, 0);
          rotation = Math.PI/2;
          break;
        case Direction.DOWN_RIGHT:
          moveVector.set(moveSpeed.current * 0.707, 0, moveSpeed.current * 0.707);
          rotation = Math.PI/4;
          break;
        case Direction.DOWN:
          moveVector.set(0, 0, moveSpeed.current);
          rotation = 0;
          break;
        case Direction.DOWN_LEFT:
          moveVector.set(-moveSpeed.current * 0.707, 0, moveSpeed.current * 0.707);
          rotation = -Math.PI/4;
          break;
        case Direction.LEFT:
          moveVector.set(-moveSpeed.current, 0, 0);
          rotation = -Math.PI/2;
          break;
        case Direction.UP_LEFT:
          moveVector.set(-moveSpeed.current * 0.707, 0, -moveSpeed.current * 0.707);
          rotation = -3*Math.PI/4;
          break;
      }
      
      // 直接更新playerPosRef (单一数据源)
      playerPosRef.current.add(moveVector);
      
      // 设置边界限制
      playerPosRef.current.x = Math.max(bounds.minX+2, Math.min(bounds.maxX-2, playerPosRef.current.x));//预留2单位防止人物穿模
      playerPosRef.current.z = Math.max(bounds.minZ+6, Math.min(bounds.maxZ-6, playerPosRef.current.z));//负向预留6单位，正向预留2单位，防止人物穿模
      
      // 更新group位置和旋转
      if (groupRef.current) {
        groupRef.current.position.copy(playerPosRef.current);
        pikachu.rotation.set(0, rotation, 0);
      }
    } else {
      actions.actions['Idle']?.play();
      actions.actions['Walking']?.stop();
      
      // 即使不移动，也要确保group位置与playerPosRef一致
      if (groupRef.current) {
        groupRef.current.position.copy(playerPosRef.current);
      }
    }
  });
    
  // 使用导入的3D模型来代替精灵图
  return (
    <group ref={groupRef} position={playerPosRef.current} scale={2.2} name="player">
      <primitive object={pikachu} scale={2.5} />
    </group>
  );
};

// 游戏物品组件
const WorldItem = ({ position, name }: { position: [number, number, number], name: string }) => {
  // 根据名称生成不同的颜色
  const getItemColor = (name: string) => {
    // 简单的哈希算法生成物品的唯一颜色
    let hash = 0;
    for (let i = 0; i < name.length; i++) {
      hash = name.charCodeAt(i) + ((hash << 5) - hash);
    }
    
    // 将哈希值转换为颜色
    const color = `hsl(${Math.abs(hash) % 360}, 70%, 60%)`;
    return color;
  };
  
  const itemColor = useMemo(() => getItemColor(name), [name]);
  
  return (
    <group position={position}>
      <Billboard follow={true}>
        {/* 物品主体 */}
        <mesh position={[0, ITEM_HEIGHT, 0]}>
          <boxGeometry args={[0.5, 0.5, 0.5]} />
          <meshStandardMaterial color={itemColor} metalness={0.6} roughness={0.2} />
        </mesh>
        
        {/* 物品光效 */}
        <mesh position={[0, ITEM_HEIGHT + 0.4, 0]}>
          <sphereGeometry args={[0.15, 8, 8]} />
          <meshStandardMaterial 
            color="white" 
            emissive={itemColor} 
            emissiveIntensity={0.5}
            transparent={true}
            opacity={0.6}
          />
        </mesh>
      </Billboard>
      
      {/* 物品阴影 */}
      <mesh position={[0, 0.01, 0]} rotation={[-Math.PI/2, 0, 0]}>
        <planeGeometry args={[0.5, 0.5]} />
        <meshBasicMaterial color="black" opacity={0.2} transparent={true} depthWrite={false} />
      </mesh>
    </group>
  );
};

// 地面网格，使用程序化生成的纹理
const Ground = ({ bounds }: { bounds: {minX: number; maxX: number; minZ: number; maxZ: number} }) => {
  // 加载地面纹理
  const groundTexture = useTexture(ground_grass);
  groundTexture.wrapS = THREE.RepeatWrapping;
  groundTexture.wrapT = THREE.RepeatWrapping;
  groundTexture.repeat.set(120, 40);
  
  // 创建程序化的地面材质
  const groundMaterial = new THREE.MeshStandardMaterial({
    map: groundTexture,
    roughness: 1,
    metalness: 0.2,
    side: THREE.DoubleSide
  });
  
  // 计算地面尺寸
  const groundWidth = bounds.maxX - bounds.minX + 2;
  const groundDepth = bounds.maxZ - bounds.minZ + 2;
  
  // 创建地面平面
  const planeGeometry = new THREE.PlaneGeometry(
    groundWidth, 
    groundDepth,
    Math.ceil(groundWidth/2), 
    Math.ceil(groundDepth/2)
  );
  
  // 添加一些随机高度变化
  for (let i = 0; i < planeGeometry.attributes.position.count; i++) {
    const y = planeGeometry.attributes.position.getZ(i);
    // 仅位移z值，创建一个略微起伏的地面
    if (y !== 0) {
      planeGeometry.attributes.position.setZ(i, y + Math.random() * 0.2 - 0.1);
    }
  }
  
  // 创建边界指示器 - 在边缘放置视觉标记
  const createBoundaryMarkers = () => {
    const markers: React.ReactNode[] = [];
    const spacing = 5; // 标记间距
    
    // 创建边界标记
    for (let x = bounds.minX; x <= bounds.maxX; x += spacing) {
      // 上边界
      markers.push(
        <mesh key={`top-${x}`} position={[x, 0.01, bounds.minZ]} rotation={[-Math.PI/2, 0, 0]}>
          <cylinderGeometry args={[0.2, 0.2, 0.05, 8]} />
          <meshBasicMaterial color="#FF5555" />
        </mesh>
      );
      
      // 下边界
      markers.push(
        <mesh key={`bottom-${x}`} position={[x, 0.01, bounds.maxZ]} rotation={[-Math.PI/2, 0, 0]}>
          <cylinderGeometry args={[0.2, 0.2, 0.05, 8]} />
          <meshBasicMaterial color="#FF5555" />
        </mesh>
      );
    }
    
    for (let z = bounds.minZ; z <= bounds.maxZ; z += spacing) {
      // 左边界
      markers.push(
        <mesh key={`left-${z}`} position={[bounds.minX, 0.01, z]} rotation={[-Math.PI/2, 0, 0]}>
          <cylinderGeometry args={[0.2, 0.2, 0.05, 8]} />
          <meshBasicMaterial color="#FF5555" />
        </mesh>
      );
      
      // 右边界
      markers.push(
        <mesh key={`right-${z}`} position={[bounds.maxX, 0.01, z]} rotation={[-Math.PI/2, 0, 0]}>
          <cylinderGeometry args={[0.2, 0.2, 0.05, 8]} />
          <meshBasicMaterial color="#FF5555" />
        </mesh>
      );
    }
    
    return markers;
  };
  
  return (
    <group>
      {/* 主地面 */}
      <mesh 
        rotation={[-Math.PI/2, 0, 0]} 
        position={[0, 0, 0]}
        receiveShadow
      >
        <primitive object={planeGeometry} />
        <primitive object={groundMaterial} attach="material" />
      </mesh>
      
      {/* 边界标记 */}
      {createBoundaryMarkers()}
      
      {/* 添加一些地面纹理细节 - 小草丛 */}
      {Array.from({ length: 100 }).map((_, i) => {
        // 确保草丛在边界内
        const x = Math.random() * (bounds.maxX - bounds.minX - 2) + bounds.minX + 1;
        const z = Math.random() * (bounds.maxZ - bounds.minZ - 2) + bounds.minZ + 1;
        
        return (
          <mesh 
            key={`grass-${i}`} 
            position={[x, 0.1, z]} 
            rotation={[0, Math.PI/4, 0]}
          >
            <planeGeometry args={[0.8, 0.8]} />
            <meshBasicMaterial 
              color={Math.random() > 0.5 ? '#2e8b57' : '#3cb371'} 
              opacity={0.7} 
              transparent={true} 
            />
          </mesh>
        );
      })}
    </group>
  );
};
// 饥荒风格的装饰物
const Decoration = ({ position, type, model, rotationY = 0 }: { position: [number, number, number], type: string, model: THREE.Object3D, rotationY?: number }) => {
  // Use the model directly since it's expected to be passed in
  const decorModel = model;
  
  // 根据类型选择不同的装饰物
  let height = 0.5;
  let scale = 1 as number;
  let color = '#3cb371'; // 默认绿色
  
  switch(type) {
    case 'tree':
      height = 1.5;
      scale = 2;
      color = '#228b22';
      break;
    case 'rock':
      height = 0.6;
      scale = 1;
      color = '#a9a9a9';
      break;
    case 'grass':
      height = 0.4;
      scale = 2;
      color = '#32cd32';
      break;
  }
  
  return (
    <group position={position}>
      <Billboard follow={true} scale={scale}>
        {type === 'tree' && (
          <primitive object={decorModel.clone()} scale={50} rotation={[0, rotationY, 0]}/>
        )}
        
        {type === 'rock' && (
          <primitive object={decorModel.clone()} scale={5} rotation={[0, rotationY, 0]}/>
        )}
        
        {type === 'grass' && (
          <>
            {/* 多个草叶 */}
            <mesh position={[0, 0.2, 0]} rotation={[0, Math.PI/4, 0]}>
              <boxGeometry args={[0.05, 0.4, 0.05]} />
              <meshStandardMaterial color="#228b22" />
            </mesh>
            <mesh position={[0.1, 0.25, 0.1]} rotation={[0.1, Math.PI/6, 0.1]}>
              <boxGeometry args={[0.05, 0.5, 0.05]} />
              <meshStandardMaterial color="#32cd32" />
            </mesh>
            <mesh position={[-0.1, 0.2, -0.1]} rotation={[-0.1, -Math.PI/6, -0.1]}>
              <boxGeometry args={[0.05, 0.4, 0.05]} />
              <meshStandardMaterial color="#228b22" />
            </mesh>
          </>
        )}
      </Billboard>
      
      {/* 阴影 */}
      <mesh position={[0, 0.01, 0]} rotation={[-Math.PI/2, 0, 0]}>
        <planeGeometry args={[scale * 0.8, scale * 0.8]} />
        <meshBasicMaterial color="black" opacity={0.2} transparent={true} depthWrite={false} />
      </mesh>
    </group>
  );
};

// 创建随机的世界装饰
const generateDecorations = (X:number,Z:number) => {
  const decorations = [];
  const types = ['tree', 'rock', 'grass'];
  
  // 生成50个随机装饰
  for (let i = 0; i < 400; i++) {
    const x = Math.random() * X - X/2;
    const z = Math.random() * Z - Z/2;
    const type = types[Math.floor(Math.random() * types.length)];
    const rotationY = Math.random() * 2 * Math.PI;
    
    decorations.push({
      id: `decoration-${i}`,
      position: [x, GROUND_LEVEL+1 , z] as [number, number, number],
      type,
      rotationY
    });
  }
  
  return decorations;
};

// 浮动物品组件 - 展示静态图片且带有2.5D效果
const FloatingItem = ({ 
  position, 
  imagePath, 
  type = 'default',
  itemId = 'unknown'
}: { 
  position: [number, number, number]; 
  imagePath: string;
  type?: string;
  itemId?: string;
}) => {
  // 引用和动画状态
  const groupRef = useRef<THREE.Group>(null!);
  const billboardRef = useRef<any>(null!);
  const playerRef = useRef<THREE.Vector3 | null>(null);
  const [isPlayerNearby, setIsPlayerNearby] = useState(false);
  const [isPickedUp, setIsPickedUp] = useState(false);
  const { addToInventory, showItemPickupMessage } = React.useContext(GameContext);
  
  // 获取物品属性
  const itemData = useMemo(() => ITEMS_DATA[itemId] || {
    name: '未知物品',
    description: '这是一个未知物品',
    rarity: 'common' as const
  }, [itemId]);
  
  // 为不同类型物品设置不同浮动参数
  const itemSettings = useMemo(() => {
    const settings = {
      floatHeight:1.2,       // 浮动高度
      floatSpeed: 1.0,        // 浮动速度
      rotationSpeed: 0.5,     // 旋转速度
      scale: 2.0,             // 物品比例
      bobEffect: true,        // 是否有上下浮动效果
      spinEffect: true,       // 是否有旋转效果
      pulseEffect: true,     // 是否有缩放脉动效果
      color: '#ffffff',       // 物品光效颜色
    };
    
    // 根据物品类型自定义参数
    switch(type) {
      case 'weapon':
        settings.floatHeight = 0.3;
        settings.rotationSpeed = 0.8;
        settings.scale = 3;
        settings.color = '#ff5555';
        break;
      case 'food':
        settings.floatHeight = 0.15;
        settings.floatSpeed = 1.5;
        settings.rotationSpeed = 0.2;
        settings.pulseEffect = true;
        settings.color = '#55ff55';
        break;
      case 'resource':
        settings.floatHeight = 0.1;
        settings.rotationSpeed = 0.3;
        settings.scale = 0.9;
        settings.color = '#5555ff';
        break;
      case 'shield':
        settings.floatHeight = 0.1;
        settings.rotationSpeed = 0.3;
        settings.scale = 3;
        settings.color = '#5555ff';
        break;
      case 'treasure':
        settings.floatHeight = 0.4;
        settings.floatSpeed = 0.7;
        settings.rotationSpeed = 0.6;
        settings.scale = 1.5;
        settings.pulseEffect = true;
        settings.color = '#ffff55';
        break;
    }
    
    // 根据物品稀有度调整光效颜色
    if (itemData) {
      switch(itemData.rarity) {
        case 'uncommon':
          settings.color = '#44ff44';
          break;
        case 'rare':
          settings.color = '#4444ff';
          break;
        case 'epic':
          settings.color = '#aa44ff';
          break;
        case 'legendary':
          settings.color = '#ffaa44';
          break;
      }
    }
    
    return settings;
  }, [type, itemData]);
  
  // 加载图片纹理
  const texture = useTexture(imagePath);
  
  // 检测玩家是否靠近
  useFrame(({ scene }) => {
    if (isPickedUp) return;
    
    // 查找场景中的玩家
    scene.traverse((object) => {
      if (object.name === 'player') {
        playerRef.current = object.position;
      }
    });
    
    // 检查玩家是否靠近
    if (playerRef.current) {
      const distance = new THREE.Vector3(...position).distanceTo(playerRef.current);
      setIsPlayerNearby(distance < 3); // 3个单位的拾取范围
    }
  });
  
  // 检查物品是否已在库存中
  const { inventory } = React.useContext(GameContext);
  const isInInventory = useMemo(() => {
    return inventory.some(item => item.itemId === itemId);
  }, [inventory, itemId]);
  
  // 如果物品已在库存中，标记为已拾取
  useEffect(() => {
    if (isInInventory && !isPickedUp) {
      setIsPickedUp(true);
    }
  }, [isInInventory, isPickedUp]);
  
  // 监听E键按下事件
  useEffect(() => {
    if (!isPlayerNearby || isPickedUp || isInInventory) return;
    
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.code === 'KeyE' && isPlayerNearby) {
        // 拾取物品
        const success = addToInventory(itemId);
        if (success) {
          setIsPickedUp(true);
          // 显示拾取消息
          showItemPickupMessage(itemData.name || '物品');
        }
      }
    };
    
    window.addEventListener('keydown', handleKeyDown);
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [isPlayerNearby, isPickedUp, isInInventory, addToInventory, itemId, itemData.name, showItemPickupMessage]);
  
  // 动画系统
  useFrame((state, delta) => {
    if (isPickedUp || !groupRef.current) return;
    
    const time = state.clock.getElapsedTime();
    
    // 上下浮动效果
    if (itemSettings.bobEffect) {
      const floatOffset = Math.sin(time * itemSettings.floatSpeed) * itemSettings.floatHeight;
      groupRef.current.position.y = position[1] + floatOffset + ITEM_HEIGHT;
    }
    
    // 旋转效果
    if (itemSettings.spinEffect && billboardRef.current) {
      billboardRef.current.rotation.y = time * itemSettings.rotationSpeed;
    }
    
    // 脉动缩放效果
    if (itemSettings.pulseEffect && billboardRef.current) {
      const pulseScale = 1.0 + Math.sin(time * 2) * 0.1;
      billboardRef.current.scale.set(pulseScale, pulseScale, pulseScale);
    }
    
    // 当玩家靠近时的高亮效果
    if (isPlayerNearby && billboardRef.current) {
      // 增强光效和脉动
      const highlightPulse = 1.0 + Math.sin(time * 4) * 0.2;
      billboardRef.current.scale.set(highlightPulse, highlightPulse, highlightPulse);
    }
  });
  
  // 如果已拾取，不渲染
  if (isPickedUp) return null;
  
  return (
    <group 
      ref={groupRef} 
      position={[position[0], position[1] + ITEM_HEIGHT, position[2]]}
    >
      <Billboard 
        ref={billboardRef}
        follow={true} 
        lockX={false} 
        lockY={false} 
        lockZ={false}
      >
        {/* 物品图片 */}
        <mesh scale={itemSettings.scale}>
          <planeGeometry args={[1, 1]} />
          <meshBasicMaterial 
            map={texture} 
            transparent={true}
            depthWrite={false}
            side={THREE.DoubleSide}
          />
        </mesh>
        
        {/* 发光效果 */}
        <pointLight 
          distance={1.5} 
          intensity={isPlayerNearby ? 1.0 : 0.5} 
          color={itemSettings.color} 
          position={[0, 0, 0.1]} 
        />
        
        {/* 当玩家靠近时显示提示 */}
        {isPlayerNearby && (
          <group position={[0, 1.5, 0]}>
            <Text
              position={[0, 0, 0]}
              fontSize={0.5}
              color="white"
              anchorX="center"
              anchorY="middle"
              outlineWidth={0.05}
              outlineColor="black"
            >
              按E拾取
            </Text>
            <Text
              position={[0, -0.6, 0]}
              fontSize={0.4}
              color={
                itemData.rarity === 'common' ? 'white' :
                itemData.rarity === 'uncommon' ? '#44ff44' :
                itemData.rarity === 'rare' ? '#4444ff' :
                itemData.rarity === 'epic' ? '#aa44ff' : '#ffaa44'
              }
              anchorX="center"
              anchorY="middle"
              outlineWidth={0.05}
              outlineColor="black"
            >
              {itemData.name}
            </Text>
          </group>
        )}
      </Billboard>
      
      {/* 阴影 */}
      <mesh position={[0, -ITEM_HEIGHT, 0]} rotation={[-Math.PI/2, 0, 0]}>
        <planeGeometry args={[0.7 * itemSettings.scale, 0.7 * itemSettings.scale]} />
        <meshBasicMaterial 
          color="black" 
          opacity={0.2} 
          transparent={true} 
          depthWrite={false} 
        />
      </mesh>
    </group>
  );
};

// Cave entrance component for the above-ground world
const CaveEntrance = ({ position, caveId, onEnterCave }: { 
  position: [number, number, number];
  caveId: string;
  onEnterCave: (caveId: string) => void;
}) => {
  const playerRef = useRef<THREE.Vector3 | null>(null);
  const [isPlayerNearby, setIsPlayerNearby] = useState(false);
  
  // Get player position from the Player component
  useFrame(({ scene }) => {
    // Find the player in the scene
    scene.traverse((object) => {
      if (object.name === 'player') {
        playerRef.current = object.position;
      }
    });
    
    // Check if player is nearby - increased detection radius for better usability
    if (playerRef.current) {
      const distance = new THREE.Vector3(...position).distanceTo(playerRef.current);
      setIsPlayerNearby(distance < 5); // Increased from 3 to 5 for better detection
    }
  });
  
  // Listen for space key press when player is nearby
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === ' ' && isPlayerNearby) {
        onEnterCave(caveId);
      }
    };
    
    if (isPlayerNearby) {
      window.addEventListener('keydown', handleKeyDown);
    }
    
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [isPlayerNearby, onEnterCave, caveId]);
  
  return (
    <group position={position}>
      {/* Cave entrance hole */}
      <mesh position={[0, 1, 0]} rotation={[-Math.PI/2, 0, 0]}>
        <circleGeometry args={[1.5, 32]} />
        <meshBasicMaterial color="black" />
      </mesh>
      
      {/* Stone rim */}
      <mesh position={[0, -0.39, 0]} rotation={[-Math.PI/2, 0, 0]}>
        <ringGeometry args={[1.5, 2, 32]} />
        <meshStandardMaterial color="#777777" roughness={1} />
      </mesh>
      
      {/* Interaction prompt */}
      {isPlayerNearby && (
        <Billboard position={[0, 1.5, 0]} follow={true}>
          <mesh>
            <planeGeometry args={[2, 0.5]} />
            <meshBasicMaterial color="#222222" transparent opacity={0.8} />
          </mesh>
          <mesh position={[0, 0, 0.01]}>
            <planeGeometry args={[1.8, 0.3]} />
            <meshBasicMaterial 
              color="#ffffff"
              map={(() => {
                const canvas = document.createElement('canvas');
                canvas.width = 256;
                canvas.height = 64;
                const context = canvas.getContext('2d');
                if (context) {
                  context.fillStyle = '#ffffff';
                  context.font = 'bold 28px Arial';
                  context.textAlign = 'center';
                  context.textBaseline = 'middle';
                  context.fillText('按空格键进入洞穴', 128, 32);
                }
                const texture = new THREE.CanvasTexture(canvas);
                return texture;
              })()}
            />
          </mesh>
        </Billboard>
      )}
    </group>
  );
};

// Cave exit component for the underground world
const CaveExit = ({ position, onExitCave }: { 
  position: [number, number, number];
  onExitCave: () => void;
}) => {
  const playerRef = useRef<THREE.Vector3 | null>(null);
  const [isPlayerNearby, setIsPlayerNearby] = useState(false);
  
  // Get player position from the Player component
  useFrame(({ scene }) => {
    // Find the player in the scene
    scene.traverse((object) => {
      if (object.name === 'player') {
        playerRef.current = object.position;
      }
    });
    
    // Check if player is nearby
    if (playerRef.current) {
      const distance = new THREE.Vector3(...position).distanceTo(playerRef.current);
      setIsPlayerNearby(distance < 5); // Increased from 3 to 5 for better detection
    }
  });
  
  // Listen for space key press when player is nearby
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === ' ' && isPlayerNearby) {
        onExitCave();
      }
    };
    
    if (isPlayerNearby) {
      window.addEventListener('keydown', handleKeyDown);
    }
    
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
    };
  }, [isPlayerNearby, onExitCave]);
  
  return (
    <group position={position}>
      {/* Light beam from above */}
      <mesh position={[0, 5, 0]} rotation={[0, 0, 0]}>
        <coneGeometry args={[1.5, 10, 32, 1, false, 0, Math.PI * 2]} />
        <meshBasicMaterial color="#ffffaa" transparent opacity={0.2} side={THREE.DoubleSide} />
      </mesh>
      
      {/* Ladder going up */}
      <mesh position={[0, 2, 0]}>
        <cylinderGeometry args={[1, 1, 4, 8]} />
        <meshStandardMaterial color="#8b4513" wireframe={true} />
      </mesh>
      
      {/* Light source */}
      <pointLight position={[0, 8, 0]} intensity={1} color="#ffffee" distance={15} />
      
      {/* Ground marking */}
      <mesh position={[0, 0.02, 0]} rotation={[-Math.PI/2, 0, 0]}>
        <circleGeometry args={[1.5, 32]} />
        <meshStandardMaterial color="#ddddcc" roughness={0.3} />
      </mesh>
      
      {/* Interaction prompt */}
      {isPlayerNearby && (
        <Billboard position={[0, 1.5, 0]} follow={true}>
          <mesh>
            <planeGeometry args={[2, 0.5]} />
            <meshBasicMaterial color="#222222" transparent opacity={0.8} />
          </mesh>
          <mesh position={[0, 0, 0.01]}>
            <planeGeometry args={[1.8, 0.3]} />
            <meshBasicMaterial 
              color="#ffffff"
              map={(() => {
                const canvas = document.createElement('canvas');
                canvas.width = 256;
                canvas.height = 64;
                const context = canvas.getContext('2d');
                if (context) {
                  context.fillStyle = '#ffffff';
                  context.font = 'bold 28px Arial';
                  context.textAlign = 'center';
                  context.textBaseline = 'middle';
                  context.fillText('按空格键返回地面', 128, 32);
                }
                const texture = new THREE.CanvasTexture(canvas);
                return texture;
              })()}
            />
          </mesh>
        </Billboard>
      )}
    </group>
  );
};

// Cave component - a reusable cave environment
const Cave = ({ 
  caveData, 
  onExitCave,
  isCave,
  pickedItemIds = []
}: { 
  caveData: CaveData; 
  onExitCave: () => void;
  isCave: boolean;
  pickedItemIds?: string[];
}): React.ReactElement => {
  // Calculate cave dimensions based on size
  const caveSize = caveData.size;
  const bounds = {
    minX: -70 * caveSize, // 缩小洞穴边界范围，使边界更符合视觉大小
    maxX: 70 * caveSize,
    minZ: -50 * caveSize,
    maxZ: 50 * caveSize
  };
  
  // Reference to the player for cave features
  const playerRef = useRef<THREE.Vector3 | null>(null);
  
  // Update player position reference (but not camera)
  useFrame(({ scene }) => {
    // Find player in scene
    scene.traverse((object) => {
      if (object.name === 'player') {
        playerRef.current = object.position.clone();
      }
    });
    
    // Camera positioning has been moved to CameraController
  });
  
  // 添加边界可视化指示器
  const BoundaryMarkers = () => {
    const markers: React.ReactNode[] = [];
    const markerSize = 1;
    const markerHeight = 1.5;
    
    // 外墙边界 - 使用简单墙壁标记边界
    const createWall = (start: [number, number, number], end: [number, number, number], index: number) => {
      const midpoint = [
        (start[0] + end[0]) / 2,
        (start[1] + end[1]) / 2,
        (start[2] + end[2]) / 2
      ] as [number, number, number];
      
      const length = Math.sqrt(
        Math.pow(end[0] - start[0], 2) +
        Math.pow(end[2] - start[2], 2)
      );
      
      const rotation = Math.atan2(midpoint[0], midpoint[2]);

      return (
        <mesh key={`wall-${index}`} position={midpoint} rotation={[0, rotation, 0]}>
          <boxGeometry args={[length, markerHeight, 0.5]} />
          <meshStandardMaterial color="#7a4e3c"/>
        </mesh>
      );
    };
    
    // 创建四周围墙
    const walls = [
      // 北墙
      [[bounds.minX, 0, bounds.minZ], [bounds.maxX, 0, bounds.minZ]],
      // 东墙
      [[bounds.maxX, 0, bounds.minZ], [bounds.maxX, 0, bounds.maxZ]],
      // 南墙
      [[bounds.maxX, 0, bounds.maxZ], [bounds.minX, 0, bounds.maxZ]],
      // 西墙
      [[bounds.minX, 0, bounds.maxZ], [bounds.minX, 0, bounds.minZ]]
    ];
    
    walls.forEach((wall, index) => {
      markers.push(createWall(wall[0] as [number, number, number], wall[1] as [number, number, number], index));
    });
    
    // 添加角落石柱
    const corners = [
      [bounds.minX, 0, bounds.minZ],
      [bounds.maxX, 0, bounds.minZ],
      [bounds.maxX, 0, bounds.maxZ],
      [bounds.minX, 0, bounds.maxZ]
    ];
    
    corners.forEach((corner, index) => {
      markers.push(
        <mesh key={`corner-${index}`} position={[corner[0], markerHeight/2, corner[2]]}>
          <cylinderGeometry args={[markerSize/2, markerSize/2, markerHeight, 8]} />
          <meshStandardMaterial color="#5c5c5c" />
        </mesh>
      );
    });
    
    return <>{markers}</>;
  };
  
  // Create cave mesh with walls and ceiling
  const CaveMesh = () => {
    // Cave dimensions
    const width = bounds.maxX - bounds.minX;
    const depth = bounds.maxZ - bounds.minZ;
    const height = 10 * caveSize;
    
    // Textures
    const caveTexture = useTexture(ground_stone);
    caveTexture.wrapS = THREE.RepeatWrapping;
    caveTexture.wrapT = THREE.RepeatWrapping;
    caveTexture.repeat.set(caveSize * 20, caveSize * 10);
    
    // Cave walls and floor material
    const caveMaterial = new THREE.MeshStandardMaterial({
      map: caveTexture,
      roughness: 1.0,
      metalness: 0.1,
      side: THREE.DoubleSide
    });

    // Generate floor with displacement
    const floorGeometry = new THREE.PlaneGeometry(
      width, 
      depth, 
      Math.min(Math.ceil(width/2), 100),  // 限制最大宽度分段数为100
      Math.min(Math.ceil(depth/2), 100)   // 限制最大深度分段数为100
    );

    for (let i = 0; i < floorGeometry.attributes.position.count; i++) {
      const y = floorGeometry.attributes.position.getZ(i);
      if (y !== 0) {
        floorGeometry.attributes.position.setZ(i, y + Math.random() * 0.4 - 0.2);
      }
    }
    
    // 不需要单独的生成函数，因为我们已经在useMemo中处理了
    
    // 获取或生成洞穴装饰物
    const { stalagmites, mushrooms } = useMemo(() => {
      // 检查缓存中是否已存在该洞穴的装饰物
      if (!caveDecorationsCache.has(caveData.id)) {
        console.log(`为洞穴 ${caveData.id} 生成新的装饰物`);
        
        // 为该洞穴生成新的装饰物
        const stalagmiteCount = Math.floor(10 * caveSize);
        const stalagmites: React.ReactNode[] = [];
        
        // 使用固定种子，确保每次生成相同的结果
        const seed = caveData.id.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0);
        const pseudoRandom = (index: number) => {
          const x = Math.sin(seed * index) * 10000;
          return x - Math.floor(x);
        };
        
        // 生成石笋
        for (let i = 0; i < stalagmiteCount; i++) {
          const x = (pseudoRandom(i * 2) * 2 - 1) * width/2 * 0.8;
          const z = (pseudoRandom(i * 2 + 1) * 2 - 1) * depth/2 * 0.8;
          const stalagmiteHeight = 1 + pseudoRandom(i + 100) * 2;
          
          stalagmites.push(
            <mesh 
              key={`stalagmite-${i}`}
              position={[x, stalagmiteHeight/2, z]}
              castShadow
            >
              <coneGeometry args={[0.3 + pseudoRandom(i + 200) * 0.4, stalagmiteHeight, 5, 1, false, Math.PI]} />
              <meshStandardMaterial 
                color={new THREE.Color(0x554444 + Math.floor(pseudoRandom(i + 300) * 0x111100))}
                roughness={1}
              />
            </mesh>
          );
        }
        
        // 生成发光蘑菇
        const mushroomCount = Math.floor(8 * caveSize);
        const mushrooms: React.ReactNode[] = [];
        
        // Random colors for mushrooms
        const colors = [0x88ccff, 0x88ffcc, 0xccff88, 0xffcc88];
        
        for (let i = 0; i < mushroomCount; i++) {
          const x = (pseudoRandom(i * 3) * 2 - 1) * width/2 * 0.9;
          const z = (pseudoRandom(i * 3 + 1) * 2 - 1) * depth/2 * 0.9;
          const scale = 0.3 + pseudoRandom(i + 400) * 0.5;
          const colorIndex = Math.floor(pseudoRandom(i + 500) * colors.length);
          const color = colors[colorIndex];
          
          mushrooms.push(
            <group key={`mushroom-${i}`} position={[x, 0.01, z]}>
              {/* Stem */}
              <mesh position={[0, 0.3 * scale, 0]}>
                <cylinderGeometry args={[0.1 * scale, 0.15 * scale, 0.6 * scale, 8]} />
                <meshStandardMaterial color={0xddddcc} />
              </mesh>
              
              {/* Cap */}
              <mesh position={[0, 0.6 * scale, 0]}>
                <sphereGeometry args={[0.3 * scale, 8, 8, 0, Math.PI * 2, 0, Math.PI / 2]} />
                <meshStandardMaterial 
                  color={color} 
                  emissive={color} 
                  emissiveIntensity={1.5} 
                />
              </mesh>
              
              {/* Light source */}
              <pointLight 
                distance={5 + scale * 5} 
                intensity={0.8} 
                color={new THREE.Color(color)} 
                position={[0, 0.6 * scale, 0]} 
              />
            </group>
          );
        }
        
        // 将生成的装饰物存入缓存
        caveDecorationsCache.set(caveData.id, { stalagmites, mushrooms });
      }
      
      // 返回缓存中的装饰物
      return caveDecorationsCache.get(caveData.id)!;
    }, [caveData.id, caveSize, width, depth]);
    
    return (
      <group name="cave-interior">
        {/* Floor - positioned at ground level with adjusted rotation */}
        <mesh rotation={[-Math.PI/2, 0, 0]} position={[0, 0, 0]} receiveShadow>
          <primitive object={floorGeometry} />
          <primitive object={caveMaterial} attach="material" />
        </mesh>

        <primitive object={new AxesHelper(5)} position={[0, 0.1, 0]} />
        
        {/* 添加可见边界 */}
        <BoundaryMarkers />
        
        {/* 使用缓存的装饰物 */}
        {stalagmites}
        {mushrooms}
        
        {/* Cave exit with ladder/light */}
        <CaveExit 
          position={caveData.exitPosition} 
          onExitCave={onExitCave} 
        />
        
        {/* Cave-specific items */}
        {caveData.caveItems?.map((item) => {
          // 跳过已拾取的物品
          if (pickedItemIds.includes(item.id)) return null;
          
          return (
            <FloatingItem
              key={item.id}
              position={item.position}
              imagePath={
                item.type === 'weapon' ? weapon : 
                item.type === 'food' ? food : 
                item.type === 'shield' ? shield : treasure
              }
              type={item.type || 'default'}
              itemId={item.id}
            />
          );
        })}
      </group>
    );
  };
  
  return (
    <>
      {/* Cave-specific fog and lighting */}
      <group visible={isCave}>
        <fog attach="fog" args={["#111122", 10, 30 * caveSize]} />
        <ambientLight intensity={0.5} /> {/* Increased ambient light for better visibility */}
        <directionalLight position={[0, 10, 0]} intensity={0.3} /> {/* Add some directional light */}
      
      {/* Main cave mesh */}
      <CaveMesh />
    </group>
    </>
  );
};

// Main game scene
const GameScene: React.FC<Game25DProps> = ({ playerPosition, worldItems, width, height }) => {
  const positionRef = useRef<THREE.Vector3>(new THREE.Vector3(0, 0, 0));
  const [activeCaveId, setActiveCaveId] = useState<string>("surface");
  const lastEntranceRef = useRef<[number, number, number]>([0, 0, 0]);
  
  // 物品状态管理 - 跟踪已拾取的物品
  const { inventory } = React.useContext(GameContext);
  const pickedItemIds = useMemo(() => {
    return inventory.map(item => item.itemId);
  }, [inventory]);
  
  // 当前使用的边界状态
  const [currentBounds, setCurrentBounds] = useState({
    minX: -width / (4),  // 地面默认边界
    maxX: width / (4),
    minZ: -height / (4),
    maxZ: height / (4)
  });
  
  // 优先加载关键模型
  const { scene:tree } = useGLTF(PRELOAD_ASSETS.models.tree);
  const { nodes:stone } = useGLTF(PRELOAD_ASSETS.models.stone);
  const { scene:flower } = useGLTF(PRELOAD_ASSETS.models.flower);
  
  // Find active cave data
  const activeCave = useMemo(() => {
    return CAVES_DATA.find(cave => cave.id === activeCaveId) || CAVES_DATA[0];
  }, [activeCaveId]);
  
  // 根据当前环境更新边界
  useEffect(() => {
    if (activeCaveId !== 'surface') {
      // 计算洞穴边界 - 使用洞穴大小
      const caveSize = activeCave.size;
      setCurrentBounds({
        minX: -70 * caveSize,
        maxX: 70 * caveSize,
        minZ: -50 * caveSize,
        maxZ: 50 * caveSize
      });
    } else {
      // 恢复地面边界
      setCurrentBounds({
        minX: -width / (4),
        maxX: width / (4),
        minZ: -height / (4),
        maxZ: height / (4)
      });
    }
  }, [activeCaveId, activeCave, width, height]);
  
  // Handle entering a specific cave
  const handleEnterCave = useCallback((caveId: string) => {
    const cave = CAVES_DATA.find(c => c.id === caveId);
    if (cave) {
      // Save the entrance position for returning later
      lastEntranceRef.current = cave.entrancePosition;
      // Position the player properly in the cave - raised the z position to ensure player is above floor
      positionRef.current.set(0, 0.01, 5);
      setActiveCaveId(caveId);
    }
  }, []);
  
  // Handle exiting current cave
  const handleExitCave = useCallback(() => {
    // Restore player to the saved entrance position
    positionRef.current.set(
      lastEntranceRef.current[0], 
      lastEntranceRef.current[1], 
      lastEntranceRef.current[2]
    );
    setActiveCaveId('surface');
  }, []);
  
  // 创建石头数组
  const stonearray = useMemo(() => {
    if (!stone) return [];
    return [stone.st1_low003, stone.st2_low003, stone.st3_low003, stone.st4_low003];
  }, [stone]);
  
  // 生成装饰物和样本物品 - 使用useMemo确保不会重新生成
  const decorations = useMemo(() => 
    generateDecorations(width / 2, height / 2), 
    [width, height]
  );
  
  // Generate sample items - 使用useMemo确保不会重新生成
  const sampleItems = useMemo(() => [
    {
      id: 'sword-01',
      name: '武器-剑',
      position: { x: 10.5, y: 10.5 },
      type: 'weapon',
      imagePath: weapon
    },
    {
      id: 'apple-01',
      name: '食物-苹果',
      position: { x: -10.5, y: 10.5 },
      type: 'food',
      imagePath: food
    },
    {
      id: 'shield-01',
      name: '资源-盾牌',
      position: { x: 10.5, y: -10.5 },
      type: 'shield',
      imagePath: shield
    },
    {
      id: 'chest-01',
      name: '宝箱',
      position: { x: -10.5, y: -10.5 },
      type: 'treasure',
      imagePath: treasure
    },
  ], []);
  
  // Convert 2D coordinates to 3D space
  const to3D = useRef((x: number, y: number): [number, number, number] => {
    return [
      (x - width/2), 
      GROUND_LEVEL + 1, 
      (y - height/2)
    ];
  }).current;
  
  // Calculate game area bounds
  const surfaceBounds = useMemo(() => {
    return {
      minX: -width / (4),  // Left boundary
      maxX: width / (4),   // Right boundary
      minZ: -height / (4), // Top boundary
      maxZ: height / (4)   // Bottom boundary
    };
  }, [width, height]);
  
  // Add camera controller to follow player in both environments
  const CameraController = ({bounds}: {bounds: {minX: number; maxX: number; minZ: number; maxZ: number}}) => {
    const { camera } = useThree();
    const currentZoom = useRef(20);

    useFrame((delta) => {
      if (!positionRef.current) return;
      
      // 计算目标zoom值
      const targetZoom = activeCaveId === 'surface' ? 20 : 20/activeCave.size;
      
      // 使用线性插值平滑过渡zoom
      currentZoom.current = THREE.MathUtils.lerp(
        currentZoom.current,
        targetZoom,
        0.1 // 过渡速度系数，值越大过渡越快
      );

      if (activeCaveId === 'surface') {
        // Surface camera position
        camera.position.x = Math.max(bounds.minX+42.5, Math.min(bounds.maxX-42.5, positionRef.current.x));
        camera.position.y = 45;
        camera.position.z = Math.max(bounds.minZ+28.5, Math.min(bounds.maxZ-28.5, positionRef.current.z)) + 45;
        camera.lookAt(camera.position.x, camera.position.y-45, camera.position.z-45);
      } else {
        // Cave camera position
        camera.position.x = Math.max(bounds.minX+42.5*activeCave.size, Math.min(bounds.maxX-42.5*activeCave.size, positionRef.current.x));
        camera.position.y = 15*activeCave.size;
        camera.position.z = Math.max(bounds.minZ+29*activeCave.size, Math.min(bounds.maxZ-29*activeCave.size, positionRef.current.z)) + 15*activeCave.size;
        camera.lookAt(camera.position.x, camera.position.y-15*activeCave.size, camera.position.z-15*activeCave.size);
      }
      camera.zoom = currentZoom.current;
      camera.updateProjectionMatrix();
    });
    
    return null;
  };
  
  return (
    <>
      {/* Player character */}
      <Player playerPosRef={positionRef} bounds={currentBounds} isCave={activeCaveId !== "surface"}/>
      
      {/* Camera controller */}
      <CameraController bounds={currentBounds}/>
      
      {/* Orthographic Camera */}
      <OrthographicCamera 
        makeDefault
        zoom={20}
        near={0.1}
        far={1000}
      />
      
      {/* Render either the surface world or a specific cave */}
        {/* Underground cave environment */}
        <Cave 
          isCave={activeCaveId !== "surface"}
          caveData={activeCave}
          onExitCave={handleExitCave}
          pickedItemIds={pickedItemIds}
        />
        {/* Surface world environment */}
        <group visible={activeCaveId === "surface"}>
          {/* Surface lighting */}
          <ambientLight intensity={0.8} />
          <directionalLight position={[0, 20, 0]} intensity={0.7} castShadow />
          
          {/* Helper */}
          <primitive object={new AxesHelper(5)} position={[0, 0.02, 0]} />
          
          {/* Ground */}
          <Ground bounds={surfaceBounds} />
          
          {/* Cave entrances */}
          {CAVES_DATA.map(cave => (
            <CaveEntrance 
              key={cave.id}
              position={cave.entrancePosition}
              caveId={cave.id}
              onEnterCave={handleEnterCave}
            />
          ))}
          
          {/* World elements */}
          <primitive object={stonearray[0]} position={[-10, 0, 10]} scale={10} rotation={[0, Math.PI/2, 0]}/>
          
          {/* World decorations */}
          {decorations.map((decoration) => {
            // Keep decorations within boundaries
            const decorX = Math.min(surfaceBounds.maxX - 1, Math.max(surfaceBounds.minX + 1, decoration.position[0]));
            const decorZ = Math.min(surfaceBounds.maxZ - 1, Math.max(surfaceBounds.minZ + 1, decoration.position[2]));
            
            // Here's the key part - pass the right object based on decoration type
            const decorObject = decoration.type === 'tree' ? tree : 
                                decoration.type === 'rock' ? stonearray[Math.floor(Math.random() * stonearray.length)] : 
                                flower;
                               
            return (
              <Decoration
                key={decoration.id}
                position={[decorX, decoration.position[1], decorZ]}
                type={decoration.type}
                model={decorObject}  // Pass the correct object based on type
                rotationY={decoration.rotationY}
              />
            );
          })}
          
          {/* Surface items */}
          {worldItems.map((item) => {
            // 跳过已拾取的物品
            if (pickedItemIds.includes(item.id)) return null;
            
            if (item.position && item.position.x && item.position.y) {
              const itemPos = to3D(item.position.x, item.position.y);
              
              if (item.imagePath) {
                return (
                  <FloatingItem
                    key={item.id}
                    position={itemPos}
                    imagePath={item.imagePath}
                    type={item.type}
                    itemId={item.id}
                  />
                );
              }
              
              return (
                <WorldItem 
                  key={item.id}
                  name={item.name}
                  position={itemPos}
                />
              );
            }
            return null;
          })}
          
          {/* Sample items */}
          {sampleItems.map((item) => {
            // 跳过已拾取的物品
            if (pickedItemIds.includes(item.id)) return null;
            
            if (item.position && item.position.x && item.position.y) {
              const itemPos = to3D(item.position.x, item.position.y);
              return (
                <FloatingItem
                  key={item.id}
                  position={itemPos}
                  imagePath={item.imagePath}
                  type={item.type}
                  itemId={item.id}
                />
              );
            }
            return null;
          })}
        </group>
    </>
  );
};

// Game25D main component
const Game25D: React.FC<Game25DProps> = (props) => {
  const containerRef = useRef<HTMLDivElement>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [isGameStarted, setIsGameStarted] = useState(false);
  const [fadeState, setFadeState] = useState<'in' | 'out' | 'none'>('none');
  const [sceneReady, setSceneReady] = useState(false);
  
  // 玩家库存和状态 - 使用useRef确保状态持久化
  const [inventory, setInventory] = useState<InventoryItem[]>([]);
  const inventoryRef = useRef<InventoryItem[]>(inventory);
  
  // 同步库存状态到ref
  useEffect(() => {
    inventoryRef.current = inventory;
  }, [inventory]);
  
  const [playerStats, setPlayerStats] = useState<PlayerStats>({
    health: 100,
    maxHealth: 100,
    attack: 1,
    defense: 1,
    speed: 1
  });
  
  // 物品拾取消息
  const [pickupMessage, setPickupMessage] = useState<string | null>(null);
  const pickupMessageTimeoutRef = useRef<NodeJS.Timeout | null>(null);
  
  // 添加物品到库存
  const addToInventory = useCallback((itemId: string) => {
    // 检查物品是否存在
    if (!ITEMS_DATA[itemId]) {
      console.warn(`尝试添加不存在的物品: ${itemId}`);
      return false;
    }
    
    // 检查物品是否已在库存中
    const currentInventory = inventoryRef.current;
    const existingItem = currentInventory.find(item => item.itemId === itemId);
    
    // 如果是不可堆叠物品且已存在，则不重复添加
    if (existingItem && !ITEMS_DATA[itemId].stackable) {
      console.log(`物品已在库存中: ${itemId}`);
      return true; // 返回true以便UI显示成功
    }
    
    const itemData = ITEMS_DATA[itemId];
    
    setInventory(prev => {
      // 如果物品可堆叠，检查是否已有该物品
      if (itemData.stackable) {
        const existingItemIndex = prev.findIndex(item => item.itemId === itemId);
        
        if (existingItemIndex >= 0) {
          // 已有该物品，检查是否达到最大堆叠数量
          const existingItem = prev[existingItemIndex];
          if (existingItem.quantity < itemData.maxStack) {
            // 可以堆叠
            const newInventory = [...prev];
            newInventory[existingItemIndex] = {
              ...existingItem,
              quantity: existingItem.quantity + 1
            };
            return newInventory;
          }
          return prev; // 已达到最大堆叠数量，不再添加
        }
      }
      
      // 添加新物品
      return [...prev, { itemId, quantity: 1 }];
    });
    
    // 应用物品效果
    if (itemData.effects) {
      setPlayerStats(prev => {
        const newStats = { ...prev };
        
        // 应用各种属性效果
        if (itemData.effects.health) {
          newStats.health = Math.min(prev.health + itemData.effects.health, prev.maxHealth);
        }
        
        if (itemData.effects.attack) {
          newStats.attack += itemData.effects.attack;
        }
        
        if (itemData.effects.defense) {
          newStats.defense += itemData.effects.defense;
        }
        
        if (itemData.effects.speed) {
          newStats.speed += itemData.effects.speed;
        }
        
        return newStats;
      });
    }
    
    return true;
  }, []);
  
  // 从库存中移除物品
  const removeFromInventory = useCallback((itemId: string, quantity: number = 1) => {
    let success = false;
    
    setInventory(prev => {
      const existingItemIndex = prev.findIndex(item => item.itemId === itemId);
      
      if (existingItemIndex < 0) {
        return prev; // 物品不存在
      }
      
      const existingItem = prev[existingItemIndex];
      
      if (existingItem.quantity <= quantity) {
        // 移除整个物品
        success = true;
        return prev.filter(item => item.itemId !== itemId);
      } else {
        // 减少数量
        success = true;
        const newInventory = [...prev];
        newInventory[existingItemIndex] = {
          ...existingItem,
          quantity: existingItem.quantity - quantity
        };
        return newInventory;
      }
    });
    
    return success;
  }, []);
  
  // 显示物品拾取消息
  const showItemPickupMessage = useCallback((itemName: string) => {
    setPickupMessage(`已拾取: ${itemName}`);
    
    // 清除之前的定时器
    if (pickupMessageTimeoutRef.current) {
      clearTimeout(pickupMessageTimeoutRef.current);
    }
    
    // 设置新的定时器，3秒后清除消息
    pickupMessageTimeoutRef.current = setTimeout(() => {
      setPickupMessage(null);
      pickupMessageTimeoutRef.current = null;
    }, 3000);
  }, []);
  
  // 资源加载完成回调
  const handleAssetsLoaded = useCallback(() => {
    console.log("所有游戏资源加载完成!");
    // 标记场景已准备好，但不立即显示
    setSceneReady(true);
  }, []);
  
  // 开始游戏回调 - 添加淡入效果
  const handleStartGame = useCallback(() => {
    // 开始淡出加载界面
    setFadeState('out');
    
    // 设置短暂延迟让场景预热
    setTimeout(() => {
      setIsGameStarted(true);
      
      // 设置另一个小延迟后移除加载界面
      setTimeout(() => {
        setIsLoading(false);
        // 开始淡入游戏界面
        setFadeState('in');
      }, 100);
    }, 300);
  }, []);
  
  // 立即开始游戏回调 - 也添加淡入效果
  const handleStartImmediately = useCallback(() => {
    console.log("用户选择立即开始游戏，继续加载资源中...");
    setFadeState('out');
    
    setTimeout(() => {
      setIsGameStarted(true);
      setTimeout(() => {
        setIsLoading(false);
        setFadeState('in');
      }, 100);
    }, 300);
  }, []);
  
  // 提供游戏上下文值
  const gameContextValue = useMemo(() => ({
    inventory,
    playerStats,
    addToInventory,
    removeFromInventory,
    showItemPickupMessage
  }), [inventory, playerStats, addToInventory, removeFromInventory, showItemPickupMessage]);

  return (
    <div 
      ref={containerRef}
      style={{ 
        width: '100%', 
        height: '100%',
        position: 'relative',
        overflow: 'hidden'
      }}
    >
      {/* 游戏画布 - 改为始终渲染，但可见性由CSS控制 */}
      <GameContext.Provider value={gameContextValue}>
        <Canvas 
          shadows 
          frameloop={isGameStarted || sceneReady ? "always" : "demand"}
          dpr={[1, 2]}
          style={{
            position: 'absolute',
            top: 0,
            left: 0,
            width: '100%',
            height: '100%',
            display: 'block',
            opacity: fadeState === 'in' ? 1 : 0,
            transition: 'opacity 500ms ease-in-out',
            visibility: isGameStarted ? 'visible' : 'hidden'
          }}
        >
          <Suspense fallback={null}>
            <AssetPreloader onLoaded={handleAssetsLoaded} />
            {/* 始终渲染GameScene，但仅在需要时可见 */}
          <GameScene {...props} />
          </Suspense>
        </Canvas>
      </GameContext.Provider>
      
      {/* 加载界面 - 添加淡出效果 */}
      {isLoading && (
        <div style={{
          position: 'absolute',
          top: 0,
          left: 0,
          width: '100%',
          height: '100%',
          opacity: fadeState === 'out' ? 0 : 1,
          transition: 'opacity 500ms ease-in-out',
          zIndex: 1000,
          pointerEvents: fadeState === 'out' ? 'none' : 'auto',
        }}>
          <LoadingScreen 
            onStartGame={handleStartGame} 
            onStartImmediately={handleStartImmediately} 
          />
        </div>
      )}
      
      {/* Game UI - 添加淡入效果 */}
      {isGameStarted && (
      <div style={{
        position: 'absolute',
        bottom: '10px',
        left: '10px',
        padding: '10px',
        background: 'rgba(0,0,0,0.5)',
        color: 'white',
        borderRadius: '5px',
        fontFamily: 'Arial, sans-serif',
        fontSize: '14px',
        pointerEvents: 'none',
          zIndex: 100,
          opacity: fadeState === 'in' ? 1 : 0,
          transition: 'opacity 500ms ease-in-out',
      }}>
        <div>WASD: 移动角色</div>
        <div>SHIFT: 加速移动</div>
        <div>空格: 与物体交互</div>
        <div>E: 拾取物品</div>
      </div>
      )}
      
      {/* 物品拾取消息 */}
      {pickupMessage && (
        <div style={{
          position: 'absolute',
          top: '20%',
          left: '50%',
          transform: 'translateX(-50%)',
          padding: '10px 20px',
          background: 'rgba(0,0,0,0.7)',
          color: '#ffffff',
          borderRadius: '5px',
          fontFamily: 'Arial, sans-serif',
          fontSize: '18px',
          fontWeight: 'bold',
          zIndex: 1000,
          animation: 'fadeInOut 3s ease-in-out'
        }}>
          {pickupMessage}
        </div>
      )}
      
      {/* 库存界面 - 按I键显示/隐藏 */}
      {isGameStarted && inventory.length > 0 && (
        <div style={{
          position: 'absolute',
          top: '10px',
          right: '10px',
          padding: '10px',
          background: 'rgba(0,0,0,0.7)',
          color: 'white',
          borderRadius: '5px',
          fontFamily: 'Arial, sans-serif',
          fontSize: '14px',
          zIndex: 100,
          opacity: fadeState === 'in' ? 0.8 : 0,
          transition: 'opacity 500ms ease-in-out',
          minWidth: '150px'
        }}>
          <div style={{ fontWeight: 'bold', marginBottom: '5px', borderBottom: '1px solid #555' }}>库存</div>
          {inventory.map((item, index) => {
            const itemData = ITEMS_DATA[item.itemId];
            if (!itemData) return null;
            
            return (
              <div key={index} style={{ 
                display: 'flex', 
                alignItems: 'center', 
                marginBottom: '3px',
                color: 
                  itemData.rarity === 'common' ? 'white' :
                  itemData.rarity === 'uncommon' ? '#44ff44' :
                  itemData.rarity === 'rare' ? '#4444ff' :
                  itemData.rarity === 'epic' ? '#aa44ff' : '#ffaa44'
              }}>
                <span style={{ flex: 1 }}>{itemData.name}</span>
                {item.quantity > 1 && <span>x{item.quantity}</span>}
              </div>
            );
          })}
        </div>
      )}
      
      {/* 玩家状态 */}
      {isGameStarted && (
        <div style={{
          position: 'absolute',
          top: '10px',
          left: '10px',
          padding: '10px',
          background: 'rgba(0,0,0,0.7)',
          color: 'white',
          borderRadius: '5px',
          fontFamily: 'Arial, sans-serif',
          fontSize: '14px',
          zIndex: 100,
          opacity: fadeState === 'in' ? 0.8 : 0,
          transition: 'opacity 500ms ease-in-out',
        }}>
          <div style={{ fontWeight: 'bold', marginBottom: '5px', borderBottom: '1px solid #555' }}>状态</div>
          <div>生命: {playerStats.health}/{playerStats.maxHealth}</div>
          <div>攻击: {playerStats.attack}</div>
          <div>防御: {playerStats.defense}</div>
          <div>速度: {playerStats.speed}</div>
        </div>
      )}
      
      <style>
        {`
          @keyframes fadeInOut {
            0% { opacity: 0; transform: translateY(-20px) translateX(-50%); }
            10% { opacity: 1; transform: translateY(0) translateX(-50%); }
            80% { opacity: 1; }
            100% { opacity: 0; }
          }
        `}
      </style>
    </div>
  );
};

export default Game25D; 