// passtrade
import React from 'react';
import './PassTradeFaq.css'; // CSS 파일 생성 필요

const PassTradeFaq = () => {
  const faqs = [
    {
      question: '이용권 거래는 어떻게 하나요?',
      answer: '거래 게시글을 확인하고, 원하는 이용권을 선택하여 구매할 수 있습니다.'
    },
    {
      question: '거래 취소는 가능한가요?',
      answer: '거래 완료 후 취소는 불가능합니다. 신중하게 선택해 주세요.'
    },
    {
      question: '환불 정책은 어떻게 되나요?',
      answer: '이용권 사용 전이라면 환불이 가능합니다. 자세한 사항은 고객센터에 문의하세요.'
    },
  ];

  return (
    <div className="pass-trade-faq">
      <h1>이용권 FAQ</h1>
      <div className="accordion" id="faqAccordion">
        {faqs.map((faq, index) => (
          <div key={index} className="accordion-item">
            <h2 className="accordion-header" id={`heading${index}`}>
              <button
                className="accordion-button"
                type="button"
                data-bs-toggle="collapse"
                data-bs-target={`#collapse${index}`}
                aria-expanded="true"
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