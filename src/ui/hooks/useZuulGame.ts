import { useState } from 'react';
import { Game } from '../utils/zuul/Game';
import type { Direction } from '../utils/zuul/Room';

export function useZuulGame() {
  const [game] = useState(() => new Game());
  const [room, setRoom] = useState(game.getCurrentRoom());
  const [message, setMessage] = useState('');

  function move(direction: Direction) {
    if (game.movePlayer(direction)) {
      setRoom(game.getCurrentRoom());
      setMessage('你移动到了 ' + game.getCurrentRoom().name + '。');
    } else {
      setMessage('这个方向没有出口！');
    }
  }

  function pickItem(itemName: string) {
    const msg = game.pickItem(itemName);
    setRoom(game.getCurrentRoom());
    setMessage(msg);
  }

  function dropItem(itemName: string) {
    const msg = game.dropItem(itemName);
    setRoom(game.getCurrentRoom());
    setMessage(msg);
  }

  function useItem(itemName: string) {
    const msg = game.useItem(itemName);
    setRoom(game.getCurrentRoom());
    setMessage(msg);
  }

  return {
    room,
    move,
    message,
    exits: Object.keys(room.exits) as Direction[],
    roomItems: room.items,
    bagItems: game.player.items,
    bagWeight: game.player.getCurrentWeight(),
    bagMax: game.player.maxWeight,
    pickItem,
    dropItem,
    useItem,
  };
}
