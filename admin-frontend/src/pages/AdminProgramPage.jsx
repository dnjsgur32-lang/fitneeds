import { useState, useEffect } from 'react'
import { useNavigate } from 'react-router-dom'
import { programApi, sportTypeApi } from '../api'

function AdminProgramPage() {
  const [items, setItems] = useState([])
  const [sportTypes, setSportTypes] = useState([])
  const [loading, setLoading] = useState(true)
  const [showModal, setShowModal] = useState(false)
  const [editingItem, setEditingItem] = useState(null)
  const [formData, setFormData] = useState({
    progNm: '',
    sportId: '',
    typeCd: 'PERSONAL',
    useYn: 1,
    oneTimeAmt: '',
    rwdGamePoint: '',
    detailTypeCd: ''
  })
  const navigate = useNavigate()

  useEffect(() => {
    loadSportTypes()
    loadData()
  }, [])

  const loadSportTypes = async () => {
    try {
      const response = await sportTypeApi.getAll()
      let sportTypesData = Array.isArray(response) ? response : (response?.data || [])
      setSportTypes(sportTypesData)
    } catch (error) {
      console.error('Failed to load sport types:', error)
      setSportTypes([])
    }
  }

  const loadData = async () => {
    try {
      setLoading(true)
      const response = await programApi.getAll()
      // API는 배열을 직접 반환
      let programs = []
      if (Array.isArray(response)) {
        programs = response
      } else if (Array.isArray(response?.data)) {
        programs = response.data
      } else {
        programs = []
      }
      setItems(programs)
    } catch (error) {
      console.error('Error loading data:', error)
      alert('데이터를 불러오는 중 오류가 발생했습니다.')
    } finally {
      setLoading(false)
    }
  }

  const handleCreate = () => {
    setEditingItem(null)
    setFormData({
      progNm: '',
      sportId: '',
      typeCd: 'PERSONAL',
      useYn: 1,
      oneTimeAmt: '',
      rwdGamePoint: '',
      detailTypeCd: ''
    })
    setShowModal(true)
  }

  const handleEdit = (item) => {
    setEditingItem(item)
    setFormData({
      progNm: item.progNm || '',
      sportId: String(item.sportId || ''),
      typeCd: item.typeCd || 'PERSONAL',
      useYn: item.useYn !== undefined ? item.useYn : 1,
      oneTimeAmt: item.oneTimeAmt ? String(item.oneTimeAmt) : '',
      rwdGamePoint: item.rwdGamePoint ? String(item.rwdGamePoint) : '',
      detailTypeCd: item.detailTypeCd || ''
    })
    setShowModal(true)
  }

  const handleFormChange = (e) => {
    const { name, value } = e.target
    setFormData(prev => ({
      ...prev,
      [name]: name === 'useYn' ? (value === '1' ? 1 : 0) : 
              (name === 'oneTimeAmt' || name === 'rwdGamePoint' ? value : value)
    }))
  }

  const handleDelete = async (progId) => {
    if (!confirm('정말 삭제하시겠습니까?')) return
    
    try {
      await programApi.delete(progId)
      alert('삭제되었습니다.')
      loadData()
    } catch (error) {
      console.error('Error deleting:', error)
      alert('삭제 중 오류가 발생했습니다.')
    }
  }

  const handleSave = async () => {
    if (!formData.progNm || !formData.sportId) {
      alert('프로그램명과 스포츠 종목을 입력해주세요.')
      return
    }
    
    if (!formData.oneTimeAmt || !formData.rwdGamePoint) {
      alert('1회 금액과 보상 게임 포인트를 선택해주세요.')
      return
    }

    try {
      const data = {
        progNm: formData.progNm.trim(),
        sportId: formData.sportId,
        typeCd: formData.typeCd,
        useYn: formData.useYn,
        oneTimeAmt: parseInt(formData.oneTimeAmt),
        rwdGamePoint: parseInt(formData.rwdGamePoint),
        detailTypeCd: formData.detailTypeCd || null
      }

      if (editingItem) {
        await programApi.update(editingItem.progId, data)
        alert('수정되었습니다.')
      } else {
        await programApi.create(data)
        alert('생성되었습니다.')
      }
      setShowModal(false)
      loadData()
    } catch (error) {
      console.error('Error saving:', error)
      alert('저장 중 오류가 발생했습니다. ' + (error.response?.data?.message || error.message))
    }
  }

  if (loading) {
    return <div className="p-4">로딩 중...</div>
  }

  return (
    <div className="p-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2>프로그램 관리</h2>
        <button className="btn btn-primary" onClick={handleCreate}>
          <i className="bi bi-plus-circle"></i> 추가
        </button>
      </div>

      <div className="table-responsive">
        <table className="table table-striped table-hover">
          <thead>
            <tr>
            <th>Program ID</th>
            <th>Program Name</th>
            <th>스포츠 종목</th>
            <th>Type Code</th>
            <th>Use Y/N</th>
            <th>One Time Amount</th>
            <th>Reward Game Point</th>
            <th>Registration Date Time</th>
              <th>작업</th>
            </tr>
          </thead>
          <tbody>
            {items.map((item) => {
              const sportType = sportTypes.find(st => String(st.sportId) === String(item.sportId))
              return (
              <tr key={item.progId}>
                <td>{item.progId}</td>
                <td>{item.progNm}</td>
                <td>{sportType?.sportNm || item.sportId || '-'}</td>
                <td>{item.typeCd}</td>
                <td>{item.useYn === 1 ? '사용' : '미사용'}</td>
                <td>{item.oneTimeAmt?.toLocaleString() || 0}원</td>
                <td>{item.rwdGamePoint || 0}</td>
                <td>{item.regDt ? new Date(item.regDt).toLocaleString() : '-'}</td>
                <td>
                  <button 
                    className="btn btn-sm btn-outline-primary me-2" 
                    onClick={() => handleEdit(item)}
                  >
                    수정
                  </button>
                  <button 
                    className="btn btn-sm btn-outline-danger" 
                    onClick={() => handleDelete(item.progId)}
                  >
                    삭제
                  </button>
                </td>
              </tr>
              )
            })}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div 
          style={{
            position: 'fixed',
            top: 0,
            left: 0,
            right: 0,
            bottom: 0,
            background: 'rgba(0,0,0,0.5)',
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            zIndex: 1050,
            backdropFilter: 'blur(2px)'
          }}
          onClick={() => setShowModal(false)}
        >
          <div 
            style={{
              background: '#fff',
              borderRadius: '12px',
              padding: '32px',
              maxWidth: '600px',
              width: '90%',
              maxHeight: '90vh',
              overflowY: 'auto',
              boxShadow: '0 10px 40px rgba(0,0,0,0.2)'
            }}
            onClick={(e) => e.stopPropagation()}
          >
            <div style={{ 
              display: 'flex', 
              justifyContent: 'space-between', 
              alignItems: 'center',
              marginBottom: '24px',
              paddingBottom: '16px',
              borderBottom: '1px solid #e0e0e0'
            }}>
              <h2 style={{ margin: 0, fontSize: '20px', fontWeight: '600' }}>
                {editingItem ? '프로그램 수정' : '프로그램 등록'}
              </h2>
              <button 
                type="button" 
                onClick={() => setShowModal(false)}
                style={{
                  background: 'none',
                  border: 'none',
                  fontSize: '24px',
                  cursor: 'pointer',
                  color: '#666',
                  padding: '0',
                  width: '28px',
                  height: '28px',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  borderRadius: '4px'
                }}
                onMouseOver={(e) => e.target.style.background = '#f0f0f0'}
                onMouseOut={(e) => e.target.style.background = 'none'}
              >
                ×
              </button>
            </div>

            <div style={{ display: 'flex', flexDirection: 'column', gap: '16px' }}>
              <div>
                <label style={{ 
                  display: 'block', 
                  marginBottom: '8px', 
                  fontSize: '14px',
                  fontWeight: '500'
                }}>
                  프로그램명 <span style={{color: 'red'}}>*</span>
                </label>
                <input
                  type="text"
                  name="progNm"
                  value={formData.progNm}
                  onChange={handleFormChange}
                  required
                  placeholder="예: 기초 요가 클래스"
                  style={{
                    width: '100%',
                    padding: '10px',
                    border: '1px solid #ddd',
                    borderRadius: '8px',
                    fontSize: '14px',
                    boxSizing: 'border-box'
                  }}
                />
              </div>

              <div>
                <label style={{ 
                  display: 'block', 
                  marginBottom: '8px', 
                  fontSize: '14px',
                  fontWeight: '500'
                }}>
                  스포츠 종목 <span style={{color: 'red'}}>*</span>
                </label>
                <select
                  name="sportId"
                  value={formData.sportId}
                  onChange={handleFormChange}
                  required
                  style={{
                    width: '100%',
                    padding: '10px',
                    border: '1px solid #ddd',
                    borderRadius: '8px',
                    fontSize: '14px',
                    boxSizing: 'border-box'
                  }}
                >
                  <option value="">선택하세요</option>
                  {sportTypes.map(sport => (
                    <option key={sport.sportId} value={String(sport.sportId)}>
                      {sport.sportNm}
                    </option>
                  ))}
                </select>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                <div>
                  <label style={{ 
                    display: 'block', 
                    marginBottom: '8px', 
                    fontSize: '14px',
                    fontWeight: '500'
                  }}>
                    타입 코드 <span style={{color: 'red'}}>*</span>
                  </label>
                  <select
                    name="typeCd"
                    value={formData.typeCd}
                    onChange={handleFormChange}
                    required
                    style={{
                      width: '100%',
                      padding: '10px',
                      border: '1px solid #ddd',
                      borderRadius: '8px',
                      fontSize: '14px',
                      boxSizing: 'border-box'
                    }}
                  >
                    <option value="PERSONAL">개인</option>
                    <option value="GROUP">그룹</option>
                  </select>
                </div>
              </div>

              <div>
                <label style={{ 
                  display: 'block', 
                  marginBottom: '8px', 
                  fontSize: '14px',
                  fontWeight: '500'
                }}>
                  상세유형코드
                </label>
                <select
                  name="detailTypeCd"
                  value={formData.detailTypeCd || ''}
                  onChange={handleFormChange}
                  style={{
                    width: '100%',
                    padding: '10px',
                    border: '1px solid #ddd',
                    borderRadius: '8px',
                    fontSize: '14px',
                    boxSizing: 'border-box'
                  }}
                >
                  <option value="">선택하세요 (선택사항)</option>
                  <option value="BEGINNER">초급반 (BEGINNER)</option>
                  <option value="INTERMEDIATE">중급반 (INTERMEDIATE)</option>
                  <option value="ADVANCED">고급반 (ADVANCED)</option>
                  <option value="HIPHOP">힙합 (HIPHOP)</option>
                  <option value="KPOP">케이팝 (KPOP)</option>
                  <option value="LATIN">라틴 (LATIN)</option>
                  <option value="MEDITATION">명상 (MEDITATION)</option>
                  <option value="CORE">코어 (CORE)</option>
                  <option value="DIET">다이어트 (DIET)</option>
                  <option value="FREESTYLE">프리스타일 (FREESTYLE)</option>
                </select>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
                <div>
                  <label style={{ 
                    display: 'block', 
                    marginBottom: '8px', 
                    fontSize: '14px',
                    fontWeight: '500'
                  }}>
                    1회 금액 (원) <span style={{color: 'red'}}>*</span>
                  </label>
                  <select
                    name="oneTimeAmt"
                    value={formData.oneTimeAmt || ''}
                    onChange={handleFormChange}
                    required
                    style={{
                      width: '100%',
                      padding: '10px',
                      border: '1px solid #ddd',
                      borderRadius: '8px',
                      fontSize: '14px',
                      boxSizing: 'border-box'
                    }}
                  >
                    <option value="">선택하세요</option>
                    <option value="15000">15,000원</option>
                    <option value="20000">20,000원</option>
                    <option value="25000">25,000원</option>
                    <option value="30000">30,000원</option>
                    <option value="35000">35,000원</option>
                    <option value="40000">40,000원</option>
                    <option value="50000">50,000원</option>
                    <option value="60000">60,000원</option>
                  </select>
                </div>

                <div>
                  <label style={{ 
                    display: 'block', 
                    marginBottom: '8px', 
                    fontSize: '14px',
                    fontWeight: '500'
                  }}>
                    보상 게임 포인트 <span style={{color: 'red'}}>*</span>
                  </label>
                  <select
                    name="rwdGamePoint"
                    value={formData.rwdGamePoint || ''}
                    onChange={handleFormChange}
                    required
                    style={{
                      width: '100%',
                      padding: '10px',
                      border: '1px solid #ddd',
                      borderRadius: '8px',
                      fontSize: '14px',
                      boxSizing: 'border-box'
                    }}
                  >
                    <option value="">선택하세요</option>
                    <option value="100">100 포인트</option>
                    <option value="150">150 포인트</option>
                    <option value="200">200 포인트</option>
                    <option value="250">250 포인트</option>
                    <option value="300">300 포인트</option>
                    <option value="350">350 포인트</option>
                    <option value="400">400 포인트</option>
                    <option value="500">500 포인트</option>
                  </select>
                </div>
              </div>

              <div>
                <label style={{ 
                  display: 'block', 
                  marginBottom: '8px', 
                  fontSize: '14px',
                  fontWeight: '500'
                }}>
                  사용 여부 <span style={{color: 'red'}}>*</span>
                </label>
                <select
                  name="useYn"
                  value={formData.useYn}
                  onChange={handleFormChange}
                  required
                  style={{
                    width: '100%',
                    padding: '10px',
                    border: '1px solid #ddd',
                    borderRadius: '8px',
                    fontSize: '14px',
                    boxSizing: 'border-box'
                  }}
                >
                  <option value="1">사용</option>
                  <option value="0">미사용</option>
                </select>
              </div>
            </div>

            <div style={{ 
              display: 'flex', 
              gap: '12px', 
              marginTop: '24px',
              justifyContent: 'flex-end',
              paddingTop: '16px',
              borderTop: '1px solid #e0e0e0'
            }}>
              <button
                onClick={() => setShowModal(false)}
                style={{
                  padding: '10px 20px',
                  background: '#6c757d',
                  color: '#fff',
                  border: 'none',
                  borderRadius: '8px',
                  fontSize: '14px',
                  fontWeight: '500',
                  cursor: 'pointer'
                }}
              >
                취소
              </button>
              <button
                onClick={handleSave}
                style={{
                  padding: '10px 20px',
                  background: '#007bff',
                  color: '#fff',
                  border: 'none',
                  borderRadius: '8px',
                  fontSize: '14px',
                  fontWeight: '500',
                  cursor: 'pointer'
                }}
              >
                {editingItem ? '수정' : '등록'}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  )
}

export default AdminProgramPage
