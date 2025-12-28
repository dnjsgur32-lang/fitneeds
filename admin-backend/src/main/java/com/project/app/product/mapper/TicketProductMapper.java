package com.project.app.product.mapper;

import com.project.app.product.dto.ProductResponse;
import com.project.app.product.dto.ProductSearchRequest;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface TicketProductMapper {

    List<ProductResponse> selectProductList(ProductSearchRequest request);
}
