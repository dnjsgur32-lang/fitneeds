package com.project.app.userpass.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.project.app.userpass.entity.PassLog;

@Mapper
public interface PassLogMapper {
    List<PassLog> findTop5ByUserPassIdOrderByRegDtDesc(Long userPassId);
}

