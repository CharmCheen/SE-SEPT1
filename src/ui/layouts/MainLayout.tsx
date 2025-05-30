import React, { type PropsWithChildren } from 'react';
import './MainLayout.scss';

const MainLayout: React.FC<PropsWithChildren> = ({ children }) => {
  return (
    <div className="main-layout">
      <header className="main-header">Zuul 游戏客户端</header>
      <main className="main-content">{children}</main>
      <footer className="main-footer">© 2025 Zuul Game</footer>
    </div>
  );
};

export default MainLayout;
