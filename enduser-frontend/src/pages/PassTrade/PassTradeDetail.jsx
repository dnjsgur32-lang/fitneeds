// PassTradeDetail.jsx
import React, { useState } from 'react';
import { useSelector } from 'react-redux';
import './PassTradeDetail.css';
import BuyModal from './BuyModal';

/*
  ===============================
  [PassTradeDetail]
  - 거래 게시글 상세 정보 표시
  - 구매 가능 여부 판단
  - 구매 버튼 제공
  ===============================
*/

function PassTradeDetail({ post, onClose }) {
  /* ===============================
     🔹 로그인 사용자 정보
     =============================== */
  const loginUserId = useSelector((state) => state.auth.userId);
  const isMyPost = post.sellerId === loginUserId;
  const [showBuyModal, setShowBuyModal] = useState(false);

  /* ===============================
     🔹 판매자 표시명 처리
     - sellerName 있으면 닉네임
     - 없으면 sellerId 마스킹
     =============================== */
  const sellerDisplayName =
    post.sellerName ?? post.sellerId?.slice(0, 3) + '***';

  return (
    <>
      {/* ===== 상세 모달 ===== */}
      <div className="modal-backdrop">
        <div className="detail-modal-content">
          <h3>이용권 거래 상세</h3>

          <div className="detail-row">
            <strong>이용권명</strong>
            <span>{post.passName ?? post.title}</span>
          </div>

          <div className="detail-row">
            <strong>종목</strong>
            <span>{post.sportNm ?? '-'}</span>
          </div>

          <div className="detail-row">
            <strong>판매자</strong>
            <span>{sellerDisplayName}</span>
          </div>

          <div className="detail-row">
            <strong>판매 수량</strong>
            <span>{post.sellCount}</span>
          </div>

          <div className="detail-row">
            <strong>총 금액</strong>
            <span>{post.saleAmount?.toLocaleString()}원</span>
          </div>

          <div className="detail-row">
            <strong>판매 사유</strong>
            <span>{post.content ?? '-'}</span>
          </div>

          <div className="modal-actions">
            {!isMyPost ? (
              <button
                className="btn btn-primary"
                onClick={() => setShowBuyModal(true)}
              >
                구매하기
              </button>
            ) : (
              <button className="btn btn-secondary" disabled>
                내가 등록한 게시물입니다
              </button>
            )}

            <button
              className="btn btn-outline"
              onClick={onClose}
            >
              닫기
            </button>
          </div>
        </div>
      </div>

      {/* ===== 구매 모달 ===== */}
      {showBuyModal && (
        <BuyModal
          post={post}
          onClose={() => setShowBuyModal(false)}
          onBuy={(buyCount) => {
            alert(`${buyCount}개 구매 완료`);
            setShowBuyModal(false);
            onClose(); // 상세 모달 닫기
          }}
        />
      )}
    </>
  );
}

export default PassTradeDetail;
