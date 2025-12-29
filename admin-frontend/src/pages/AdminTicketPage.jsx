import React, { useState, useEffect, useCallback } from "react";
import passApi from "../api/passApi"; // 기반의 커스텀 API

const AdminTicketPage = () => {
  const [passes, setPasses] = useState([]);
  const [searchDto, setSearchDto] = useState({
    username: "",
    sportName: "",
    status: "",
  });
  const [sports, setSports] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false); // 등록 모달 제어

  // --- API 호출 로직 (passApi 활용) ---
  const fetchPasses = useCallback(async () => {
    try {
      // AdminPassController.getPasses (@ModelAttribute) 대응
      const res = await passApi.getPasses(searchDto);
      console.log("이용권 목록 응답:", res.data);
      // 백엔드 응답이 PagedResponse 구조면: { content: [...] }
      // 아니면 직접 배열이면: [...]
      setPasses(res.data.content || res.data || []);
    } catch (err) {
      console.error("조회 실패", err);
      alert("이용권 목록을 불러오는데 실패했습니다: " + (err.response?.data?.message || err.message));
    }
  }, [searchDto]);

  const fetchSports = async () => {
    try {
      // AdminPassController.getActiveSports 대응
      const res = await passApi.getActiveSports();
      console.log("스포츠 목록 응답:", res.data);
      setSports(res.data || []);
    } catch (err) {
      console.error("스포츠 목록 로드 실패", err);
      alert("스포츠 목록을 불러오는데 실패했습니다: " + (err.response?.data?.message || err.message));
    }
  };

  useEffect(() => {
    const loadData = async () => {
      try {
        // 초기 로드: 검색 조건 없이 전체 목록 조회
        const res = await passApi.getPasses({});
        console.log("이용권 목록 응답:", res.data);
        setPasses(res.data.content || res.data || []);
      } catch (err) {
        console.error("조회 실패", err);
        alert("이용권 목록을 불러오는데 실패했습니다: " + (err.response?.data?.message || err.message));
      }
      
      try {
        const res = await passApi.getActiveSports();
        console.log("스포츠 목록 응답:", res.data);
        setSports(res.data || []);
      } catch (err) {
        console.error("스포츠 목록 로드 실패", err);
      }
    };
    loadData();
  }, []);

  return (
    <div style={styles.container}>
      {/* 상단바 */}
      <div style={styles.statBar}>
        <div style={styles.statItem}>
          전체 이용권: <strong>{passes.length}</strong>
        </div>
        <button style={styles.createBtn} onClick={() => setIsModalOpen(true)}>
          + 수동 등록
        </button>
      </div>

      {/* 검색 필터 영역 - ERP 스타일 카드 레이아웃 */}
      <div style={styles.filterCard}>
        <div style={styles.filterGrid}>
          {/* 회원명 검색 */}
          <div style={styles.inputGroup}>
            <label style={styles.label}>회원명</label>
            <input
              type="text"
              placeholder="회원 이름 입력"
              style={styles.input}
              value={searchDto.username}
              onChange={(e) => setSearchDto({ ...searchDto, username: e.target.value })}
            />
          </div>

          {/* 종목 선택 (백엔드 SportType 기반) */}
          <div style={styles.inputGroup}>
            <label style={styles.label}>스포츠 종목</label>
            <select
              style={styles.select}
              value={searchDto.sportName}
              onChange={(e) => setSearchDto({ ...searchDto, sportName: e.target.value })}
            >
              <option value="">전체 종목</option>
              {sports.map((s) => (
                <option key={s.sportId} value={s.sportNm}>{s.sportNm}</option>
              ))}
            </select>
          </div>

          {/* 상태 필터 */}
          <div style={styles.inputGroup}>
            <label style={styles.label}>이용권 상태</label>
            <select
              style={styles.select}
              value={searchDto.status}
              onChange={(e) => setSearchDto({ ...searchDto, status: e.target.value })}
            >
              <option value="">전체 상태</option>
              <option value="ACTIVE">활성 (ACTIVE)</option>
              <option value="STOP">정지 (STOP)</option>
              <option value="DELETED">삭제 (DELETED)</option>
            </select>
          </div>

          {/* 조회 버튼 */}
          <button style={styles.searchBtn} onClick={fetchPasses}>
            🔍 검색 (Search)
          </button>
        </div>
      </div>

      {/* 메인 데이터 테이블 */}
      <div style={styles.tableCard}>
        <table style={styles.table}>
          <thead>
            <tr>
              <th>ID</th>
              <th>회원명</th>
              <th>스포츠</th>
              <th>잔여 횟수</th>
              <th>상태</th>
              <th>관리</th>
            </tr>
          </thead>
          <tbody>
            {passes.map((pass) => (
              <tr key={pass.passId} style={styles.row}>
                <td>{pass.passId}</td>
                <td>
                  <strong>{pass.userName}</strong>
                </td>
                <td>{pass.sportName}</td>
                <td style={{ color: "#0056b3", fontWeight: "bold" }}>
                  {pass.remainingCount}회
                </td>
                <td>
                  <StatusBadge status={pass.passStatusCode} />
                </td>
                <td>
                  <button onClick={() => alert("이력 조회")}>이력</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* 수동 등록 모달 */}
      {isModalOpen && (
        <PassCreateModal
          sports={sports}
          onClose={() => setIsModalOpen(false)}
          onSuccess={() => {
            setIsModalOpen(false);
            fetchPasses();
          }}
        />
      )}
    </div>
  );
};

// --- [신규] 이용권 수동 등록 모달 컴포넌트 ---
const PassCreateModal = ({ sports, onClose, onSuccess }) => {
  // UserPassCreateRequest 필드와 매핑
  const [formData, setFormData] = useState({
    userId: "",
    sportId: "",
    rmnCnt: 0,
    status: "ACTIVE",
    prodId: null,
  });
  const [userKeyword, setUserKeyword] = useState("");
  const [searchResults, setSearchResults] = useState([]);

  // 회원 검색 (AdminPassController.searchUsers)
  const handleUserSearch = async () => {
    if (!userKeyword) {
      alert("회원명이나 ID를 입력해주세요.");
      return;
    }
    try {
      const res = await passApi.searchUsers(userKeyword);
      console.log("회원 검색 응답:", res.data);
      setSearchResults(res.data || []);
    } catch (err) {
      console.error("회원 검색 실패", err);
      alert("회원 검색에 실패했습니다: " + (err.response?.data?.message || err.message));
    }
  };

  // 등록 제출 (AdminPassController.createPass)
  const handleSubmit = async () => {
    if (!formData.userId || !formData.sportId) {
      alert("회원과 종목을 선택해주세요.");
      return;
    }
    try {
      await passApi.createPass(formData); // @RequestBody 전달
      alert("이용권이 등록되었습니다.");
      onSuccess();
    } catch (err) {
      alert("등록 실패: " + (err.response?.data || "서버 오류"));
    }
  };

  return (
    <div style={styles.modalOverlay}>
      <div style={styles.modalContent}>
        <h3>🎫 이용권 수동 등록</h3>
        <hr />
        {/* 1. 회원 검색 섹션 */}
        <div style={styles.inputGroup}>
          <label>회원 검색 (ID/이름)</label>
          <div style={{ display: "flex", gap: "5px" }}>
            <input
              type="text"
              value={userKeyword}
              onChange={(e) => setUserKeyword(e.target.value)}
            />
            <button onClick={handleUserSearch}>검색</button>
          </div>
          {searchResults.length > 0 && (
            <select
              size="3"
              style={{ width: "100%", marginTop: "5px" }}
              onChange={(e) =>
                setFormData({ ...formData, userId: e.target.value })
              }
            >
              {searchResults.map((u) => (
                <option key={u.userId} value={u.userId}>
                  {u.userName}({u.userId})
                </option>
              ))}
            </select>
          )}
        </div>

        {/* 2. 종목 선택 (SportTypeRepository 기반) */}
        <div style={styles.inputGroup}>
          <label>스포츠 종목</label>
          <select
            onChange={(e) =>
              setFormData({ ...formData, sportId: Number(e.target.value) })
            }
          >
            <option value="">종목 선택</option>
            {sports.map((s) => (
              <option key={s.sportId} value={s.sportId}>
                {s.sportNm}
              </option>
            ))}
          </select>
        </div>

        {/* 3. 횟수 입력 */}
        <div style={styles.inputGroup}>
          <label>부여 횟수</label>
          <input
            type="number"
            min="0"
            onChange={(e) =>
              setFormData({ ...formData, rmnCnt: Number(e.target.value) })
            }
          />
        </div>

        <div style={styles.modalActions}>
          <button onClick={onClose} style={styles.cancelBtn}>
            취소
          </button>
          <button onClick={handleSubmit} style={styles.submitBtn}>
            등록 확정
          </button>
        </div>
      </div>
    </div>
  );
};

// 상태 배지 컴포넌트 (상세 구현)
const StatusBadge = ({ status }) => {
  const statusConfig = {
    ACTIVE: { bg: "#e6f4ea", text: "#1e7e34" },
    STOP: { bg: "#feefe3", text: "#d9480f" },
    DELETED: { bg: "#fce8e6", text: "#c92a2a" },
  };
  const config = statusConfig[status] || { bg: "#f1f3f5", text: "#495057" };
  return (
    <span style={{
      padding: "2px 8px", borderRadius: "4px", fontSize: "12px", fontWeight: "bold",
      backgroundColor: config.bg, color: config.text
    }}>{status}</span>
  );
};

// ERP 스타일 CSS-in-JS (주요 부분)
const styles = {
  container: {
    padding: "24px",
    backgroundColor: "#f8f9fa",
    minHeight: "100vh",
    fontFamily: "Inter, sans-serif",
  },
  statBar: {
    display: "flex",
    justifyContent: "space-between",
    marginBottom: "16px",
  },
  filterCard: {
    background: "#fff",
    padding: "20px",
    borderRadius: "8px",
    border: "1px solid #dee2e6",
    marginBottom: "20px",
    boxShadow: "0 2px 4px rgba(0,0,0,0.05)",
  },
  filterGrid: {
    display: "grid",
    gridTemplateColumns: "repeat(4, 1fr)",
    gap: "15px",
    alignItems: "end",
  },
  label: { fontSize: "13px", color: "#666", marginBottom: "5px", fontWeight: "600" },
  input: { padding: "8px", border: "1px solid #ced4da", borderRadius: "4px", width: "100%" },
  select: { padding: "8px", border: "1px solid #ced4da", borderRadius: "4px", backgroundColor: "#fff", width: "100%" },
  searchBtn: {
    backgroundColor: "#495057", color: "#fff", border: "none", padding: "9px",
    borderRadius: "4px", cursor: "pointer", fontWeight: "bold"
  },
  tableCard: {
    background: "#fff",
    borderRadius: "8px",
    border: "1px solid #dee2e6",
    overflow: "hidden",
  },
  table: { width: "100%", borderCollapse: "collapse", fontSize: "14px" },
  row: { borderBottom: "1px solid #eee", textAlign: "center", height: "48px" },
  createBtn: {
    backgroundColor: "#007bff",
    color: "#fff",
    border: "none",
    padding: "8px 16px",
    borderRadius: "4px",
    cursor: "pointer",
  },
  modalOverlay: {
    position: "fixed",
    top: 0,
    left: 0,
    width: "100%",
    height: "100%",
    backgroundColor: "rgba(0,0,0,0.5)",
    display: "flex",
    justifyContent: "center",
    alignItems: "center",
  },
  modalContent: {
    background: "#fff",
    padding: "30px",
    borderRadius: "8px",
    width: "400px",
    boxShadow: "0 4px 15px rgba(0,0,0,0.2)",
  },
  inputGroup: {
    marginBottom: "15px",
    display: "flex",
    flexDirection: "column",
  },
  modalActions: {
    display: "flex",
    justifyContent: "flex-end",
    gap: "10px",
    marginTop: "20px",
  },
  submitBtn: {
    backgroundColor: "#28a745",
    color: "#fff",
    border: "none",
    padding: "10px 20px",
    borderRadius: "4px",
    cursor: "pointer",
  },
  cancelBtn: {
    backgroundColor: "#6c757d",
    color: "#fff",
    border: "none",
    padding: "10px 20px",
    borderRadius: "4px",
    cursor: "pointer",
  },
};

export default AdminTicketPage;
