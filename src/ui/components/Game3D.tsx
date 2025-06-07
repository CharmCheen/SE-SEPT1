import React, { useRef, useEffect, useState, createContext, useContext } from 'react';
import * as THREE from 'three';
import { useThree, Canvas, useFrame } from '@react-three/fiber';
import { OrbitControls, Text, useTexture, PerspectiveCamera } from '@react-three/drei';

// 扩展Three.js状态类型
declare module '@react-three/fiber' {
  interface ThreeStoreState {
    viewMode?: ViewModeType;
    setViewMode?: (mode: ViewModeType) => void;
    playerRef?: any;
    setPlayerRef?: (ref: any) => void;
  }
}

interface Room3DProps {
  width: number;
  height: number;
  playerPosition: { x: number, y: number };
  roomItems: Array<{ name: string; description: string; weight: number; }>;
  itemPositions: { [name: string]: { x: number, y: number } };
}

// 视角模式枚举
const ViewMode = {
  FREE: 'FREE', // 自由视角
  THIRD_PERSON: 'THIRD_PERSON', // 第三人称
  FIRST_PERSON: 'FIRST_PERSON'  // 第一人称
} as const;

type ViewModeType = typeof ViewMode[keyof typeof ViewMode];

// 创建上下文
interface RoomContextType {
  viewMode: ViewModeType;
  setViewMode: (mode: ViewModeType) => void;
  playerRef: any;
  setPlayerRef: (ref: any) => void;
}

const RoomContext = createContext<RoomContextType>({
  viewMode: ViewMode.FREE,
  setViewMode: () => {},
  playerRef: null,
  setPlayerRef: () => {}
});

// Player character component with 3D model
const Player = ({ position }: { position: [number, number, number] }) => {
  // Player 组件中管理状态和 3D 对象引用的核心变量
  const mesh = useRef<THREE.Mesh>(null!); // 引用玩家的 3D 身体网格（用于操作模型属性）
  const [playerPos, setPlayerPos] = useState<[number, number, number]>(position); // 当前玩家位置状态（触发重渲染）
  const targetPos = useRef<THREE.Vector3>(new THREE.Vector3(...position)); // 平滑移动的目标位置（Three.js 向量）
  const [direction, setDirection] = useState<[number, number, number]>([0, 0, -1]); // 玩家朝向方向（默认朝 -Z 轴）
  const playerGroup = useRef<THREE.Group>(null!); // 玩家所有 3D 对象的容器（统一管理位置/旋转）
  const cameraRef = useRef<THREE.PerspectiveCamera>(null!); // 第一人称视角相机引用
  
  // 移动相关状态
  const moveKeys = useRef({
    forward: false,
    backward: false,
    left: false,
    right: false
  });
  const movementSpeed = useRef(0.15);  // 较低的基础速度，支持加速度
  const maxSpeed = useRef(0.3);        // 最大移动速度
  const acceleration = useRef(0.01);   // 加速度
  const deceleration = useRef(0.05);   // 减速度
  const currentSpeed = useRef(0);      // 当前速度
  
  // 鼠标旋转控制
  const [rotation, setRotation] = useState<[number, number, number]>([0, 0, 0]);
  const lastMousePosition = useRef({ x: 0, y: 0 });
  const isFirstMouseMove = useRef(true);
  
  // 使用上下文
  const { viewMode, setViewMode, setPlayerRef } = useContext(RoomContext);
  
  // 注册到上下文，便于场景访问
  useEffect(() => {
    if (playerGroup.current) {
      setPlayerRef({
        position: playerPos,
        direction,
        ref: playerGroup,
        rotation,
        cameraRef
      });
    }
  }, [playerPos, direction, setPlayerRef, rotation]);
  
  // 鼠标控制第一人称视角 - 修改为直接移动控制
  useEffect(() => {
    if (viewMode !== ViewMode.FIRST_PERSON) return;
    
    const handleMouseMove = (e: MouseEvent) => {
      if (viewMode !== ViewMode.FIRST_PERSON) return;
      
      // 忽略第一次鼠标移动，防止视角突变
      if (isFirstMouseMove.current) {
        isFirstMouseMove.current = false;
        lastMousePosition.current = { x: e.clientX, y: e.clientY };
        return;
      }
      
      // 计算鼠标移动差值
      const deltaX = e.clientX - lastMousePosition.current.x;
      const deltaY = e.clientY - lastMousePosition.current.y;
      lastMousePosition.current = { x: e.clientX, y: e.clientY };
      
      // 减小移动灵敏度
      const sensitivity = 0.002;
      
      // 更新旋转角度 (水平旋转是Y轴，垂直旋转是X轴)
      setRotation(prev => [
        // 限制垂直视角范围 (-Math.PI/2 到 Math.PI/2)
        Math.max(-Math.PI/2, Math.min(Math.PI/2, prev[0] - deltaY * sensitivity)),
        prev[1] - deltaX * sensitivity,
        0
      ]);
    };
    
    // 鼠标进入Canvas时重置firstMouseMove标记
    const handleMouseEnter = () => {
      isFirstMouseMove.current = true;
    };
    
    // 设置指针锁定和样式
    const canvas = document.querySelector('canvas');
    if (canvas) {
      canvas.style.cursor = 'grab';
      canvas.addEventListener('mousemove', handleMouseMove);
      canvas.addEventListener('mouseenter', handleMouseEnter);
    }
    
    return () => {
      if (canvas) {
        canvas.style.cursor = 'default';
        canvas.removeEventListener('mousemove', handleMouseMove);
        canvas.removeEventListener('mouseenter', handleMouseEnter);
      }
    };
  }, [viewMode]);
  
  // 移动动画和平滑处理
  useFrame((state) => {
    if (mesh.current) {
      // 根据移动方向设置人物朝向
      if (viewMode !== ViewMode.FIRST_PERSON) {
        // 计算朝向角度 - 使用arctan2从方向向量计算角度
        const directionVector = new THREE.Vector3(direction[0], 0, direction[2]);
        if (directionVector.length() > 0.1) { // 只有在有明显移动方向时才旋转
          // 计算旋转角度 (arctan2(z, x)得到相对于x轴的角度)
          const targetRotation = Math.atan2(directionVector.z, directionVector.x);
          // 平滑转向
          mesh.current.rotation.y = THREE.MathUtils.lerp(
            mesh.current.rotation.y,
            targetRotation + Math.PI/2, // 调整为朝向移动方向
            0.1
          );
        }
      }
      
      // 上下浮动动画（第一人称时停用）
      if (viewMode !== ViewMode.FIRST_PERSON) {
        const t = state.clock.getElapsedTime();
        mesh.current.position.y = Math.sin(t * 2) * 0.1 + 1;
      }
    }
    
    // 在第一人称视角下更新摄像机旋转
    if (viewMode === ViewMode.FIRST_PERSON && cameraRef.current) {
      cameraRef.current.rotation.x = rotation[0]*0.4;
      cameraRef.current.rotation.y = rotation[1];
      cameraRef.current.rotation.z = rotation[2];
      
      // 更新摄像机矩阵以确保世界方向正确计算
      cameraRef.current.updateMatrixWorld(true);
      
      // 更新方向向量，用于移动
      const lookDir = new THREE.Vector3();
      cameraRef.current.getWorldDirection(lookDir);
      lookDir.y = 0; // 限制垂直移动
      lookDir.normalize();
      
      // 将视角朝向设为移动方向，这样W移动就是视角方向
      setDirection([lookDir.x, 0, lookDir.z]);
    }
    
    // 处理平滑移动
    const moveVector = new THREE.Vector3(0, 0, 0);
    const { forward, backward, left, right } = moveKeys.current;
    
    // 更新加速度
    if (forward || backward || left || right) {
      // 有按键按下，加速
      currentSpeed.current = Math.min(
        maxSpeed.current, 
        currentSpeed.current + acceleration.current
      );
    } else {
      // 无按键，减速
      currentSpeed.current = Math.max(
        0, 
        currentSpeed.current - deceleration.current
      );
    }
    
    // 根据当前方向和键盘输入计算移动向量
    if (currentSpeed.current > 0) {
      // 创建前进方向向量
      const forwardVector = new THREE.Vector3(direction[0], 0, direction[2]).normalize();
      
      // 创建右方向向量 (叉乘得到垂直于前进方向的向量)
      const rightVector = new THREE.Vector3().crossVectors(
        new THREE.Vector3(0, 1, 0), 
        forwardVector
      ).normalize();
      
      // 根据按键状态添加移动分量
      if (forward) moveVector.add(forwardVector.clone().multiplyScalar(currentSpeed.current));
      if (backward) moveVector.add(forwardVector.clone().multiplyScalar(-currentSpeed.current));
      if (left) moveVector.add(rightVector.clone().multiplyScalar(-currentSpeed.current));
      if (right) moveVector.add(rightVector.clone().multiplyScalar(currentSpeed.current));
      
      // 如果有移动分量，则归一化
      if (moveVector.length() > 0) {
        moveVector.normalize().multiplyScalar(currentSpeed.current);
      }
      // 更新目标位置
      targetPos.current.x += moveVector.x;
      targetPos.current.z += moveVector.z;
      
      // 限制在房间边界内
      targetPos.current.x = Math.max(-9.5, Math.min(9.5, targetPos.current.x));
      targetPos.current.z = Math.max(-9.5, Math.min(9.5, targetPos.current.z));
    }
    
    // 当前位置向目标位置平滑插值移动
    const currentPosition = new THREE.Vector3(playerPos[0], playerPos[1], playerPos[2]);
    currentPosition.lerp(targetPos.current, 0.1);
    
    // 只有当位置变化明显时才更新状态，减少不必要的重渲染
    const distanceSquared = currentPosition.distanceToSquared(new THREE.Vector3(...playerPos));
    if (distanceSquared > 0.0001) {
      setPlayerPos([currentPosition.x, playerPos[1], currentPosition.z]);
    }
  });

  // 处理键盘输入
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      switch (e.key.toLowerCase()) {
        case 'w':
          moveKeys.current.forward = true;
          break;
        case 's':
          moveKeys.current.backward = true;
          break;
        case 'a':
          moveKeys.current.left = true;
          break;
        case 'd':
          moveKeys.current.right = true;
          break;
        // 切换视角模式 - V键
        case 'v':
          handleViewChange();
          break;
        default:
          break;
      }
    };
    
    const handleKeyUp = (e: KeyboardEvent) => {
      switch (e.key.toLowerCase()) {
        case 'w':
          moveKeys.current.forward = false;
          break;
        case 's':
          moveKeys.current.backward = false;
          break;
        case 'a':
          moveKeys.current.left = false;
          break;
        case 'd':
          moveKeys.current.right = false;
          break;
        default:
          break;
      }
    };
    
    // 视角切换处理函数
    function handleViewChange() {
      if (viewMode === ViewMode.FREE) {
        setViewMode(ViewMode.THIRD_PERSON);
      } else if (viewMode === ViewMode.THIRD_PERSON) {
        setViewMode(ViewMode.FIRST_PERSON);
        // 重置第一次鼠标移动标记
        isFirstMouseMove.current = true;
      } else {
        setViewMode(ViewMode.FREE);
      }
    }
    
    window.addEventListener('keydown', handleKeyDown);
    window.addEventListener('keyup', handleKeyUp);
    
    return () => {
      window.removeEventListener('keydown', handleKeyDown);
      window.removeEventListener('keyup', handleKeyUp);
    };
  }, [viewMode, setViewMode]);

  // Update position from props
  useEffect(() => {
    setPlayerPos(position);
    targetPos.current = new THREE.Vector3(...position);
  }, [position]);

  // Simple player model
  return (
    <group ref={playerGroup} position={[playerPos[0], playerPos[1], playerPos[2]]}>
      {/* 只在非第一人称模式下显示玩家身体 */}
      {viewMode !== ViewMode.FIRST_PERSON && (
        <>
          {/* Body */}
          <mesh ref={mesh}>
            <boxGeometry args={[1, 2, 1]} />
            <meshStandardMaterial color="royalblue" />
          </mesh>
          {/* Head */}
          <mesh position={[0, 1.5, 0]}>
            <sphereGeometry args={[0.5, 16, 16]} />
            <meshStandardMaterial color="#FFD580" />
          </mesh>
          {/* Eyes */}
          <mesh position={[0.2, 1.6, 0.4]}>
            <sphereGeometry args={[0.1, 8, 8]} />
            <meshStandardMaterial color="black" />
          </mesh>
          <mesh position={[-0.2, 1.6, 0.4]}>
            <sphereGeometry args={[0.1, 8, 8]} />
            <meshStandardMaterial color="black" />
          </mesh>
        </>
      )}
      
      {/* 显示名称标签 */}
      {viewMode !== ViewMode.FIRST_PERSON && (
        <Text
          position={[0, 2.2, 0]}
          rotation={[0, Math.PI, 0]}
          fontSize={0.5}
          color="black"
          anchorX="center"
          anchorY="middle"
          outlineWidth={0.05}
          outlineColor="white"
        >
          玩家
        </Text>
      )}
      
      {/* 第一人称摄像机 */}
      {viewMode === ViewMode.FIRST_PERSON && (
        <PerspectiveCamera 
          makeDefault 
          position={[0, 1.7, 0]} 
          fov={75}
          near={0.1}
          far={100}
          ref={cameraRef}
        />
      )}
    </group>
  );
};

// Camera Controller Component
const CameraController = () => {
  const { camera } = useThree();
  const { playerRef, viewMode } = useContext(RoomContext);
  const cameraPosition = useRef(new THREE.Vector3(0, 10, 15));
  const cameraLookAt = useRef(new THREE.Vector3(0, 0, 0));
  
  useFrame(() => {
    if (!playerRef) return;
    
    // 第三人称视角
    if (viewMode === ViewMode.THIRD_PERSON) {
      // 摄像机目标位置
      const idealOffset = new THREE.Vector3();
      // 获取当前朝向
      const lookDir = new THREE.Vector3(
        playerRef.direction[0],
        0,
        playerRef.direction[2]
      ).normalize();
      
      // 摄像机位于玩家后方的偏移量
      idealOffset.copy(lookDir).multiplyScalar(-5); // 后方5个单位
      idealOffset.y = 3; // 向上3个单位
      idealOffset.add(new THREE.Vector3(
        playerRef.position[0],
        playerRef.position[1],
        playerRef.position[2]
      ));
      
      // 平滑过渡
      cameraPosition.current.lerp(idealOffset, 0.05);
      
      // 视点也平滑过渡
      const targetLookAt = new THREE.Vector3(
        playerRef.position[0],
        playerRef.position[1] + 1.5,
        playerRef.position[2]
      );
      cameraLookAt.current.lerp(targetLookAt, 0.1);
      
      // 更新摄像机
      camera.position.copy(cameraPosition.current);
      camera.lookAt(cameraLookAt.current);
    }
    // 自由视角不需要额外控制，由OrbitControls处理
  });
  
  return null;
};

// Room item component with glow effect
const Item = ({ position }: { position: [number, number, number] }) => {
  const mesh = useRef<THREE.Mesh>(null!);
  const glowRef = useRef<THREE.Mesh>(null!);
  
  useFrame((state) => {
    if (mesh.current) {
      mesh.current.rotation.y += 0.005;
      mesh.current.position.y = Math.sin(state.clock.getElapsedTime() * 2) * 0.2 + 0.7;
      
      // Pulsating glow
      if (glowRef.current && glowRef.current.material instanceof THREE.Material) {
        const scale = 1.1 + Math.sin(state.clock.getElapsedTime() * 3) * 0.1;
        glowRef.current.scale.set(scale, scale, scale);
        (glowRef.current.material as THREE.MeshBasicMaterial).opacity = 0.3 + Math.sin(state.clock.getElapsedTime() * 2) * 0.1;
      }
    }
  });

  return (
    <group position={position}>
      {/* Glowing effect */}
      <mesh ref={glowRef} scale={1.2}>
        <sphereGeometry args={[0.6, 16, 16]} />
        <meshBasicMaterial 
          color="yellow" 
          transparent={true} 
          opacity={0.3}
        />
      </mesh>
      {/* Actual item */}
      <mesh ref={mesh}>
        <sphereGeometry args={[0.5, 16, 16]} />
        <meshStandardMaterial 
          color="gold"
          emissive="orange"
          emissiveIntensity={0.5}
          metalness={0.8}
          roughness={0.2}
        />
      </mesh>
    </group>
  );
};

// Floor component with texture
const Floor = ({ width, depth }: { width: number; depth: number }) => {
  const texture = useTexture({
    map: '/game_background.png',
  });
  
  // Repeat texture
  texture.map.wrapS = texture.map.wrapT = THREE.RepeatWrapping;
  texture.map.repeat.set(3, 3);
  
  return (
    <mesh rotation={[-Math.PI / 2, 0, 0]} position={[0, -0.5, 0]}>
      <planeGeometry args={[width, depth]} />
      <meshStandardMaterial
        {...texture}
        side={THREE.DoubleSide}
      />
    </mesh>
  );
};

// Ceiling component
const Ceiling = ({ width, depth }: { width: number; depth: number }) => {
  return (
    <mesh rotation={[Math.PI / 2, 0, 0]} position={[0, 8, 0]}>
      <planeGeometry args={[width, depth]} />
      <meshStandardMaterial
        color="#d8d8d8"
        side={THREE.DoubleSide}
      />
    </mesh>
  );
};

// Walls component with textures
const Walls = ({ width, height, depth }: { width: number; height: number; depth: number }) => {
  const halfWidth = width / 2;
  const halfDepth = depth / 2;
  const wallHeight = height / 2;
  
  return (
    <group>
      {/* Back wall */}
      <mesh position={[0, wallHeight, -halfDepth]}>
        <planeGeometry args={[width, height]} />
        <meshStandardMaterial color="#d4c4aa" side={THREE.DoubleSide} />
      </mesh>
      
      {/* Right wall */}
      <mesh position={[halfWidth, wallHeight, 0]} rotation={[0, -Math.PI / 2, 0]}>
        <planeGeometry args={[depth, height]} />
        <meshStandardMaterial color="#e8dccc" side={THREE.DoubleSide} />
      </mesh>
      
      {/* Left wall */}
      <mesh position={[-halfWidth, wallHeight, 0]} rotation={[0, Math.PI / 2, 0]}>
        <planeGeometry args={[depth, height]} />
        <meshStandardMaterial color="#e8dccc" side={THREE.DoubleSide} />
      </mesh>
    </group>
  );
};

// Door component with interactive elements
const Door = ({ position, rotation }: { position: [number, number, number]; rotation: [number, number, number] }) => {
  return (
    <group position={position} rotation={rotation}>
      <mesh>
        <boxGeometry args={[2.2, 3.5, 0.2]} />
        <meshStandardMaterial color="#5d4037" />
      </mesh>
      <mesh position={[0, 0, 0.1]}>
        <boxGeometry args={[1.8, 3, 0.1]} />
        <meshStandardMaterial color="#8d6e63" />
      </mesh>
      <mesh position={[0.7, 0, 0.2]}>
        <cylinderGeometry args={[0.2, 0.2, 0.3, 16]} />
        <meshStandardMaterial color="#FFD700" metalness={0.8} roughness={0.2} />
      </mesh>
    </group>
  );
};

// Furniture components
const Table = ({ position }: { position: [number, number, number] }) => {
  return (
    <group position={position}>
      <mesh position={[0, 0.5, 0]}>
        <boxGeometry args={[3, 0.2, 2]} />
        <meshStandardMaterial color="#5d4037" />
      </mesh>
      <mesh position={[-1.2, 0, -0.7]}>
        <cylinderGeometry args={[0.1, 0.1, 1, 8]} />
        <meshStandardMaterial color="#4e342e" />
      </mesh>
      <mesh position={[1.2, 0, -0.7]}>
        <cylinderGeometry args={[0.1, 0.1, 1, 8]} />
        <meshStandardMaterial color="#4e342e" />
      </mesh>
      <mesh position={[-1.2, 0, 0.7]}>
        <cylinderGeometry args={[0.1, 0.1, 1, 8]} />
        <meshStandardMaterial color="#4e342e" />
      </mesh>
      <mesh position={[1.2, 0, 0.7]}>
        <cylinderGeometry args={[0.1, 0.1, 1, 8]} />
        <meshStandardMaterial color="#4e342e" />
      </mesh>
    </group>
  );
};

const Chair = ({ position, rotation = [0, 0, 0] }: { position: [number, number, number]; rotation?: [number, number, number] }) => {
  return (
    <group position={position} rotation={rotation}>
      <mesh position={[0, 0.5, 0]}>
        <boxGeometry args={[0.8, 0.1, 0.8]} />
        <meshStandardMaterial color="#795548" />
      </mesh>
      <mesh position={[0, 0.9, -0.35]}>
        <boxGeometry args={[0.8, 0.8, 0.1]} />
        <meshStandardMaterial color="#795548" />
      </mesh>
      <mesh position={[-0.3, 0, 0.3]}>
        <cylinderGeometry args={[0.05, 0.05, 0.5, 8]} />
        <meshStandardMaterial color="#5d4037" />
      </mesh>
      <mesh position={[0.3, 0, 0.3]}>
        <cylinderGeometry args={[0.05, 0.05, 0.5, 8]} />
        <meshStandardMaterial color="#5d4037" />
      </mesh>
      <mesh position={[-0.3, 0, -0.3]}>
        <cylinderGeometry args={[0.05, 0.05, 0.5, 8]} />
        <meshStandardMaterial color="#5d4037" />
      </mesh>
      <mesh position={[0.3, 0, -0.3]}>
        <cylinderGeometry args={[0.05, 0.05, 0.5, 8]} />
        <meshStandardMaterial color="#5d4037" />
      </mesh>
    </group>
  );
};

// Scene setup with camera, lighting, furniture, etc.
const SceneContent: React.FC<Room3DProps> = ({ width, height, playerPosition, roomItems, itemPositions }) => {
  // 使用上下文
  const { viewMode, setViewMode } = useContext(RoomContext);
  
  // Convert 2D coordinates to 3D space coordinates
  const to3DCoord = (x: number, y: number): [number, number, number] => {
    // 新的转换逻辑，支持任意尺寸
    // 将2D坐标映射到正负10的3D坐标范围
    const roomWidth = 20; // 3D空间中房间宽度固定为20单位
    const roomDepth = 20; // 3D空间中房间深度固定为20单位
    
    // 将像素坐标映射到比例 (0-1)
    const normalizedX = x / width;
    const normalizedY = y / height;
    
    // 将比例转换到3D坐标 (-10 到 10)
    const x3D = (normalizedX * roomWidth) - (roomWidth / 2);
    const z3D = (normalizedY * roomDepth) - (roomDepth / 2);
    
    return [x3D, 0, z3D];
  };
  
  // Player 3D position
  const playerPos = to3DCoord(playerPosition.x, playerPosition.y);

  const { camera } = useThree();
  
  useEffect(() => {
    if (viewMode === ViewMode.FREE) {
      // 自由视角摄像机位置
      camera.position.set(0, 10, 15);
      camera.lookAt(0, 0, 0);
    }
  }, [camera, viewMode]);

  return (
    <>
      {/* Lighting */}
      <ambientLight intensity={0.5} />
      <pointLight position={[0, 7, 0]} intensity={1} castShadow />
      <pointLight position={[10, 5, 10]} intensity={0.8} />
      <pointLight position={[-10, 5, -10]} intensity={0.8} />
      
      {/* Room structure */}
      <Floor width={20} depth={20} />
      <Ceiling width={20} depth={20} />
      <Walls width={20} height={8} depth={20} />
      
      {/* Furniture */}
      <Table position={[-5, 0, -5]} />
      <Chair position={[-5, 0, -3.5]} rotation={[0, Math.PI, 0]} />
      <Chair position={[-3.5, 0, -5]} rotation={[0, Math.PI * 1.5, 0]} />
      <Chair position={[-6.5, 0, -5]} rotation={[0, Math.PI * 0.5, 0]} />
      
      {/* Add doors for each direction */}
      <Door position={[0, 1, -10]} rotation={[0, 0, 0]} />  {/* North */}
      <Door position={[0, 1, 10]} rotation={[0, Math.PI, 0]} />  {/* South */}
      <Door position={[10, 1, 0]} rotation={[0, -Math.PI/2, 0]} />  {/* East */}
      <Door position={[-10, 1, 0]} rotation={[0, Math.PI/2, 0]} />  {/* West */}
      
      {/* Player */}
      <Player position={playerPos} />
      
      {/* Items */}
      {roomItems.map((item) => {
        if (itemPositions[item.name]) {
          const pos = to3DCoord(itemPositions[item.name].x, itemPositions[item.name].y);
          return <Item key={item.name} position={pos} />;
        }
        return null;
      })}
      
      {/* Room name display */}
      <Text
        position={[0, 7, 0]}
        rotation={[-Math.PI / 2, 0, 0]}
        fontSize={1.5}
        color="black"
        anchorX="center"
        anchorY="middle"
      >
        房间
      </Text>
      
      {/* 摄像机控制器 */}
      <CameraController />
      
      {/* 只在自由视角模式下启用轨道控制 */}
      {viewMode === ViewMode.FREE && (
        <OrbitControls 
          enableZoom={true} 
          enablePan={true} 
          enableRotate={true} 
          maxPolarAngle={Math.PI / 2 - 0.1} // Prevent seeing below the floor
        />
      )}
    </>
  );
};

const Room3D: React.FC<Room3DProps> = (props) => {
  // 使用状态
  const [viewMode, setViewMode] = useState<ViewModeType>(ViewMode.FREE);
  const [playerRef, setPlayerRef] = useState<any>(null);
  
  // 确保画布尺寸与父容器匹配
  useEffect(() => {
    const handleResize = () => {
      // 无需特别处理，因为Canvas本身会填充其容器
    };
    
    window.addEventListener('resize', handleResize);
    return () => window.removeEventListener('resize', handleResize);
  }, []);
  
  // 提供上下文值
  const contextValue: RoomContextType = {
    viewMode,
    setViewMode,
    playerRef,
    setPlayerRef
  };
  
  return (
    <div style={{ width: '100%', height: '100%', position: 'relative', overflow: 'hidden' }}>
      <RoomContext.Provider value={contextValue}>
        <Canvas style={{ background: '#87CEEB' }} shadows>
          <fog attach="fog" args={['#e0e0e0', 0, 40]} />
          <SceneContent {...props} />
        </Canvas>
        <div style={{
          position: 'absolute',
          bottom: '10px',
          left: '10px',
          color: 'white',
          background: 'rgba(0,0,0,0.5)',
          padding: '10px',
          borderRadius: '5px',
          zIndex: 10,
          maxWidth: '250px',
          pointerEvents: 'none'
        }}>
          <div style={{ marginBottom: '5px' }}>
            <b>当前模式: </b>
            {viewMode === ViewMode.FREE ? '自由视角' : 
             viewMode === ViewMode.THIRD_PERSON ? '第三人称' : 
             '第一人称'}
          </div>
          <div>按 <b>ESC</b> 键打开菜单切换视角模式</div>
          <div>按 <b>WASD</b> 键移动{viewMode === ViewMode.FIRST_PERSON ? '（前进方向跟随视角）' : ''}</div>
          {viewMode === ViewMode.FIRST_PERSON && 
            <div>移动<b>鼠标</b>可转动视角</div>}
        </div>
      </RoomContext.Provider>
    </div>
  );
};

export default Room3D; 