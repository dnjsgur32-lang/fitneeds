// PassTradePost.jsx
import { useState, useEffect, useMemo } from 'react';
import { useSelector } from 'react-redux';
import api from '../../api';

import PassTradeDetail from './PassTradeDetail';
import './PassTradePost.css';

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
     🔹 로그인 사용자 정보
     =============================== */
  const { isAuthenticated, userId, userName  } = useSelector((state) => state.auth);
  console.log(useSelector((state) => state.auth));
  /* ===============================
     🔹 상태(state)
     =============================== */
  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(false);

  // 등록 모달
  const [showRegisterModal, setShowRegisterModal] = useState(false);

  // 상세 모달
  const [selectedPost, setSelectedPost] = useState(null);
  const [isDetailOpen, setIsDetailOpen] = useState(false);

  // 새로고침 후에도 posts 유지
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
      const res = await api.get('/api/pass-trade/posts');
      setPosts(res.data);
    } catch (e) {
      console.error('게시글 조회 실패', e);
      setPosts([]);
    }
  };

  useEffect(() => {
    const saved = localStorage.getItem('posts');

    if (!saved) {
      // localStorage 없을 때만 서버 조회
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
     🔹 등록 모달 컴포넌트
     =============================== */
  const RegisterModal = () => {
    // 내 이용권 목록
    const [userPasses, setUserPasses] = useState([]);

    // 선택된 이용권
    const [selectedPassId, setSelectedPassId] = useState('');
    const selectedPass = useMemo(
      () => userPasses.find(p => p.userPassId === Number(selectedPassId)),
      [selectedPassId, userPasses]
    );

    // 입력값
    const [unitPrice, setUnitPrice] = useState('');
    const [sellCount, setSellCount] = useState('');
    const [reason, setReason] = useState('');

    // 총 판매 금액
    const totalPrice = useMemo(() => {
      if (!unitPrice || !sellCount) return 0;
      return Number(unitPrice) * Number(sellCount);
    }, [unitPrice, sellCount]);

    // 등록 가능 여부
    const isDisabled =
      !selectedPass ||
      sellCount <= 0 ||
      sellCount > (selectedPass?.rmnCnt ?? 0) ||
      unitPrice <= 0;

    /* ===============================
       🔹 내 이용권 조회
       =============================== */
    useEffect(() => {
      const fetchUserPasses = async () => {
        try {
          const res = await api.get(`/api/pass/passes/api?userId=${userId}`);
          setUserPasses(res.data);
        } catch (e) {
          console.warn('이용권 API 실패 → 가데이터 사용');
          setUserPasses(mockUserPasses);
        }
      };
      fetchUserPasses();
    }, []);

    /* ===============================
       🔹 등록 처리
       =============================== */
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
        await api.post('/api/pass-trade/posts', payload);
        //fetchPosts();

        // ✅ 서버 성공 시에도 바로 posts에 반영
        setPosts(prev => [
          {
            id: Date.now(),          // 임시 ID
            sellerId: userId,        // 상세 모달에서 내 글 판단용

            // 🔽 등록 시 입력한 값 그대로 유지
            title: payload.title,
            sellCount: payload.sellCount,
            saleAmount: payload.saleAmount,
            content: payload.content,   // ✅ 판매 사유
            passName: payload.passName, // (추가했다면)
            sportNm: payload.sportNm,   // (추가했다면)
          },
          ...prev,
        ]);

      } catch (e) {
        console.warn('서버 등록 실패 → 화면 임시 반영');

        // ❗ 실패 시도 동일하게 처리 (구조 통일)
        setPosts(prev => [
          {
            id: Date.now(),
            sellerId: userId,
            title: payload.title,
            sellCount: payload.sellCount,
            saleAmount: payload.saleAmount,
            content: payload.content,
            passName: payload.passName,
            sportNm: payload.sportNm,
          },
          ...prev,
        ]);
      } finally {
        setLoading(false);
        setShowRegisterModal(false);
      }
    };
    //등록모달
    return (
      <div className="modal-overlay">
        <div className="register-modal-content">

          <h2>거래 게시글 등록</h2>

          <form onSubmit={handleSubmit} className="register-form">
            <label>보유 이용권</label>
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

            {selectedPass && (
              <div className="user-pass-summary">
                <p><strong>종목</strong>: {selectedPass.sportNm}</p>
                <p><strong>이용권명</strong>: {selectedPass.passName}</p>
                <p><strong>유효기간</strong>: {selectedPass.expireDt}</p>
                <p><strong>잔여 횟수</strong>: {selectedPass.rmnCnt}회</p>
              </div>
            )}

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
              className="btn btn-secondary"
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
        {posts.map(post => (
          <div
            key={post.id}
            className="post-card"
            onClick={() => handleCardClick(post)}
          >
            <h3>{post.title}</h3>
            <p>
              <strong>판매자</strong>:{' '}
              {post.sellerId === userId
                ? userName
                : post.sellerId.slice(0, 3) + '***'}
            </p>

            <p>
              <strong>1장 가격</strong>:{' '}
              {post.sellCount
                ? Math.floor(post.saleAmount / post.sellCount)
                : 0}원
            </p>
            <p>판매 수량: {post.sellCount}</p>
            <p>총 금액: {post.saleAmount}원</p>
          </div>
        ))}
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
