import React, { useState } from "react";
import productApi from "../../api/productApi"; //

const ProductCreateModal = ({ sports, onClose, onSuccess }) => {
  // 1. DTO 필드와 1:1 매핑되는 초기 상태
  const [formData, setFormData] = useState({
    sportId: "",
    prodNm: "",
    prodAmt: 0,
    prvCnt: 1, // 최소 1회 이상
  });

  // 2. 입력값 핸들러
  const handleChange = (e) => {
    const { name, value } = e.target;
    // 숫자 타입 필드는 Number로 변환하여 DTO 타입(Integer, BigDecimal)에 맞춤
    setFormData({
      ...formData,
      [name]: name === "prodNm" ? value : Number(value),
    });
  };

  // 3. 등록 제출 (AdminProductController.createProduct 호출)
  const handleSubmit = async (e) => {
    e.preventDefault();

    // 프론트엔드 기본 유효성 검사
    if (!formData.sportId) return alert("스포츠 종목을 선택해주세요.");
    if (!formData.prodNm.trim()) return alert("상품명을 입력해주세요.");
    if (formData.prodAmt < 0) return alert("가격은 0원 이상이어야 합니다.");
    if (formData.prvCnt < 1) return alert("제공 횟수는 1회 이상이어야 합니다.");

    try {
      await productApi.createProduct(formData); //
      alert("이용권 상품이 정상적으로 등록되었습니다.");
      onSuccess(); // 목록 새로고침
      onClose();   // 모달 닫기
    } catch (err) {
      // 에러 발생 시 [object Object] 방지 로직
      const errorMsg = err.response?.data?.message || err.response?.data || "등록 중 오류가 발생했습니다.";
      alert(`등록 실패: ${errorMsg}`);
    }
  };

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <div className="stat-bar">
          <h3>📦 신규 이용권 상품 등록</h3>
          <button onClick={onClose} style={{ cursor: 'pointer', border: 'none', background: 'none', fontSize: '18px' }}>&times;</button>
        </div>
        <hr />

        <form onSubmit={handleSubmit} style={{ marginTop: '20px' }}>
          {/* 종목 선택 */}
          <div className="input-group" style={{ marginBottom: '15px' }}>
            <label>스포츠 종목 <span style={{ color: 'red' }}>*</span></label>
            <select 
              className="input-field"
              name="sportId"
              value={formData.sportId}
              onChange={handleChange}
              required
            >
              <option value="">종목을 선택하세요</option>
              {sports.map((s) => (
                <option key={s.sportId} value={s.sportId}>{s.sportNm}</option>
              ))}
            </select>
          </div>

          {/* 상품명 */}
          <div className="input-group" style={{ marginBottom: '15px' }}>
            <label>상품명 <span style={{ color: 'red' }}>*</span></label>
            <input
              type="text"
              name="prodNm"
              className="input-field"
              placeholder="예: 헬스 3개월 (30회)"
              value={formData.prodNm}
              onChange={handleChange}
              required
            />
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '15px' }}>
            {/* 가격 (BigDecimal 매핑) */}
            <div className="input-group">
              <label>상품 가격 (원) <span style={{ color: 'red' }}>*</span></label>
              <input
                type="number"
                name="prodAmt"
                className="input-field"
                min="0"
                value={formData.prodAmt}
                onChange={handleChange}
                required
              />
            </div>

            {/* 제공 횟수 */}
            <div className="input-group">
              <label>제공 횟수 (회) <span style={{ color: 'red' }}>*</span></label>
              <input
                type="number"
                name="prvCnt"
                className="input-field"
                min="1"
                value={formData.prvCnt}
                onChange={handleChange}
                required
              />
            </div>
          </div>

          <div className="modal-actions" style={{ marginTop: '30px', display: 'flex', justifyContent: 'flex-end', gap: '10px' }}>
            <button type="button" onClick={onClose} style={{ padding: '10px 20px', background: '#f1f3f5', border: '1px solid #dee2e6', borderRadius: '4px', cursor: 'pointer' }}>취소</button>
            <button type="submit" className="create-btn" style={{ padding: '10px 24px' }}>상품 등록 확정</button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default ProductCreateModal;