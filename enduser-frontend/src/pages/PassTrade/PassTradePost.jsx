// PassTradePost.jsx
import { useState, useEffect, useMemo } from 'react';
import { useSelector } from 'react-redux';
import api from '../../api';

import PassTradeDetail from './PassTradeDetail';
import './PassTradePost.css';
import fitnessPass from '../../assets/passes/pass-fitness.png';
import swimPass from '../../assets/passes/pass-swim.png';
import yogaPass from '../../assets/passes/pass-yoga.png';
import pilatesPass from '../../assets/passes/pass-pilates.png';
import jujitsuPass from '../../assets/passes/pass-jujitsu.png';


/*
  ===============================
  [PassTradePost - 메인 페이지 컴포넌트]
  - 거래 게시글 목록 조회 (API + fallback)
  - 게시글 등록
  - 카드 클릭 → 상세 모달
  ===============================
*/

/*
  ===============================
  [가데이터] 보유 이용권 목록
  - API 실패 시 fallback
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

  /* ===============================
    🔹 pass 이미지 매핑
    - sportNm → pass 이미지
    - UI 전용 상수
    =============================== */
  const passImageMap = {
    헬스: fitnessPass,
    수영: swimPass,
    요가: yogaPass,
    필라테스: pilatesPass,
    주짓수: jujitsuPass,
  };

  /* ===============================
     🔹 로그인 사용자 정보
     =============================== */
  const { isAuthenticated, userId, userName } = useSelector(
    (state) => state.auth
  );


  /* ===============================
     🔹 상태(state)
     =============================== */
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(false);

  const [showRegisterModal, setShowRegisterModal] = useState(false);
  const [selectedPost, setSelectedPost] = useState(null);
  const [isDetailOpen, setIsDetailOpen] = useState(false);

  useEffect(() => {
    const saved = localStorage.getItem('posts');
    if (saved) {
      setPosts(JSON.parse(saved));
    }
  }, []);

  useEffect(() => {
    localStorage.setItem('posts', JSON.stringify(posts));
  }, [posts]);

  /* ===============================
     🔹 거래 게시글 목록 조회
     =============================== */
  const fetchPosts = async () => {
    try {
      const res = await api.get('/pass-trade/posts');
      setPosts(res.data);
    } catch (e) {
      console.error('게시글 조회 실패', e);
      setPosts([]);
    }
  };

  useEffect(() => {
    const saved = localStorage.getItem('posts');
    if (!saved) {
      fetchPosts();
    }
  }, []);

  /* ===============================
     🔹 카드 클릭 → 상세 모달
     =============================== */
  const handleCardClick = (post) => {
    setSelectedPost(post);
    setIsDetailOpen(true);
  };

  const handleCloseDetailModal = () => {
    setIsDetailOpen(false);
    setSelectedPost(null);
  };

  /* ===============================
     🔹 등록 모달
     =============================== */
  const RegisterModal = () => {
    const [userPasses, setUserPasses] = useState([]);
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

    useEffect(() => {
      const fetchUserPasses = async () => {
        try {
          const res = await api.get(`/pass/passes/api?userId=${userId}`);
          // await api.get('/pass/passes/api');
          setUserPasses(res.data);
        } catch (e) {
          setUserPasses(mockUserPasses);
        }
      };
      fetchUserPasses();
    }, []);
    //   useEffect(() => {
    //   // 🔴 API 완전히 제거
    //   setUserPasses(mockUserPasses);
    // }, []);



    const handleSubmit = async (e) => {
      e.preventDefault();
      if (isDisabled) return;

      const payload = {
        userPassId: selectedPass.userPassId,
        sellCount: Number(sellCount),
        saleAmount: totalPrice,
        title: `${selectedPass.passName} 판매`,
        content: reason,
        sportNm: selectedPass.sportNm,
      };

      try {
        setLoading(true);
        // await api.post('/pass-trade/posts', payload);
        await api.post(
          `/pass-trade/posts?sellerId=${userId}`,
          payload
        );


        setPosts(prev => [
          {
            id: Date.now(),
            sellerId: userId,
            sellerName: userName, // ✅ 닉네임 저장
            title: payload.title,
            sellCount: payload.sellCount,
            saleAmount: payload.saleAmount,
            content: payload.content,
            sportNm: payload.sportNm,
            passImage: passImageMap[payload.sportNm],
          },
          ...prev,
        ]);
      } finally {
        setLoading(false);
        setShowRegisterModal(false);
      }
    };

    return (
      <div className="modal-overlay">
        <div className="register-modal-content">
          <h2>거래 게시글 등록</h2>

          <form onSubmit={handleSubmit} className="register-form">
            <select
              value={selectedPassId}
              onChange={(e) => setSelectedPassId(e.target.value)}
            >
              <option value="">선택하세요</option>
              {userPasses.map(pass => (
                <option key={pass.userPassId} value={pass.userPassId}>
                  {pass.passName} ({pass.rmnCnt}회)
                </option>
              ))}
            </select>

            <input
              type="number"
              placeholder="단가"
              value={unitPrice}
              onChange={(e) => setUnitPrice(e.target.value)}
            />

            <input
              type="number"
              placeholder="판매 수량"
              value={sellCount}
              onChange={(e) => setSellCount(e.target.value)}
            />

            <input type="number" value={totalPrice} readOnly />

            <textarea
              placeholder="판매 사유"
              value={reason}
              onChange={(e) => setReason(e.target.value)}
            />

            <button type="submit" disabled={isDisabled || loading}>
              등록
            </button>
            <button
              type="button"
              onClick={() => setShowRegisterModal(false)}
            >
              닫기
            </button>
          </form>
        </div>
      </div>
    );
  };

  /* ===============================
     🔹 메인 렌더링
     =============================== */
  return (
    <div className="pass-trade-post">
      <h1>거래 게시글 목록</h1>

      {isAuthenticated && (
        <button onClick={() => setShowRegisterModal(true)}>
          게시글 등록
        </button>
      )}

      <div className="post-list">
        {posts.map(post => {
          const sellerDisplayName =
            post.sellerName ?? post.sellerId?.slice(0, 3) + '***';

          return (
            <div
              key={post.id}
              className="post-card"
              onClick={() => handleCardClick(post)}
            >

              {post.passImage && (
                <img
                  src={post.passImage}
                  alt="이용권"
                  className="pass-image"
                />
              )}
              <h3>{post.title}</h3>
              <p><strong>판매자</strong>: {sellerDisplayName}</p>
              <p>판매 수량: {post.sellCount}</p>
              <p>총 금액: {post.saleAmount}원</p>
            </div>
          );
        })}
      </div>

      {showRegisterModal && <RegisterModal />}

      {isDetailOpen && selectedPost && (
        <PassTradeDetail
          post={selectedPost}
          onClose={handleCloseDetailModal}
        />
      )}
    </div>
  );
};

export default PassTradePost;
