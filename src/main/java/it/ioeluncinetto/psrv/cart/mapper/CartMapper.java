package it.ioeluncinetto.psrv.cart.mapper;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface CartMapper {

    void insert(@Param("id") UUID id, @Param("expiresAt") OffsetDateTime expiresAt);

    CartRow findById(@Param("id") UUID id);

    void touch(@Param("id") UUID id, @Param("expiresAt") OffsetDateTime expiresAt);
}
