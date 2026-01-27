// file: src/pages/MyClass/AdminMyClassDetailPage.jsx
import React, { useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import "../Teachers/css/AdminTeachers.css";
import { getMyScheduleDetail, getMyScheduleReservations } from "../../api/myclass";

const SCHEDULE_STATUS_LABEL = {
    OPEN: "오픈",
    CLOSED: "마감",
    CANCELED: "취소",
};

const RSVP_STATUS_LABEL = {
    RESERVED: "예약",
    CONFIRMED: "확정",
    COMPLETED: "완료",
    CANCELED: "취소",
};

function fmtTime(v) {
    if (!v) return "-";
    if (typeof v === "string" && v.length >= 5) return v.slice(0, 5);
    return String(v);
}

function unwrapList(res) {
    const x = res?.data ?? res;
    if (Array.isArray(x)) return x;
    return x?.items ?? x?.list ?? x?.reservations ?? [];
}

function normalizeSchedule(d) {
    const s = d || {};
    return {
        progNm: s.progNm ?? s.prog_nm ?? "-",
        brchNm: s.brchNm ?? s.brch_nm ?? "-",
        teacherName: s.teacherName ?? s.teacher_name ?? "-",
        date: s.strtDt ?? s.strt_dt ?? "-",
        strtTm: s.strtTm ?? s.strt_tm,
        endTm: s.endTm ?? s.end_tm,
        max: s.maxNopCnt ?? s.max_nop_cnt ?? "-",
        rsv: s.rsvCnt ?? s.rsv_cnt ?? 0,
        sttsCd: s.sttsCd ?? s.stts_cd,
        desc: s.description ?? s.DESCRIPTION ?? "",
    };
}

export default function AdminMyClassDetailPage() {
    const navigate = useNavigate();
    const { schdId: p1, id: p2, scheduleId: p3 } = useParams();
    const schdId = p1 ?? p2 ?? p3;

    const [detail, setDetail] = useState(null);
    const [reservations, setReservations] = useState([]);
    const [loading, setLoading] = useState(false);
    const [errMsg, setErrMsg] = useState("");

    useEffect(() => {
        if (!schdId) return;

        const load = async () => {
            setLoading(true);
            setErrMsg("");

            try {
                const d = await getMyScheduleDetail(schdId);
                const dObj = d?.data ?? d ?? null;
                setDetail(dObj);

                const rs = await getMyScheduleReservations(schdId);
                setReservations(unwrapList(rs));
            } catch (e) {
                setDetail(null);
                setReservations([]);

                const status = e?.response?.status ?? "";
                const msg = e?.response?.data?.message || e?.message || "조회 실패";
                setErrMsg(`[${status}] ${msg}`.trim());
            } finally {
                setLoading(false);
            }
        };

        load();
    }, [schdId]);

    const vm = useMemo(() => {
        const s = normalizeSchedule(detail);

        return {
            progNm: s.progNm,
            brchNm: s.brchNm,
            teacherName: s.teacherName,
            date: s.date,
            time: `${fmtTime(s.strtTm)} ~ ${fmtTime(s.endTm)}`,
            max: s.max,
            rsv: s.rsv,
            sttsLabel: SCHEDULE_STATUS_LABEL[s.sttsCd] || s.sttsCd || "-",
            desc: s.desc,
        };
    }, [detail]);

    return (
        <div className="teachers-page">
            <div className="teachers-header">
                <div>
                    <div className="teachers-breadcrumb">MYCLASS - 수업 상세</div>
                    <h2 className="teachers-title">내 수업 상세</h2>
                </div>

                <div className="teachers-header-actions">
                    <button className="btn-sm" onClick={() => navigate("/teachers")} disabled={loading}>
                        강사 목록
                    </button>
                    <button className="btn-sm" onClick={() => navigate("/myclass")} disabled={loading}>
                        목록으로
                    </button>
                </div>
            </div>

            <div className="teachers-content">
                {errMsg && <div className="teachers-error">{errMsg}</div>}

                {loading ? (
                    <div className="teachers-loading">로딩 중...</div>
                ) : !detail ? (
                    <div className="teachers-empty">데이터가 없습니다.</div>
                ) : (
                    <div className="detail-grid">
                        <div className="panel">
                            <div className="panel-title">수업(스케줄) 정보</div>

                            <div className="kv">
                                <div className="kv-row">
                                    <div className="kv-k">수업명</div>
                                    <div className="kv-v">{vm.progNm}</div>
                                </div>
                                <div className="kv-row">
                                    <div className="kv-k">지점명</div>
                                    <div className="kv-v">{vm.brchNm}</div>
                                </div>
                                <div className="kv-row">
                                    <div className="kv-k">강사명</div>
                                    <div className="kv-v">{vm.teacherName}</div>
                                </div>
                                <div className="kv-row">
                                    <div className="kv-k">일자</div>
                                    <div className="kv-v">{vm.date}</div>
                                </div>
                                <div className="kv-row">
                                    <div className="kv-k">시간</div>
                                    <div className="kv-v">{vm.time}</div>
                                </div>
                                <div className="kv-row">
                                    <div className="kv-k">정원</div>
                                    <div className="kv-v">{vm.max}</div>
                                </div>
                                <div className="kv-row">
                                    <div className="kv-k">예약</div>
                                    <div className="kv-v">{vm.rsv}</div>
                                </div>
                                <div className="kv-row">
                                    <div className="kv-k">상태</div>
                                    <div className="kv-v">{vm.sttsLabel}</div>
                                </div>
                                <div className="kv-row">
                                    <div className="kv-k">설명</div>
                                    <div className="kv-v">{vm.desc || "-"}</div>
                                </div>
                            </div>
                        </div>

                        <div className="panel">
                            <div className="panel-title">예약자 현황</div>
                            <div className="hint">RESERVATION + (선택) CLASS_ATTENDANCE 조인 결과를 표시합니다.</div>

                            <div className="teachers-table-wrap" style={{ marginTop: 12 }}>
                                <table>
                                    <thead>
                                    <tr>
                                        <th>회원명</th>
                                        <th>예약일</th>
                                        <th>예약시간</th>
                                        <th>상태</th>
                                        <th>출석</th>
                                        <th>체크인</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {reservations.length === 0 ? (
                                        <tr>
                                            <td colSpan={6} style={{ padding: 20 }}>
                                                예약자가 없습니다.
                                            </td>
                                        </tr>
                                    ) : (
                                        reservations.map((r, idx) => {
                                            const userName = r.userName ?? r.user_name ?? "-";
                                            const rsvDt = r.rsvDt ?? r.rsv_dt ?? "-";
                                            const rsvTime = fmtTime(r.rsvTime ?? r.rsv_time);

                                            const sttsCd = r.sttsCd ?? r.stts_cd;
                                            const sttsLabel = RSVP_STATUS_LABEL[sttsCd] || sttsCd || "-";

                                            const atnd = r.atndYn ?? r.atnd_yn;
                                            const atndLabel =
                                                atnd === 1 || atnd === true
                                                    ? "출석"
                                                    : atnd === 0 || atnd === false
                                                        ? "미출석"
                                                        : "-";

                                            const checkinAt = r.checkinAt ?? r.checkin_at ?? "-";

                                            return (
                                                <tr key={(r.rsvId ?? r.rsv_id) ?? idx}>
                                                    <td style={{ maxWidth: 260, wordBreak: "break-all" }}>{userName}</td>
                                                    <td>{rsvDt}</td>
                                                    <td>{rsvTime}</td>
                                                    <td>{sttsLabel}</td>
                                                    <td>{atndLabel}</td>
                                                    <td>{checkinAt}</td>
                                                </tr>
                                            );
                                        })
                                    )}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    );
}