// passtrade
import React, { useState, useEffect } from 'react';
import api from '../../api';
import { mockFaqs } from './mockFaqs'; // ✅ 가데이터 추가
import './PassTradeFaq.css';
import QnaDetailModal from './QnaDetailModal';

const PassTradeFaq = () => {
  const [faqs, setFaqs] = useState([]);
  const [filteredFaqs, setFilteredFaqs] = useState([]);
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('all');

  // =========================
  // Q&A 관련 state (추가)
  // =========================
  const [qnaList, setQnaList] = useState([
    {
      id: 1,
      title: '환불 문의',
      content: '이미 결제한 이용권 환불 가능한가요?',
      answer: null,
      writer: 'me',
      createdAt: '2026-01-16',
      isMine: true
    },
    {
      id: 2,
      title: '이용권 양도 문의',
      content: '가족에게 이용권 양도 가능한가요?',
      answer: '현재 이용권 양도 기능은 제공되지 않습니다.',
      writer: 'user02',
      createdAt: '2026-01-15',
      isMine: false
    }
  ]);

  const [selectedQna, setSelectedQna] = useState(null);
  const [isWriteOpen, setIsWriteOpen] = useState(false);

  // ✅ 지금은 가데이터 기준
  const fetchFaqs = async () => {
    try {
      // 🔽 나중에 API 붙일 자리
      // const response = await api.get('/api/passfaq');
      // const data = response.data;

      const data = mockFaqs; // ✅ 임시 데이터
      setFaqs(data);
      setFilteredFaqs(data);

      // 카테고리 추출
      const cats = [...new Set(data.map(faq => faq.category))];
      setCategories(cats);
    } catch (error) {
      console.error('FAQ 조회 실패:', error);
    }
  };

  useEffect(() => {
    fetchFaqs();
  }, []);

  useEffect(() => {
    if (selectedCategory === 'all') {
      setFilteredFaqs(faqs);
    } else {
      setFilteredFaqs(faqs.filter(faq => faq.category === selectedCategory));
    }
  }, [selectedCategory, faqs]);


  return (
    <div className="pass-trade-faq">

      {/* FAQ 영역 (스크롤 영역) */}
      <div className="faq-section">
        <h1>이용권 FAQ</h1>

        <div className="category-filter">
          <button
            className={selectedCategory === 'all' ? 'active' : ''}
            onClick={() => setSelectedCategory('all')}
          >
            전체
          </button>

          {categories.map(cat => (
            <button
              key={cat}
              className={selectedCategory === cat ? 'active' : ''}
              onClick={() => setSelectedCategory(cat)}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      <div className="accordion" id="faqAccordion">
        {filteredFaqs.map((faq, index) => (
          <div key={faq.id} className="accordion-item">
            <h2 className="accordion-header" id={`heading${index}`}>
              <button
                className="accordion-button collapsed" // ✅ 초기 접힘
                type="button"
                data-bs-toggle="collapse"
                data-bs-target={`#collapse${index}`}
                aria-expanded="false"
                aria-controls={`collapse${index}`}
              >
                {faq.question}
              </button>
            </h2>

            <div
              id={`collapse${index}`}
              className="accordion-collapse collapse"
              aria-labelledby={`heading${index}`}
              data-bs-parent="#faqAccordion"
            >
              <div className="accordion-body">
                {faq.answer}
              </div>
            </div>
          </div>
        ))}
      </div>

      {/* =========================
          Q&A 게시판 영역 (추가)
         ========================= */}

      <div className="qna-section">
        <hr className="qna-divider" />

        <h1>문의 게시판</h1>

        <div className="qna-header">
          <button
            className="qna-write-btn"
            onClick={() => setIsWriteOpen(true)}
          >
            문의하기
          </button>
        </div>

        <div className="qna-table-header">
          <span>상태</span>
          <span>제목</span>
          <span>작성자</span>
          <span>작성일</span>
        </div>

        <div className="qna-table-body">
          {qnaList.map(qna => (
            <div
              key={qna.id}
              className="qna-row"
              onClick={() => setSelectedQna(qna)}
            >
              <span className={`badge ${qna.answer ? 'answered' : 'waiting'}`}>
                {qna.answer ? '답변완료' : '미답변'}
              </span>
              <span>{qna.title}</span>
              <span>{qna.isMine ? '나' : qna.writer[0] + '**'}</span>
              <span>{qna.createdAt}</span>
            </div>
          ))}
        </div>
      </div>

      {selectedQna && (
        <QnaDetailModal
          qna={selectedQna}
          onClose={() => setSelectedQna(null)}
        />
      )}

      {/* selectedQna && <QnaDetailModal /> */}
      {/* isWriteOpen && <QnaWriteModal /> */}

    </div>
  );
};

export default PassTradeFaq;
