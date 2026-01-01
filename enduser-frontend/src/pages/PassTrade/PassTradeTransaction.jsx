// passtrade
import React from 'react';
import './PassTradeTransaction.css'; // CSS 파일 생성 필요

const PassTradeTransaction = () => {
  // 더미 데이터
  const transactions = [
    { id: 1, type: '구매', item: '헬스 이용권', date: '2023-10-01', amount: 50000 },
    { id: 2, type: '판매', item: '요가 이용권', date: '2023-10-02', amount: 30000 },
    { id: 3, type: '구매', item: '필라테스 이용권', date: '2023-10-03', amount: 70000 },
  ];

  return (
    <div className="pass-trade-transaction">
      <h1>거래 내역</h1>
      <div className="transaction-list">
        {transactions.map((transaction) => (
          <div key={transaction.id} className="transaction-item">
            <span className={`transaction-type ${transaction.type === '구매' ? 'buy' : 'sell'}`}>
              {transaction.type}
            </span>
            <span>{transaction.item}</span>
            <span>{transaction.date}</span>
            <span>{transaction.amount}원</span>
          </div>
        ))}
      </div>
    </div>
  );
};

export default PassTradeTransaction;