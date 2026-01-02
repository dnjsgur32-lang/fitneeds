import React, { useState, useEffect } from "react";
import productApi from "../../api/productApi"; //

const ProductDetailModal = ({ prodId, onClose, onRefresh }) => {
  const [product, setProduct] = useState(null);
  // 수정을 위한 폼 상태
  const [editForm, setEditForm] = useState({
    prodNm: "",
    prodAmt: 0,
    prvCnt: 1,
  });

  // 1. 상품 상세 정보 로드
  const fetchDetail = async () => {
    try {
      const res = await productApi.getProductDetail(prodId);
      setProduct(res.data); // 데이터 매핑
      setEditForm({
        prodNm: res.data.prodNm,
        prodAmt: res.data.prodAmt,
        prvCnt: res.data.prvCnt,
      });
    } catch (err) {
      const msg = err.response?.data?.message || err.message || "오류가 발생했습니다.";
      alert(`상품 정보 로드 실패: ${msg}`);
      onClose();
    }
  };

  useEffect(() => {
    if (prodId) fetchDetail();
  }, [prodId]);

  // 2. 상품 정보 수정 (PUT)
  const handleUpdate = async () => {
    if (!window.confirm("상품 정보를 수정하시겠습니까?")) return;
    try {
      await productApi.updateProduct(prodId, editForm);
      alert("수정되었습니다.");
      fetchDetail(); // 상세 정보 갱신
      onRefresh();   // 메인 목록 갱신
    } catch (err) {
      const msg = err.response?.data?.message || err.message || "오류가 발생했습니다.";
      alert(`수정 실패: ${msg}`);
    }
  };

  // 3. 판매 상태 토글 (PATCH)
  const handleStatusToggle = async () => {
    const nextStatus = !product.useYn;
    const msg = nextStatus ? "상품을 판매(노출) 상태로 변경하시겠습니까?" : "상품을 판매 중지 처리하시겠습니까?";
    
    if (!window.confirm(msg)) return;
    try {
      await productApi.updateStatus(prodId, nextStatus);
      fetchDetail();
      onRefresh();
    } catch (err) {
      const msg = err.response?.data?.message || err.message || "오류가 발생했습니다.";
      alert(`상태 변경 실패: ${msg}`);
    }
  };

  // 4. 상품 삭제 (DELETE)
  const handleDelete = async () => {
    if (!window.confirm("상품을 영구 삭제하시겠습니까? 이 작업은 되돌릴 수 없습니다.")) return;
    try {
      await productApi.deleteProduct(prodId);
      alert("삭제되었습니다.");
      onRefresh();
      onClose();
    } catch (err) {
      const msg = err.response?.data?.message || err.message || "오류가 발생했습니다.";
      alert(`삭제 실패: ${msg}`);
    }
  };

  if (!product) return null;

  return (
    <div className="modal-overlay">
      <div className="modal-content">
        <div className="stat-bar">
          <h3>🔍 상품 상세 관리: {product.prodNm}</h3>
          <button onClick={onClose} style={{ cursor: 'pointer', border: 'none', background: 'none', fontSize: '18px' }}>&times;</button>
        </div>
        <hr />

        <div className="detail-grid">
          {/* 왼쪽: 수정 폼 영역 */}
          <div className="admin-card">
            <h4>⚙️ 정보 수정</h4>
            <div className="input-group">
              <label>스포츠 종목</label>
              <input className="input-field" value={product.sportName} disabled style={{ backgroundColor: '#f1f3f5' }} />
            </div>
            <div className="input-group">
              <label>상품명</label>
              <input 
                className="input-field" 
                value={editForm.prodNm} 
                onChange={e => setEditForm({...editForm, prodNm: e.target.value})} 
              />
            </div>
            <div className="input-group">
              <label>가격 (원)</label>
              <input 
                type="number" 
                className="input-field" 
                value={editForm.prodAmt} 
                onChange={e => setEditForm({...editForm, prodAmt: Number(e.target.value)})} 
              />
            </div>
            <div className="input-group">
              <label>제공 횟수</label>
              <input 
                type="number" 
                className="input-field" 
                value={editForm.prvCnt} 
                onChange={e => setEditForm({...editForm, prvCnt: Number(e.target.value)})} 
              />
            </div>

            <div className="button-group" style={{ marginTop: '20px', display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
              <button className="update-btn" onClick={handleUpdate} style={{ flex: 1, minWidth: '120px' }}>정보 저장</button>
              <button 
                className={product.useYn ? "stop-btn" : "active-btn"} 
                onClick={handleStatusToggle}
                style={{ flex: 1, minWidth: '120px' }}
              >
                {product.useYn ? "판매 중지" : "판매 시작"}
              </button>
              <button className="delete-btn" onClick={handleDelete} style={{ width: '100%', marginTop: '6px' }}>상품 영구 삭제</button>
            </div>
          </div>

          {/* 오른쪽: 상품 정보 및 로그 영역 */}
          <div className="history-card" style={{ padding: '15px', border: '1px solid #eee', borderRadius: '6px' }}>
            <h4>📄 시스템 정보</h4>
            <table className="erp-table mini">
              <tbody>
                <tr>
                  <th>상품 ID</th>
                  <td>{product.prodId}</td>
                </tr>
                <tr>
                  <th>현재 상태</th>
                  <td>
                    <span className={product.useYn ? "badge-active" : "badge-stop"}>
                      {product.useYn ? "판매 중" : "판매 중지"}
                    </span>
                  </td>
                </tr>
                <tr>
                  <th>등록일</th>
                  <td>{product.regDt?.replace('T', ' ').substring(0, 16)}</td>
                </tr>
                <tr>
                  <th>최종 수정일</th>
                  <td>{product.updDt?.replace('T', ' ').substring(0, 16) || '-'}</td>
                </tr>
              </tbody>
            </table>
            <div style={{ marginTop: '20px', fontSize: '12px', color: '#666', lineHeight: '1.6' }}>
              * 상품명과 가격을 수정하면 즉시 서비스에 반영됩니다.<br />
              * 판매 중지 처리 시 신규 회원은 해당 상품을 구매할 수 없습니다.
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default ProductDetailModal;