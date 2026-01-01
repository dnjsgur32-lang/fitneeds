// passtrade
import React from 'react';
import './PassTradePost.css'; // CSS 파일 생성 필요

const PassTradePost = () => {
  // 더미 데이터
  const posts = [
    { id: 1, type: '헬스 이용권', remaining: 5, price: 50000, seller: '김철수' },
    { id: 2, type: '요가 이용권', remaining: 10, price: 30000, seller: '이영희' },
    { id: 3, type: '필라테스 이용권', remaining: 3, price: 70000, seller: '박민수' },
  ];

  return (
    <div className="pass-trade-post">
      <h1>거래 게시글 목록</h1>
      <div className="post-list">
        {posts.map((post) => (
          <div key={post.id} className="post-card">
            <h3>{post.type}</h3>
            <p>잔여 횟수: {post.remaining}</p>
            <p>가격: {post.price}원</p>
            <p>판매자: {post.seller}</p>
          </div>
        ))}
      </div>
    </div>
  );
};

export default PassTradePost;