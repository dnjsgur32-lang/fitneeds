// passtrade
import React from 'react';
import { Outlet, useLocation, Link } from 'react-router-dom';
import './PassTradeLayout.css'; // CSS 파일 생성 필요

const PassTradeLayout = () => {
  const location = useLocation();

  const menuItems = [
    { path: '/pass-trade', label: '거래 게시글 목록' },
    { path: '/pass-trade/transactions', label: '거래 내역' },
    { path: '/pass-trade/faq', label: '이용권 FAQ' },
    { path: '/pass-trade/favorite', label: '즐겨찾기' },
  ];

  return (
    <div className="pass-trade-layout">
      <aside className="pass-trade-sidebar">
        <nav>
          <ul>
            {menuItems.map((item) => (
              <li key={item.path}>
                <Link
                  to={item.path}
                  className={location.pathname === item.path ? 'active' : ''}
                >
                  {item.label}
                </Link>
              </li>
            ))}
          </ul>
        </nav>
      </aside>
      <main className="pass-trade-main">
        <Outlet />
      </main>
    </div>
  );
};

export default PassTradeLayout;