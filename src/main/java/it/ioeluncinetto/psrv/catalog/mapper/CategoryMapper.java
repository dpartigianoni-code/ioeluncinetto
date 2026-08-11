package it.ioeluncinetto.psrv.catalog.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CategoryMapper {

    boolean existsActiveByCode(@Param("code") String code);
}
