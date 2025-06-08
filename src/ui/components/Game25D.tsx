import React, { useRef, useEffect, useState, useMemo, useCallback } from 'react';
import * as THREE from 'three';
import { Canvas, useFrame, useThree } from '@react-three/fiber';
import { OrthographicCamera, Billboard, useTexture, useGLTF, useAnimations, useFBX } from '@react-three/drei';
import { TGALoader } from 'three-stdlib';
import { AxesHelper } from 'three';
import ground_stone from '@/ui/assets/textures/ground_stone.png';
import ground_grass from '@/ui/assets/textures/ground_grass.png';
import weapon from '@/ui/assets/items/W_Throw001.png';
import food from '@/ui/assets/items/food.png';
import shield from '@/ui/assets/items/shield.png';
import treasure from '@/ui/assets/items/treasure.png';

interface Game25DProps {
  width: number;
  height: number;
  playerPosition: { x: number, y: number };
  worldItems: Array<{ id: string; name: string; position: { x: number, y: number }; type?: string; imagePath?: string }>;
}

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

// 使用基本几何体而非纹理的玩家组件
const Player = ({ playerPos, bounds }: { 
  playerPos: [number, number, number]; 
  bounds: {minX: number; maxX: number; minZ: number; maxZ: number} 
}) => {
  const { camera } = useThree();
  const { scene:pikachu, animations } = useGLTF('src/ui/assets/models/pikachu/pikachu.gltf');
  const actions = useAnimations(animations, pikachu);
  const [direction, setDirection] = useState<DirectionType>(Direction.DOWN);
  const [isMoving, setIsMoving] = useState(false);
  const groupRef = useRef<THREE.Group>(null!);
  let rotation = 0;
  
  // 目标位置和移动速度
  const moveSpeed = useRef(0.1);  // 增加移动速度
  const currentPos = useRef(new THREE.Vector3(...playerPos));

  // 键盘状态
  const keysRef = useRef({
    w: false,
    a: false,
    s: false,
    d: false
  });
  
  // 当外部位置改变时，更新玩家位置
  useEffect(() => {
    // 只在组件初始化或外部强制位置更新时同步
    if (Math.abs(currentPos.current.x - playerPos[0]) > 1 || 
        Math.abs(currentPos.current.z - playerPos[2]) > 1) {
      currentPos.current.set(playerPos[0], playerPos[1], playerPos[2]);
      if (groupRef.current) {
        groupRef.current.position.set(playerPos[0], playerPos[1], playerPos[2]);
      }
    }
  }, [playerPos]);
  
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
      
      // 使用当前位置计算新位置
      currentPos.current.add(moveVector);
      
      // 设置边界限制
      currentPos.current.x = Math.max(bounds.minX, Math.min(bounds.maxX, currentPos.current.x));
      currentPos.current.z = Math.max(bounds.minZ, Math.min(bounds.maxZ, currentPos.current.z));
      
      // 直接更新group位置，避免使用状态更新的延迟
      if (groupRef.current) {
        groupRef.current.position.copy(currentPos.current);
        pikachu.rotation.set(0, rotation, 0);
        camera.position.set(currentPos.current.x, currentPos.current.y+45, currentPos.current.z+45);
        camera.lookAt(currentPos.current.x, currentPos.current.y-15, currentPos.current.z-15);
      }
    } else {
      actions.actions['Idle']?.play();
      actions.actions['Walking']?.stop();
      // 即使不移动，也要确保group位置与currentPos一致
      if (groupRef.current) {
        groupRef.current.position.copy(currentPos.current);
      }
    }
  });
    
  // 使用导入的3D模型来代替精灵图
  return (
    <group ref={groupRef} position={playerPos} scale={2.2}>
      <primitive object={pikachu}  scale={2.5} />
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
  const groundWidth = bounds.maxX - bounds.minX + 84;
  const groundDepth = bounds.maxZ - bounds.minZ + 60;
  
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
    const markers = [];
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
const Decoration = ({ position, type, tree, rotationY }: { position: [number, number, number], type: string, tree: THREE.Object3D, rotationY: number }) => {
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
      scale = 1;
      color = '#32cd32';
      break;
  }
  
  return (
    <group position={position}>
      <Billboard follow={true} scale={scale}>
        {type === 'tree' && (
          // <>
          //   {/* 树干 */}
          //   <mesh position={[0, 1, 0]}>
          //     <cylinderGeometry args={[0.2, 0.3, 2, 8]} />
          //     <meshStandardMaterial color="#8b4513" />
          //   </mesh>
            
          //   {/* 树冠 */}
          //   <mesh position={[0, 2.2, 0]}>
          //     <coneGeometry args={[1.2, 2, 8]} />
          //     <meshStandardMaterial color="#006400" />
          //   </mesh>
          // </>
          <primitive object={tree.clone()} scale={25} rotation={[0, rotationY, 0]}/>
        )}
        
        {type === 'rock' && (
          <primitive object={tree.clone()} scale={10} rotation={[0, rotationY, 0]}/>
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
const generateDecorations = () => {
  const decorations = [];
  const types = ['tree', 'rock', 'grass'];
  
  // 生成50个随机装饰
  for (let i = 0; i < 50; i++) {
    const x = Math.random() * 100 - 50;
    const z = Math.random() * 100 - 50;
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
const FloatingItem = ({ position, imagePath, type = 'default' }: { 
  position: [number, number, number]; 
  imagePath: string;
  type?: string;
}) => {
  // 引用和动画状态
  const groupRef = useRef<THREE.Group>(null!);
  const billboardRef = useRef<any>(null!);
  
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
    
    return settings;
  }, [type]);
  
  // 加载图片纹理
  const texture = useTexture(imagePath);
  
  // 动画系统
  useFrame((state, delta) => {
    if (groupRef.current) {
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
    }
  });
  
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
          intensity={0.5} 
          color={itemSettings.color} 
          position={[0, 0, 0.1]} 
        />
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

// 主游戏场景
const GameScene: React.FC<Game25DProps> = ({ playerPosition, worldItems, width, height }) => {
  const bush = useFBX('src/ui/assets/models/items/bush/bush.FBX');
  const bamboo = useFBX('src/ui/assets/models/items/bamboo/bamboo.FBX');
  const hemp = useFBX('src/ui/assets/models/items/hemp/hemp.FBX');
  const {scene:tree} = useGLTF('src/ui/assets/models/items/lowpoly_tree/lowpoly_tree.gltf');
  const {nodes:stone} = useGLTF('src/ui/assets/models/items/stone/stone.gltf');
  const {scene:flower} = useGLTF('src/ui/assets/models/items/flower/flower.gltf');
  const stonearray = [stone.st1_low003, stone.st2_low003, stone.st3_low003, stone.st4_low003]
  const loader = new TGALoader();
  loader.setPath('src/ui/assets/models/items/');
  const bambooTexture = loader.load('bamboo/diffuse.tga');
  const bushTexture = loader.load('bush/diffuse.tga');
  const hempTexture = loader.load('hemp/diffuse.tga');
  bamboo.traverse((child) => {
    if (child instanceof THREE.Mesh) {
      child.material.map = bambooTexture;
    }
  });
  bush.traverse((child) => {
    if (child instanceof THREE.Mesh) {
      child.material.map = bushTexture;
    }
  });
  hemp.traverse((child) => {
    if (child instanceof THREE.Mesh) {
      child.material.map = hempTexture;
    }
  });
  const [decorations] = useState(() => generateDecorations());
  // 添加示例物品
  const [sampleItems] = useState(() => [
    {
      id: 'sword-01',
      name: '武器-剑',
      position: { x: width/4 * 0.25, y: height/4 * 0.25 },
      type: 'weapon',
      imagePath: weapon
    },
    {
      id: 'apple-01',
      name: '食物-苹果',
      position: { x: width/4 * 0.75, y: height/4 * 0.25 },
      type: 'food',
      imagePath: food
    },
    {
      id: 'shield-01',
      name: '资源-盾牌',
      position: { x: width/4 * 0.25, y: height/4 * 0.75 },
      type: 'shield',
      imagePath: shield
    },
    {
      id: 'chest-01',
      name: '宝箱',
      position: { x: width/4 * 0.75, y: height/4 * 0.75 },
      type: 'treasure',
      imagePath: treasure
    },
  ]);
  
  // 转换2D坐标到3D空间 - 根据容器尺寸动态调整
  const to3D = useRef((x: number, y: number): [number, number, number] => {
    return [
      (x - width/2), 
      GROUND_LEVEL + 1, 
      (y - height/2)
    ];
  }).current;
  
  // 计算游戏区域边界，确保与容器边缘对齐
  const bounds = useMemo(() => {
    return {
      minX: -width / (4 ),  // 左边界
      maxX: width / (4 ),   // 右边界
      minZ: -height / (4 ), // 上边界
      maxZ: height / (4)   // 下边界
    };
  }, [width, height]);
  
  return (
    <>
      <ambientLight intensity={0.8} />
      <directionalLight position={[0, 20, 0]} intensity={0.7} castShadow />

      {/* 添加坐标轴辅助线（X轴红色，Y轴绿色，Z轴蓝色） */}
      <primitive object={new AxesHelper(5)} position={[0, 0.02, 0]} />

      {/* 玩家精灵 */}
      <Player playerPos={[0, 0, 0]} bounds={bounds} />
      
      {/* 使用正交相机创建自上而下的鸟瞰视角，动态适应容器尺寸 */}
      <OrthographicCamera 
        makeDefault
        position={[0, 15, 0]} 
        rotation={[-Math.PI/4, 0, 0]}
        zoom={20}
        near={0.1}
        far={1000}
      />
      
      {/* 游戏地面 - 尺寸与边界匹配 */}
      <Ground bounds={bounds} />
      
      <primitive object={bamboo} position={[10, 0, 10]} scale={0.08} rotation={[0, Math.PI/2, 0]}/>
      <primitive object={bush} position={[-10, 0, -10]} scale={0.1} rotation={[0, 0, 0]}/>
      <primitive object={hemp} position={[10, 0, -10]} scale={0.1} rotation={[0, Math.PI/2, 0]}/>
      <primitive object={stonearray[0]} position={[10, 0, 10]} scale={0.01} rotation={[0, Math.PI/2, 0]}/>
      {/* 世界装饰 - 根据边界生成 */}
      {decorations.map((decoration) => {
        // 将装饰物限制在边界内
        const x = Math.min(bounds.maxX - 1, Math.max(bounds.minX + 1, decoration.position[0]));
        const z = Math.min(bounds.maxZ - 1, Math.max(bounds.minZ + 1, decoration.position[2]));
        return (
          <Decoration
            key={decoration.id}
            position={[x, decoration.position[1], z]}
            type={decoration.type}
            tree={(decoration.type === 'tree') ? tree : (decoration.type === 'rock') ? stonearray[Math.floor(Math.random() * stonearray.length)] : flower}
            rotationY={decoration.rotationY}
          />
        );
      })}
      
      {/* 游戏物品 */}
      {worldItems.map((item) => {
        if (item.position && item.position.x && item.position.y) {
          const itemPos = to3D(item.position.x, item.position.y);
          
          // 如果有图片路径，使用FloatingItem组件渲染
          if (item.imagePath) {
            return (
              <FloatingItem
                key={item.id}
                position={itemPos}
                imagePath={item.imagePath}
                type={item.type}
              />
            );
          }
          
          // 否则使用默认的WorldItem组件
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
      
      {/* 示例物品 */}
      {sampleItems.map((item) => {
        if (item.position && item.position.x && item.position.y) {
          const itemPos = to3D(item.position.x, item.position.y);
          return (
            <FloatingItem
              key={item.id}
              position={itemPos}
              imagePath={item.imagePath}
              type={item.type}
            />
          );
        }
        return null;
      })}
    </>
  );
};

// 游戏主组件
const Game25D: React.FC<Game25DProps> = (props) => {
  const containerRef = useRef<HTMLDivElement>(null);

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
      <Canvas 
        shadows 
        dpr={[1, 2]}
        style={{
          position: 'absolute',
          top: 0,
          left: 0,
          width: '100%',
          height: '100%',
          display: 'block'
        }}
      >
        <GameScene {...props} />
      </Canvas>
      
      {/* 游戏UI */}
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
        zIndex: 100
      }}>
        <div>WASD: 移动角色</div>
        <div>空格: 交互</div>
      </div>
    </div>
  );
};

export default Game25D; 