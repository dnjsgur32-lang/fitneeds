package com.project.app.notice.service;

import com.project.app.notice.dto.NoticeDto;
import com.project.app.notice.mapper.AdminNoticeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AdminNoticeService {

    private final AdminNoticeMapper adminNoticeMapper;

    public AdminNoticeService(AdminNoticeMapper adminNoticeMapper) {
        this.adminNoticeMapper = adminNoticeMapper;
    }

    /**
     * =========================
     * ADMIN 공지사항 목록 조회 (기존, 페이징 없음)
     * =========================
     */
    public List<NoticeDto> getNoticeList() {

        List<NoticeDto> list = adminNoticeMapper.selectNoticeList();
        LocalDateTime now = LocalDateTime.now();

        for (NoticeDto notice : list) {
            // 종료 날짜가 있고, 현재 시간보다 과거면 자동 숨김
            if (
                    notice.getDisplayEnd() != null
                            && notice.getDisplayEnd().isBefore(now)
            ) {
                notice.setIsVisible(false);
            }
        }

        return list;
    }

    /**
     * =========================
     * ADMIN 공지사항 목록 조회 (페이징)
     * - page: 1부터 시작
     * - size: 페이지당 건수 (기본 10)
     * =========================
     */
    public PagedResult<NoticeDto> getNoticeListPaged(int page, int size) {

        int offset = (page - 1) * size;

        List<NoticeDto> list =
                adminNoticeMapper.selectNoticeListPaged(offset, size);

        int totalCount = adminNoticeMapper.selectNoticeCount();
        LocalDateTime now = LocalDateTime.now();

        for (NoticeDto notice : list) {
            // 종료 날짜가 있고, 현재 시간보다 과거면 자동 숨김
            if (
                notice.getDisplayEnd() != null
                && notice.getDisplayEnd().isBefore(now)
            ) {
                notice.setIsVisible(false);
            }
        }

        return new PagedResult<>(list, totalCount);
    }

    /**
     * =========================
     * ADMIN 공지사항 상세 조회
     * =========================
     */
    public NoticeDto getNoticeDetail(Long postId) {
        return adminNoticeMapper.selectNoticeDetail(postId);
    }

    /**
     * =========================
     * ADMIN 공지사항 등록
     * =========================
     */
    @Transactional
    public void createNotice(NoticeDto dto) {

        dto.setPostType("NOTICE");
        dto.setWriterType("STAFF");
        dto.setViews(0);
        dto.setIsVisible(true);

        // 🔥 임시 관리자 ID (권한 연동 전)
        dto.setWriterId("1");

        if (dto.getTitle() == null || dto.getTitle().trim().isEmpty()
                || dto.getContent() == null || dto.getContent().trim().isEmpty()) {
            throw new IllegalArgumentException("필수값 누락 (title, content)");
        }

        adminNoticeMapper.insertNotice(dto);
    }

    /**
     * =========================
     * ADMIN 공지사항 수정
     * =========================
     */
    @Transactional
    public void updateNotice(NoticeDto dto) {
        dto.setPostType("NOTICE");
        adminNoticeMapper.updateNotice(dto);
    }

    /**
     * =========================
     * ADMIN 공지사항 숨김 / 보이기
     * =========================
     */
    @Transactional
    public void updateVisible(Long postId, boolean visible) {
        adminNoticeMapper.updateVisible(postId, visible);
    }

    /**
     * =========================
     * ADMIN 공지사항 삭제
     * =========================
     */
    @Transactional
    public void deleteNotice(Long postId) {
        adminNoticeMapper.deleteNotice(postId);
    }

    /**
     * =========================
     * 페이징 응답용 내부 DTO
     * (커뮤니티와 동일한 구조)
     * =========================
     */
    public static class PagedResult<T> {
        private List<T> list;
        private int totalCount;

        public PagedResult(List<T> list, int totalCount) {
            this.list = list;
            this.totalCount = totalCount;
        }

        public List<T> getList() {
            return list;
        }

        public int getTotalCount() {
            return totalCount;
        }
    }
}
