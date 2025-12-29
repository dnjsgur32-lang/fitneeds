import React, { useState, useEffect, useCallback } from "react";
import productApi from "../api/productApi";
import passApi from "../api/passApi"; // 스포츠 목록 조회를 위해 재사용
import ProductCreateModal from "../components/product/ProductCreateModal";
import ProductDetailModal from "../components/product/ProductDetailModal";
import "../styles/AdminPass.css";

const AdminProductPage = () => {
  const [products, setProducts] = useState([]);
  const [sports, setSports] = useState([]);
  const [pageInfo, setPageInfo] = useState({
    currentPage: 1,
    totalPages: 0,
    totalElements: 0,
    size: 10,
  });
  const [searchDto, setSearchDto] = useState({
    sportId: "",
    useYn: "",
    keyword: "",
    page: 1,
    size: 10,
  });

  const [isCreateOpen, setIsCreateOpen] = useState(false);
  const [selectedProdId, setSelectedProdId] = useState(null);

  // 상품 목록 로드
  const fetchProducts = useCallback(
    async (params = searchDto) => {
      try {
        const res = await productApi.getProducts(params);
        
        // PagedResponse 구조에서 데이터와 페이징 정보 추출
        if (res.data.content) {
          setProducts(res.data.content);
          setPageInfo({
            currentPage: res.data.currentPage,
            totalPages: res.data.totalPages,
            totalElements: res.data.totalElements,
            size: res.data.size,
          });
        } else {
          // 배열 응답 처리 (하위 호환)
          setProducts(Array.isArray(res.data) ? res.data : []);
        }
      } catch (err) {
        console.error("상품 로드 실패:", err);
      }
    },
    [searchDto]
  );

  // 검색 핸들러
  const handleSearch = () => {
    const searchParams = {
      ...searchDto,
      page: 1,
    };
    setSearchDto(searchParams);
    fetchProducts(searchParams);
  };

  // 페이지 변경 핸들러
  const handlePageChange = (newPage) => {
    const updatedParams = { ...searchDto, page: newPage };
    setSearchDto(updatedParams);
    fetchProducts(updatedParams);
  };

  useEffect(() => {
    passApi.getActiveSports().then((res) => setSports(res.data || []));
    fetchProducts();
  }, [fetchProducts]);

  return (
    <div className="erp-container">
      <div className="stat-bar">
        <h2>📦 이용권 상품 관리</h2>
        <button className="create-btn" onClick={() => setIsCreateOpen(true)}>
          + 신규 상품 등록
        </button>
      </div>

      {/* 검색 필터 */}
      <div className="filter-card">
        <div className="filter-grid">
          <div className="input-group">
            <label>종목</label>
            <select
              onChange={(e) =>
                setSearchDto({ ...searchDto, sportId: e.target.value })
              }
            >
              <option value="">전체</option>
              {sports.map((s) => (
                <option key={s.sportId} value={s.sportId}>
                  {s.sportNm}
                </option>
              ))}
            </select>
          </div>
          <div className="input-group">
            <label>판매 상태</label>
            <select
              onChange={(e) =>
                setSearchDto({ ...searchDto, useYn: e.target.value })
              }
            >
              <option value="">전체</option>
              <option value="true">판매 중</option>
              <option value="false">판매 중지</option>
            </select>
          </div>
          <div className="input-group">
            <label>상품명 검색</label>
            <input
              type="text"
              placeholder="상품명 입력"
              onChange={(e) =>
                setSearchDto({ ...searchDto, keyword: e.target.value })
              }
            />
          </div>
          <button className="search-btn" onClick={handleSearch}>
            🔍 조회
          </button>
        </div>
      </div>

      {/* 상품 테이블 */}
      <div className="table-card">
        <table className="erp-table">
          <thead>
            <tr>
              <th>ID</th>
              <th>종목</th>
              <th>상품명</th>
              <th>가격</th>
              <th>제공횟수</th>
              <th>상태</th>
              <th>등록일</th>
              <th>관리</th>
            </tr>
          </thead>
          <tbody>
            {products.length === 0 ? (
              <tr>
                <td colSpan="8" style={{ textAlign: "center", padding: "20px" }}>
                  등록된 상품이 없습니다.
                </td>
              </tr>
            ) : (
              products.map((prod) => (
                <tr key={prod.prodId}>
                  <td>{prod.prodId}</td>
                  <td>{prod.sportName}</td>
                  <td style={{ textAlign: "left" }}>
                    <strong>{prod.prodNm}</strong>
                  </td>
                  <td>{prod.prodAmt?.toLocaleString()}원</td>
                  <td>{prod.prvCnt}회</td>
                  <td>
                    <span className={prod.useYn ? "badge-active" : "badge-stop"}>
                      {prod.useYn ? "판매 중" : "판매 중지"}
                    </span>
                  </td>
                  <td>{prod.regDt?.substring(0, 10)}</td>
                  <td>
                    <button
                      className="detail-btn"
                      onClick={() => setSelectedProdId(prod.prodId)}
                    >
                      상세/수정
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {/* 페이지네이션 */}
      {pageInfo.totalPages > 0 && (
        <div className="pagination">
          <button
            className="page-btn"
            disabled={pageInfo.currentPage === 1}
            onClick={() => handlePageChange(1)}
          >
            처음
          </button>
          <button
            className="page-btn"
            disabled={pageInfo.currentPage === 1}
            onClick={() => handlePageChange(pageInfo.currentPage - 1)}
          >
            이전
          </button>
          <span className="page-info">
            {pageInfo.currentPage} / {pageInfo.totalPages} 페이지
            (총 {pageInfo.totalElements}건)
          </span>
          <button
            className="page-btn"
            disabled={pageInfo.currentPage >= pageInfo.totalPages}
            onClick={() => handlePageChange(pageInfo.currentPage + 1)}
          >
            다음
          </button>
          <button
            className="page-btn"
            disabled={pageInfo.currentPage >= pageInfo.totalPages}
            onClick={() => handlePageChange(pageInfo.totalPages)}
          >
            마지막
          </button>
        </div>
      )}

      {isCreateOpen && (
        <ProductCreateModal
          sports={sports}
          onClose={() => setIsCreateOpen(false)}
          onSuccess={fetchProducts}
        />
      )}
      {selectedProdId && (
        <ProductDetailModal
          prodId={selectedProdId}
          onClose={() => setSelectedProdId(null)}
          onRefresh={fetchProducts}
        />
      )}
    </div>
  );
};

export default AdminProductPage;
