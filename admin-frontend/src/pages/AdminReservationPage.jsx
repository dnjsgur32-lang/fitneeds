import React, { useEffect, useState } from 'react';
import { reservationService } from '../api/reservation';
import ReservationModal from '../components/ReservationModal';
import '../styles/pgc.css';

function AdminReservationPage() {
  const [reservations, setReservations] = useState([]);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [selectedRsvId, setSelectedRsvId] = useState(null);

  // 목록 로드 (MyBatis selectReservationList 호출)
  const fetchReservations = async () => {
    try {
      const res = await reservationService.getList();
      setReservations(res.data);
    } catch (error) {
      console.error('데이터 로드 실패:', error);
      alert('목록을 불러오는데 실패했습니다.');
    }
  };

  useEffect(() => { fetchReservations(); }, []);

  return (
    <div className="erp-page">
      <div className="header-flex">
        <h2>📅 예약 현황 관리</h2>
        <button className="btn-primary" onClick={() => {
          setSelectedRsvId(null); // 등록 모드
          setIsModalOpen(true);
        }}>+ 예약 수동 등록</button>
      </div>

      <table className="erp-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>회원명</th>
            <th>종목</th>
            <th>예약일시</th>
            <th>상태</th>
            <th>관리</th>
          </tr>
        </thead>
        <tbody>
          {reservations.length === 0 && (
            <tr>
              <td colSpan="6" style={{ textAlign: 'center', padding: '20px' }}>
                예약 내역이 없습니다.
              </td>
            </tr>
          )}
          {reservations.map((r) => (
            <tr key={r.rsvId}>
              <td>{r.rsvId}</td>
              <td>{r.memberName}</td>
              <td>{r.sportName}</td>
              <td>{r.rsvDt} {r.rsvTime}</td>
              <td><span className={`status-badge ${r.sttsCd}`}>{r.sttsCd}</span></td>
              <td>
                <button className="btn-outline" onClick={() => {
                  setSelectedRsvId(r.rsvId);
                  setIsModalOpen(true);
                }}>상세/수정</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {/* 예약 등록/수정 모달 */}
      {isModalOpen && (
        <ReservationModal 
          rsvId={selectedRsvId} 
          onClose={() => setIsModalOpen(false)} 
          onRefresh={fetchReservations}
        />
      )}
    </div>
  );
}

export default AdminReservationPage;