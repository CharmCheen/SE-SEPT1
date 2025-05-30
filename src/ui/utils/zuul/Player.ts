import { Room, type Direction } from './Room';
import { Item } from './Item';

export class Player {
  currentRoom: Room;
  items: Item[] = [];
  maxWeight: number = 5;

  constructor(startRoom: Room) {
    this.currentRoom = startRoom;
  }

  move(direction: Direction): boolean {
    const nextRoom = this.currentRoom.getExit(direction);
    if (nextRoom) {
      this.currentRoom = nextRoom;
      return true;
    }
    return false;
  }

  getCurrentWeight(): number {
    return this.items.reduce((sum, item) => sum + item.weight, 0);
  }

  pickItem(item: Item): boolean {
    if (this.getCurrentWeight() + item.weight > this.maxWeight) {
      return false;
    }
    this.items.push(item);
    return true;
  }

  dropItem(itemName: string): Item | undefined {
    const idx = this.items.findIndex(i => i.name === itemName);
    if (idx !== -1) {
      return this.items.splice(idx, 1)[0];
    }
    return undefined;
  }

  useItem(itemName: string): boolean {
    const idx = this.items.findIndex(i => i.name === itemName);
    if (idx !== -1) {
      this.items.splice(idx, 1);
      return true;
    }
    return false;
  }
}
