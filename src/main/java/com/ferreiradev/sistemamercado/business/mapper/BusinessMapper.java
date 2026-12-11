package com.ferreiradev.sistemamercado.business.mapper;

import com.ferreiradev.sistemamercado.business.Business;
import com.ferreiradev.sistemamercado.business.dto.BusinessResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BusinessMapper {
   BusinessResponse toResponse(Business business);
}
