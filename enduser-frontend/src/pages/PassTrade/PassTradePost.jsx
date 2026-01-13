// passtrade
import React, { useState, useEffect, useMemo } from 'react';
import { useSelector } from 'react-redux';
import api from '../../api';
import './PassTradePost.css';

/*
  ===============================
  [가데이터] 보유 이용권 목록
  👉 나중에 여기만 API로 교체
  ===============================
*/
const mockUserPasses = [
  {
    userPassId: 1,
    sportNm: '헬스',
    passName: '헬스 이용권',
    rmnCnt: 5,
    expireDt: '2026-05-30',
  },
  {
    userPassId: 2,
    sportNm: '수영',
    passName: '수영 이용권',
    rmnCnt: 3,
    expireDt: '2026-04-10',
  },
];

const PassTradePost = () => {
  const { isAuthenticated, userId } = useSelector((state) => state.auth);

  const [posts, setPosts] = useState([]);
  const [favorites, setFavorites] = useState(new Set());

  const [showRegisterModal, setShowRegisterModal] = useState(false);
  const [loading, setLoading] = useState(false);

  // ===============================
  // 게시글 목록 (지금은 그대로)
  // ===============================
  const fetchPosts = async () => {
    try {
      const res = await api.get('/api/pass-trade/posts');
      setPosts(res.data);
    } catch (e) {
      console.error(e);
    }
  };

  useEffect(() => {
    fetchPosts();
  }, []);

  // ===============================
  // 등록 모달
  // ===============================
  const RegisterModal = () => {
    const [userPasses] = useState(mockUserPasses); // ← 가데이터
    const [selectedPassId, setSelectedPassId] = useState('');

    const selectedPass = useMemo(
      () => userPasses.find(p => p.userPassId === Number(selectedPassId)),
      [selectedPassId, userPasses]
    );

    const [unitPrice, setUnitPrice] = useState('');
    const [sellCount, setSellCount] = useState('');
    const [reason, setReason] = useState('');

    const totalPrice = useMemo(() => {
      if (!unitPrice || !sellCount) return 0;
      return Number(unitPrice) * Number(sellCount);
    }, [unitPrice, sellCount]);

    const isDisabled =
      !selectedPass ||
      sellCount <= 0 ||
      sellCount > (selectedPass?.rmnCnt ?? 0) ||
      unitPrice <= 0;

    // ===============================
    // 등록 처리 로직 (JS만)
    // ===============================
    const handleSubmit = async (e) => {
      e.preventDefault();
      if (isDisabled) return;

      const payload = {
        userPassId: selectedPass.userPassId,
        sellCount: Number(sellCount),
        saleAmount: totalPrice, // BigDecimal 대응
        title: `${selectedPass.passName} 판매`,
        content: reason,
      };

      try {
        setLoading(true);
        await api.post('/api/pass-trade/posts', payload);
        alert('등록 완료');
        setShowRegisterModal(false);
        fetchPosts(); // ⭐ 목록 즉시 반영
      } catch (e) {
        console.error(e);
        alert('등록 실패');
      } finally {
        setLoading(false);
      }
      return;
    }

    // ===============================
    // JSX 렌더링 영역
    // ===============================
    return (
      <div className="modal-overlay" onClick={() => setShowRegisterModal(false)}>
        <div className="modal-content" onClick={(e) => e.stopPropagation()}>
          <h2>거래 게시글 등록</h2>

          <form onSubmit={handleSubmit}>
            {/* 이용권 선택 */}
            <div>
              <label>보유 이용권</label>
              <select
                value={selectedPassId}
                onChange={(e) => setSelectedPassId(e.target.value)}
              >
                <option value="">선택하세요</option>
                {userPasses.length === 0 && (
                  <option disabled>이용권이 없습니다</option>
                )}
                {userPasses.map(pass => (
                  <option key={pass.userPassId} value={pass.userPassId}>
                    {pass.passName} ({pass.rmnCnt}회)
                  </option>
                ))}
              </select>
            </div>

            {/* 이용권 정보 자동 표시 */}
            {selectedPass && (
              <div className="user-pass-summary">
                <p>종목: {selectedPass.sportNm}</p>
                <p>이용권명: {selectedPass.passName}</p>
                <p>유효기간: {selectedPass.expireDt}</p>
                <p>잔여 횟수: {selectedPass.rmnCnt}회</p>
              </div>
            )}

            {/* 단가 */}
            <div>
              <label>단가</label>
              <input
                type="number"
                value={unitPrice}
                onChange={(e) => setUnitPrice(e.target.value)}
                min="1"
              />
            </div>

            {/* 판매 수량 */}
            <div>
              <label>판매 수량</label>
              <input
                type="number"
                value={sellCount}
                onChange={(e) => setSellCount(e.target.value)}
                min="1"
                max={selectedPass?.rmnCnt ?? 0}
              />
            </div>

            {/* 총액 */}
            <div>
              <label>총 판매 금액</label>
              <input type="number" value={totalPrice} readOnly />
            </div>

            {/* 판매 사유 */}
            <div>
              <label>판매 사유</label>
              <textarea
                value={reason}
                onChange={(e) => setReason(e.target.value)}
                placeholder="판매 사유를 입력하세요"
              />
            </div>

            <button type="submit" disabled={isDisabled || loading}>
              등록
            </button>
          </form>
        </div>
      </div>
    );
  };

  // ===============================
  // 메인 렌더링
  // ===============================
  return (
    <div className="pass-trade-post">
      <h1>거래 게시글 목록</h1>

      {isAuthenticated && (
        <button onClick={() => setShowRegisterModal(true)}>
          게시글 등록
        </button>
      )}

      <div className="post-list">
        {posts.map(post => (
          <div key={post.id} className="post-card">
            <h3>{post.type}</h3>
            <p>가격: {post.price}원</p>
          </div>
        ))}
      </div>

      {showRegisterModal && <RegisterModal />}

      {/* 
        BuyModal 구현 위치:
        👉 같은 파일 하단 or
        👉 components/BuyModal.jsx 로 분리
      */}
    </div>
  );
};

export default PassTradePost;
