// passtrade
import React from 'react';
import './PassTradeFavorite.css'; // CSS 파일 생성 필요

const PassTradeFavorite = () => {
  // 더미 데이터 또는 빈 구조
  const favorites = [
    // 즐겨찾기 데이터 구조
  ];

  return (
    <div className="pass-trade-favorite">
      <h1>즐겨찾기</h1>
      <div className="favorite-list">
        {favorites.length > 0 ? (
          favorites.map((fav) => (
            <div key={fav.id} className="favorite-item">
              {/* 즐겨찾기 항목 표시 */}
            </div>
          ))
        ) : (
          <p>즐겨찾기한 게시글이 없습니다.</p>
        )}
      </div>
    </div>
  );
};

export default PassTradeFavorite;