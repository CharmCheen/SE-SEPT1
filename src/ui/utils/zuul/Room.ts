import type { Item } from './Item';

export type Direction = 'north' | 'south' | 'east' | 'west' | 'up' | 'down';

export class Room {
  name: string;
  description: string;
  exits: Partial<Record<Direction, Room>> = {};
  items: Item[] = [];

  constructor(name: string, description: string) {
    this.name = name;
    this.description = description;
  }

  setExit(direction: Direction, room: Room) {
    this.exits[direction] = room;
  }

  getExit(direction: Direction): Room | undefined {
    return this.exits[direction];
  }

  addItem(item: Item) {
    this.items.push(item);
  }

  removeItem(itemName: string): Item | undefined {
    const idx = this.items.findIndex(i => i.name === itemName);
    if (idx !== -1) {
      return this.items.splice(idx, 1)[0];
    }
    return undefined;
  }
}
