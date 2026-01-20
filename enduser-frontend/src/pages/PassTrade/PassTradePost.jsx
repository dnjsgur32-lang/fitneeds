// PassTradePost.jsx
import { useState, useEffect, useMemo } from 'react';
import { useSelector } from 'react-redux';

import PassTradeDetail from './PassTradeDetail';
import BuyModal from './BuyModal';
import './PassTradePost.css';

import fitnessPass from '../../assets/passes/pass-fitness.png';
import swimPass from '../../assets/passes/pass-swim.png';
import yogaPass from '../../assets/passes/pass-yoga.png';
import pilatesPass from '../../assets/passes/pass-pilates.png';
import jujitsuPass from '../../assets/passes/pass-jujitsu.png';

import BookmarkButton from '../../components/BookmarkButton';
import { mockTradePosts } from './mockTradePosts';

/* ===============================
   가데이터: 사용자 이용권
=============================== */
const mockUserPasses = [
  { userPassId: 1, sportNm: '헬스', passName: '헬스 이용권', rmnCnt: 5 },
  { userPassId: 2, sportNm: '수영', passName: '수영 이용권', rmnCnt: 3 },
];

const PassTradePost = () => {
  const passImageMap = {
    헬스: fitnessPass,
    수영: swimPass,
    요가: yogaPass,
    필라테스: pilatesPass,
    주짓수: jujitsuPass,
  };

  const { isAuthenticated, userId, userName } = useSelector(
    (state) => state.auth
  );

  /* ===============================
     상태
  =============================== */
  const [posts, setPosts] = useState([]);
  const [activeModal, setActiveModal] = useState(null); // detail | buy | register
  const [selectedPost, setSelectedPost] = useState(null);
  const [viewMode, setViewMode] = useState('all'); // all | mine

  // 🔹 필터 UI 상태 (지우지 않음)
  const [sportFilter, setSportFilter] = useState('전체 종목');
  const [priceFilter, setPriceFilter] = useState('가격');
  const [qtyFilter, setQtyFilter] = useState('수량');

  /* ===============================
     초기 로딩
  =============================== */
  useEffect(() => {
    const saved = localStorage.getItem('passTradePosts');
    if (saved) {
      setPosts(JSON.parse(saved));
    } else {
      setPosts(mockTradePosts);
    }
  }, []);

  useEffect(() => {
    localStorage.setItem('passTradePosts', JSON.stringify(posts));
  }, [posts]);

  /* ===============================
     검색 버튼용 (에러 방지용 더미)
     ❗ UX 유지용, 실제 필터는 useMemo
  =============================== */
  const loadFavoritesFromStorage = () => {
    // 일부러 비워둠 (지우면 에러남)
  };

  /* ===============================
     핵심: 렌더링 목록 결정
  =============================== */
  const filteredPosts = useMemo(() => {
    let result = [...posts];

    // 내가 등록한 이용권
    if (viewMode === 'mine') {
      result = result.filter(
        (post) => String(post.sellerId) === String(userId)
      );
    }

    // 종목 필터 (UI 유지용, 실제 적용)
    if (sportFilter !== '전체 종목') {
      result = result.filter((post) => post.sportNm === sportFilter);
    }

    return result;
  }, [posts, viewMode, sportFilter, userId]);

  /* ===============================
     모달 제어
  =============================== */
  const openDetail = (post) => {
    setSelectedPost(post);
    setActiveModal('detail');
  };

  const closeModal = () => {
    setActiveModal(null);
    setSelectedPost(null);
  };

  /* ===============================
     등록 모달
  =============================== */
  const RegisterModal = () => {
    const [selectedPassId, setSelectedPassId] = useState('');
    const [unitPrice, setUnitPrice] = useState('');
    const [sellCount, setSellCount] = useState('');

    const selectedPass = mockUserPasses.find(
      (p) => p.userPassId === Number(selectedPassId)
    );

    const totalPrice =
      unitPrice && sellCount ? Number(unitPrice) * Number(sellCount) : 0;

    const isDisabled =
      !selectedPass ||
      sellCount <= 0 ||
      sellCount > (selectedPass?.rmnCnt ?? 0) ||
      unitPrice <= 0;

    const handleSubmit = (e) => {
      e.preventDefault();
      if (isDisabled) return;

      setPosts((prev) => [
        {
          id: Date.now(),
          sellerId: userId,
          sellerName: userName,
          title: `${selectedPass.passName} 판매`,
          sellCount: Number(sellCount),
          saleAmount: totalPrice,
          sportNm: selectedPass.sportNm,
          isFavorite: false,
        },
        ...prev,
      ]);

      closeModal();
    };

    return (
      <div className="register-modal-content">
        <h2>거래 게시글 등록</h2>

        <form className="register-form" onSubmit={handleSubmit}>
          <select
            value={selectedPassId}
            onChange={(e) => setSelectedPassId(e.target.value)}
          >
            <option value="">이용권 선택</option>
            {mockUserPasses.map((p) => (
              <option key={p.userPassId} value={p.userPassId}>
                {p.passName} ({p.rmnCnt}회)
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

          <button type="submit" disabled={isDisabled}>
            등록
          </button>
          <button type="button" onClick={closeModal}>
            닫기
          </button>
        </form>
      </div>
    );
  };

  /* ===============================
     렌더
  =============================== */
  return (
    <div className="pass-trade-post">
      <h1>거래 게시글 목록</h1>

      {/* 🔹 상단 툴바 (절대 삭제 안 함) */}
      <div className="trade-toolbar">
        <div className="trade-toolbar-left">
          <button
            className={`filter-btn ${viewMode === 'all' ? 'active' : ''}`}
            onClick={() => setViewMode('all')}
          >
            목록으로
          </button>

          <button
            className={`filter-btn ${viewMode === 'mine' ? 'active' : ''}`}
            onClick={() => setViewMode('mine')}
          >
            내가 등록한 이용권
          </button>

          <select
            className="filter-select"
            value={sportFilter}
            onChange={(e) => setSportFilter(e.target.value)}
          >
            <option>전체 종목</option>
            <option>헬스</option>
            <option>수영</option>
            <option>요가</option>
            <option>필라테스</option>
            <option>주짓수</option>
          </select>

          <select
            className="filter-select"
            value={priceFilter}
            onChange={(e) => setPriceFilter(e.target.value)}
          >
            <option>가격</option>
            <option>낮은 가격순</option>
            <option>높은 가격순</option>
          </select>

          <select
            className="filter-select"
            value={qtyFilter}
            onChange={(e) => setQtyFilter(e.target.value)}
          >
            <option>수량</option>
            <option>10개 이하</option>
            <option>20개 이하</option>
            <option>30개 이하</option>
            <option>40개 이하</option>
            <option>50개 이하</option>
            <option>50개 이상</option>
          </select>

          <button className="search-btn" onClick={loadFavoritesFromStorage}>
            검색
          </button>
        </div>

        <div className="trade-toolbar-right">
          {isAuthenticated && (
            <button
              className="register-btn"
              onClick={() => setActiveModal('register')}
            >
              + 이용권 등록하기
            </button>
          )}
        </div>
      </div>

      {/* 🔹 목록 */}
      {filteredPosts.length === 0 ? (
        <p style={{ color: '#6c757d' }}>
          {viewMode === 'mine'
            ? '내가 등록한 이용권이 없습니다.'
            : '등록된 거래 게시글이 없습니다.'}
        </p>
      ) : (
        <div className="post-list">
          {filteredPosts.map((post) => (
            <div
              key={post.id}
              className="post-card"
              onClick={() => openDetail(post)}
            >
              <img
                src={passImageMap[post.sportNm]}
                alt="이용권"
                className="pass-image"
              />
              <h3>{post.title}</h3>
              <p>판매자: {post.sellerName}</p>
              <p>판매 수량: {post.sellCount}</p>
              <p>총 금액: {post.saleAmount}원</p>

              <div
                className="card-actions"
                onClick={(e) => e.stopPropagation()}
              >
                <BookmarkButton
                  isFavorite={post.isFavorite}
                  onToggle={() =>
                    setPosts((prev) =>
                      prev.map((p) =>
                        p.id === post.id
                          ? { ...p, isFavorite: !p.isFavorite }
                          : p
                      )
                    )
                  }
                />
              </div>
            </div>
          ))}
        </div>
      )}

      {/* 🔹 모달 */}
      {activeModal && (
        <div className="modal-backdrop">
          {activeModal === 'detail' && selectedPost && (
            <PassTradeDetail
              post={selectedPost}
              onClose={closeModal}
              onOpenBuy={() => setActiveModal('buy')}
            />
          )}

          {activeModal === 'buy' && selectedPost && (
            <BuyModal post={selectedPost} onClose={closeModal} />
          )}

          {activeModal === 'register' && <RegisterModal />}
        </div>
      )}
    </div>
  );
};

export default PassTradePost;
