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
import BookmarkButton from '../../components/BookmarkButton';


/*
  ===============================
  [PassTradePost - 메인 페이지 컴포넌트]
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

  const [posts, setPosts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [showRegisterModal, setShowRegisterModal] = useState(false);
  const [selectedPost, setSelectedPost] = useState(null);
  const [isDetailOpen, setIsDetailOpen] = useState(false);


  /* ===============================
     ✅ 여기부터 추가
     =============================== */

  // 🔹 최초 진입 시 localStorage → posts
  useEffect(() => {
    const saved = localStorage.getItem('passTradePosts');

    if (saved) {
      setPosts(JSON.parse(saved));
    } else {
      fetchPosts(); // 서버 or 초기값
    }
  }, []);

  // 🔹 posts 변경 시 localStorage 저장
  useEffect(() => {
    localStorage.setItem(
      'passTradePosts',
      JSON.stringify(posts)
    );
  }, [posts]);



  const fetchPosts = async () => {
    try {
      const res = await api.get('/pass-trade/posts');
      setPosts(res.data);
    } catch (e) {
      setPosts([]);
    }
  };

  // useEffect(() => {
  //   fetchPosts();
  // }, []);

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
      // const fetchUserPasses = async () => {
      //   try {
      //     const res = await api.get(`/pass/passes/api?userId=${userId}`);
      //     setUserPasses(res.data);
      //   } catch (e) {
      //     setUserPasses(mockUserPasses);
      //   }
      // };
      // fetchUserPasses();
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
        // ❌ sportNm 제거 (서버에서 판단)
      };

      try {
        setLoading(true);

        // await api.post(
        //   `/pass-trade/posts?sellerId=${userId}`,
        //   payload
        // );

        // ✅ 화면 즉시 반영용 (서버 저장과 무관)
        setPosts(prev => [
          {
            id: Date.now(),
            sellerId: userId,
            sellerName: userName,
            title: payload.title,
            sellCount: payload.sellCount,
            saleAmount: payload.saleAmount,
            content: payload.content,
            sportNm: selectedPass.sportNm,                 // ⭕ 화면 표시용
            passImage: passImageMap[selectedPass.sportNm], // ⭕ 이미지 매핑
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

            <input type="number" placeholder="단가" value={unitPrice}
              onChange={(e) => setUnitPrice(e.target.value)} />

            <input type="number" placeholder="판매 수량" value={sellCount}
              onChange={(e) => setSellCount(e.target.value)} />

            <input type="number" value={totalPrice} readOnly />

            <textarea placeholder="판매 사유" value={reason}
              onChange={(e) => setReason(e.target.value)} />

            <button type="submit" disabled={isDisabled || loading}>등록</button>
            <button type="button" onClick={() => setShowRegisterModal(false)}>닫기</button>
          </form>
        </div>
      </div>
    );
  };

  return (
    <div className="pass-trade-post">
      <h1>거래 게시글 목록</h1>



      {/* ===============================
    🔹 거래 게시글 상단 컨트롤 바 (UI 전용)
   =============================== */}
      <div className="trade-toolbar">

        {/* 왼쪽 영역 */}
        <div className="trade-toolbar-left">
          <button className="filter-btn active">목록으로</button>
          <button className="filter-btn">내가 등록한 이용권</button>

          <select className="filter-select">
            <option>전체 종목</option>
            <option>헬스</option>
            <option>수영</option>
            <option>요가</option>
            <option>필라테스</option>
            <option>주짓수</option>
          </select>

          {/* ✅ 가격 */}
          <select className="filter-select">
            <option>가격</option>
            <option>낮은 가격순</option>
            <option>높은 가격순</option>
          </select>

          {/* ✅ 수량 */}
          <select className="filter-select">
            <option>수량</option>
            <option>10개 이하</option>
            <option>20개 이하</option>
            <option>30개 이하</option>
            <option>40개 이하</option>
            <option>50개 이하</option>
            <option>50개 이상</option>
          </select>

          {/* ✅ 검색 버튼 */}
          <button className="search-btn">검색</button>
        </div>

        {/* 오른쪽 영역 */}
        <div className="trade-toolbar-right">
          {isAuthenticated && (
            <button
              className="register-btn"
              onClick={() => setShowRegisterModal(true)}
            >
              + 이용권 등록하기
            </button>
          )}
        </div>
      </div>


      <div className="post-list">
        {posts.map(post => (
          <div
            key={post.id}
            className="post-card"
            onClick={() => {
              setSelectedPost(post);
              setIsDetailOpen(true);
            }}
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

            {
            /* ===============================
              ⭐ 즐겨찾기 토글 (아이콘)
              =============================== */}
            <div className="card-actions">
              <BookmarkButton
                isFavorite={post.isFavorite}
                onToggle={() => {
                  setPosts(prev =>
                    prev.map(p =>
                      p.id === post.id
                        ? { ...p, isFavorite: !p.isFavorite }
                        : p
                    )
                  );
                }}
              />
            </div>
          </div>
        ))}
      </div>

      {showRegisterModal && <RegisterModal />}
      {isDetailOpen && selectedPost && (
        <PassTradeDetail post={selectedPost} onClose={() => setIsDetailOpen(false)} />
      )}
    </div>
  );
};

export default PassTradePost;
