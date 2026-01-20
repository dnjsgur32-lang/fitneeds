// passtrade
import { useEffect, useMemo, useState } from 'react';
import './PassTradePost.css'; // ✅ Post 페이지 CSS 그대로 재사용

import fitnessPass from '../../assets/passes/pass-fitness.png';
import swimPass from '../../assets/passes/pass-swim.png';
import yogaPass from '../../assets/passes/pass-yoga.png';
import pilatesPass from '../../assets/passes/pass-pilates.png';
import jujitsuPass from '../../assets/passes/pass-jujitsu.png';

import BookmarkButton from '../../components/BookmarkButton';
import PassTradeDetail from './PassTradeDetail';
import BuyModal from './BuyModal';

/*
  ===============================
  [PassTradeFavorite - 즐겨찾기 페이지]
  - Post 페이지 UX(툴바/모달) 그대로 유지
  - 데이터: localStorage(passTradePosts)에서 isFavorite=true 필터링
  ===============================
*/

// ✅ (가데이터) 등록 모달에서 선택할 "보유 이용권"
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

// ✅ 로그인/DB 없으니 "내 아이디" 가데이터로 고정
const MOCK_USER = { userId: 'mockUser', userName: '가데이터유저' };

const PassTradeFavorite = () => {
  const passImageMap = {
    헬스: fitnessPass,
    수영: swimPass,
    요가: yogaPass,
    필라테스: pilatesPass,
    주짓수: jujitsuPass,
  };

  // ✅ Post 페이지 UX 유지용 state들
  const [activeModal, setActiveModal] = useState(null); // 'register' | 'detail' | 'buy' | null
  const [selectedPost, setSelectedPost] = useState(null);
  const [loading, setLoading] = useState(false);

  // ✅ 즐겨찾기 원본(전체 글 중 isFavorite=true)
  const [favoritePosts, setFavoritePosts] = useState([]);

  // ✅ 툴바 필터: 목록(전체 즐겨찾기) / 내가등록한이용권(즐겨찾기 중 내 글만)
  const [viewMode, setViewMode] = useState('all'); // 'all' | 'mine'

  // ✅ (UI만) 검색/필터 state
  const [sportFilter, setSportFilter] = useState('전체 종목');
  const [priceFilter, setPriceFilter] = useState('가격');
  const [qtyFilter, setQtyFilter] = useState('수량');

  // ✅ 페이지 진입 시 localStorage에서 즐겨찾기 로드
  const loadFavoritesFromStorage = () => {
    const saved = localStorage.getItem('passTradePosts');
    if (!saved) {
      setFavoritePosts([]);
      return;
    }

    try {
      const allPosts = JSON.parse(saved);
      const favorites = allPosts.filter((p) => p.isFavorite);
      setFavoritePosts(favorites);
    } catch (e) {
      setFavoritePosts([]);
    }
  };

  useEffect(() => {
    loadFavoritesFromStorage();
  }, []);

  // ✅ 카드 클릭 → 상세 모달
  const openDetail = (post) => {
    setSelectedPost(post);
    setActiveModal('detail');
  };

  const openRegister = () => setActiveModal('register');

  const closeModal = () => {
    setActiveModal(null);
    setSelectedPost(null);
  };

  // ✅ "즐겨찾기 목록"에 Post 페이지의 검색 UX 흉내 (실제 필터링만 수행)
  const filteredPosts = useMemo(() => {
    let list = [...favoritePosts];

    // 1) 보기모드: 내 글만
    if (viewMode === 'mine') {
      list = list.filter((p) => p.sellerId === MOCK_USER.userId);
    }

    // 2) 종목
    if (sportFilter !== '전체 종목') {
      list = list.filter((p) => p.sportNm === sportFilter);
    }

    // 3) 수량
    if (qtyFilter !== '수량') {
      const n = parseInt(qtyFilter.replace(/[^0-9]/g, ''), 10); // "10개 이하" → 10
      if (!Number.isNaN(n)) {
        if (qtyFilter.includes('이하')) list = list.filter((p) => p.sellCount <= n);
        if (qtyFilter.includes('이상')) list = list.filter((p) => p.sellCount >= n);
      }
    }

    // 4) 가격 정렬
    if (priceFilter === '낮은 가격순') {
      list.sort((a, b) => (a.saleAmount ?? 0) - (b.saleAmount ?? 0));
    }
    if (priceFilter === '높은 가격순') {
      list.sort((a, b) => (b.saleAmount ?? 0) - (a.saleAmount ?? 0));
    }

    return list;
  }, [favoritePosts, viewMode, sportFilter, qtyFilter, priceFilter]);

  // ✅ Post 페이지와 동일한 RegisterModal(가데이터)
  const RegisterModal = () => {
    const [userPasses, setUserPasses] = useState([]);
    const [selectedPassId, setSelectedPassId] = useState('');

    const selectedPass = useMemo(
      () => userPasses.find((p) => p.userPassId === Number(selectedPassId)),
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
      Number(sellCount) <= 0 ||
      Number(sellCount) > (selectedPass?.rmnCnt ?? 0) ||
      Number(unitPrice) <= 0;

    useEffect(() => {
      setUserPasses(mockUserPasses);
    }, []);

    const handleSubmit = async (e) => {
      e.preventDefault();
      if (isDisabled) return;

      const payload = {
        userPassId: selectedPass.userPassId,
        sellCount: Number(sellCount),
        saleAmount: totalPrice,
        title: `${selectedPass.passName} 판매`,
        content: reason,
      };

      try {
        setLoading(true);

        // ✅ localStorage(passTradePosts)에 새 글 추가 (Post 페이지처럼)
        const saved = localStorage.getItem('passTradePosts');
        const prev = saved ? JSON.parse(saved) : [];

        const newPost = {
          id: Date.now(),
          sellerId: MOCK_USER.userId,
          sellerName: MOCK_USER.userName,
          title: payload.title,
          sellCount: payload.sellCount,
          saleAmount: payload.saleAmount,
          content: payload.content,
          sportNm: selectedPass.sportNm,
          isFavorite: false, // ✅ Post와 동일 (즐겨찾기 페이지에서는 바로 안 보이는게 정상)
        };

        const next = [newPost, ...prev];
        localStorage.setItem('passTradePosts', JSON.stringify(next));

        // ✅ 즐겨찾기 목록 갱신 (newPost는 isFavorite=false라 바로 안 보일 거임)
        loadFavoritesFromStorage();
      } finally {
        setLoading(false);
        closeModal();
      }
    };

    return (
      <div className="register-modal-content">
        <h2>거래 게시글 등록</h2>

        <form onSubmit={handleSubmit} className="register-form">
          <select
            value={selectedPassId}
            onChange={(e) => setSelectedPassId(e.target.value)}
          >
            <option value="">선택하세요</option>
            {userPasses.map((pass) => (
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

          <button type="button" onClick={closeModal}>
            닫기
          </button>
        </form>
      </div>
    );
  };

  return (
    <div className="pass-trade-post">
      <h1>즐겨찾기</h1>

      {/* ✅ Post 페이지와 동일한 툴바 UX */}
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

          {/* ✅ "검색" UX 유지: 실제로는 useMemo 필터가 이미 적용중이라 버튼은 리프레시 용도로만 */}
          <button className="search-btn" onClick={loadFavoritesFromStorage}>
            검색
          </button>
        </div>

        <div className="trade-toolbar-right">
          <button className="register-btn" onClick={openRegister}>
            + 이용권 등록하기
          </button>
        </div>
      </div>

      {/* ✅ 목록 */}
      {filteredPosts.length === 0 ? (
        <p style={{ color: '#6c757d' }}>
          즐겨찾기한 거래 게시글이 없습니다.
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

              {/* ⭐ 즐겨찾기 해제 */}
              <div className="card-actions" onClick={(e) => e.stopPropagation()}>
                <BookmarkButton
                  isFavorite={true}
                  onToggle={() => {
                    const saved = JSON.parse(localStorage.getItem('passTradePosts') || '[]');

                    const updated = saved.map((p) =>
                      p.id === post.id ? { ...p, isFavorite: false } : p
                    );

                    localStorage.setItem('passTradePosts', JSON.stringify(updated));

                    // ✅ 현재 즐겨찾기 페이지에서 즉시 제거
                    setFavoritePosts((prev) => prev.filter((p) => p.id !== post.id));
                  }}
                />
              </div>
            </div>
          ))}
        </div>
      )}

      {/* ✅ Post 페이지와 동일한 단일 모달 */}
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
            <BuyModal
              post={selectedPost}
              onClose={closeModal}
              onBuy={(buyCount) => {
                alert(`${buyCount}개 구매 완료`);
                closeModal();
              }}
            />
          )}

          {activeModal === 'register' && <RegisterModal />}
        </div>
      )}
    </div>
  );
};

export default PassTradeFavorite;
