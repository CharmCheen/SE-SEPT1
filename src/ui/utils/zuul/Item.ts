export class Item {
  name: string;
  description: string;
  weight: number;

  constructor(name: string, description: string, weight = 1) {
    this.name = name;
    this.description = description;
    this.weight = weight;
  }
} 