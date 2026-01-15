// passtrade
import React, { useState, useEffect } from 'react';
import api from '../../api';
import { mockFaqs } from './mockFaqs'; // ✅ 가데이터 추가
import './PassTradeFaq.css';

const PassTradeFaq = () => {
  const [faqs, setFaqs] = useState([]);
  const [filteredFaqs, setFilteredFaqs] = useState([]);
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState('all');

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
    </div>
  );
};

export default PassTradeFaq;
