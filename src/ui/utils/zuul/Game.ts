import { Room } from './Room';
import type { Direction } from './Room';
import { Player } from './Player';
import { Item } from './Item';

export class Game {
  rooms: Record<string, Room> = {};
  player: Player;

  constructor() {
    this.createRooms();
    this.player = new Player(this.rooms['hall']);
  }

  createRooms() {
    // 创建房间
    const hall = new Room('hall', '你在大厅。');
    const kitchen = new Room('kitchen', '你在厨房，闻到一股饭香。');
    const bedroom = new Room('bedroom', '你在卧室，床很柔软。');
    const garden = new Room('garden', '你在花园，花草芬芳。');
    const study = new Room('study', '你在书房，书架上有很多书。');
    const cellar = new Room('cellar', '你在地窖，光线昏暗。');
    const attic = new Room('attic', '你在阁楼，窗外能看到远方。');
    const bathroom = new Room('bathroom', '你在浴室，水声潺潺。');
    const balcony = new Room('balcony', '你在阳台，微风拂面。');

    // 设置出口
    hall.setExit('north', kitchen);
    hall.setExit('east', bedroom);
    hall.setExit('west', garden);
    hall.setExit('south', bathroom);

    kitchen.setExit('south', hall);
    kitchen.setExit('east', study);
    kitchen.setExit('up', attic);

    bedroom.setExit('west', hall);
    bedroom.setExit('north', study);
    bedroom.setExit('south', balcony);

    study.setExit('west', kitchen);
    study.setExit('south', bedroom);
    study.setExit('down', cellar);

    garden.setExit('east', hall);
    garden.setExit('south', cellar);

    cellar.setExit('north', garden);
    cellar.setExit('up', study);

    attic.setExit('down', kitchen);

    bathroom.setExit('north', hall);
    bathroom.setExit('east', balcony);

    balcony.setExit('west', bathroom);
    balcony.setExit('north', bedroom);

    // 初始化房间物品
    hall.addItem(new Item('钥匙', '一把锈迹斑斑的钥匙', 1));
    kitchen.addItem(new Item('苹果', '新鲜的红苹果', 1));
    bedroom.addItem(new Item('日记本', '一本发黄的日记本', 2));
    garden.addItem(new Item('花朵', '一朵美丽的花', 1));

    // 注册所有房间
    this.rooms = {
      hall, kitchen, bedroom, garden, study, cellar, attic, bathroom, balcony
    };
  }

  movePlayer(direction: Direction): boolean {
    return this.player.move(direction);
  }

  getCurrentRoom() {
    return this.player.currentRoom;
  }

  pickItem(itemName: string): string {
    const item = this.player.currentRoom.removeItem(itemName);
    if (!item) return '房间里没有这个物品。';
    if (!this.player.pickItem(item)) {
      // 放回房间
      this.player.currentRoom.addItem(item);
      return '你携带的物品太多，无法捡起。';
    }
    return `你捡起了${item.name}。`;
  }

  dropItem(itemName: string): string {
    const item = this.player.dropItem(itemName);
    if (!item) return '你没有这个物品。';
    this.player.currentRoom.addItem(item);
    return `你丢下了${item.name}。`;
  }

  useItem(itemName: string): string {
    if (this.player.useItem(itemName)) {
      return `你使用了${itemName}。`;
    }
    return '你没有这个物品。';
  }
}
