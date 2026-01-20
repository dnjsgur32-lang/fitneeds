// passtrade
import React, { useState, useEffect } from 'react';
import api from '../../api';
import { mockFaqs } from './mockFaqs';
import './PassTradeFaq.css';
import QnaDetailModal from './QnaDetailModal';
import QnaWriteModal from './QnaWriteModal';

const PassTradeFaq = () => {
  const [faqs, setFaqs] = useState([]);
  const [filteredFaqs, setFilteredFaqs] = useState([]);
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('all');

  /* =========================
     Q&A 가데이터 (유지)
     ========================= */
  const [qnaList] = useState([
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

  /* =========================
     ✅ 단일 모달 상태 (핵심)
     ========================= */
  const [activeModal, setActiveModal] = useState(null); 
  // 'detail' | 'write' | null
  const [selectedQna, setSelectedQna] = useState(null);

  /* =========================
     FAQ 조회 (가데이터)
     ========================= */
  const fetchFaqs = async () => {
    try {
      const data = mockFaqs;
      setFaqs(data);
      setFilteredFaqs(data);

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

  /* =========================
     QnA 모달 제어
     ========================= */
  const openDetail = (qna) => {
    setSelectedQna(qna);
    setActiveModal('detail');
  };

  const openWrite = () => {
    setSelectedQna(null);
    setActiveModal('write');
  };

  const closeModal = () => {
    setSelectedQna(null);
    setActiveModal(null);
  };

  return (
    <div className="pass-trade-faq">

      {/* =========================
          FAQ 영역 (기존 그대로)
         ========================= */}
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
                className="accordion-button collapsed"
                type="button"
                data-bs-toggle="collapse"
                data-bs-target={`#collapse${index}`}
              >
                {faq.question}
              </button>
            </h2>

            <div
              id={`collapse${index}`}
              className="accordion-collapse collapse"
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
          Q&A 게시판
         ========================= */}
      <div className="qna-section">
        <hr className="qna-divider" />
        <h1>문의 게시판</h1>

        <div className="qna-header">
          <button className="qna-write-btn" onClick={openWrite}>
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
              onClick={() => openDetail(qna)}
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

      {/* =========================
          ✅ 단일 모달 영역
         ========================= */}
      {activeModal && (
        <div className="qna-modal-backdrop">
          {activeModal === 'detail' && selectedQna && (
            <QnaDetailModal
              qna={selectedQna}
              onClose={closeModal}
            />
          )}

          {activeModal === 'write' && (
            <QnaWriteModal onClose={closeModal} />
          )}
        </div>
      )}
    </div>
  );
};

export default PassTradeFaq;
