// PassTradeDetail.jsx
import React from 'react';
import { useSelector } from 'react-redux';
import './PassTradeDetail.css';

/*
  ===============================
  [PassTradeDetail]
  - 거래 게시글 상세 정보 표시
  - 구매 가능 여부 판단
  - 구매 버튼 제공 (다음 단계 확장 예정)
  ===============================
*/

function PassTradeDetail({ post, onClose }) {
    /* ===============================
       🔹 로그인 사용자 정보
       =============================== */

    const loginUserId = useSelector((state) => state.auth.userId);
    const isMyPost = post.sellerId === loginUserId;

    return (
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
                    <strong>판매 수량</strong>
                    <span>{post.sellCount}</span>
                </div>

                <div className="detail-row">
                    <strong>총 금액</strong>
                    <span>{post.saleAmount?.toLocaleString()}원</span>
                </div>

                <div className="detail-row">
                    <strong>판매 사유</strong>
                    <p>{post.content ?? '-'}</p>
                </div>

                <div className="modal-actions">
                    {!isMyPost ? (
                        <button
                            className="btn btn-primary"
                            onClick={() => console.log('구매 대상:', post)}
                        >
                            구매하기
                        </button>
                    ) : (
                        <button className="btn btn-secondary" disabled>
                            내가 등록한 게시물입니다
                        </button>
                    )}

                    <button className="btn btn-outline" onClick={onClose}>
                        닫기
                    </button>
                </div>
            </div>
        </div>
    );
}

export default PassTradeDetail;
