// passtrade
import React, { useState, useEffect } from 'react';
import { useSelector } from 'react-redux';
import api from '../../api';
import './PassTradeTransaction.css';

const PassTradeTransaction = () => {
  // ✅ 실제 로그인 정보 사용
  const { isAuthenticated, userId } = useSelector((state) => state.auth);

  const [activeTab, setActiveTab] = useState('buy'); // 'buy' | 'sell'
  const [transactions, setTransactions] = useState([]);

  /* ===============================
     거래 내역 API 호출
  =============================== */
  const fetchTransactions = async (type) => {
    if (!isAuthenticated) return;

    try {
      const endpoint =
        type === 'buy'
          ? '/api/pass-trade-transactions/buy'
          : '/api/pass-trade-transactions/sell';

      const response = await api.get(`${endpoint}?userId=${userId}`);
      setTransactions(response.data);
    } catch (error) {
      console.error('거래 내역 조회 실패:', error);
    }
  };

  useEffect(() => {
    fetchTransactions(activeTab);
  }, [activeTab]);

  // 상태 뱃지 색상
  const getStatusColor = (status) => {
    switch (status) {
      case 'COMPLETED':
        return 'green';
      case 'PENDING':
        return 'yellow';
      case 'CANCELED':
        return 'red';
      default:
        return 'gray';
    }
  };

  return (
    <div className="pass-trade-transaction">
      <h1>거래 내역</h1>

      {/* 탭 */}
      <div className="tabs">
        <button
          className={activeTab === 'buy' ? 'active' : ''}
          onClick={() => setActiveTab('buy')}
        >
          구매 내역
        </button>
        <button
          className={activeTab === 'sell' ? 'active' : ''}
          onClick={() => setActiveTab('sell')}
        >
          판매 내역
        </button>
      </div>

      {/* 테이블 헤더 */}
      <div className="transaction-header">
        <span>구분</span>
        <span>이용권</span>
        <span>거래상대</span>
        <span>수량</span>
        <span>금액</span>
        <span>상태</span>
        <span>거래일</span>
      </div>

      {/* 거래 내역 리스트 */}
      <div className="transaction-list">
        {transactions.map((tx) => (
          <div key={tx.txId} className="transaction-item">
            <span
              className={`transaction-type ${
                tx.type === 'BUY' ? 'buy' : 'sell'
              }`}
            >
              {tx.type === 'BUY' ? '구매' : '판매'}
            </span>
            <span>{tx.title}</span>
            <span>{tx.counterParty}</span>
            <span>{tx.quantity}</span>
            <span>{tx.price.toLocaleString()}원</span>
            <span className={`status ${getStatusColor(tx.status)}`}>
              {tx.status}
            </span>
            <span>{tx.tradedAt}</span>
          </div>
        ))}
      </div>
    </div>
  );
};

export default PassTradeTransaction;
