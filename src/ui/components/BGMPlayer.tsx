import React, { useRef, useState, useEffect } from 'react';

interface BGMPlayerProps {
  src: string;
  volume?: number; // 0.0 ~ 1.0
  loop?: boolean;
  play?: boolean;
}

const BGMPlayer: React.FC<BGMPlayerProps> = ({ src, volume = 0.5, loop = true, play = true }) => {
  const audioRef = useRef<HTMLAudioElement>(null);

  useEffect(() => {
    const audio = audioRef.current;
    if (!audio) return;
    audio.volume = volume;
    audio.loop = loop;
    if (play) {
      audio.play().catch(() => {});
    } else {
      audio.pause();
    }
    return () => {
      audio.pause();
    };
  }, [src, volume, loop, play]);

  return <audio ref={audioRef} src={src} />;
};

export default BGMPlayer;