// passtrade
import { useEffect, useState } from 'react';
import './PassTradePost.css'; // 기존 카드 스타일 재사용
import fitnessPass from '../../assets/passes/pass-fitness.png';
import swimPass from '../../assets/passes/pass-swim.png';
import yogaPass from '../../assets/passes/pass-yoga.png';
import pilatesPass from '../../assets/passes/pass-pilates.png';
import jujitsuPass from '../../assets/passes/pass-jujitsu.png';
import BookmarkButton from '../../components/BookmarkButton';

const PassTradeFavorite = () => {
  const [posts, setPosts] = useState([]);

  const passImageMap = {
    헬스: fitnessPass,
    수영: swimPass,
    요가: yogaPass,
    필라테스: pilatesPass,
    주짓수: jujitsuPass,
  };

  useEffect(() => {
    const saved = localStorage.getItem('passTradePosts');
    if (!saved) {
      setPosts([]);
      return;
    }

    const allPosts = JSON.parse(saved);
    const favorites = allPosts.filter((p) => p.isFavorite);

    setPosts(favorites);
  }, []);

  return (
    <div className="pass-trade-post">
      <h1>즐겨찾기</h1>

      {posts.length === 0 ? (
        <p style={{ color: '#6c757d' }}>
          즐겨찾기한 거래 게시글이 없습니다.
        </p>
      ) : (
        <div className="post-list">
          {posts.map((post) => (
            <div key={post.id} className="post-card">
              <img
                src={passImageMap[post.sportNm]}
                alt="이용권"
                className="pass-image"
              />

              <h3>{post.title}</h3>
              <p>판매자: {post.sellerName}</p>
              <p>판매 수량: {post.sellCount}</p>
              <p>총 금액: {post.saleAmount}원</p>

              {/* ⭐ 즐겨찾기 유지 (해제 가능) */}
              <div className="card-actions">
                <BookmarkButton
                  isFavorite={true}
                  onToggle={() => {
                    const saved = JSON.parse(
                      localStorage.getItem('passTradePosts')
                    );

                    const updated = saved.map((p) =>
                      p.id === post.id
                        ? { ...p, isFavorite: false }
                        : p
                    );

                    localStorage.setItem(
                      'passTradePosts',
                      JSON.stringify(updated)
                    );

                    setPosts((prev) =>
                      prev.filter((p) => p.id !== post.id)
                    );
                  }}
                />
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default PassTradeFavorite;
