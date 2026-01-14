// BuyModal.jsx
import { useState, useMemo } from 'react';
import './BuyModal.css';

const BuyModal = ({ post, onClose, onBuy }) => {
  const [buyCount, setBuyCount] = useState(1);

  const sellerDisplayName =
    post.sellerName ?? post.sellerId?.slice(0, 3) + '***';

  const unitPrice = useMemo(() => {
    if (!post.sellCount) return 0;
    return Math.floor(post.saleAmount / post.sellCount);
  }, [post]);

  const totalPrice = unitPrice * buyCount;

  return (
    <div className="modal-overlay">
      <div className="buy-modal-container">
        <div className="buy-modal-content">
          <h2>구매하기</h2>

          <p><strong>이용권</strong>: {post.passName ?? post.title}</p>
          <p><strong>판매자</strong>: {sellerDisplayName}</p>
          <p><strong>1장 단가</strong>: {unitPrice}원</p>

          <input
            type="number"
            min="1"
            max={post.sellCount}
            value={buyCount}
            onChange={(e) => setBuyCount(Number(e.target.value))}
          />

          <p><strong>총 금액</strong>: {totalPrice}원</p>

          <button onClick={() => onBuy(buyCount)}>구매</button>
          <button onClick={onClose}>닫기</button>
        </div>
      </div>
    </div>
  );
};

export default BuyModal;
