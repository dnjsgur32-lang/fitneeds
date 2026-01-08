package com.project.app.sportTypes.service;

import com.project.app.sportTypes.dto.SportTypeDto.*;
import com.project.app.sportTypes.dto.SportSearchResponse;
import com.project.app.sportTypes.entity.SportType;
import com.project.app.sportTypes.repository.SportTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SportTypeService {

    private final SportTypeRepository repo;

    @Transactional
    public List<Resp> list() {
        List<SportType> list = repo.findAll();

        return list.stream().map(this::toResp).toList();
    }

    @Transactional
    public Resp create(CreateReq req) {
        SportType st = repo.save(
                SportType.builder()
                        .sportNm(req.name().trim())
                        .sportMemo(req.memo() == null ? null : req.memo().trim())
                        .useYn(true)
                        .build()
        );

        return toResp(st);
    }

    @Transactional
    public Resp update(Long id, UpdateReq req) {
        SportType st = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("SportType not found: " + id));

        st.update(req.name().trim(), req.memo() == null ? null : req.memo().trim());
        return toResp(st);
    }

    @Transactional
    public void deactivate(Long id) {
        SportType st = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("SportType not found: " + id));
        st.deactivate();
    }

    // 활성화된 스포츠 타입 조회
    @Transactional(readOnly = true)
    public List<SportSearchResponse> getActiveSports() {
        return repo.findByUseYnOrderBySportNm(true).stream()
                .map(SportSearchResponse::from)
                .toList();
    }

    // 스포츠명으로 조회
    @Transactional(readOnly = true)
    public SportSearchResponse findBySportNm(String sportNm) {
        return repo.findBySportNm(sportNm)
                .map(SportSearchResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Sports not found: " + sportNm));
    }

    // 스포츠명 검색
    @Transactional(readOnly = true)
    public List<SportSearchResponse> searchBySportNm(String sportNm) {
        return repo.findBySportNmContaining(sportNm).stream()
                .map(SportSearchResponse::from)
                .toList();
    }

    private Resp toResp(SportType e) {
        return new Resp(
                e.getSportId(),
                e.getSportNm(),
                e.getSportMemo(),
                Boolean.TRUE.equals(e.getUseYn()),
                e.getRegDt(),
                e.getUpdDt(),
                e.getDelDt()
        );
    }
}
