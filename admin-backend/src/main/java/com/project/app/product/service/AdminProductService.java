package com.project.app.product.service;

import com.project.app.product.dto.ProductCreateRequest;
import com.project.app.product.dto.ProductResponse;
import com.project.app.product.dto.ProductSearchRequest;
import com.project.app.product.dto.ProductUpdateRequest;
import com.project.app.product.entity.SportType;
import com.project.app.product.entity.PassProduct;
import com.project.app.product.mapper.TicketProductMapper;
import com.project.app.product.repository.SportTypeRepository;
import com.project.app.product.repository.TicketProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminProductService {

    private final TicketProductRepository productRepository;
    private final TicketProductMapper productMapper;
    private final SportTypeRepository sportTypeRepository;

    //리스트조회
    public List<ProductResponse> getProductList(ProductSearchRequest request) {
        return productMapper.selectProductList(request);
    }

    // 2. 상세 조회 (JPA -> DTO 변환)
    public ProductResponse getProductDetail(Long productId) {
        PassProduct product = findProductById(productId);

        return new ProductResponse(
                product.getProdId(),
                product.getSport().getSportId(),
                product.getSport().getSportNm(),
                product.getProdNm(),
                product.getProdAmt(),
                product.getPrvCnt(),
                product.getUseYn(),
                product.getRegDt(),
                product.getUpdDt()
        );
    }

    @Transactional
    public void createProduct(ProductCreateRequest request) {
        SportType sportType = sportTypeRepository.findById(request.sportId())
                .orElseThrow(() -> new IllegalArgumentException("스포츠 종목 정보를 찾을 수 없습니다."));

        PassProduct product = PassProduct.builder()
                .sportType(sportType)
                .prodNm(request.prodNm())
                .prodAmt(request.prodAmt())
                .prvCnt(request.prvCnt())
                .build();

        productRepository.save(product);
    }

    //정보수정
    @Transactional
    public void updateProduct(Long productId, ProductUpdateRequest request) {
        PassProduct product = findProductById(productId);

        product.updateInfo(
                request.prodNm(),
                request.prodAmt(),
                request.prvCnt()
        );
    }

    //상태변경
    @Transactional
    public void updateProductStatus(Long productId, Boolean useYn) {
        PassProduct product = findProductById(productId);
        product.updateStatus(useYn);
    }

    //6. 삭제
    @Transactional
    public void deleteProduct(Long productId) {
        PassProduct product = findProductById(productId);
        productRepository.delete(product);
    }

    private PassProduct findProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("상품 정보를 찾을 수 없습니다."));
    }
}
